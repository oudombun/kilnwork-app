/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KilnworkWidgetUpdater @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun refresh() {
        runCatching {
            KilnworkWidget().updateAll(context)
        }
    }
}
