package com.example

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.XOOnlineTheme
import com.example.ui.theme.XoBg
import com.example.ui.theme.XoBgGlow
import com.example.ui.theme.XoBlue
import com.example.ui.theme.XoBorder
import com.example.ui.theme.XoCard
import com.example.ui.theme.XoGold
import com.example.ui.theme.XoGoldText
import com.example.ui.theme.XoInputBg
import com.example.ui.theme.XoMuted
import com.example.ui.theme.XoPanel
import com.example.ui.theme.XoSecondaryBtn
import com.example.ui.theme.XoText
import kotlinx.coroutines.delay

object XoAppConfig {
  const val APP_URL = "https://xo-online-game.pages.dev/"
  const val USER_AGENT_SUFFIX = "XOOnlineAndroidApp/1.0"
  private val IN_APP_HOSTS =
    setOf(
      "zunvora.pages.dev",
      "xo-online-game.pages.dev",
      "xo-z7s.pages.dev",
      "sample-firebase-ai-app-e8368.firebaseapp.com",
      "sample-firebase-ai-app-e8368.web.app",
      "aajajaj.firebaseapp.com",
      "aajajaj.web.app",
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
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val darkBar = SystemBarStyle.dark(android.graphics.Color.parseColor("#081426"))
    enableEdgeToEdge(statusBarStyle = darkBar, navigationBarStyle = darkBar)

    setContent {
      XOOnlineTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          XOOnlineAppScreen()
        }
      }
    }
  }

  override fun onPause() {
    super.onPause()
    CookieManager.getInstance().flush()
  }
}

private class XOAndroidBridge(private val context: Context) {
  @JavascriptInterface
  fun copyText(text: String) {
    val clean = text.trim()
    if (clean.isEmpty() || clean.length > 200) return
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("XO ONLINE", clean))
    Toast.makeText(context, "تم النسخ: $clean", Toast.LENGTH_SHORT).show()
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
          "انضم معي في لعبة XO ONLINE!\nكود الغرفة: $clean\n${XoAppConfig.APP_URL}",
        )
      }
    val chooser = Intent.createChooser(shareIntent, context.getString(R.string.share_room_chooser))
    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
      context.startActivity(chooser)
    } catch (_: Exception) {}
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
    if (webView == null || !isOnline || hasLoadError) {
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
          setBackgroundColor(android.graphics.Color.parseColor("#081426"))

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

          addJavascriptInterface(XOAndroidBridge(ctx), "XOAndroidBridge")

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
                val popupDialog = android.app.Dialog(ctx, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
                val popupWebView = WebView(ctx).apply {
                  settings.javaScriptEnabled = true
                  settings.domStorageEnabled = true
                  settings.javaScriptCanOpenWindowsAutomatically = true
                  settings.allowFileAccess = false
                  settings.allowContentAccess = false
                  settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                  settings.userAgentString = view?.settings?.userAgentString
                  CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                  webChromeClient = object : WebChromeClient() {
                    override fun onCloseWindow(window: WebView?) {
                      popupDialog.dismiss()
                      destroy()
                    }
                  }
                  webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(v: WebView?, req: WebResourceRequest?): Boolean {
                      val uri = req?.url ?: return true
                      val scheme = uri.scheme?.lowercase() ?: return true
                      return scheme != "https" && scheme != "about"
                    }
                  }
                }
                popupDialog.setContentView(popupWebView)
                popupDialog.setOnDismissListener {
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
              override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                pageLoading = true
                hasLoadError = false
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                pageLoading = false
                isInitialSplashVisible = false
                CookieManager.getInstance().flush()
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
        }
      },
      onRelease = { webView ->
        webView.stopLoading()
        webView.destroy()
      },
    )

    if (pageLoading && !isInitialSplashVisible && isOnline && !hasLoadError) {
      LinearProgressIndicator(
        progress = { loadProgress / 100f },
        modifier = Modifier.fillMaxWidth().height(3.dp).align(Alignment.TopCenter),
        color = XoGold,
        trackColor = XoCard,
      )
    }

    if (!isOnline || hasLoadError) {
      ConnectionFallbackOverlay(
        isOffline = !isOnline,
        onRetry = {
          isOnline = checkNetworkAvailable(context)
          if (isOnline) {
            hasLoadError = false
            val currentUrl = webViewRef?.url
            if (currentUrl.isNullOrBlank() || currentUrl == "about:blank") {
              webViewRef?.loadUrl(XoAppConfig.APP_URL)
            } else {
              webViewRef?.reload()
            }
          }
        },
      )
    }

    AnimatedVisibility(
      visible = isInitialSplashVisible,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      SplashOverlay()
    }
  }

  if (showExitDialog) {
    AlertDialog(
      onDismissRequest = { showExitDialog = false },
      containerColor = XoCard,
      titleContentColor = XoGold,
      textContentColor = XoText,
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
            (context as? ComponentActivity)?.finish()
          },
          colors = ButtonDefaults.buttonColors(containerColor = XoGold, contentColor = XoGoldText),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(text = stringResource(R.string.exit_confirm), fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitDialog = false }) {
          Text(text = stringResource(R.string.exit_cancel), color = XoMuted)
        }
      },
    )
  }
}

