package com.zunvora.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.messaging.FirebaseMessaging
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.zunvora.app.ui.theme.XOOnlineTheme
import com.zunvora.app.ui.theme.XoBg
import com.zunvora.app.ui.theme.XoBgGlow
import com.zunvora.app.ui.theme.XoBlue
import com.zunvora.app.ui.theme.XoBorder
import com.zunvora.app.ui.theme.XoCard
import com.zunvora.app.ui.theme.XoGlassBorder
import com.zunvora.app.ui.theme.XoGlassSurface
import com.zunvora.app.ui.theme.XoGold
import com.zunvora.app.ui.theme.XoGoldSoft
import com.zunvora.app.ui.theme.XoGoldText
import com.zunvora.app.ui.theme.XoInputBg
import com.zunvora.app.ui.theme.XoMuted
import com.zunvora.app.ui.theme.XoPanel
import com.zunvora.app.ui.theme.XoPurple
import com.zunvora.app.ui.theme.XoSecondaryBtn
import com.zunvora.app.ui.theme.XoText

internal object XoNativeAuthBus {
  var pendingCustomTabState: String? = null
  var pendingCustomTabUpgrade: Boolean = false
  var pendingCallbackResult: Triple<String, String, Boolean>? = null
  var pendingCancelled: Boolean = false
  var pendingFcmToken: String? = null
  var pendingNotificationUrl: String? = null
  var webView: WebView? = null
  var isPageLoaded: Boolean = false

  fun deliverFcmToken(token: String) {
    val clean = token.trim()
    if (clean.isEmpty()) return
    pendingFcmToken = clean
    val wv = webView ?: return
    if (!isPageLoaded) return
    val script = "window.__onAndroidFcmToken && window.__onAndroidFcmToken(${JSONObject.quote(clean)});"
    wv.post { wv.evaluateJavascript(script, null) }
  }

  fun deliverNotificationLink(activity: ComponentActivity?, rawUrl: String?) {
    val safeUrl = ZunvoraNotificationHelper.sanitizeNotificationLink(rawUrl)
    if (safeUrl.isEmpty()) return
    pendingNotificationUrl = safeUrl
    deliverToWebView(activity)
  }

  fun deliverToWebView(activity: ComponentActivity?) {
    val wv = webView ?: return
    if (!isPageLoaded) return

    val fcm = pendingFcmToken
    if (!fcm.isNullOrBlank()) {
      val fcmScript = "window.__onAndroidFcmToken && window.__onAndroidFcmToken(${JSONObject.quote(fcm)});"
      if (activity != null) {
        activity.runOnUiThread { wv.evaluateJavascript(fcmScript, null) }
      } else {
        wv.post { wv.evaluateJavascript(fcmScript, null) }
      }
    }

    val notifyUrl = pendingNotificationUrl
    if (!notifyUrl.isNullOrBlank()) {
      pendingNotificationUrl = null
      val navScript = "window.__onAndroidNotificationLink && window.__onAndroidNotificationLink(${JSONObject.quote(notifyUrl)});"
      if (activity != null) {
        activity.runOnUiThread { wv.evaluateJavascript(navScript, null) }
      } else {
        wv.post { wv.evaluateJavascript(navScript, null) }
      }
    }

    val res = pendingCallbackResult
    if (res != null) {
      pendingCallbackResult = null
      val (idToken, accessToken, isUpgrade) = res
      val script =
        "window.__onNativeGoogleSignIn && window.__onNativeGoogleSignIn(${JSONObject.quote(idToken)}, ${JSONObject.quote(accessToken)}, $isUpgrade);"
      if (activity != null) {
        activity.runOnUiThread { wv.evaluateJavascript(script, null) }
      } else {
        wv.post { wv.evaluateJavascript(script, null) }
      }
      return
    }
    if (pendingCancelled) {
      pendingCancelled = false
      val script = "window.__onNativeGoogleSignInCancel && window.__onNativeGoogleSignInCancel();"
      if (activity != null) {
        activity.runOnUiThread { wv.evaluateJavascript(script, null) }
      } else {
        wv.post { wv.evaluateJavascript(script, null) }
      }
    }
  }

  fun handleAuthCallbackUri(activity: ComponentActivity, uri: Uri?) {
    if (uri == null) return
    if (uri.scheme != "zunvora" || uri.host != "auth-callback") return

    val cbState = uri.getQueryParameter("state")
    val expectedState = pendingCustomTabState
    pendingCustomTabState = null

    if (uri.getQueryParameter("cancelled") == "1") {
      pendingCancelled = true
      deliverToWebView(activity)
      return
    }

    if (expectedState != null && cbState != null && cbState != expectedState) {
      pendingCancelled = true
      deliverToWebView(activity)
      return
    }

    val idToken = uri.getQueryParameter("idToken")?.trim().orEmpty()
    val accessToken = uri.getQueryParameter("accessToken")?.trim().orEmpty()
    val isUpgrade = (uri.getQueryParameter("upgrade") == "1") || pendingCustomTabUpgrade
    if (idToken.isBlank() && accessToken.isBlank()) {
      pendingCancelled = true
      deliverToWebView(activity)
      return
    }

    pendingCallbackResult = Triple(idToken, accessToken, isUpgrade)
    deliverToWebView(activity)
  }
}

