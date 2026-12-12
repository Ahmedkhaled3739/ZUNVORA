package com.zunvora.app.games

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.cargame.game.Car
import com.cargame.helpers.AssetLoader
import com.zunvora.app.data.local.GameProgressRepository

class CarGameActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameProgressRepository.recordPlayAsync(this, "car_game")
        initialize(
            Car(),
            AndroidApplicationConfiguration().apply {
                useImmersiveMode = true
            }
        )
    }

    override fun onDestroy() {
        runCatching {
            val score = AssetLoader.getHighScore()
            if (score > 0) {
                GameProgressRepository.recordPlayAsync(this, "car_game", score)
            }
        }
        super.onDestroy()
    }
}
