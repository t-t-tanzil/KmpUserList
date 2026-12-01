package com.potential.kmpuserlist.features.user_list.data.source

import com.potential.kmpuserlist.features.user_list.data.model.UserDto

/** What the repository needs from the server. An interface so tests need no HTTP client. */
interface UserRemoteSource {
    /** Throws if the request fails. */
    suspend fun createUser(dto: UserDto): UserDto
}
