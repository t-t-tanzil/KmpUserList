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
 * One view model for every platform. It is a plain class so that `shared` needs no UI
 * lifecycle library: whoever creates it must call [onCleared]. Android does that from an
 * androidx ViewModel wrapper, desktop from a DisposableEffect.
 * (androidx.lifecycle.ViewModel is also multiplatform now; using it is a fair alternative.)
 *
 * It reads NetworkInfo directly: online/offline is screen state, not a business rule.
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

        // Also fires once at start, which sends anything left over from last time.
        networkInfo.observe().onEach { online ->
            _state.update { it.copy(isOffline = !online) }
            if (online) sync()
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

    private fun sync() {
        viewModelScope.launch {
            syncUsers(Unit).fold(
                ifLeft = { failure -> _state.update { it.copy(errorMessage = failure.message) } },
                ifRight = { } // the list updates itself: it observes the database
            )
        }
    }

    fun consumeError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun onCleared() {
        viewModelScope.cancel()
    }
}