private tailrec fun Context?.findComponentActivity(): ComponentActivity? = when (this) {
  is ComponentActivity -> this
  is ContextWrapper -> baseContext.findComponentActivity()
  else -> null
}

object XoAppConfig {
  const val APP_URL = "https://zunvora.pages.dev/"
  const val USER_AGENT_SUFFIX = "XOOnlineAndroidApp/1.0 ZUNVORAAndroidApp/1.2"
  private val BUNDLED_HOSTS = setOf("zunvora.pages.dev", "xo-online-game.pages.dev")
  private val IN_APP_HOSTS =
    setOf(
      "zunvora.pages.dev",
      "xo-online-game.pages.dev",
      "xo-z7s.pages.dev",
      "sample-firebase-ai-app-e8368.firebaseapp.com",
      "sample-firebase-ai-app-e8368.web.app",
      "zunvora-63adf.firebaseapp.com",
      "zunvora-63adf.web.app",
      "accounts.google.com",
      "accounts.youtube.com",
      "apis.google.com",
    )

  fun isInAppUrl(uri: Uri?): Boolean {
    if (uri == null) return false
    if (uri.scheme != "https") return false
    val host = uri.host?.lowercase() ?: return false
    return host in IN_APP_HOSTS ||
      host.endsWith(".zunvora.pages.dev") ||
      host.endsWith(".xo-online-game.pages.dev")
  }

  fun isBundledHost(host: String?): Boolean {
    return host?.lowercase() in BUNDLED_HOSTS
  }
}

enum class FirestoreOperationType(val value: String) {
  CREATE("create"),
  UPDATE("update"),
  DELETE("delete"),
  LIST("list"),
  GET("get"),
  WRITE("write"),
}

object ZunvoraFirebaseHelper {
  fun firestore(context: Context): FirebaseFirestore {
    val dbId = context.applicationContext.getString(R.string.firestore_database_id)
    return FirebaseFirestore.getInstance(dbId)
  }

  fun handleFirestoreError(
    exception: Throwable,
    operationType: FirestoreOperationType,
    path: String?,
  ): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
      ?: causes.firstOrNull { it !is CancellationException }
      ?: exception

    val currentUser = try {
      FirebaseAuth.getInstance().currentUser
    } catch (_: Exception) {
      null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
      JSONObject().apply {
        put("providerId", provider.providerId)
        put("displayName", provider.displayName)
        put("email", provider.email)
      }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
      put("userId", currentUser?.uid)
      put("email", currentUser?.email)
      put("emailVerified", currentUser?.isEmailVerified)
      put("tenantId", currentUser?.tenantId)
      put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
      put("error", rootError.message ?: rootError.toString())
      put("operationType", operationType.value)
      put("path", path)
      put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
  }
}

private fun mimeTypeForPath(assetPath: String): Pair<String, String?> {
  val lower = assetPath.lowercase()
  return when {
    lower.endsWith(".html") -> "text/html" to "utf-8"
    lower.endsWith(".json") -> "application/json" to "utf-8"
    lower.endsWith(".mp3") -> "audio/mpeg" to null
    lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg" to null
    lower.endsWith(".png") -> "image/png" to null
    lower.endsWith(".webp") -> "image/webp" to null
    lower.endsWith(".svg") -> "image/svg+xml" to "utf-8"
    else -> "application/octet-stream" to null
  }
}

