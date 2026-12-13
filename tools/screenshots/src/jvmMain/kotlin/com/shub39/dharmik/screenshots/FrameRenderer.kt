/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.shub39.dharmik.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.Density
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.coroutines.Dispatchers
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

/**
 * Renders [content] off screen and writes it to [target] as a PNG.
 *
 * Getting a settled picture out of a `ComposeScene` is the only delicate part of this module:
 * 1. the first `render(0)` measures, lays out and draws the first frame;
 * 2. the scene is then pumped with an increasing virtual clock while it still reports
 *    invalidations, so `animate*AsState`, `AnimatedVisibility` and the screen transitions reach
 *    their end state before the picture is taken. A short real sleep between frames gives any
 *    coroutine a chance to finish, which virtual time alone cannot do;
 * 3. the [gestures] of the frame are replayed and the scene is settled again, because the screens
 *    keep their scroll position and their expanded rows in local composition state;
 * 4. the last frame of that loop is encoded, so a mid-transition frame can never be captured.
 *
 * The PNG is written through a temporary file, so an existing screenshot is either replaced by a
 * valid PNG or left untouched.
 */
fun renderFrame(
    metrics: FrameMetrics,
    target: File,
    gestures: List<Gesture> = emptyList(),
    content: @Composable () -> Unit,
) {
    val scene =
        ImageComposeScene(
            width = metrics.widthPx,
            height = metrics.heightPx,
            density = Density(metrics.density),
            coroutineContext = Dispatchers.Unconfined,
            content = content,
        )

    try {
        var settled = settle(scene, startNanos = 0L, budget = SETTLE_STEPS)

        gestures.forEach { gesture ->
            replay(scene, metrics, gesture)
            settled.image.close()
            // A drag leaves a scroll fling behind, which keeps invalidating for a long time: the
            // post gesture settle gets a small budget so a fling cannot stall the render.
            settled = settle(scene, settled.timeNanos, budget = GESTURE_SETTLE_STEPS)
        }

        val image = settled.image
        val data =
            requireNotNull(image.encodeToData(EncodedImageFormat.PNG)) {
                "Could not encode ${target.name} as PNG"
            }
        val bytes = data.bytes
        image.close()
        require(bytes.size > PNG_MAGIC.size && bytes.startsWithPngHeader()) {
            "Encoded ${target.name} is not a PNG"
        }
        writeAtomically(target, bytes)
    } finally {
        scene.close()
    }
}

/** The last frame of a settle run and the virtual time it was drawn at. */
private class Settled(val image: Image, val timeNanos: Long)

/**
 * Pumps the scene until it stops reporting invalidations, releasing every intermediate frame.
 *
 * An animated screen can need a hundred frames to settle, and a 3840x2160 surface per frame adds up
 * to gigabytes of native memory, so each image is closed as soon as the next one is drawn.
 */
private fun settle(scene: ImageComposeScene, startNanos: Long, budget: Int): Settled {
    var timeNanos = startNanos
    var stableFrames = 0
    var image = scene.render(timeNanos)

    for (step in 0 until budget) {
        if (stableFrames >= STABLE_FRAMES) break
        Thread.sleep(FRAME_SLEEP_MILLIS)
        timeNanos += FRAME_STEP_NANOS
        image.close()
        image = scene.render(timeNanos)
        stableFrames = if (scene.hasInvalidations()) 0 else stableFrames + 1
    }

    return Settled(image, timeNanos)
}

/** Replays one configured interaction. */
private fun replay(scene: ImageComposeScene, metrics: FrameMetrics, gesture: Gesture) {
    gesture.tap?.let { point ->
        require(point.size == 2) { "A tap needs two coordinates, got $point" }
        val position = Offset(point[0].toFloat(), point[1].toFloat())
        scene.sendPointerEvent(PointerEventType.Press, position, type = PointerType.Touch)
        Thread.sleep(INPUT_SLEEP_MILLIS)
        scene.sendPointerEvent(PointerEventType.Release, position, type = PointerType.Touch)
    }

    gesture.scrollBy?.let { distance -> wheel(scene, metrics, distance) }
}

/**
 * Scrolls the panel with mouse wheel ticks instead of a drag.
 *
 * A drag leaves a fling behind that keeps invalidating the scene, which makes the frame both slow
 * to capture and dependent on how the fling happens to be timed. A wheel scroll is an impulse with
 * no inertia, so the picture is the same on every run.
 */
private fun wheel(scene: ImageComposeScene, metrics: FrameMetrics, distancePx: Int) {
    val position = Offset(metrics.widthPx / 2f, (metrics.panelTopPx + metrics.heightPx) / 2f)
    var remaining = distancePx

    while (remaining != 0) {
        val step =
            if (remaining > 0) maxOf(remaining, WHEEL_PIXELS) else minOf(remaining, -WHEEL_PIXELS)
        remaining -= step
        scene.sendPointerEvent(
            PointerEventType.Scroll,
            position,
            scrollDelta = Offset(0f, step / WHEEL_PIXELS.toFloat()),
            type = PointerType.Mouse,
        )
        Thread.sleep(INPUT_SLEEP_MILLIS)
    }
}

private val PNG_MAGIC = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47)

private fun ByteArray.startsWithPngHeader(): Boolean =
    PNG_MAGIC.indices.all { this[it] == PNG_MAGIC[it] }

private fun writeAtomically(target: File, bytes: ByteArray) {
    target.parentFile?.mkdirs()
    val temp = File(target.parentFile, "${target.name}.tmp")
    try {
        temp.writeBytes(bytes)
        Files.move(
            temp.toPath(),
            target.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE,
        )
    } finally {
        temp.delete()
    }
}

private const val FRAME_STEP_NANOS = 16_000_000L
private const val FRAME_SLEEP_MILLIS = 10L
private const val STABLE_FRAMES = 8
private const val SETTLE_STEPS = 60
private const val GESTURE_SETTLE_STEPS = 20
private const val INPUT_SLEEP_MILLIS = 8L

/** How many pixels of content one mouse wheel tick scrolls. */
private const val WHEEL_PIXELS = 64
