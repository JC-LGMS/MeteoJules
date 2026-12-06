// SPDX-FileCopyrightText: 2026 Jean-Cyril Poiraud <jclgms@gmail.com>
// SPDX-License-Identifier: AGPL-3.0-only
package com.meteojules.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Reçoit l'alarme quotidienne : affiche la notification météo
 * puis reprogramme la prochaine occurrence (jour suivant activé).
 */
class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val scheduledAt = intent.getLongExtra(WeatherNotificationScheduler.EXTRA_SCHEDULED_AT, 0L)
        // Reprogramme tout de suite : la chaîne survit même si l'affichage échoue
        // ou si le processus est tué pendant l'appel réseau.
        WeatherNotificationScheduler.scheduleNext(context)
        val pendingResult = goAsync()
        Thread {
            try {
                if (!WeatherNotificationScheduler.showNotification(context)) {
                    WeatherNotificationScheduler.scheduleRetry(context, scheduledAt)
                }
            } catch (_: Exception) {
                // Ne jamais crasher depuis un receiver
            } finally {
                pendingResult.finish()
            }
        }.start()
    }
}

/** Reprogramme la notification après un redémarrage ou une mise à jour de l'app. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            WeatherNotificationScheduler.scheduleNext(context)
        }
    }
}