private fun serveBundledSite(context: Context, request: WebResourceRequest?): WebResourceResponse? {
  val uri = request?.url ?: return null
  if (uri.scheme?.lowercase() != "https" || !XoAppConfig.isBundledHost(uri.host)) return null
  val rawPath = uri.path ?: "/"
  if (rawPath.contains("..")) return null

  if (rawPath == "/favicon.ico") {
    val svg =
      """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><polygon points="32,3 59,17.5 59,46.5 32,61 5,46.5 5,17.5" fill="#0f172a" stroke="#f59e0b" stroke-width="3"/><path d="M20 22h24L22 42h22" fill="none" stroke="#fbbf24" stroke-width="5.5" stroke-linecap="round" stroke-linejoin="round"/></svg>"""
    return WebResourceResponse("image/svg+xml", "utf-8", java.io.ByteArrayInputStream(svg.toByteArray()))
  }

  val relAsset =
    when (rawPath) {
      "", "/", "/index.html" -> "www/index.html"
      "/download-apk", "/download-apk.html" -> "www/download-apk.html"
      "/download-ios", "/download-ios.html" -> "www/download-ios.html"
      "/privacy", "/privacy.html", "/privacy-policy" -> "www/privacy.html"
      "/promo-video", "/promo-video.html" -> "www/promo-video.html"
      "/firebase-applet-config.json" -> "www/firebase-applet-config.json"
      else -> {
        if (rawPath.startsWith("/assets/")) {
          "www" + rawPath
        } else {
          return null
        }
      }
    }

  val (mime, encoding) = mimeTypeForPath(relAsset)
  return try {
    val headers = hashMapOf("Accept-Ranges" to "bytes", "X-Content-Type-Options" to "nosniff")
    val rangeHeader = request.requestHeaders?.entries?.firstOrNull {
      it.key.equals("Range", ignoreCase = true)
    }?.value

    if (rangeHeader != null && rangeHeader.startsWith("bytes=") && relAsset.endsWith(".mp3")) {
      val bytes = context.assets.open(relAsset).use { it.readBytes() }
      val total = bytes.size
      val spec = rangeHeader.removePrefix("bytes=").split("-", limit = 2)
      val start = spec.getOrNull(0)?.toIntOrNull()?.coerceIn(0, (total - 1).coerceAtLeast(0)) ?: 0
      val rawEnd = spec.getOrNull(1)?.toIntOrNull()
      val end = (rawEnd ?: (total - 1)).coerceIn(start, (total - 1).coerceAtLeast(0))
      val sliceLen = (end - start + 1).coerceAtLeast(0)
      headers["Content-Range"] = "bytes $start-$end/$total"
      headers["Content-Length"] = sliceLen.toString()
      val sliceStream = java.io.ByteArrayInputStream(bytes, start, sliceLen)
      WebResourceResponse(mime, encoding, 206, "Partial Content", headers, sliceStream)
    } else {
      val stream = context.assets.open(relAsset)
      WebResourceResponse(mime, encoding, 200, "OK", headers, stream)
    }
  } catch (_: Exception) {
    null
  }
}

class MainActivity : ComponentActivity() {
  companion object {
    private const val REQ_POST_NOTIFICATIONS = 4102
  }

  private fun syncFcmTokenSafely() {
    val saved = ZunvoraNotificationHelper.getSavedFcmToken(applicationContext)
    if (saved.isNotBlank()) {
      XoNativeAuthBus.pendingFcmToken = saved
    }
    try {
      if (FirebaseApp.getApps(this).isNotEmpty()) {
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
          if (!token.isNullOrBlank()) {
            ZunvoraNotificationHelper.saveFcmToken(applicationContext, token)
            XoNativeAuthBus.deliverFcmToken(token)
          }
        }
      }
    } catch (_: Exception) {}
  }

  private fun setupNotificationsForApk() {
    ZunvoraNotificationHelper.ensureChannel(applicationContext)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) {
        ActivityCompat.requestPermissions(
          this,
          arrayOf(Manifest.permission.POST_NOTIFICATIONS),
          REQ_POST_NOTIFICATIONS,
        )
      }
    }
    syncFcmTokenSafely()
  }

  @Deprecated("Uses standard permission callback for ComponentActivity compatibility")
  override fun onRequestPermissionsResult(
    requestCode: Int,
    permissions: Array<String>,
    grantResults: IntArray,
  ) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    if (requestCode == REQ_POST_NOTIFICATIONS) {
      syncFcmTokenSafely()
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val darkBar = SystemBarStyle.dark(android.graphics.Color.parseColor("#060913"))
    enableEdgeToEdge(statusBarStyle = darkBar, navigationBarStyle = darkBar)
    XoNativeAuthBus.handleAuthCallbackUri(this, intent?.data)
    XoNativeAuthBus.deliverNotificationLink(this, intent?.getStringExtra("zunvora_notify_url"))
    setupNotificationsForApk()

    setContent {
      XOOnlineTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          XOOnlineAppScreen()
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    XoNativeAuthBus.handleAuthCallbackUri(this, intent.data)
    XoNativeAuthBus.deliverNotificationLink(this, intent.getStringExtra("zunvora_notify_url"))
  }

  override fun onResume() {
    super.onResume()
    XoNativeAuthBus.deliverToWebView(this)
    val waitingState = XoNativeAuthBus.pendingCustomTabState
    if (waitingState != null) {
      lifecycleScope.launch {
        delay(1600)
        if (XoNativeAuthBus.pendingCustomTabState == waitingState &&
          XoNativeAuthBus.pendingCallbackResult == null
        ) {
          XoNativeAuthBus.pendingCustomTabState = null
          XoNativeAuthBus.pendingCancelled = true
          XoNativeAuthBus.deliverToWebView(this@MainActivity)
        }
      }
    }
  }

  override fun onPause() {
    super.onPause()
    CookieManager.getInstance().flush()
  }
}

