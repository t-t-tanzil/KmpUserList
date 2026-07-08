package com.potential.kmpuserlist.core.worker

import com.potential.kmpuserlist.core.platform.PlatformContext

/**
 * Placeholder actual: no-op until an iOS app target adopts BGTaskScheduler
 * (only Android was requested/verified for this project).
 */
actual class SyncScheduler actual constructor(context: PlatformContext) {
    actual fun schedulePeriodic() = Unit
    actual fun triggerImmediate() = Unit
}
