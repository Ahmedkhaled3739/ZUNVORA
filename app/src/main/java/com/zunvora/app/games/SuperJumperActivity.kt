package com.zunvora.app.games

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.siondream.superjumper.Assets
import com.siondream.superjumper.Settings
import com.siondream.superjumper.SuperJumper
import com.zunvora.app.data.local.GameProgressRepository

class SuperJumperActivity : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameProgressRepository.recordPlayAsync(this, "super_jumper")
        initialize(
            SuperJumper(),
            AndroidApplicationConfiguration().apply {
                useImmersiveMode = true
            }
        )
    }

    override fun onPause() {
        runCatching {
            val topScore = Settings.highscores?.firstOrNull() ?: 0
            if (topScore > 0) {
                GameProgressRepository.recordPlayAsync(this, "super_jumper", topScore, incrementPlayCount = false)
            }
        }
        super.onPause()
    }

    override fun onDestroy() {
        runCatching {
            Assets.music?.stop()
            val topScore = Settings.highscores?.firstOrNull() ?: 0
            if (topScore > 0) {
                GameProgressRepository.recordPlayAsync(this, "super_jumper", topScore, incrementPlayCount = false)
            }
        }
        super.onDestroy()
    }
}
