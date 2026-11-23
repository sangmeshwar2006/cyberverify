package com.cyberverify

import com.cyberverify.presentation.viewmodel.AuthViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthViewModelTest {

    @Test
    fun `login falls back to local session when Firebase is unconfigured`() {
        val viewModel = AuthViewModel(auth = null)
        viewModel.login("test@example.com", "password123") { success, error ->
            assertTrue(success)
            assertEquals(null, error)
        }
        assertTrue(viewModel.userProfile.value.isLoggedIn)
        assertEquals("Test", viewModel.userProfile.value.name)
        assertEquals("test@example.com", viewModel.userProfile.value.email)
    }

    @Test
    fun `register falls back to local session when Firebase is unconfigured`() {
        val viewModel = AuthViewModel(auth = null)
        viewModel.register("John Doe", "john@example.com", "password123") { success, error ->
            assertTrue(success)
            assertEquals(null, error)
        }
        assertTrue(viewModel.userProfile.value.isLoggedIn)
        assertEquals("John Doe", viewModel.userProfile.value.name)
        assertEquals("john@example.com", viewModel.userProfile.value.email)
    }

    @Test
    fun `logout clears session`() {
        val viewModel = AuthViewModel(auth = null)
        viewModel.login("test@example.com", "password123")
        assertTrue(viewModel.userProfile.value.isLoggedIn)

        viewModel.logout()
        assertTrue(!viewModel.userProfile.value.isLoggedIn)
    }
}
