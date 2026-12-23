/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.cloud

import com.dot.gallery.cloud.core.ProviderType
import com.dot.gallery.cloud.sync.isBackupTransferAllowed
import com.dot.gallery.data.entity.CloudServerConfigEntity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupTransferAllowedTest {

    @Test
    fun switchingToMeteredStopsWifiOnlyAccounts() {
        assertTrue(allowed(config(), isMetered = false))
        assertFalse(allowed(config(), isMetered = true))
        assertFalse(allowed(config(), isMetered = true, isManual = true))
    }

    @Test
    fun cellularOverridesApplyPerMediaType() {
        val photosOnly = config().copy(cellularPhotos = true)
        assertTrue(allowed(photosOnly, isMetered = true))
        assertFalse(allowed(photosOnly, isMetered = true, mimeType = "video/mp4"))
    }

    @Test
    fun chargingRuleOnlyLimitsBackgroundRuns() {
        val charging = config().copy(requireCharging = true)
        assertFalse(allowed(charging, isCharging = false))
        assertTrue(allowed(charging, isCharging = true))
        assertTrue(allowed(charging, isCharging = false, isManual = true))
    }

    private fun config() = CloudServerConfigEntity(
        providerType = ProviderType.NEXTCLOUD,
        serverUrl = "https://cloud.example",
        wifiOnly = true
    )

    private fun allowed(
        config: CloudServerConfigEntity,
        mimeType: String = "image/jpeg",
        isManual: Boolean = false,
        isMetered: Boolean = false,
        isCharging: Boolean = false
    ) = isBackupTransferAllowed(config, mimeType, isManual, isMetered, isCharging)
}