@Composable
private fun SplashOverlay() {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.radialGradient(
            colors = listOf(XoBgGlow, XoBg),
            radius = 900f,
          )
        ),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier.padding(24.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = XoCard,
        border = BorderStroke(1.5.dp, XoBorder),
        shadowElevation = 12.dp,
      ) {
        Column(
          modifier = Modifier.padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniTile(label = "X", color = XoBlue)
            MiniTile(label = "O", color = XoGold)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniTile(label = "O", color = XoGold)
            MiniTile(label = "X", color = XoBlue)
          }
        }
      }

      Text(
        text = stringResource(R.string.app_name),
        color = XoGold,
        fontSize = 36.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 2.sp,
      )
      Text(
        text = stringResource(R.string.app_subtitle),
        color = XoMuted,
        fontSize = 14.sp,
      )
      Spacer(modifier = Modifier.height(8.dp))
      CircularProgressIndicator(
        color = XoGold,
        strokeWidth = 3.dp,
        modifier = Modifier.size(30.dp),
      )
      Text(
        text = stringResource(R.string.loading_text),
        color = XoMuted,
        fontSize = 12.sp,
      )
    }
  }
}

@Composable
private fun MiniTile(label: String, color: Color) {
  Box(
    modifier =
      Modifier.size(44.dp)
        .background(XoInputBg, RoundedCornerShape(12.dp))
        .border(1.dp, XoBorder, RoundedCornerShape(12.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Text(text = label, color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
  }
}

@Composable
private fun ConnectionFallbackOverlay(isOffline: Boolean, onRetry: () -> Unit) {
  Box(
    modifier = Modifier.fillMaxSize().background(XoBg.copy(alpha = 0.96f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      color = XoCard,
      border = BorderStroke(1.dp, XoBorder),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.app_name),
          color = XoGold,
          fontSize = 30.sp,
          fontWeight = FontWeight.Black,
          letterSpacing = 1.5.sp,
        )
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = XoPanel,
          border = BorderStroke(1.dp, XoBorder),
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
              color = XoGold,
              fontSize = 19.sp,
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
          shape = RoundedCornerShape(13.dp),
          colors = ButtonDefaults.buttonColors(containerColor = XoGold, contentColor = XoGoldText),
        ) {
          Text(
            text = stringResource(R.string.retry_button),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
          )
        }
        Button(
          onClick = { onRetry() },
          modifier = Modifier.fillMaxWidth().height(48.dp),
          shape = RoundedCornerShape(13.dp),
          colors = ButtonDefaults.buttonColors(containerColor = XoSecondaryBtn, contentColor = XoText),
        ) {
          Text(text = "تحديث الصفحة", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}
