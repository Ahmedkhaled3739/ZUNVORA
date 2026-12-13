package com.zunvora.app.games

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.davidkaluta.airhockey.HockeyTable
import com.zunvora.app.R
import com.zunvora.app.data.local.GameProgressRepository
import com.zunvora.app.ui.theme.ZunvoraTheme

class AirHockeyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#060913")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#060913"))
        )
        GameProgressRepository.recordPlayAsync(this, "air_hockey")

        setContent {
            ZunvoraTheme(darkTheme = true) {
                var difficulty by remember { mutableStateOf("Medium") }
                var resetNonce by remember { mutableIntStateOf(0) }
                var redScore by remember { mutableIntStateOf(0) }
                var blueScore by remember { mutableIntStateOf(0) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = { finish() },
                                    modifier = Modifier.testTag("airhockey_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back)
                                    )
                                }
                                Text(
                                    text = "AIR HOCKEY  •  $redScore : $blueScore",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = {
                                        redScore = 0
                                        blueScore = 0
                                        resetNonce++
                                    },
                                    modifier = Modifier.testTag("airhockey_reset_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = stringResource(R.string.cd_restart)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                listOf("Easy", "Medium", "Hard").forEach { mode ->
                                    FilterChip(
                                        selected = difficulty == mode,
                                        onClick = {
                                            difficulty = mode
                                            redScore = 0
                                            blueScore = 0
                                            resetNonce++
                                        },
                                        label = { Text(mode) }
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        key(difficulty, resetNonce) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { ctx ->
                                    HockeyTable(ctx, difficulty).apply {
                                        setScoreListener { red, blue, redWon, _ ->
                                            redScore = red
                                            blueScore = blue
                                            if (redWon || red > 0) {
                                                GameProgressRepository.recordPlayAsync(
                                                    ctx,
                                                    "air_hockey",
                                                    red * 100,
                                                    incrementPlayCount = false
                                                )
                                            }
                                        }
                                    }
                                },
                                onRelease = { view ->
                                    view.stopGame()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
