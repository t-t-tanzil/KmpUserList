package com.potential.kmpuserlist.features.user_list.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Long? = null,
    val name: String,
    val age: Int
)
