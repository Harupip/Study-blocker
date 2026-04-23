package com.studytounlock.platform.blocking

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class UnlockExpiryMonitorTest {

    @Test
    fun handleUnlockExpired_reopensLockWhenBlockedAppIsStillForeground() = runBlocking {
        val launched = mutableListOf<LaunchRequest>()
        val monitor = UnlockExpiryMonitor(
            foregroundAppDetector = FakeForegroundAppDetector("com.facebook.katana"),
            lockOverlayLauncher = FakeLockOverlayLauncher(launched),
        )

        monitor.handleUnlockExpired(
            packageName = "com.facebook.katana",
            unlockMinutes = 1,
            questionSetId = 42L,
        )

        assertEquals(
            listOf(LaunchRequest("com.facebook.katana", 1, 42L)),
            launched,
        )
    }

    @Test
    fun handleUnlockExpired_doesNothingWhenDifferentAppIsForeground() = runBlocking {
        val launched = mutableListOf<LaunchRequest>()
        val monitor = UnlockExpiryMonitor(
            foregroundAppDetector = FakeForegroundAppDetector("com.android.settings"),
            lockOverlayLauncher = FakeLockOverlayLauncher(launched),
        )

        monitor.handleUnlockExpired(
            packageName = "com.facebook.katana",
            unlockMinutes = 1,
            questionSetId = null,
        )

        assertEquals(emptyList<LaunchRequest>(), launched)
    }
}

private data class LaunchRequest(
    val packageName: String,
    val unlockMinutes: Int,
    val questionSetId: Long?,
)

private class FakeForegroundAppDetector(
    private val packageName: String?,
) : ForegroundAppDetector {
    override fun getForegroundPackageName(): String? = packageName
}

private class FakeLockOverlayLauncher(
    private val launched: MutableList<LaunchRequest>,
) : LockOverlayLauncher {
    override fun launch(packageName: String, unlockMinutes: Int, questionSetId: Long?) {
        launched += LaunchRequest(packageName, unlockMinutes, questionSetId)
    }
}
