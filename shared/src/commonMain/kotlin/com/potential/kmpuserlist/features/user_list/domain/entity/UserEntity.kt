package com.potential.kmpuserlist.features.user_list.domain.entity

data class UserEntity(
    val localId: Long, // assigned by this device, so it exists even offline
    val remoteId: Long?, // assigned by the server; null until synced
    val name: String,
    val age: Int,
    val isSynced: Boolean
)
