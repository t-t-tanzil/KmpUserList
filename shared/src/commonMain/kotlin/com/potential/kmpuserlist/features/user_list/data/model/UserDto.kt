package com.potential.kmpuserlist.features.user_list.data.model

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@InternalSerializationApi @Serializable
data class UserDto(
    val id: Long? = null,
    val name: String,
    val age: Int
)
