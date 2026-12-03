package com.instantroom

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.instantroom.core.*
import com.instantroom.data.InstantDatabase
import com.instantroom.data.PhotoRepository
import com.instantroom.data.Preferences
import com.instantroom.data.Settings
import com.instantroom.imaging.FilmProcessor
import com.instantroom.ui.InstantTheme
import com.instantroom.ui.ManualFilmScreen
import com.instantroom.ui.RoomViewModel
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ManualFilmWorkflowTest {
    @get:Rule val compose = createComposeRule()

    @Test fun manualReplacementSurvivesViewModelRecreationAndCommitsOnlyAfterClosure() {
        val app = ApplicationProvider.getApplicationContext<InstantRoomApp>()
        val session = app.getSharedPreferences("manual-film-load", 0)
        val previousSession = session.getString("session", null)
        session.edit().remove("session").commit()
        val database = Room.inMemoryDatabaseBuilder(app, InstantDatabase::class.java).build()
        val repository = PhotoRepository(app, database, FilmProcessor(Preferences(app)))
        runBlocking { repository.replace(FilmFormat.CLASSIC, Appearance.COLOR) }
        val old = runBlocking {
            val old = checkNotNull(repository.active())
            database.dao().consume(old.id)
            checkNotNull(repository.active())
        }
        lateinit var vm: RoomViewModel
        compose.runOnUiThread { vm = RoomViewModel(app, repository) }
        try {
            compose.waitUntil(15_000) { vm.initialized.value }
            compose.runOnUiThread {
                assertTrue(vm.startManualLoad())
                val locked = checkNotNull(vm.manualLoad.value)
                vm.advanceManualLoad(locked)
                vm.advanceManualLoad(locked)
                assertEquals(ManualStage.UNLOCKED, vm.manualLoad.value?.stage)
                repeat(3) { vm.advanceManualLoad(checkNotNull(vm.manualLoad.value)) }
                val selector = checkNotNull(vm.manualLoad.value)
                val stock = FilmStock(FilmFormat.GO, Appearance.WARM)
                vm.selectManualFilm(selector, stock)
                repeat(6) { vm.advanceManualLoad(checkNotNull(vm.manualLoad.value)) }
                vm.advanceManualLoad(checkNotNull(vm.manualLoad.value))
                assertEquals(ManualStage.PARTIAL_INSERTION, vm.manualLoad.value?.stage)
                vm.takePicture(false)
                assertEquals(CapturePhase.IDLE, vm.capture.value.phase)
                vm.viewModelScope.cancel()
                vm = RoomViewModel(app, repository)
                assertEquals(stock, vm.manualLoad.value?.stock)
                assertEquals(ManualStage.PARTIAL_INSERTION, vm.manualLoad.value?.stage)
            }
            compose.waitUntil(15_000) { vm.initialized.value }
            compose.setContent {
                val load by vm.manualLoad.collectAsState()
                val cart by vm.cartridge.collectAsState()
                InstantTheme {
                    load?.let { ManualFilmScreen(vm, it, cart, Settings(cameraColor = CameraColor.RED), true) }
                }
            }
            compose.onNodeWithText("Blush · 9 shots remaining").assertIsDisplayed()
            compose.onNodeWithText("Realign cartridge").performScrollTo().performClick()
            assertEquals(ManualStage.ALIGNED, vm.manualLoad.value?.stage)
            repeat(2) { compose.onNodeWithTag("advance-film").performScrollTo().performClick() }
            assertEquals(old, runBlocking { repository.active() })
            val operation = checkNotNull(vm.manualLoad.value).operationId
            compose.onNodeWithTag("advance-film").performScrollTo().performClick()
            compose.waitUntil(15_000) { vm.manualLoad.value == null }
            val loaded = runBlocking { checkNotNull(repository.active()) }
            assertEquals(operation, loaded.id)
            assertEquals("GO", loaded.format)
            assertEquals("WARM", loaded.appearance)
            assertEquals(10, loaded.remaining)
            runBlocking {
                database.dao().consume(operation)
                repository.replace(FilmFormat.GO, Appearance.WARM, operation)
                assertEquals(9, repository.active()?.remaining)
            }
        } finally {
            compose.runOnUiThread { vm.viewModelScope.cancel() }
            database.close()
            session.edit().putString("session", previousSession).commit()
        }
    }
}
