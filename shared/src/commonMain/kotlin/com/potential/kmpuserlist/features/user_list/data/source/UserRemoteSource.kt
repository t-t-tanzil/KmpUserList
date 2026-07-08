package com.potential.kmpuserlist.features.user_list.data.source

import com.potential.kmpuserlist.features.user_list.data.model.UserDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class UserRemoteSource(private val client: HttpClient) {
    suspend fun createUser(dto: UserDto): UserDto =
        client.post("https://jsonplaceholder.typicode.com/users") {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }.body()
}
