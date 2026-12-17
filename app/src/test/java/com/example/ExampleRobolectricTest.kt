package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("GreenMob", appName)
  }

  @Test
  fun `admob application id metadata is a literal string`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appInfo = context.packageManager.getApplicationInfo(
      context.packageName,
      PackageManager.GET_META_DATA
    )
    val admobAppId = appInfo.metaData?.getString("com.google.android.gms.ads.APPLICATION_ID")
    assertEquals("ca-app-pub-4595308192541733~8149741618", admobAppId)
  }

  @Test
  fun `main activity launches and renders splash ui`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    if (FirebaseApp.getApps(context).isEmpty()) {
      FirebaseApp.initializeApp(context)
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("GREENMOB").assertExists()
    composeTestRule.mainClock.advanceTimeBy(2500L)
    composeTestRule.waitForIdle()
  }

  @Test
  fun `launcher icon and nodpi assets load cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertNotNull(context.getDrawable(R.mipmap.ic_launcher))
    assertNotNull(context.getDrawable(R.mipmap.ic_launcher_round))
    assertNotNull(context.getDrawable(R.drawable.ic_launcher_foreground))
    assertNotNull(context.getDrawable(R.drawable.img_greenmob_logo_1797403270511))
    assertNotNull(context.getDrawable(R.drawable.img_mlbb_diamonds_1797403271743))
    assertNotNull(context.getDrawable(R.drawable.img_reward_hero_1797403270986))
  }

  @Test
  fun `network monitor initializes and refreshes safely`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val monitor = com.example.network.NetworkMonitor(context)
    monitor.refresh()
    monitor.unregister()
  }
}
