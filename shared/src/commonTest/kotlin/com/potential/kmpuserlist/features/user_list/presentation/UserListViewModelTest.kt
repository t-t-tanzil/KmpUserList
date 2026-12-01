package com.potential.kmpuserlist.features.user_list.presentation

import com.potential.kmpuserlist.core.error.Failure
import com.potential.kmpuserlist.core.util.left
import com.potential.kmpuserlist.features.user_list.domain.entity.UserEntity
import com.potential.kmpuserlist.features.user_list.domain.usecase.AddUserUseCase
import com.potential.kmpuserlist.features.user_list.domain.usecase.DeleteUserUseCase
import com.potential.kmpuserlist.features.user_list.domain.usecase.GetUsersUseCase
import com.potential.kmpuserlist.features.user_list.domain.usecase.SyncUsersUseCase
import com.potential.kmpuserlist.features.user_list.testdoubles.FakeNetworkInfo
import com.potential.kmpuserlist.features.user_list.testdoubles.MockUserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The view model with real use cases on top of a mocked repository: the tests check what
 * the screen shows and which repository calls were made.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UserListViewModelTest {
    private val repository = MockUserRepository()
    private val network = FakeNetworkInfo(online = true)
    private var viewModel: UserListViewModel? = null

    // The view model runs on Dispatchers.Main, which does not exist in unit tests.
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() {
        viewModel?.onCleared()
        Dispatchers.resetMain()
    }

    private fun createViewModel() = UserListViewModel(
        GetUsersUseCase(repository),
        AddUserUseCase(repository),
        DeleteUserUseCase(repository),
        SyncUsersUseCase(repository),
        network
    ).also { viewModel = it }

    private val alice = UserEntity(localId = 1, remoteId = null, name = "Alice", age = 30, isSynced = false)

    @Test
    fun `shows the users and follows every change`() = runTest {
        val vm = createViewModel()
        assertTrue(vm.state.value.users.isEmpty())

        repository.users.value = listOf(alice)

        assertEquals(listOf(alice), vm.state.value.users)
    }

    @Test
    fun `online at start sends what was left from last time`() = runTest {
        val vm = createViewModel()

        assertFalse(vm.state.value.isOffline)
        assertEquals(1, repository.syncCalls)
    }

    @Test
    fun `offline at start shows the banner and does not sync`() = runTest {
        network.online = false

        val vm = createViewModel()

        assertTrue(vm.state.value.isOffline)
        assertEquals(0, repository.syncCalls)
    }

    @Test
    fun `coming back online hides the banner and syncs`() = runTest {
        network.online = false
        val vm = createViewModel()

        network.online = true

        assertFalse(vm.state.value.isOffline)
        assertEquals(1, repository.syncCalls)
    }

    @Test
    fun `an invalid user shows the rule's message and saves nothing`() = runTest {
        val vm = createViewModel()

        vm.onAddUser("   ", 30)

        assertEquals("Name cannot be empty", vm.state.value.errorMessage)
        assertTrue(repository.addCalls.isEmpty())
    }

    @Test
    fun `a valid user is passed to the repository`() = runTest {
        val vm = createViewModel()

        vm.onAddUser("Alice", 30)

        assertEquals(listOf("Alice" to 30), repository.addCalls)
        assertNull(vm.state.value.errorMessage)
    }

    @Test
    fun `a failed save shows the message`() = runTest {
        repository.addResult = Failure.CacheFailure("Disk full").left()
        val vm = createViewModel()

        vm.onAddUser("Alice", 30)

        assertEquals("Disk full", vm.state.value.errorMessage)
    }

    @Test
    fun `delete passes the row id`() = runTest {
        val vm = createViewModel()

        vm.onDeleteUser(7)

        assertEquals(listOf(7L), repository.deleteCalls)
    }

    @Test
    fun `a failed sync shows the message`() = runTest {
        repository.syncResult = Failure.CacheFailure("Database locked").left()

        val vm = createViewModel()

        assertEquals("Database locked", vm.state.value.errorMessage)
    }

    @Test
    fun `consumeError clears the message once it was shown`() = runTest {
        val vm = createViewModel()
        vm.onAddUser("", 30)

        vm.consumeError()

        assertNull(vm.state.value.errorMessage)
    }

    @Test
    fun `after onCleared it stops reacting`() = runTest {
        network.online = false
        val vm = createViewModel()

        vm.onCleared()
        network.online = true

        assertEquals(0, repository.syncCalls)
    }
}
