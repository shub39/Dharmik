# Screenshot renderer

Renders the store screenshots from the real app composables, off screen, with Compose Desktop.
Nothing is uploaded and there is no CI job: the PNGs are reviewed and committed by hand.

The renderer has to run from inside the repository, because it reads the chapter files from
`gita/text`.

```bash
./gradlew :tools:screenshots:run                 # every frame
./gradlew :tools:screenshots:run --args="--only 3"
./gradlew :tools:screenshots:run --args="--layout wide"
./gradlew :tools:screenshots:run --args="--out /tmp/frames"   # dry run, no repo write
```

| Flag | Meaning |
| :--- | :--- |
| `--only 1,6` | render only these frame numbers (the `file` name without `.png`). |
| `--layout phone\|wide` | render only the phone or the wide frames. |
| `--out <dir>` | write everything there instead of fastlane. |
| `--config <json>` | use another frame list than `src/jvmMain/resources/frames.json`. |

Output — one directory, both layouts, told apart by the file name:

| Frames | Layout | Size |
| :--- | :--- | :--- |
| `1.png` … `5.png` | `PHONE` | 1620 × 2880 |
| `6.png` … `10.png` | `WIDE` | 3840 × 2160 |

Everything lands in `fastlane/metadata/android/en-US/images/phoneScreenshots`.

## Files

| File | Purpose |
| :--- | :--- |
| `Main.kt` | flags, repository root lookup, render loop. |
| `FrameConfig.kt` | the JSON model: headline, screen, layout, fixtures, palette. |
| `FrameRenderer.kt` | `ImageComposeScene`, settle loop, gestures, atomic PNG write. |
| `MarketingFrame.kt` | `FrameMetrics` (phone / wide) and the frame chrome. |
| `FrameScreens.kt` | theme, window size class, navigation rail, screen dispatch. |
| `SampleData.kt` | turns the JSON fixtures into the state objects the screens take. |
| `resources/frames.json` | the frame list, the only file a designer needs to touch. |
| `resources/collections.json` | the collections of the store listing. |

The verse text is not copied into this module: `SampleData` reads
`gita/text/bhagavad_gita_chapter_<n>.json` from the repository root (found by walking up to
`settings.gradle.kts`), so the frames always show the same text the app ships.

## Adding or changing a frame

Only `frames.json` changes: pick a `screen`, the fixture fields (`chapter`, `verse`,
`verseCardState`, `favoriteRefs`, `bookmarkRef`, `collection`, playback) and the palette
(`background`, `seedColor`, `headlineColor`).

`gesture` replays an interaction before the picture is taken, for state a fixture cannot set:

```json
"gesture": [{ "scrollBy": 600 }, { "tap": [810, 1950] }]
```

- `scrollBy` scrolls the panel by that many pixels with mouse wheel ticks (positive scrolls down).
  Wheel ticks are used instead of a drag because a drag starts a scroll fling that keeps the scene
  invalidating, which makes the capture slow and non-deterministic.
- `tap` clicks a point in frame pixels, e.g. to expand a translation row.

Coordinates and offsets are tuned by rendering into `--out /tmp/frames` and looking at the result.
