package com.zunvora.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

object ZunvoraNotificationHelper {
  const val CHANNEL_ID = "zunvora_apk_announcements"
  private const val CHANNEL_NAME = "إشعارات ZUNVORA"
  private const val CHANNEL_DESC = "تحديثات الألعاب والإشعارات الرسمية لتطبيق ZUNVORA"
  private const val PREFS_NAME = "zunvora_app_prefs"
  private const val KEY_FCM_TOKEN = "fcm_token"

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (manager.getNotificationChannel(CHANNEL_ID) != null) return
    val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH).apply {
      description = CHANNEL_DESC
      enableVibration(true)
    }
    manager.createNotificationChannel(channel)
  }

  fun saveFcmToken(context: Context, token: String) {
    val clean = token.trim()
    if (clean.isEmpty()) return
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_FCM_TOKEN, clean)
      .apply()
  }

  fun getSavedFcmToken(context: Context): String {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getString(KEY_FCM_TOKEN, "")
      .orEmpty()
  }

  fun sanitizeNotificationLink(rawLink: String?): String {
    val clean = rawLink?.trim().orEmpty()
    if (clean.isEmpty()) return ""
    if (clean.startsWith("/")) return "https://zunvora.pages.dev$clean"
    val parsed = try {
      Uri.parse(clean)
    } catch (_: Exception) {
      return ""
    }
    if (parsed.scheme?.lowercase() != "https") return ""
    return clean
  }
}

class ZunvoraFirebaseMessagingService : FirebaseMessagingService() {

  override fun onNewToken(token: String) {
    super.onNewToken(token)
    ZunvoraNotificationHelper.saveFcmToken(applicationContext, token)
    XoNativeAuthBus.deliverFcmToken(token)
  }

  override fun onMessageReceived(remoteMessage: RemoteMessage) {
    super.onMessageReceived(remoteMessage)
    val data = remoteMessage.data
    val targetPlatform = data["targetPlatform"]?.trim().orEmpty()
    if (targetPlatform.isNotEmpty() && targetPlatform != "android_apk") {
      return
    }

    val title = remoteMessage.notification?.title
      ?: data["title"]
      ?: getString(R.string.app_name)
    val body = remoteMessage.notification?.body
      ?: data["body"]
      ?: ""
    if (body.isBlank() && title.isBlank()) return

    val link = ZunvoraNotificationHelper.sanitizeNotificationLink(data["link"])
    ZunvoraNotificationHelper.ensureChannel(applicationContext)

    val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
      addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
      if (link.isNotEmpty()) {
        putExtra("zunvora_notify_url", link)
      }
    }
    val reqCode = ((System.currentTimeMillis() and 0x7FFFFFFF).toInt())
    val pendingIntent = PendingIntent.getActivity(
      applicationContext,
      reqCode,
      launchIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val notification = NotificationCompat.Builder(applicationContext, ZunvoraNotificationHelper.CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle(title)
      .setContentText(body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setAutoCancel(true)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setContentIntent(pendingIntent)
      .build()

    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    manager.notify(reqCode, notification)
  }
}
