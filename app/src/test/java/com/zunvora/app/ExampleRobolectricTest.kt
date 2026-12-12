package com.zunvora.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.zunvora.app.data.catalog.GameCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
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
    fun `all catalog games resolve valid cover drawables`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(11, GameCatalog.allGames.size)
        GameCatalog.allGames.forEach { game ->
            val drawable = context.getDrawable(game.coverResId)
            assertNotNull("Missing cover drawable for ${game.id}", drawable)
            assertTrue("Expected offline ready for ${game.id}", game.isOfflineReady)
        }
    }
}
