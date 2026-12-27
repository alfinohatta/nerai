package com.nera.nerai.data.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ApiClientUrlTest {
    @Test
    fun acceptsHttpsServerUrl() {
        ApiClient.setBaseUrl("https://api.example.com")
        assertEquals("https://api.example.com/", ApiClient.getBaseUrl())
    }

    @Test
    fun acceptsLocalEmulatorHttpUrl() {
        ApiClient.setBaseUrl("http://10.0.2.2:8080")
        assertEquals("http://10.0.2.2:8080/", ApiClient.getBaseUrl())
    }

    @Test
    fun rejectsRemoteCleartextHttpUrl() {
        assertThrows(IllegalArgumentException::class.java) {
            ApiClient.setBaseUrl("http://api.example.com")
        }
    }

    @Test
    fun rejectsServerUrlWithPath() {
        assertThrows(IllegalArgumentException::class.java) {
            ApiClient.setBaseUrl("https://api.example.com/api")
        }
    }
}
