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
}
