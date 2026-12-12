package com.example.traveler

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testAdminLogin() {
        val email = "tahmidkabir5@gmail.com"
        val password = "2004Three@5"
        assertTrue(AdminAccount.isAdminEmail(email))
        val user = AdminAccount.login(password)
        assertNotNull(user)
        assertEquals("admin", user?.role)
        assertEquals(email, user?.email)
    }
}