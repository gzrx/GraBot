package com.example.grabot.ui.screen.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.grabot.MainCoroutineRule
import com.example.grabot.api.RetrofitInstance
import com.example.grabot.getOrAwaitValue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class AuthViewModelTest {

    @get:Rule
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    var mainCoroutineRule = MainCoroutineRule()

    private lateinit var viewModel: AuthViewModel
    private lateinit var userRepository: UserRepository
    private lateinit var context: Context
    private lateinit var sharedPreferences: SharedPreferences

    @Before
    fun setup() {
        context = mock()
        sharedPreferences = mock()
        whenever(context.getSharedPreferences(any(), any()))
            .thenReturn(sharedPreferences)

        RetrofitInstance.init(context)
        userRepository = mock()
        viewModel = AuthViewModel(userRepository)
    }

    @Test
    fun `login with empty credentials returns error`() = runTest {
        println("\n\n\n\n\n\n\n\n\n\n\n")
        println("Testing login with empty credentials...")

        println("Calling viewModel.login(\"\", \"\")")
        viewModel.login("", "")

        val result = viewModel.authState.getOrAwaitValue()
        println("Expected result: AuthState.Error(\"Username or password can't be empty\")")
        println("Actual result: $result")

        assertEquals(AuthState.Error("Username or password can't be empty"), result)

        println("Test passed!")
        println("\n\n\n")
    }
}