private class XOAndroidBridge(
  private val context: Context,
  private val webViewProvider: () -> WebView?,
) {
  private fun evalJsOnUiThread(script: String) {
    val activity = context.findComponentActivity()
    val runnable = Runnable {
      webViewProvider()?.evaluateJavascript(script, null)
    }
    if (activity != null) {
      activity.runOnUiThread(runnable)
    } else {
      webViewProvider()?.post(runnable)
    }
  }

  @JavascriptInterface
  fun isAndroidApk(): Boolean = true

  @JavascriptInterface
  fun getAppVersion(): String = BuildConfig.VERSION_NAME

  @JavascriptInterface
  fun getFcmToken(): String = ZunvoraNotificationHelper.getSavedFcmToken(context)

  @JavascriptInterface
  fun hasGoogleServicesConfig(): Boolean = try {
    FirebaseApp.getApps(context).isNotEmpty()
  } catch (_: Exception) {
    false
  }

  @JavascriptInterface
  fun copyText(text: String) {
    val clean = text.trim()
    if (clean.isEmpty() || clean.length > 200) return
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("ZUNVORA", clean))
    context.findComponentActivity()?.runOnUiThread {
      Toast.makeText(context, "تم النسخ: $clean", Toast.LENGTH_SHORT).show()
    }
  }

  @JavascriptInterface
  fun shareRoom(code: String) {
    val clean = code.trim()
    if (!Regex("^\\d{6}$").matches(clean)) return
    val shareIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(
          Intent.EXTRA_TEXT,
          "انضم معي في ZUNVORA!\nكود الغرفة: $clean\n${XoAppConfig.APP_URL}",
        )
      }
    val chooser = Intent.createChooser(shareIntent, context.getString(R.string.share_room_chooser))
    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
      context.startActivity(chooser)
    } catch (_: Exception) {}
  }

  @JavascriptInterface
  fun openWebsite(url: String = XoAppConfig.APP_URL) {
    val parsed = try {
      Uri.parse(url.trim())
    } catch (_: Exception) {
      null
    }
    val safeUri = if (
      parsed != null &&
      parsed.scheme?.lowercase() == "https" &&
      XoAppConfig.isBundledHost(parsed.host)
    ) {
      parsed
    } else {
      Uri.parse(XoAppConfig.APP_URL)
    }
    val intent = Intent(Intent.ACTION_VIEW, safeUri).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
      context.startActivity(intent)
    } catch (_: Exception) {}
  }

  private fun launchCustomTabGoogleAuth(activity: ComponentActivity, isUpgrade: Boolean): Boolean {
    val state = UUID.randomUUID().toString()
    XoNativeAuthBus.pendingCustomTabState = state
    XoNativeAuthBus.pendingCustomTabUpgrade = isUpgrade
    XoNativeAuthBus.pendingCancelled = false
    val authUri = Uri.parse("${XoAppConfig.APP_URL}apk-auth.html").buildUpon()
      .appendQueryParameter("state", state)
      .appendQueryParameter("upgrade", if (isUpgrade) "1" else "0")
      .build()
    return try {
      val customTabsIntent = CustomTabsIntent.Builder()
        .setShowTitle(true)
        .build()
      customTabsIntent.launchUrl(activity, authUri)
      true
    } catch (_: Exception) {
      try {
        val browserIntent = Intent(Intent.ACTION_VIEW, authUri).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        activity.startActivity(browserIntent)
        true
      } catch (_: Exception) {
        XoNativeAuthBus.pendingCustomTabState = null
        false
      }
    }
  }

  @JavascriptInterface
  fun signInWithGoogle(isUpgrade: Boolean = false) {
    val activity = context.findComponentActivity()
    if (activity == null) {
      evalJsOnUiThread("window.__onNativeGoogleSignInFallback && window.__onNativeGoogleSignInFallback('NO_ACTIVITY', $isUpgrade);")
      return
    }
    val clientId = try {
      activity.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
      ""
    }
    if (clientId.isBlank()) {
      if (!launchCustomTabGoogleAuth(activity, isUpgrade)) {
        evalJsOnUiThread(
          "window.__onNativeGoogleSignInFallback && window.__onNativeGoogleSignInFallback('MISSING_CLIENT_ID', $isUpgrade);"
        )
      }
      return
    }
    activity.lifecycleScope.launch {
      try {
        val credentialManager = CredentialManager.create(activity)
        val signInWithGoogleOption =
          GetSignInWithGoogleOption.Builder(clientId).build()
        val request =
          GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        val result = try {
          credentialManager.getCredential(activity, request)
        } catch (_: NoCredentialException) {
          val googleIdOption =
            GetGoogleIdOption.Builder()
              .setFilterByAuthorizedAccounts(false)
              .setServerClientId(clientId)
              .setAutoSelectEnabled(false)
              .build()
          val fallbackReq =
            GetCredentialRequest.Builder()
              .addCredentialOption(googleIdOption)
              .build()
          credentialManager.getCredential(activity, fallbackReq)
        }

        val credential = result.credential
        if (credential is CustomCredential &&
          credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
          val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
          val idToken = googleCred.idToken
          if (idToken.isNotBlank()) {
            try {
              Firebase.auth.signInWithCredential(
                GoogleAuthProvider.getCredential(idToken, null)
              ).await()
            } catch (e: CancellationException) {
              throw e
            } catch (e: Exception) {
              Log.w("Auth", "Native Firebase Auth credential sync skipped: ${e.message}")
            }
            evalJsOnUiThread(
              "window.__onNativeGoogleSignIn && window.__onNativeGoogleSignIn(${JSONObject.quote(idToken)}, \"\", $isUpgrade);"
            )
            return@launch
          }
        }
        if (!launchCustomTabGoogleAuth(activity, isUpgrade)) {
          evalJsOnUiThread(
            "window.__onNativeGoogleSignInFallback && window.__onNativeGoogleSignInFallback('EMPTY_TOKEN', $isUpgrade);"
          )
        }
      } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
        evalJsOnUiThread("window.__onNativeGoogleSignInCancel && window.__onNativeGoogleSignInCancel();")
      } catch (e: CancellationException) {
        throw e
      } catch (err: Exception) {
        Log.e("Auth", "Google Sign-In failed", err)
        if (!launchCustomTabGoogleAuth(activity, isUpgrade)) {
          val reason = JSONObject.quote(err.message ?: err.javaClass.simpleName)
          evalJsOnUiThread(
            "window.__onNativeGoogleSignInFallback && window.__onNativeGoogleSignInFallback($reason, $isUpgrade);"
          )
        }
      }
    }
  }

  @JavascriptInterface
  fun signOut() {
    val activity = context.findComponentActivity() ?: return
    activity.lifecycleScope.launch {
      withContext(NonCancellable) {
        try {
          CredentialManager.create(activity).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
          Log.w("Auth", "Failed to clear credential state: ${e.message}")
        } finally {
          try {
            Firebase.auth.signOut()
          } catch (e: Exception) {
            Log.w("Auth", "Failed to sign out FirebaseAuth: ${e.message}")
          }
        }
      }
    }
  }
}

