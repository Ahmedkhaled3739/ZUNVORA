package com.zunvora.app.games

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.github.quillraven.quillysadventure.Main
import com.zunvora.app.data.local.GameProgressRepository

class QuillyGameActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameProgressRepository.recordPlayAsync(this, "quilly_adventure")
        initialize(
            Main(),
            AndroidApplicationConfiguration().apply {
                useImmersiveMode = true
            }
        )
    }

    override fun onPause() {
        syncQuillyProgress()
        super.onPause()
    }

    override fun onDestroy() {
        syncQuillyProgress()
        super.onDestroy()
    }

    private fun syncQuillyProgress() {
        runCatching {
            val prefs = getSharedPreferences("quillyAdventurePrefs", MODE_PRIVATE)
            val savedRaw = prefs.getString("saveState", null)
            if (!savedRaw.isNullOrBlank()) {
                GameProgressRepository.saveGameStateAsync(
                    this,
                    "quilly_adventure",
                    savedRaw,
                    "Checkpoint Saved"
                )
            }
            GameProgressRepository.recordPlayAsync(this, "quilly_adventure", 0, incrementPlayCount = false)
        }
    }
}
