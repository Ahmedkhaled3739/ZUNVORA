package com.zunvora.app.games

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.badlogic.invaders.Invaders
import com.zunvora.app.data.local.GameProgressRepository

class InvadersActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameProgressRepository.recordPlayAsync(this, "gdx_invaders")
        initialize(
            Invaders(),
            AndroidApplicationConfiguration().apply {
                useImmersiveMode = true
            }
        )
    }
}
