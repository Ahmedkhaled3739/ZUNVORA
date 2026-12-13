package com.zunvora.app.games

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.gamestudio24.martianrun.MartianRun
import com.gamestudio24.martianrun.utils.GameEventListener
import com.gamestudio24.martianrun.utils.GameManager
import com.zunvora.app.data.local.GameProgressRepository

class MartianRunActivity : AndroidApplication(), GameEventListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameProgressRepository.recordPlayAsync(this, "martian_run")
        initialize(
            MartianRun(this),
            AndroidApplicationConfiguration().apply {
                useImmersiveMode = true
            }
        )
    }

    override fun onPause() {
        runCatching {
            val best = GameManager.getInstance().maxScore
            if (best > 0) {
                GameProgressRepository.recordPlayAsync(this, "martian_run", best, incrementPlayCount = false)
            }
        }
        super.onPause()
    }

    override fun displayAd() {}
    override fun hideAd() {}

    override fun submitScore(score: Int) {
        GameManager.getInstance().saveScore(score)
        GameProgressRepository.recordPlayAsync(this, "martian_run", score, incrementPlayCount = false)
    }

    override fun displayLeaderboard() {
        runOnUiThread {
            val best = GameManager.getInstance().maxScore
            Toast.makeText(this, "Best Distance: $best", Toast.LENGTH_SHORT).show()
        }
    }

    override fun displayAchievements() {
        runOnUiThread {
            Toast.makeText(this, "Martian Run — Local Offline Progress", Toast.LENGTH_SHORT).show()
        }
    }

    override fun share() {
        val best = GameManager.getInstance().maxScore
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Playing Martian Run on ZUNVORA! Best score: $best")
        }
        runCatching { startActivity(Intent.createChooser(shareIntent, "ZUNVORA")) }
    }

    override fun unlockAchievement(id: String) {
        GameManager.getInstance().setAchievementUnlocked(id)
    }

    override fun incrementAchievement(id: String, steps: Int) {
        GameManager.getInstance().incrementAchievementCount(id, steps)
    }

    override fun getGettingStartedAchievementId(): String = "getting_started"
    override fun getLikeARoverAchievementId(): String = "like_a_rover"
    override fun getSpiritAchievementId(): String = "spirit"
    override fun getCuriosityAchievementId(): String = "curiosity"
    override fun get5kClubAchievementId(): String = "5k_club"
    override fun get10kClubAchievementId(): String = "10k_club"
    override fun get25kClubAchievementId(): String = "25k_club"
    override fun get50kClubAchievementId(): String = "50k_club"
    override fun get10JumpStreetAchievementId(): String = "10_jump_street"
    override fun get100JumpStreetAchievementId(): String = "100_jump_street"
    override fun get500JumpStreetAchievementId(): String = "500_jump_street"
}
