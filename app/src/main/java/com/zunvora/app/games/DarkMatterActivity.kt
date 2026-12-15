package com.zunvora.app.games

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.github.quillraven.darkmatter.Game
import com.zunvora.app.data.local.GameProgressRepository

class DarkMatterActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameProgressRepository.recordPlayAsync(this, "dark_matter")
        initialize(
            Game(),
            AndroidApplicationConfiguration().apply {
                useImmersiveMode = true
            }
        )
    }

    override fun onPause() {
        syncProgress()
        super.onPause()
    }

    override fun onDestroy() {
        syncProgress()
        super.onDestroy()
    }

    private fun syncProgress() {
        runCatching {
            val prefs = getSharedPreferences("dark-matter", MODE_PRIVATE)
            val best = prefs.getInt("highScore", 0)
            if (best > 0) {
                GameProgressRepository.recordPlayAsync(this, "dark_matter", best, incrementPlayCount = false)
            }
        }
    }
}
