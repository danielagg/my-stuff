package com.tracker.features.settings

import com.tracker.core.storage.JsonFileStore
import com.tracker.core.storage.WidgetRefreshNotifier
import com.tracker.features.settings.data.JsonSettingsRepository
import com.tracker.features.settings.data.SettingsStoreDto
import com.tracker.features.settings.domain.AccentColor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class JsonSettingsRepositoryTest {

    private lateinit var tempFile: File

    @Before
    fun setUp() {
        tempFile = File.createTempFile("settings_test_", ".json")
        tempFile.delete()
    }

    @After
    fun tearDown() {
        tempFile.delete()
        File(tempFile.parentFile, "${tempFile.name}.tmp").delete()
    }

    private fun createRepository(
        notifier: WidgetRefreshNotifier = WidgetRefreshNotifier.NoOp
    ): JsonSettingsRepository {
        val store = JsonFileStore(tempFile, SettingsStoreDto.serializer(), { SettingsStoreDto() })
        return JsonSettingsRepository(store = store, widgetRefreshNotifier = notifier)
    }

    @Test
    fun defaults_arePeachOpaqueAndNoGlass() = runTest {
        val repo = createRepository()
        val settings = repo.getSettings()

        assertEquals(AccentColor.PEACH, settings.accentColor)
        assertEquals(0, settings.widgetTransparencyPercent)
        assertEquals(1f, settings.widgetBackgroundAlpha, 0.0001f)
        assertFalse(settings.widgetGlassEffect)
    }

    @Test
    fun setAccentColor_updatesStateAndNotifiesWidget() = runTest {
        var refreshCount = 0
        val repo = createRepository(notifier = WidgetRefreshNotifier { refreshCount++ })

        repo.setAccentColor(AccentColor.SAGE)
        assertEquals(AccentColor.SAGE, repo.getSettings().accentColor)
        assertEquals(1, refreshCount)

        repo.setAccentColor(AccentColor.LAVENDER)
        assertEquals(AccentColor.LAVENDER, repo.observeSettings().first().accentColor)
        assertEquals(2, refreshCount)
    }

    @Test
    fun setWidgetTransparency_clampsRangeAndComputesAlpha() = runTest {
        val repo = createRepository()

        repo.setWidgetTransparency(-10)
        assertEquals(0, repo.getSettings().widgetTransparencyPercent)
        assertEquals(1f, repo.getSettings().widgetBackgroundAlpha, 0.0001f)

        repo.setWidgetTransparency(150)
        assertEquals(100, repo.getSettings().widgetTransparencyPercent)
        assertEquals(0f, repo.getSettings().widgetBackgroundAlpha, 0.0001f)

        repo.setWidgetTransparency(100)
        assertEquals(0f, repo.getSettings().widgetBackgroundAlpha, 0.0001f)

        repo.setWidgetTransparency(25)
        assertEquals(25, repo.getSettings().widgetTransparencyPercent)
        assertEquals(0.75f, repo.getSettings().widgetBackgroundAlpha, 0.0001f)
    }

    @Test
    fun setWidgetGlassEffect_togglesAndNotifiesWidget() = runTest {
        var refreshCount = 0
        val repo = createRepository(notifier = WidgetRefreshNotifier { refreshCount++ })

        repo.setWidgetGlassEffect(true)
        assertTrue(repo.getSettings().widgetGlassEffect)
        assertEquals(1, refreshCount)

        repo.setWidgetGlassEffect(false)
        assertFalse(repo.getSettings().widgetGlassEffect)
        assertEquals(2, refreshCount)
    }

    @Test
    fun persistenceRoundTrip_survivesAcrossRepositoryInstances() = runTest {
        var refreshCount = 0
        val repo1 = createRepository(notifier = WidgetRefreshNotifier { refreshCount++ })

        repo1.setAccentColor(AccentColor.ICE)
        repo1.setWidgetTransparency(60)
        repo1.setWidgetGlassEffect(true)
        assertEquals(3, refreshCount)

        val repo2 = createRepository()
        val loaded = repo2.observeSettings().first()

        assertEquals(AccentColor.ICE, loaded.accentColor)
        assertEquals(60, loaded.widgetTransparencyPercent)
        assertEquals(0.4f, loaded.widgetBackgroundAlpha, 0.0001f)
        assertTrue(loaded.widgetGlassEffect)
    }
}
