package com.zunvora.app.ui.navigation

import kotlinx.serialization.Serializable

sealed interface ZunvoraRoute {
    @Serializable
    data object Home : ZunvoraRoute

    @Serializable
    data object Settings : ZunvoraRoute

    @Serializable
    data class GameDetail(val gameId: String) : ZunvoraRoute

    @Serializable
    data object Play2048 : ZunvoraRoute

    @Serializable
    data object PlayMinesweeper : ZunvoraRoute

    @Serializable
    data object PlaySudoku : ZunvoraRoute

    @Serializable
    data object PlayTetris : ZunvoraRoute

    @Serializable
    data object PlaySnake : ZunvoraRoute

    @Serializable
    data object PlaySolitaire : ZunvoraRoute

    @Serializable
    data object PlayWordle : ZunvoraRoute

    @Serializable
    data class PlayMiniGame(val gameId: String) : ZunvoraRoute
}
