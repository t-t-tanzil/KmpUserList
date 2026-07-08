package com.potential.kmpuserlist.features.user_list.presentation

import com.potential.kmpuserlist.core.network.NetworkInfo
import com.potential.kmpuserlist.features.user_list.domain.usecase.AddUserParams
import com.potential.kmpuserlist.features.user_list.domain.usecase.AddUserUseCase
import com.potential.kmpuserlist.features.user_list.domain.usecase.DeleteUserUseCase
import com.potential.kmpuserlist.features.user_list.domain.usecase.GetUsersUseCase
import com.potential.kmpuserlist.features.user_list.domain.usecase.SyncUsersUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Plain multiplatform "ViewModel": kept free of androidx.lifecycle so it stays usable
 * from any target. androidApp wraps it in a real androidx ViewModel; call [onCleared]
 * from wherever owns its lifecycle if you use it standalone.
 */
class UserListViewModel(
    private val getUsers: GetUsersUseCase,
    private val addUser: AddUserUseCase,
    private val deleteUser: DeleteUserUseCase,
    private val syncUsers: SyncUsersUseCase,
    private val networkInfo: NetworkInfo
) {
    private val viewModelScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(UserListState())
    val state: StateFlow<UserListState> = _state.asStateFlow()

    init {
        getUsers().onEach { users ->
            _state.update { it.copy(users = users) }
        }.launchIn(viewModelScope)

        networkInfo.observe().onEach { online ->
            _state.update { it.copy(isOffline = !online) }
            if (online) requestSync()
        }.launchIn(viewModelScope)
    }

    fun onAddUser(name: String, age: Int) {
        viewModelScope.launch {
            addUser(AddUserParams(name, age)).fold(
                ifLeft = { failure -> _state.update { it.copy(errorMessage = failure.message) } },
                ifRight = { }
            )
        }
    }

    fun onDeleteUser(localId: Long) {
        viewModelScope.launch {
            deleteUser(localId).fold(
                ifLeft = { failure -> _state.update { it.copy(errorMessage = failure.message) } },
                ifRight = { }
            )
        }
    }

    fun requestSync() {
        viewModelScope.launch {
            _state.update { it.copy(isSyncing = true) }
            syncUsers(Unit).fold(
                ifLeft = { failure -> _state.update { it.copy(errorMessage = failure.message) } },
                ifRight = { }
            )
            _state.update { it.copy(isSyncing = false) }
        }
    }

    fun consumeError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun onCleared() {
        viewModelScope.cancel()
    }
}