private fun checkNetworkAvailable(context: Context): Boolean {
  val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
  val network = cm.activeNetwork ?: return false
  val caps = cm.getNetworkCapabilities(network) ?: return false
  return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun XOOnlineAppScreen() {
  val context = LocalContext.current
  var isOnline by remember { mutableStateOf(checkNetworkAvailable(context)) }
  var isInitialSplashVisible by remember { mutableStateOf(true) }
  var pageLoading by remember { mutableStateOf(true) }
  var loadProgress by remember { mutableIntStateOf(15) }
  var hasLoadError by remember { mutableStateOf(false) }
  var showExitDialog by remember { mutableStateOf(false) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }

  // Monitor live connectivity changes so the WebView recovers automatically when internet returns.
  DisposableEffect(context) {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val callback =
      object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
          isOnline = true
        }

        override fun onLost(network: Network) {
          isOnline = checkNetworkAvailable(context)
        }

        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
          isOnline =
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
              caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
      }
    try {
      cm.registerDefaultNetworkCallback(callback)
    } catch (_: Exception) {
      isOnline = checkNetworkAvailable(context)
    }
    onDispose {
      try {
        cm.unregisterNetworkCallback(callback)
      } catch (_: Exception) {}
    }
  }

  // Fallback timeout so the splash screen never stays stuck indefinitely.
  LaunchedEffect(Unit) {
    delay(2800)
    isInitialSplashVisible = false
  }

  // Automatically reload when returning online after an error.
  LaunchedEffect(isOnline, hasLoadError) {
    if (isOnline && hasLoadError) {
      hasLoadError = false
      webViewRef?.reload()
    }
  }

  BackHandler {
    val webView = webViewRef
    if (webView == null || hasLoadError) {
      showExitDialog = true
      return@BackHandler
    }

    webView.evaluateJavascript(
      "(function(){ return typeof window.__xoHandleBack === 'function' ? !!window.__xoHandleBack() : false; })()"
    ) { result ->
      val handledByApp = result?.trim() == "true"
      if (!handledByApp) {
        if (webView.canGoBack()) {
          webView.goBack()
        } else {
          showExitDialog = true
        }
      }
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(XoBg)
        .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { ctx ->
        WebView(ctx).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          setBackgroundColor(android.graphics.Color.parseColor("#060913"))

          val prefs = ctx.getSharedPreferences("zunvora_app_prefs", Context.MODE_PRIVATE)
          val lastClearedVersion = prefs.getInt("last_cleared_ver", 0)
          if (lastClearedVersion < BuildConfig.VERSION_CODE) {
            clearCache(true)
            prefs.edit().putInt("last_cleared_ver", BuildConfig.VERSION_CODE).apply()
          }

          val webViewInstance = this
          CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webViewInstance, true)
          }

          settings.apply {
            javaScriptEnabled = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(true)
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
            userAgentString = "$userAgentString ${XoAppConfig.USER_AGENT_SUFFIX}"
          }

          addJavascriptInterface(XOAndroidBridge(ctx) { webViewRef }, "XOAndroidBridge")

          webChromeClient =
            object : WebChromeClient() {
              override fun onProgressChanged(view: WebView?, newProgress: Int) {
                loadProgress = newProgress.coerceIn(0, 100)
                if (newProgress >= 90) {
                  isInitialSplashVisible = false
                }
              }

              override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: android.os.Message?,
              ): Boolean {
                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                val popupDialog = android.app.Dialog(ctx, android.R.style.Theme_DeviceDefault_NoActionBar)
                val popupWebView = WebView(ctx).apply {
                  layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                  )
                  settings.javaScriptEnabled = true
                  settings.domStorageEnabled = true
                  settings.databaseEnabled = true
                  settings.javaScriptCanOpenWindowsAutomatically = true
                  settings.allowFileAccess = false
                  settings.allowContentAccess = false
                  settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                  settings.useWideViewPort = true
                  settings.loadWithOverviewMode = true
                  settings.userAgentString = view?.settings?.userAgentString
                  val popupInstance = this
                  CookieManager.getInstance().apply {
                    setAcceptCookie(true)
                    setAcceptThirdPartyCookies(popupInstance, true)
                  }
                  webChromeClient = object : WebChromeClient() {
                    override fun onCloseWindow(window: WebView?) {
                      CookieManager.getInstance().flush()
                      popupDialog.dismiss()
                      destroy()
                    }
                  }
                  webViewClient = object : WebViewClient() {
                    override fun onPageFinished(v: WebView?, url: String?) {
                      CookieManager.getInstance().flush()
                    }

                    override fun shouldOverrideUrlLoading(v: WebView?, req: WebResourceRequest?): Boolean {
                      val uri = req?.url ?: return true
                      val scheme = uri.scheme?.lowercase() ?: return true
                      return scheme != "https" && scheme != "about"
                    }
                  }
                }
                popupDialog.setContentView(popupWebView)
                popupDialog.window?.setLayout(
                  ViewGroup.LayoutParams.MATCH_PARENT,
                  ViewGroup.LayoutParams.MATCH_PARENT,
                )
                popupDialog.setOnDismissListener {
                  CookieManager.getInstance().flush()
                  try { popupWebView.destroy() } catch (_: Exception) {}
                }
                popupDialog.show()
                transport.webView = popupWebView
                resultMsg.sendToTarget()
                return true
              }
            }

          webViewClient =
            object : WebViewClient() {
              override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?,
              ): WebResourceResponse? {
                return serveBundledSite(ctx, request) ?: super.shouldInterceptRequest(view, request)
              }

              override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                pageLoading = true
                hasLoadError = false
                XoNativeAuthBus.isPageLoaded = false
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                pageLoading = false
                isInitialSplashVisible = false
                CookieManager.getInstance().flush()
                XoNativeAuthBus.webView = view
                XoNativeAuthBus.isPageLoaded = true
                XoNativeAuthBus.deliverToWebView(ctx.findComponentActivity())
              }

              override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
              ) {
                if (request?.isForMainFrame == true) {
                  pageLoading = false
                  hasLoadError = true
                  isInitialSplashVisible = false
                }
              }

              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
              ): Boolean {
                val uri = request?.url ?: return false
                if (XoAppConfig.isInAppUrl(uri)) {
                  return false
                }
                if (uri.scheme == "https" || uri.scheme == "mailto") {
                  try {
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    ctx.startActivity(intent)
                  } catch (_: Exception) {}
                }
                return true
              }
            }

          loadUrl(XoAppConfig.APP_URL)
          webViewRef = this
          XoNativeAuthBus.webView = this
        }
      },
      onRelease = { webView ->
        if (XoNativeAuthBus.webView === webView) {
          XoNativeAuthBus.webView = null
          XoNativeAuthBus.isPageLoaded = false
        }
        webView.stopLoading()
        webView.destroy()
      },
    )

    if (pageLoading && !isInitialSplashVisible && !hasLoadError) {
      LinearProgressIndicator(
        progress = { loadProgress / 100f },
        modifier = Modifier.fillMaxWidth().height(3.dp).align(Alignment.TopCenter),
        color = XoGold,
        trackColor = XoCard,
      )
    }

    if (hasLoadError) {
      ConnectionFallbackOverlay(
        isOffline = !isOnline,
        onRetry = {
          isOnline = checkNetworkAvailable(context)
          hasLoadError = false
          val currentUrl = webViewRef?.url
          if (currentUrl.isNullOrBlank() || currentUrl == "about:blank") {
            webViewRef?.loadUrl(XoAppConfig.APP_URL)
          } else {
            webViewRef?.reload()
          }
        },
      )
    }

    AnimatedVisibility(
      visible = isInitialSplashVisible,
      enter = fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260)),
      exit = fadeOut(animationSpec = tween(260)) + scaleOut(targetScale = 1.03f, animationSpec = tween(260)),
    ) {
      SplashOverlay()
    }
  }

  if (showExitDialog) {
    AlertDialog(
      onDismissRequest = { showExitDialog = false },
      containerColor = Color(0xEA0F172A),
      titleContentColor = XoGoldSoft,
      textContentColor = XoText,
      shape = RoundedCornerShape(24.dp),
      title = {
        Text(
          text = stringResource(R.string.exit_title),
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
        )
      },
      text = {
        Text(
          text = stringResource(R.string.exit_message),
          color = XoMuted,
          fontSize = 14.sp,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showExitDialog = false
            context.findComponentActivity()?.finish()
          },
          colors = ButtonDefaults.buttonColors(containerColor = XoGold, contentColor = XoGoldText),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(text = stringResource(R.string.exit_confirm), fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitDialog = false }) {
          Text(text = stringResource(R.string.exit_cancel), color = XoBlue)
        }
      },
    )
  }
}

