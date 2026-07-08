package com.potential.kmpuserlist.features.user_list.presentation

import com.potential.kmpuserlist.features.user_list.domain.entity.UserEntity

data class UserListState(
    val users: List<UserEntity> = emptyList(),
    val isOffline: Boolean = false,
    val isSyncing: Boolean = false,
    val errorMessage: String? = null
)
