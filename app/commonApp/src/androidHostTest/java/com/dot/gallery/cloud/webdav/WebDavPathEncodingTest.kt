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
import org.junit.Before
import org.junit.Test

class WebDavPathEncodingTest {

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
    fun deleteOfHashPrefixedFileDoesNotTargetItsFolder() {
        assertEquals("/dav/album/%231.jpg", deletedPath("album/#1.jpg"))
    }

    @Test
    fun hashInFolderNameIsKept() {
        assertEquals("/dav/Trip%20%231/a.jpg", deletedPath("Trip #1/a.jpg"))
    }

    @Test
    fun questionMarkAndPercentAreEncoded() {
        assertEquals("/dav/album/why%3F.jpg", deletedPath("album/why?.jpg"))
        assertEquals("/dav/album/50%2520off.jpg", deletedPath("album/50%20off.jpg"))
    }

    @Test
    fun ordinaryPathsAndRootAreUnchanged() {
        assertEquals("/dav/album/a.jpg", deletedPath("/album/a.jpg"))
        assertEquals(server.url("/dav/").toString(), client.getDownloadUrl(""))
    }

    @Test
    fun encodedPathRoundTrips() {
        val path = "Trip #1/50% why?.jpg"
        assertEquals(path, client.relativePath(client.getDownloadUrl(path)))
    }

    private fun deletedPath(remotePath: String): String? {
        server.enqueue(MockResponse().setResponseCode(204))
        client.delete(remotePath)
        return server.takeRequest().path
    }
}
