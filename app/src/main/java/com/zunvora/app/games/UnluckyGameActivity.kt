package com.zunvora.app.games

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.unlucky.main.Unlucky
import com.zunvora.app.data.local.GameProgressRepository
import java.io.File

class UnluckyGameActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameProgressRepository.recordPlayAsync(this, "unlucky_rpg")
        initialize(
            Unlucky(),
            AndroidApplicationConfiguration().apply {
                useImmersiveMode = true
                useAccelerometer = false
                useCompass = false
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
            val saveFile = File(filesDir, "save.json")
            if (saveFile.exists() && saveFile.length() > 0L) {
                val raw = saveFile.readText()
                GameProgressRepository.saveGameStateAsync(
                    this,
                    "unlucky_rpg",
                    raw,
                    "RPG Save Active"
                )
            }
        }
    }
}
