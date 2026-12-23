/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.cloud.webdav

import com.dot.gallery.cloud.webdav.data.api.WebDavClient
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WebDavUploadMtimeTest {

    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var server: MockWebServer
    private lateinit var client: WebDavClient

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        client = WebDavClient(
            okHttpClient = OkHttpClient(),
            baseUrl = server.url("/dav").toString(),
            username = "u",
            password = "p",
            filesEndpoint = ""
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun mediaDateIsSentAsMtime() {
        assertEquals("1786000000", uploadedMtime(1_786_000_000L))
    }

    @Test
    fun missingOrInvalidDateSendsNoHeader() {
        assertNull(uploadedMtime(null))
        assertNull(uploadedMtime(0L))
    }

    private fun uploadedMtime(seconds: Long?): String? {
        val file = folder.newFile().apply { writeText("x") }
        server.enqueue(MockResponse().setResponseCode(201))
        client.upload("album/a.jpg", file, "image/jpeg", modifiedAtSeconds = seconds)
        return server.takeRequest().getHeader("X-OC-MTime")
    }
}
