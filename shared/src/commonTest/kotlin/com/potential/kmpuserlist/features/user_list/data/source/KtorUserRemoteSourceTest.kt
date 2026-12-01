package com.potential.kmpuserlist.features.user_list.data.source

import com.potential.kmpuserlist.core.network.createHttpClient
import com.potential.kmpuserlist.features.user_list.data.model.UserDto
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * The real client setup from core (createHttpClient), with Ktor's MockEngine in place of
 * the network: it answers what the test says and keeps the request for checking.
 */
class KtorUserRemoteSourceTest {
    private val requests = mutableListOf<HttpRequestData>()

    private fun serverReplying(status: HttpStatusCode, body: String = "") =
        KtorUserRemoteSource(
            client = createHttpClient(MockEngine { request ->
                requests += request
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
            }),
            baseUrl = "https://api.example.test"
        )

    @Test
    fun `posts the user as JSON to the users endpoint`() = runTest {
        val source = serverReplying(HttpStatusCode.Created, """{"id": 11, "name": "Alice", "age": 30}""")

        source.createUser(UserDto(name = "Alice", age = 30))

        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("https://api.example.test/users", request.url.toString())
        assertEquals("""{"name":"Alice","age":30}""", request.body.toByteArray().decodeToString())
    }

    @Test
    fun `returns the id the server gave the user`() = runTest {
        val source = serverReplying(HttpStatusCode.Created, """{"id": 11, "name": "Alice", "age": 30}""")

        val created = source.createUser(UserDto(name = "Alice", age = 30))

        assertEquals(11L, created.id)
    }

    // The repository counts a throw as "not sent", so the row stays pending.
    @Test
    fun `a rejected or failed request throws instead of returning`() = runTest {
        assertFailsWith<ClientRequestException> {
            serverReplying(HttpStatusCode.BadRequest).createUser(UserDto(name = "Alice", age = 30))
        }
        assertFailsWith<ServerResponseException> {
            serverReplying(HttpStatusCode.InternalServerError).createUser(UserDto(name = "Alice", age = 30))
        }
    }
}
