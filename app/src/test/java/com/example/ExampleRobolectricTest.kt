package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ExtensionDirectoryData
import com.example.data.local.FrioCarnesDatabase
import com.example.data.local.DatabaseSeeder
import com.example.data.repository.FrioCarnesRepository
import com.example.data.security.KeystoreCryptoManager
import com.example.domain.model.FrioCarnesRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Frío Carnes Seguridad", appName)
    }

    @Test
    fun `verify extension directory and dual lince validation lock`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = FrioCarnesDatabase.getDatabase(context)
        DatabaseSeeder.seedIfEmpty(db)
        val repo = FrioCarnesRepository(context, db)

        val fleet = repo.fleetFlow.first()
        assertEquals(10, fleet.size)
        assertEquals(7, fleet.count { it.status == "EN_PLANTA" })
        assertEquals(2, fleet.count { it.status == "PERNOCTA_FUERA" })
        assertEquals(1, fleet.count { it.status == "EN_TALLER" })

        val dispatch = repo.dispatchesFlow.first().first()
        // Lince 1 alone must keep PARCIAL_LINCE, never APROBADO_FINAL until Lince 2 also validates
        val afterL1 = repo.validateDispatch(dispatch, FrioCarnesRole.LINCE_1, "Juana Rabanales", true)
        assertEquals("PARCIAL_LINCE", afterL1)

        val updatedDispatch = repo.dispatchesFlow.first().first()
        val afterL2 = repo.validateDispatch(updatedDispatch, FrioCarnesRole.LINCE_2, "Lince 2", true)
        assertEquals("APROBADO_FINAL", afterL2)

        assertTrue(ExtensionDirectoryData.extensions.any { it.extensionRange.contains("100") })
        assertTrue(ExtensionDirectoryData.extensions.any { it.extensionRange.contains("174") })

        val encrypted = KeystoreCryptoManager.encrypt("TailscaleToken123")
        assertEquals("TailscaleToken123", KeystoreCryptoManager.decrypt(encrypted))
    }
}
