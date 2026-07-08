package com.potential.kmpuserlist.android

import androidx.lifecycle.ViewModel
import com.potential.kmpuserlist.features.user_list.presentation.UserListViewModel

/**
 * Thin androidx.lifecycle.ViewModel adapter around the shared multiplatform
 * UserListViewModel, so Compose gets lifecycle-aware retention over configuration changes.
 */
class AndroidUserListViewModel(
    private val shared: UserListViewModel
) : ViewModel() {

    val state = shared.state

    fun onAddUser(name: String, age: Int) = shared.onAddUser(name, age)
    fun onDeleteUser(localId: Long) = shared.onDeleteUser(localId)
    fun requestSync() = shared.requestSync()
    fun consumeError() = shared.consumeError()

    override fun onCleared() {
        super.onCleared()
        shared.onCleared()
    }
}
