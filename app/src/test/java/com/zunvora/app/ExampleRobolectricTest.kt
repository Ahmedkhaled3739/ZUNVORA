package com.zunvora.app

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("ZUNVORA", appName)
  }

  @Test
  fun `in app url allowlist enforces https and trusted hosts`() {
    assertTrue(XoAppConfig.isInAppUrl(Uri.parse("https://zunvora.pages.dev/")))
    assertTrue(XoAppConfig.isInAppUrl(Uri.parse("https://xo-online-game.pages.dev/")))
    assertTrue(
      XoAppConfig.isInAppUrl(Uri.parse("https://sample-firebase-ai-app-e8368.firebaseapp.com/"))
    )
    assertFalse(XoAppConfig.isInAppUrl(Uri.parse("http://xo-online-game.pages.dev/")))
    assertFalse(XoAppConfig.isInAppUrl(Uri.parse("https://evil.example.com/")))
  }
}
