// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ocr

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import io.github.m41z3.screenshotorganizer.MainActivity
import io.github.m41z3.screenshotorganizer.R
import java.text.NumberFormat
import java.util.UUID

/** Benachrichtigung, solange die Texterkennung läuft, mit Fortschritt und einer Schaltfläche zum Anhalten. */
internal class ProgressNotification(private val context: Context, private val workId: UUID) {

    fun foregroundInfo(read: Int, total: Int): ForegroundInfo =
        ForegroundInfo(ID, build(read, total), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)

    fun update(read: Int, total: Int) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED || android.os.Build.VERSION.SDK_INT < 33
        ) {
            NotificationManagerCompat.from(context).notify(ID, build(read, total))
        }
    }

    private fun build(read: Int, total: Int): Notification {
        createChannel()
        val format = NumberFormat.getIntegerInstance()
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stop = WorkManager.getInstance(context).createCancelPendingIntent(workId)
        return NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_search)
            .setContentTitle(context.getString(R.string.recognition_title))
            .setContentText(
                if (total == 0) null else context.getString(R.string.recognition_progress, format.format(read), format.format(total))
            )
            .setProgress(total, read, total == 0)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(open)
            .addAction(0, context.getString(R.string.recognition_stop), stop)
            .build()
    }

    private fun createChannel() {
        val channel = NotificationChannel(CHANNEL, context.getString(R.string.recognition_channel), NotificationManager.IMPORTANCE_LOW)
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    private companion object {
        const val CHANNEL = "text_recognition"
        const val ID = 1
    }
}