@Composable
private fun SplashOverlay() {
  val infiniteTransition = rememberInfiniteTransition(label = "zunvoraSplashMotion")
  val orbitAngle by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(animation = tween(5600, easing = LinearEasing)),
      label = "orbitAngle",
    )
  val pulseScale by
    infiniteTransition.animateFloat(
      initialValue = 0.96f,
      targetValue = 1.04f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulseScale",
    )

  Box(
    modifier = Modifier.fillMaxSize().background(XoBg),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(XoPurple.copy(alpha = 0.24f), Color.Transparent),
            center = Offset(size.width * 0.2f, size.height * 0.16f),
            radius = size.minDimension * 0.72f,
          ),
        center = Offset(size.width * 0.2f, size.height * 0.16f),
        radius = size.minDimension * 0.72f,
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(XoBlue.copy(alpha = 0.20f), Color.Transparent),
            center = Offset(size.width * 0.82f, size.height * 0.78f),
            radius = size.minDimension * 0.68f,
          ),
        center = Offset(size.width * 0.82f, size.height * 0.78f),
        radius = size.minDimension * 0.68f,
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(XoGold.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.48f),
            radius = size.minDimension * 0.52f,
          ),
        center = Offset(size.width * 0.5f, size.height * 0.48f),
        radius = size.minDimension * 0.52f,
      )
    }

    Surface(
      modifier = Modifier.padding(24.dp).widthIn(max = 360.dp).fillMaxWidth(),
      shape = RoundedCornerShape(28.dp),
      color = XoGlassSurface,
      border =
        BorderStroke(
          1.2.dp,
          Brush.linearGradient(
            colors = listOf(XoGlassBorder, XoBlue.copy(alpha = 0.45f), XoGold.copy(alpha = 0.42f))
          ),
        ),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 30.dp),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(126.dp)) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val ringRadius = size.minDimension * 0.47f
            drawCircle(
              color = XoBlue.copy(alpha = 0.14f),
              radius = ringRadius,
              style = Stroke(width = 2.dp.toPx()),
            )
            rotate(orbitAngle) {
              drawArc(
                brush =
                  Brush.sweepGradient(
                    colors = listOf(Color.Transparent, XoBlue, XoGoldSoft, Color.Transparent)
                  ),
                startAngle = 0f,
                sweepAngle = 210f,
                useCenter = false,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
              )
            }
          }
          ZunvoraLogoEmblem(
            modifier =
              Modifier.size(92.dp).graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
              }
          )
        }

        Text(
          text = stringResource(R.string.app_name),
          color = XoText,
          fontSize = 36.sp,
          fontWeight = FontWeight.Black,
          letterSpacing = 3.5.sp,
        )
        Text(
          text = stringResource(R.string.app_subtitle),
          color = XoGoldSoft,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 2.2.sp,
        )
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = Color(0x2638BDF8),
          border = BorderStroke(1.dp, Color(0x5538BDF8)),
        ) {
          Text(
            text = "v${BuildConfig.VERSION_NAME} • FUTURISTIC EDITION",
            color = XoBlue,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        CircularProgressIndicator(
          color = XoGold,
          trackColor = Color(0x26FFFFFF),
          strokeWidth = 3.dp,
          modifier = Modifier.size(28.dp),
        )
        Text(
          text = stringResource(R.string.loading_text),
          color = XoMuted,
          fontSize = 12.sp,
        )
      }
    }
  }
}

