package com.potential.kmpuserlist.core.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.potential.kmpuserlist.features.user_list.domain.usecase.SyncUsersUseCase
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val syncUsersUseCase: SyncUsersUseCase by inject()

    override suspend fun doWork(): Result =
        syncUsersUseCase(Unit).fold(
            ifLeft = { Result.retry() },
            ifRight = { Result.success() }
        )
}
