/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.core.notifications

import android.app.NotificationManager
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DndController @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val notificationManager: NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private var previousFilter: Int? = null

    fun hasPolicyAccess(): Boolean = notificationManager.isNotificationPolicyAccessGranted

    @Synchronized
    fun setFocusDndActive(active: Boolean) {
        if (!hasPolicyAccess()) {
            previousFilter = null
            return
        }

        if (active) {
            if (previousFilter == null) {
                val current = notificationManager.currentInterruptionFilter
                if (current == NotificationManager.INTERRUPTION_FILTER_ALL) {
                    runCatching {
                        notificationManager.setInterruptionFilter(
                            NotificationManager.INTERRUPTION_FILTER_PRIORITY,
                        )
                        previousFilter = current
                    }
                }
            }
        } else {
            val saved = previousFilter ?: return
            previousFilter = null
            runCatching {
                notificationManager.setInterruptionFilter(saved)
            }
        }
    }
}
