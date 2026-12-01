package com.potential.kmpuserlist.features.user_list.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.util.Either
import com.potential.kmpuserlist.features.user_list.domain.entity.SyncResult
import com.potential.kmpuserlist.features.user_list.domain.usecase.SyncUsersUseCase
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * WorkManager creates workers itself, so the use case cannot come in through the
 * constructor; it is looked up from Koin instead.
 */
class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val syncUsersUseCase: SyncUsersUseCase by inject()

    override suspend fun doWork(): Result = syncUsersUseCase(Unit).toWorkResult()
}

/** Asks WorkManager to retry (with backoff) while any row is still waiting to be sent. */
internal fun Either<Failure, SyncResult>.toWorkResult(): ListenableWorker.Result = fold(
    ifLeft = { ListenableWorker.Result.retry() },
    ifRight = { if (it.stillPending > 0) ListenableWorker.Result.retry() else ListenableWorker.Result.success() }
)