@Composable
private fun ZunvoraLogoEmblem(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val s = size.minDimension / 64f
    val outerHex = Path().apply {
      moveTo(32f * s, 3f * s)
      lineTo(59f * s, 17.5f * s)
      lineTo(59f * s, 46.5f * s)
      lineTo(32f * s, 61f * s)
      lineTo(5f * s, 46.5f * s)
      lineTo(5f * s, 17.5f * s)
      close()
    }
    val innerHex = Path().apply {
      moveTo(32f * s, 9f * s)
      lineTo(53f * s, 20.5f * s)
      lineTo(53f * s, 43.5f * s)
      lineTo(32f * s, 55f * s)
      lineTo(11f * s, 43.5f * s)
      lineTo(11f * s, 20.5f * s)
      close()
    }
    val zPath = Path().apply {
      moveTo(20f * s, 22f * s)
      lineTo(44f * s, 22f * s)
      lineTo(22f * s, 42f * s)
      lineTo(44f * s, 42f * s)
    }
    val primaryBrush = Brush.linearGradient(
      colors = listOf(Color(0xFFF59E0B), Color(0xFFFBBF24), Color(0xFF38BDF8)),
      start = Offset.Zero,
      end = Offset(size.width, size.height),
    )
    val glassBrush = Brush.verticalGradient(
      colors = listOf(Color(0xFF1E293B), Color(0xFF090E1C)),
    )
    drawPath(outerHex, brush = glassBrush)
    drawPath(outerHex, brush = primaryBrush, style = Stroke(width = 2.6f * s, join = StrokeJoin.Round))
    drawPath(innerHex, color = Color.White.copy(alpha = 0.14f), style = Stroke(width = 1.1f * s))
    drawPath(
      zPath,
      brush = primaryBrush,
      style = Stroke(width = 5.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawCircle(
      color = Color(0xFF38BDF8),
      radius = 2.7f * s,
      center = Offset(46f * s, 22f * s),
    )
  }
}

@Composable
private fun ConnectionFallbackOverlay(isOffline: Boolean, onRetry: () -> Unit) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.radialGradient(
            colors = listOf(XoBgGlow.copy(alpha = 0.85f), XoBg.copy(alpha = 0.98f)),
            radius = 1100f,
          )
        )
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
      shape = RoundedCornerShape(28.dp),
      color = XoGlassSurface,
      border =
        BorderStroke(
          1.2.dp,
          Brush.linearGradient(
            colors = listOf(XoGlassBorder, XoBlue.copy(alpha = 0.42f), XoGold.copy(alpha = 0.35f))
          ),
        ),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ZunvoraLogoEmblem(modifier = Modifier.size(56.dp))
        Text(
          text = stringResource(R.string.app_name),
          color = XoGoldSoft,
          fontSize = 28.sp,
          fontWeight = FontWeight.Black,
          letterSpacing = 2.sp,
        )
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = XoPanel,
          border = BorderStroke(1.dp, XoGlassBorder),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text =
                stringResource(
                  if (isOffline) R.string.offline_title else R.string.error_title
                ),
              color = XoBlue,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
            Text(
              text =
                stringResource(
                  if (isOffline) R.string.offline_message else R.string.error_message
                ),
              color = XoMuted,
              fontSize = 13.sp,
              lineHeight = 22.sp,
              textAlign = TextAlign.Center,
            )
          }
        }
        Button(
          onClick = onRetry,
          modifier = Modifier.fillMaxWidth().height(52.dp),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = XoGold, contentColor = XoGoldText),
        ) {
          Text(
            text = stringResource(R.string.retry_button),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
          )
        }
        Button(
          onClick = { onRetry() },
          modifier = Modifier.fillMaxWidth().height(48.dp),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = XoSecondaryBtn, contentColor = XoText),
        ) {
          Text(text = "تحديث الصفحة", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}
