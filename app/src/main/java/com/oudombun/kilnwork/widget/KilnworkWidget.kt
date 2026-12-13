/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.kilnwork.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.oudombun.kilnwork.MainActivity
import com.oudombun.kilnwork.core.data.repository.FocusSessionRepository
import com.oudombun.kilnwork.core.data.repository.UserSettingsRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first

class KilnworkWidget : GlanceAppWidget() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface KilnworkWidgetEntryPoint {
        fun focusSessionRepository(): FocusSessionRepository
        fun userSettingsRepository(): UserSettingsRepository
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            KilnworkWidgetEntryPoint::class.java,
        )
        val todayMinutes = entryPoint.focusSessionRepository().observeTodayFocusMinutes().first()
        val streakDays = entryPoint.focusSessionRepository().observeCurrentStreakDays().first()
        val dailyGoalMinutes = entryPoint.userSettingsRepository().settings.first().dailyGoalMinutes

        provideContent {
            KilnworkWidgetContent(
                todayMinutes = todayMinutes,
                dailyGoalMinutes = dailyGoalMinutes,
                streakDays = streakDays,
            )
        }
    }
}

@Composable
private fun KilnworkWidgetContent(
    todayMinutes: Int,
    dailyGoalMinutes: Int,
    streakDays: Int,
) {
    val progress = if (dailyGoalMinutes <= 0) {
        0f
    } else {
        (todayMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
    }
    val pct = (progress * 100f).toInt()

    val surfaceBg = ColorProvider(Color(0xFF121722))
    val pillBg = ColorProvider(Color(0xFF1F2737))
    val ember = ColorProvider(Color(0xFFF97316))
    val trackBg = ColorProvider(Color(0xFF263042))
    val textPrimary = ColorProvider(Color(0xFFF8FAFC))
    val textMuted = ColorProvider(Color(0xFF94A3B8))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(surfaceBg)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(16.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = "Kilnwork",
                style = TextStyle(
                    color = ember,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Box(
                modifier = GlanceModifier
                    .background(pillBg)
                    .cornerRadius(999.dp)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "${streakDays}d streak",
                    style = TextStyle(
                        color = textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.Bottom,
        ) {
            Text(
                text = "$todayMinutes",
                style = TextStyle(
                    color = textPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.width(4.dp))
            Text(
                text = "/ $dailyGoalMinutes min",
                style = TextStyle(
                    color = textMuted,
                    fontSize = 13.sp,
                ),
                modifier = GlanceModifier.padding(bottom = 4.dp),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = "$pct%",
                style = TextStyle(
                    color = ember,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = GlanceModifier.padding(bottom = 4.dp),
            )
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        LinearProgressIndicator(
            progress = progress,
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(6.dp)
                .cornerRadius(999.dp),
            color = ember,
            backgroundColor = trackBg,
        )
    }
}
