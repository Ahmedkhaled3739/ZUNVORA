package com.zunvora.app.games

import android.os.Bundle
import com.badlogic.cubocy.Cubocy
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.zunvora.app.data.local.GameProgressRepository

class CubocActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameProgressRepository.recordPlayAsync(this, "cuboc_platformer")
        initialize(
            Cubocy(),
            AndroidApplicationConfiguration().apply {
                useImmersiveMode = true
            }
        )
    }
}
