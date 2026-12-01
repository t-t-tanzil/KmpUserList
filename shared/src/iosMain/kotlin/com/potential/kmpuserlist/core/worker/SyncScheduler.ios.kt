package com.potential.kmpuserlist.core.worker

import com.potential.kmpuserlist.core.platform.PlatformContext

/** iOS actual intentionally stubbed — no iOS app target in this repo yet */
actual class SyncScheduler actual constructor(context: PlatformContext) {
    actual fun schedulePeriodic() = Unit
}
