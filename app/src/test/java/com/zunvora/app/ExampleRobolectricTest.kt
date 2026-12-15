package com.zunvora.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.zunvora.app.data.catalog.GameCatalog
import com.zunvora.app.data.local.AppDatabase
import com.zunvora.app.data.local.GameProgressRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ZUNVORA", appName)
    }

    @Test
    fun `logo and all 20 offline catalog games resolve valid drawables`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertNotNull(context.getDrawable(R.drawable.img_zunvora_logo))
        assertEquals(20, GameCatalog.allGames.size)
        GameCatalog.allGames.forEach { game ->
            val drawable = context.getDrawable(game.coverResId)
            assertNotNull("Missing cover drawable for ${game.id}", drawable)
        }
    }

    @Test
    fun `room database persists and restores saved game state across repository calls`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dao = AppDatabase.getInstance(context).gameLibraryDao()
        val repo = GameProgressRepository(dao)

        repo.recordSession("tetris_drop", 120, incrementPlayCount = true)
        repo.recordSession("tetris_drop", 480, incrementPlayCount = false)
        repo.saveGameState("tetris_drop", """{"score":480,"lines":6}""", "Score 480 • 6 lines")

        val restored = repo.getSavedState("tetris_drop")
        assertNotNull(restored)
        assertEquals("Score 480 • 6 lines", restored?.summaryLabel)

        val progress = repo.progress.first().firstOrNull { it.gameId == "tetris_drop" }
        assertNotNull(progress)
        assertEquals(480, progress?.bestScore)
        assertEquals(1, progress?.playCount)
    }
}
