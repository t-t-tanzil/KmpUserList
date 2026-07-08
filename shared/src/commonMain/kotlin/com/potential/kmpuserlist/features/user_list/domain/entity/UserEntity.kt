package com.potential.kmpuserlist.features.user_list.domain.entity

data class UserEntity(
    val localId: Long,
    val remoteId: Long?,
    val name: String,
    val age: Int,
    val isSynced: Boolean
)
