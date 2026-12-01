package com.potential.kmpuserlist.core.worker

import com.potential.kmpuserlist.core.platform.PlatformContext
import com.potential.kmpuserlist.features.user_list.domain.usecase.SyncUsersUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.time.Duration.Companion.minutes

/**
 * The JVM has no WorkManager, so this is a loop that lives as long as the app does.
 * Failed rows are simply tried again on the next round.
 */
actual class SyncScheduler actual constructor(context: PlatformContext) : KoinComponent {

    // Looked up when first used, the same way Android's SyncWorker gets it.
    private val syncUsersUseCase: SyncUsersUseCase by inject()
    private val scope = CoroutineScope(SupervisorJob())

    actual fun schedulePeriodic() {
        scope.launch {
            while (true) {
                delay(15.minutes)
                syncUsersUseCase(Unit)
            }
        }
    }
}
