package com.zunvora.app.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.zunvora.app.BuildConfig
import com.zunvora.app.R
import com.zunvora.app.ZunvoraNotificationHelper
import com.zunvora.app.data.catalog.GameCatalog
import com.zunvora.app.data.catalog.GameCategory
import com.zunvora.app.data.catalog.GameItem
import com.zunvora.app.data.local.AppDatabase
import com.zunvora.app.data.local.GameProgressEntity
import com.zunvora.app.data.local.GameProgressRepository
import com.zunvora.app.data.prefs.PreferencesRepository
import com.zunvora.app.data.prefs.UserSettings
import com.zunvora.app.games.arena.ArenaLogic
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AuthUserUi(
    val uid: String,
    val displayName: String,
    val email: String
)

data class OnlineRoomState(
    val roomCode: String = "",
    val hostUid: String = "",
    val guestUid: String = "",
    val status: String = "",
    val turn: String = "",
    val winner: String = "",
    val board: List<String> = List(9) { "" },
    val isHost: Boolean = false,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

class ZunvoraViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val progressRepo = GameProgressRepository(AppDatabase.getInstance(appContext).gameLibraryDao())
    private val prefsRepo = PreferencesRepository(appContext)

    val settings: StateFlow<UserSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val favoriteIds: StateFlow<Set<String>> = progressRepo.favorites
        .combine(MutableStateFlow(Unit)) { list, _ -> list.map { it.gameId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val progressMap: StateFlow<Map<String, GameProgressEntity>> = progressRepo.progress
        .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.gameId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(GameCategory.ALL)
    val selectedCategory: StateFlow<GameCategory> = _selectedCategory.asStateFlow()

    private val _offlineOnlyFilter = MutableStateFlow(false)
    val offlineOnlyFilter: StateFlow<Boolean> = _offlineOnlyFilter.asStateFlow()

    val filteredGames: StateFlow<List<GameItem>> = combine(
        _searchQuery,
        _selectedCategory,
        _offlineOnlyFilter
    ) { query, cat, offlineOnly ->
        val clean = query.trim().lowercase()
        GameCatalog.allGames.filter { game ->
            val matchesCat = cat == GameCategory.ALL || game.category == cat
            val matchesOffline = !offlineOnly || game.isOfflineReady
            val matchesQuery = clean.isEmpty() ||
                game.titleEn.lowercase().contains(clean) ||
                game.titleAr.lowercase().contains(clean) ||
                game.developer.lowercase().contains(clean) ||
                game.subtitleEn.lowercase().contains(clean) ||
                game.subtitleAr.lowercase().contains(clean)
            matchesCat && matchesOffline && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, GameCatalog.allGames)

    private val _isOnline = MutableStateFlow(checkNetworkAvailable(appContext))
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _authUser = MutableStateFlow<AuthUserUi?>(readFirebaseUser())
    val authUser: StateFlow<AuthUserUi?> = _authUser.asStateFlow()

    private val _authStatus = MutableStateFlow<String?>(null)
    val authStatus: StateFlow<String?> = _authStatus.asStateFlow()

    private val _onlineRoom = MutableStateFlow(OnlineRoomState())
    val onlineRoom: StateFlow<OnlineRoomState> = _onlineRoom.asStateFlow()

    private var activeRoomRef: DatabaseReference? = null
    private var activeRoomListener: ValueEventListener? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    init {
        registerConnectivityObserver()
        syncDeviceTokenIfSignedIn()
    }

    private fun readFirebaseUser(): AuthUserUi? {
        return try {
            if (FirebaseApp.getApps(appContext).isEmpty()) return null
            val u = Firebase.auth.currentUser ?: return null
            AuthUserUi(
                uid = u.uid,
                displayName = u.displayName?.takeIf { it.isNotBlank() } ?: (u.email ?: "Player"),
                email = u.email.orEmpty()
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun registerConnectivityObserver() {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _isOnline.value = true
            }

            override fun onLost(network: Network) {
                _isOnline.value = checkNetworkAvailable(appContext)
            }

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                _isOnline.value =
                    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }
        }
        networkCallback = cb
        runCatching { cm.registerDefaultNetworkCallback(cb) }
    }

    fun setSearchQuery(value: String) {
        _searchQuery.value = value
    }

    fun selectCategory(category: GameCategory) {
        _selectedCategory.value = category
    }

    fun toggleOfflineOnly() {
        _offlineOnlyFilter.value = !_offlineOnlyFilter.value
    }

    fun toggleFavorite(gameId: String) {
        viewModelScope.launch {
            progressRepo.toggleFavorite(gameId)
        }
    }

    fun recordPlay(gameId: String, score: Int = 0) {
        viewModelScope.launch {
            progressRepo.recordSession(gameId, score)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { prefsRepo.setLanguage(code) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun setFcmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setFcmEnabled(enabled)
            syncDeviceTokenIfSignedIn()
        }
    }

    fun clearAuthStatus() {
        _authStatus.value = null
    }

    fun signInWithGoogle(activity: Activity) {
        if (!_isOnline.value) {
            _authStatus.value = if (settings.value.languageCode == "ar") {
                "تسجيل الدخول يتطلب اتصالاً بالإنترنت. يمكنك لعب جميع الألعاب الفردية دون اتصال."
            } else {
                "Sign-in requires an internet connection. Offline games work without signing in."
            }
            return
        }
        val clientId = runCatching { activity.getString(R.string.default_web_client_id) }.getOrDefault("")
        if (clientId.isBlank()) {
            _authStatus.value = "Google Web Client ID is missing in configuration."
            return
        }
        viewModelScope.launch {
            try {
                val cm = CredentialManager.create(activity)
                val req = GetCredentialRequest.Builder()
                    .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
                    .build()
                val res = try {
                    cm.getCredential(activity, req)
                } catch (_: NoCredentialException) {
                    val fallback = GetCredentialRequest.Builder()
                        .addCredentialOption(
                            GetGoogleIdOption.Builder()
                                .setFilterByAuthorizedAccounts(false)
                                .setServerClientId(clientId)
                                .setAutoSelectEnabled(false)
                                .build()
                        )
                        .build()
                    cm.getCredential(activity, fallback)
                }
                val cred = res.credential
                if (cred is CustomCredential &&
                    cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val idToken = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    Firebase.auth.signInWithCredential(
                        GoogleAuthProvider.getCredential(idToken, null)
                    ).await()
                    _authUser.value = readFirebaseUser()
                    _authStatus.value = null
                    syncDeviceTokenIfSignedIn()
                }
            } catch (_: GetCredentialCancellationException) {
                _authStatus.value = null
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w("ZunvoraAuth", "Google sign-in failed", e)
                _authStatus.value = e.localizedMessage ?: "Sign-in failed"
            }
        }
    }

    fun signOut(activity: Activity) {
        viewModelScope.launch {
            leaveOnlineRoom()
            runCatching {
                CredentialManager.create(activity).clearCredentialState(ClearCredentialStateRequest())
            }
            runCatching { Firebase.auth.signOut() }
            _authUser.value = null
        }
    }

    private fun rtdb(): FirebaseDatabase {
        return FirebaseDatabase.getInstance("https://zunvora-63adf-default-rtdb.firebaseio.com")
    }

    private fun syncDeviceTokenIfSignedIn() {
        val user = _authUser.value ?: return
        val token = ZunvoraNotificationHelper.getSavedFcmToken(appContext)
        if (token.length < 20) return
        viewModelScope.launch {
            runCatching {
                val payload = mapOf(
                    "uid" to user.uid,
                    "fcmToken" to token,
                    "platform" to "android_apk",
                    "packageName" to "com.zunvora.app",
                    "appVersion" to BuildConfig.VERSION_NAME,
                    "displayName" to user.displayName.take(60),
                    "email" to user.email.take(120),
                    "enabled" to settings.value.fcmEnabled,
                    "updatedAt" to System.currentTimeMillis()
                )
                rtdb().getReference("apkDevices").child(user.uid).setValue(payload).await()
            }
        }
    }

    fun createOnlineXoRoom() {
        val user = _authUser.value
        if (user == null) {
            _onlineRoom.value = _onlineRoom.value.copy(
                errorMessage = if (settings.value.languageCode == "ar") {
                    "سجّل الدخول بحساب Google أولاً لإنشاء غرفة أونلاين."
                } else {
                    "Sign in with Google first to create an online room."
                }
            )
            return
        }
        if (!_isOnline.value) {
            _onlineRoom.value = _onlineRoom.value.copy(
                errorMessage = if (settings.value.languageCode == "ar") {
                    "لا يوجد اتصال بالإنترنت حاليًا."
                } else {
                    "No internet connection right now."
                }
            )
            return
        }
        viewModelScope.launch {
            _onlineRoom.value = OnlineRoomState(isLoading = true)
            val code = Random.nextInt(100000, 1000000).toString()
            val boardMap = (0..8).associate { it.toString() to "" }
            val roomData = mapOf(
                "hostUid" to user.uid,
                "guestUid" to "",
                "status" to "waiting",
                "turn" to user.uid,
                "winner" to "",
                "createdAt" to System.currentTimeMillis(),
                "board" to boardMap
            )
            try {
                val ref = rtdb().getReference("rooms").child(code)
                ref.setValue(roomData).await()
                listenToRoom(code, user.uid)
            } catch (e: Exception) {
                _onlineRoom.value = OnlineRoomState(errorMessage = e.localizedMessage ?: "Room error")
            }
        }
    }

    fun joinOnlineXoRoom(codeInput: String) {
        val clean = codeInput.trim()
        if (!Regex("^\\d{6}$").matches(clean)) {
            _onlineRoom.value = _onlineRoom.value.copy(
                errorMessage = if (settings.value.languageCode == "ar") {
                    "أدخل كود غرفة مكوّنًا من 6 أرقام."
                } else {
                    "Enter a valid 6-digit room code."
                }
            )
            return
        }
        val user = _authUser.value
        if (user == null) {
            _onlineRoom.value = _onlineRoom.value.copy(
                errorMessage = if (settings.value.languageCode == "ar") {
                    "سجّل الدخول بحساب Google للانضمام لغرفة أونلاين."
                } else {
                    "Sign in with Google to join an online room."
                }
            )
            return
        }
        if (!_isOnline.value) {
            _onlineRoom.value = _onlineRoom.value.copy(
                errorMessage = if (settings.value.languageCode == "ar") {
                    "لا يوجد اتصال بالإنترنت حاليًا."
                } else {
                    "No internet connection right now."
                }
            )
            return
        }
        viewModelScope.launch {
            _onlineRoom.value = OnlineRoomState(isLoading = true)
            try {
                val ref = rtdb().getReference("rooms").child(clean)
                val snap = ref.get().await()
                if (!snap.exists()) {
                    _onlineRoom.value = OnlineRoomState(
                        errorMessage = if (settings.value.languageCode == "ar") "الغرفة غير موجودة." else "Room not found."
                    )
                    return@launch
                }
                val hostUid = snap.child("hostUid").getValue(String::class.java).orEmpty()
                val guestUid = snap.child("guestUid").getValue(String::class.java).orEmpty()
                val status = snap.child("status").getValue(String::class.java).orEmpty()
                if (hostUid != user.uid && guestUid.isEmpty() && status == "waiting") {
                    ref.updateChildren(
                        mapOf(
                            "guestUid" to user.uid,
                            "status" to "playing"
                        )
                    ).await()
                }
                listenToRoom(clean, user.uid)
            } catch (e: Exception) {
                _onlineRoom.value = OnlineRoomState(errorMessage = e.localizedMessage ?: "Failed to join")
            }
        }
    }

    fun playOnlineXoCell(index: Int) {
        val room = _onlineRoom.value
        val user = _authUser.value ?: return
        if (room.roomCode.isEmpty() || room.status != "playing" || room.winner.isNotEmpty()) return
        if (room.turn != user.uid) return
        if (index !in 0..8 || room.board[index].isNotEmpty()) return

        val mark = if (user.uid == room.hostUid) "X" else "O"
        val nextBoard = room.board.toMutableList()
        nextBoard[index] = mark
        val winResult = ArenaLogic.checkXoWinner(nextBoard)?.first ?: ""
        val nextTurn = if (user.uid == room.hostUid) room.guestUid else room.hostUid

        val updates = mapOf(
            "board/$index" to mark,
            "turn" to nextTurn,
            "winner" to winResult
        )
        rtdb().getReference("rooms").child(room.roomCode).updateChildren(updates)
        if (winResult == mark) {
            recordPlay("zunvora_xo", 100)
        }
    }

    fun leaveOnlineRoom() {
        val ref = activeRoomRef
        val listener = activeRoomListener
        if (ref != null && listener != null) {
            ref.removeEventListener(listener)
        }
        activeRoomRef = null
        activeRoomListener = null
        _onlineRoom.value = OnlineRoomState()
    }

    private fun listenToRoom(code: String, myUid: String) {
        leaveOnlineRoom()
        val ref = rtdb().getReference("rooms").child(code)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) return
                val hostUid = snapshot.child("hostUid").getValue(String::class.java).orEmpty()
                val guestUid = snapshot.child("guestUid").getValue(String::class.java).orEmpty()
                val status = snapshot.child("status").getValue(String::class.java).orEmpty()
                val turn = snapshot.child("turn").getValue(String::class.java).orEmpty()
                val winner = snapshot.child("winner").getValue(String::class.java).orEmpty()
                val board = (0..8).map { idx ->
                    snapshot.child("board").child(idx.toString()).getValue(String::class.java).orEmpty()
                }
                _onlineRoom.value = OnlineRoomState(
                    roomCode = code,
                    hostUid = hostUid,
                    guestUid = guestUid,
                    status = status,
                    turn = turn,
                    winner = winner,
                    board = board,
                    isHost = myUid == hostUid,
                    errorMessage = null,
                    isLoading = false
                )
            }

            override fun onCancelled(error: DatabaseError) {
                _onlineRoom.value = _onlineRoom.value.copy(
                    errorMessage = error.message,
                    isLoading = false
                )
            }
        }
        activeRoomRef = ref
        activeRoomListener = listener
        ref.addValueEventListener(listener)
    }

    override fun onCleared() {
        leaveOnlineRoom()
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        networkCallback?.let { cb -> runCatching { cm.unregisterNetworkCallback(cb) } }
        super.onCleared()
    }

    companion object {
        fun checkNetworkAvailable(context: Context): Boolean {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
    }
}
