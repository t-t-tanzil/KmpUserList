package com.potential.kmpuserlist.core.worker

import com.potential.kmpuserlist.core.platform.PlatformContext
import com.potential.kmpuserlist.features.user_list.domain.usecase.SyncUsersUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.time.Duration.Companion.minutes

/**
 * No WorkManager on the JVM, so periodic sync is a simple coroutine loop for the
 * lifetime of the desktop process.
 */
actual class SyncScheduler actual constructor(context: PlatformContext) : KoinComponent {

    private val syncUsersUseCase: SyncUsersUseCase by inject()
    private val scope = CoroutineScope(SupervisorJob())
    private var periodicJob: Job? = null

    actual fun schedulePeriodic() {
        periodicJob?.cancel()
        periodicJob = scope.launch {
            while (isActive) {
                delay(15.minutes)
                syncUsersUseCase(Unit)
            }
        }
    }

    actual fun triggerImmediate() {
        scope.launch { syncUsersUseCase(Unit) }
    }
}
