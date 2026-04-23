package com.studytounlock.platform.blocking

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class UnlockExpiryReceiver : BroadcastReceiver() {
    @Inject lateinit var unlockExpiryMonitor: UnlockExpiryMonitor

    override fun onReceive(context: Context, intent: Intent) {
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: return
        val unlockMinutes = intent.getIntExtra(EXTRA_UNLOCK_MINUTES, 1)
        val questionSetId = intent.getLongExtra(EXTRA_QUESTION_SET_ID, -1L).takeIf { it > 0 }

        unlockExpiryMonitor.handleUnlockExpired(
            packageName = packageName,
            unlockMinutes = unlockMinutes,
            questionSetId = questionSetId,
        )
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        const val EXTRA_UNLOCK_MINUTES = "extra_unlock_minutes"
        const val EXTRA_QUESTION_SET_ID = "extra_question_set_id"
    }
}
