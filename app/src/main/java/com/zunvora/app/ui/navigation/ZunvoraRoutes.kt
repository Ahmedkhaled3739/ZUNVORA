package com.zunvora.app.ui.navigation

import kotlinx.serialization.Serializable

sealed interface ZunvoraRoute {
    @Serializable
    data object Discover : ZunvoraRoute

    @Serializable
    data object Library : ZunvoraRoute

    @Serializable
    data object Favorites : ZunvoraRoute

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
    data class PlayArena(val isConnect4: Boolean) : ZunvoraRoute
}
