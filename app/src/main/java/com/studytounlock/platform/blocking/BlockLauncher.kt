package com.studytounlock.platform.blocking

import android.content.Context
import android.content.Intent
import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.ui.lock.LockActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlockLauncher @Inject constructor(
    @ApplicationContext private val context: Context,
) : LockOverlayLauncher {
    override fun launch(packageName: String, unlockMinutes: Int, questionSetId: Long?) {
        launch(packageName, unlockMinutes, questionSetId, AppBlockMode.TIMED_UNLOCK)
    }

    fun launch(packageName: String, unlockMinutes: Int, questionSetId: Long?, blockMode: AppBlockMode) {
        val intent = Intent(context, LockActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(LockActivity.EXTRA_PACKAGE_NAME, packageName)
            putExtra(LockActivity.EXTRA_UNLOCK_MINUTES, unlockMinutes)
            putExtra(LockActivity.EXTRA_QUESTION_SET_ID, questionSetId ?: -1L)
            putExtra(LockActivity.EXTRA_BLOCK_MODE, blockMode.name)
        }
        context.startActivity(intent)
    }
}
