package com.studytounlock.platform.blocking

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.studytounlock.domain.blocking.BlockingCoordinator
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AppBlockAccessibilityService : AccessibilityService() {
    @Inject lateinit var blockingCoordinator: BlockingCoordinator
    @Inject lateinit var blockLauncher: BlockLauncher

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastInterceptedPackage: String? = null
    private var lastInterceptedAt: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return
        val now = System.currentTimeMillis()
        if (packageName == this.packageName) return
        if (packageName == lastInterceptedPackage && now - lastInterceptedAt < 1_500L) return

        serviceScope.launch {
            val decision = blockingCoordinator.isBlockedNow(packageName)
            if (decision.shouldBlock) {
                lastInterceptedPackage = packageName
                lastInterceptedAt = now
                performGlobalAction(GLOBAL_ACTION_HOME)
                blockLauncher.launch(
                    packageName = packageName,
                    unlockMinutes = decision.unlockDurationMinutes ?: 10,
                    questionSetId = decision.questionSetId,
                    blockMode = decision.blockMode,
                )
            }
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
