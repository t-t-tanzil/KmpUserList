package com.potential.kmpuserlist.android

import androidx.lifecycle.ViewModel
import com.potential.kmpuserlist.features.user_list.presentation.UserListViewModel

/**
 * Gives the shared view model an Android lifecycle: it survives rotation, and its
 * coroutines are cancelled when the screen is gone for good. No logic belongs here.
 */
class AndroidUserListViewModel(
    private val shared: UserListViewModel
) : ViewModel() {

    val state = shared.state

    fun onAddUser(name: String, age: Int) = shared.onAddUser(name, age)
    fun onDeleteUser(localId: Long) = shared.onDeleteUser(localId)
    fun consumeError() = shared.consumeError()

    override fun onCleared() {
        super.onCleared()
        shared.onCleared()
    }
}
