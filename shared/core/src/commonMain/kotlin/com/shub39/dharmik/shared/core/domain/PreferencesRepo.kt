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
package com.shub39.dharmik.shared.core.domain

import kotlinx.coroutines.flow.Flow

interface PreferencesRepo {
    fun getAppTheme(): Flow<AppTheme>

    suspend fun setAppTheme(appTheme: AppTheme)

    fun getBgBookMark(): Flow<LongPair>

    suspend fun setBgBookMark(mark: LongPair)

    fun getVerseCardState(): Flow<VerseCardState>

    suspend fun setVerseCardState(state: VerseCardState)

    fun getFontSize(): Flow<Float>

    suspend fun setFontSize(size: Float)

    fun getBulkAudioVersion(): Flow<String?>

    suspend fun setBulkAudioVersion(version: String?)

    fun getProgressiveBlur(): Flow<Boolean>

    suspend fun setProgressiveBlur(pref: Boolean)
}
