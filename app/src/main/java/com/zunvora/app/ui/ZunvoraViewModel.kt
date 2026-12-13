package com.zunvora.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zunvora.app.data.catalog.GameCatalog
import com.zunvora.app.data.catalog.GameCategory
import com.zunvora.app.data.catalog.GameItem
import com.zunvora.app.data.local.AppDatabase
import com.zunvora.app.data.local.GameProgressEntity
import com.zunvora.app.data.local.GameProgressRepository
import com.zunvora.app.data.local.SavedGameStateEntity
import com.zunvora.app.data.prefs.PreferencesRepository
import com.zunvora.app.data.prefs.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ZunvoraViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val progressRepo = GameProgressRepository(AppDatabase.getInstance(appContext).gameLibraryDao())
    private val prefsRepo = PreferencesRepository(appContext)

    val settings: StateFlow<UserSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val favoriteIds: StateFlow<Set<String>> = progressRepo.favorites
        .map { list -> list.map { it.gameId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val progressMap: StateFlow<Map<String, GameProgressEntity>> = progressRepo.progress
        .map { list -> list.associateBy { it.gameId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val savedStatesMap: StateFlow<Map<String, SavedGameStateEntity>> = progressRepo.savedStates
        .map { list -> list.associateBy { it.gameId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(GameCategory.ALL)
    val selectedCategory: StateFlow<GameCategory> = _selectedCategory.asStateFlow()

    val filteredGames: StateFlow<List<GameItem>> = combine(
        _searchQuery,
        _selectedCategory
    ) { query, cat ->
        val clean = query.trim().lowercase()
        GameCatalog.allGames.filter { game ->
            val matchesCat = cat == GameCategory.ALL || game.category == cat
            val matchesQuery = clean.isEmpty() ||
                game.titleEn.lowercase().contains(clean) ||
                game.titleAr.lowercase().contains(clean) ||
                game.subtitleEn.lowercase().contains(clean) ||
                game.subtitleAr.lowercase().contains(clean)
            matchesCat && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, GameCatalog.allGames)

    fun setSearchQuery(value: String) {
        _searchQuery.value = value
    }

    fun selectCategory(category: GameCategory) {
        _selectedCategory.value = category
    }

    fun toggleFavorite(gameId: String) {
        viewModelScope.launch {
            progressRepo.toggleFavorite(gameId)
        }
    }

    fun recordPlay(gameId: String, score: Int = 0, incrementPlayCount: Boolean = true) {
        viewModelScope.launch {
            progressRepo.recordSession(gameId, score, incrementPlayCount)
        }
    }

    fun saveGameState(gameId: String, stateJson: String, summaryLabel: String) {
        viewModelScope.launch {
            progressRepo.saveGameState(gameId, stateJson, summaryLabel)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { prefsRepo.setLanguage(code) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun setFcmEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setFcmEnabled(enabled) }
    }
}
