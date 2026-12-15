package com.zunvora.app.games

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import io.wasin.asteroids.Game
import com.zunvora.app.data.local.GameProgressRepository

class AsteroidsActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameProgressRepository.recordPlayAsync(this, "asteroids_retro")
        initialize(
            Game(),
            AndroidApplicationConfiguration().apply {
                useImmersiveMode = true
            }
        )
    }
}
