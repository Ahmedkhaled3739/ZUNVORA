package com.zunvora.app.games

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.zunvora.app.data.local.GameProgressRepository
import io.wasin.omo.Game

class OmoGameActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameProgressRepository.recordPlayAsync(this, "omo_neon")
        initialize(
            Game(),
            AndroidApplicationConfiguration().apply {
                useImmersiveMode = true
            }
        )
    }
}
