package com.studytounlock.platform.blocking

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import com.studytounlock.platform.permissions.PermissionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

interface ForegroundAppDetector {
    fun getForegroundPackageName(): String?
}

interface LockOverlayLauncher {
    fun launch(packageName: String, unlockMinutes: Int, questionSetId: Long?)
}

interface UnlockExpirySchedulerContract {
    fun schedule(packageName: String, triggerAtMillis: Long, unlockMinutes: Int, questionSetId: Long?)
    fun cancel(packageName: String)
}

@Singleton
class UnlockExpiryMonitor @Inject constructor(
    private val foregroundAppDetector: ForegroundAppDetector,
    private val lockOverlayLauncher: LockOverlayLauncher,
) {
    fun handleUnlockExpired(packageName: String, unlockMinutes: Int, questionSetId: Long?) {
        if (foregroundAppDetector.getForegroundPackageName() != packageName) {
            return
        }

        lockOverlayLauncher.launch(
            packageName = packageName,
            unlockMinutes = unlockMinutes,
            questionSetId = questionSetId,
        )
    }
}

@Singleton
class UsageStatsForegroundAppDetector @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionRepository: PermissionRepository,
) : ForegroundAppDetector {
    override fun getForegroundPackageName(): String? {
        if (!permissionRepository.getPermissionStatus().usageAccessEnabled) {
            return null
        }

        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val events = usageStatsManager.queryEvents(endTime - LOOKBACK_WINDOW_MILLIS, endTime)
        val event = UsageEvents.Event()
        var foregroundPackage: String? = null

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
            ) {
                foregroundPackage = event.packageName
            }
        }

        return foregroundPackage
    }

    private companion object {
        const val LOOKBACK_WINDOW_MILLIS = 10_000L
    }
}

@Singleton
class UnlockExpiryScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionRepository: PermissionRepository,
) : UnlockExpirySchedulerContract {
    override fun cancel(packageName: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(
            pendingIntent(
                packageName = packageName,
                unlockMinutes = 0,
                questionSetId = null,
            ),
        )
    }

    override fun schedule(packageName: String, triggerAtMillis: Long, unlockMinutes: Int, questionSetId: Long?) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = pendingIntent(
            packageName = packageName,
            unlockMinutes = unlockMinutes,
            questionSetId = questionSetId,
        )

        alarmManager.cancel(pendingIntent)
        if (permissionRepository.getPermissionStatus().exactAlarmEnabled) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun pendingIntent(packageName: String, unlockMinutes: Int, questionSetId: Long?): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            packageName.hashCode(),
            Intent(context, UnlockExpiryReceiver::class.java).apply {
                putExtra(UnlockExpiryReceiver.EXTRA_PACKAGE_NAME, packageName)
                putExtra(UnlockExpiryReceiver.EXTRA_UNLOCK_MINUTES, unlockMinutes)
                putExtra(UnlockExpiryReceiver.EXTRA_QUESTION_SET_ID, questionSetId ?: -1L)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
