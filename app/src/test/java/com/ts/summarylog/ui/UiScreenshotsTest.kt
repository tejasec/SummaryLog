package com.ts.summarylog.ui

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.ts.summarylog.AppTab
import com.ts.summarylog.SummaryLogRootScreen
import com.ts.summarylog.data.AppDatabase
import com.ts.summarylog.data.ChatMessageEntity
import com.ts.summarylog.data.MonitoredAppEntity
import com.ts.summarylog.data.NotificationEntity
import com.ts.summarylog.ui.components.NotificationSearchBar
import com.ts.summarylog.ui.theme.SummaryLogTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xhdpi")
class UiScreenshotsTest {

    companion object {
        private const val SCREENSHOT_DIR = "../Screenshots"
    }

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    @Suppress("DEPRECATION")
    fun setupMockData() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getDatabase(context)

        runBlocking(Dispatchers.IO) {
            db.clearAllTables()

            // Deterministic frozen timestamp for pixel-perfect screenshot stability across test runs
            val now = 1729764000000L
            val dao = db.notificationDao()

            // Seed Notifications for Chats & Insights
            listOf(
                NotificationEntity(
                    packageName = "org.telegram.messenger",
                    appName = "Telegram",
                    title = "Alice Smith",
                    text = "Can you send over the updated design spec?",
                    timestamp = now - 180_000,
                    isRead = false
                ),
                NotificationEntity(
                    packageName = "org.telegram.messenger",
                    appName = "Telegram",
                    title = "Alice Smith",
                    text = "Also ping me before the sync call.",
                    timestamp = now - 60_000,
                    isRead = false
                ),
                NotificationEntity(
                    packageName = "com.whatsapp",
                    appName = "WhatsApp",
                    title = "Dev Team",
                    text = "PR #128 has been approved and merged to main.",
                    timestamp = now - 900_000,
                    isRead = true
                ),
                NotificationEntity(
                    packageName = "com.slack",
                    appName = "Slack",
                    title = "Engineering Alerts",
                    text = "Staging deployment completed successfully 🚀",
                    timestamp = now - 3_600_000,
                    isRead = true
                ),
                NotificationEntity(
                    packageName = "com.google.android.gm",
                    appName = "Gmail",
                    title = "GitHub Security",
                    text = "Dependabot alert resolved for repository SummaryLog.",
                    timestamp = now - 7_200_000,
                    isRead = false
                )
            ).forEach { dao.insert(it) }

            // Seed Chat messages for Home screen
            val chatDao = db.chatDao()
            chatDao.insertMessage(
                ChatMessageEntity(
                    text = "Summarize notifications from Alice and Dev Team",
                    isUser = true,
                    timestamp = now - 120_000
                )
            )
            chatDao.insertMessage(
                ChatMessageEntity(
                    text = "Here is the summary:\n- **Alice Smith (Telegram)**: Requested updated design spec before sync.\n- **Dev Team (WhatsApp)**: PR #128 merged to main.",
                    isUser = false,
                    timestamp = now - 60_000
                )
            )

            // Seed Monitored Apps
            val monitoredDao = db.monitoredAppDao()
            monitoredDao.setAppMonitoringBatch(
                listOf(
                    MonitoredAppEntity("org.telegram.messenger", "Telegram", true),
                    MonitoredAppEntity("com.whatsapp", "WhatsApp", true),
                    MonitoredAppEntity("com.slack", "Slack", false),
                    MonitoredAppEntity("com.google.android.gm", "Gmail", true)
                )
            )
        }

        // Seed Launcher Activities into ShadowPackageManager for Track Apps
        val pm = context.packageManager
        val shadowPm = Shadows.shadowOf(pm)
        val mainLauncherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        listOf(
            "org.telegram.messenger" to "Telegram",
            "com.whatsapp" to "WhatsApp",
            "com.slack" to "Slack",
            "com.google.android.gm" to "Gmail"
        ).forEach { (pkg, name) ->
            val resolveInfo = ResolveInfo().apply {
                nonLocalizedLabel = name
                activityInfo = ActivityInfo().apply {
                    packageName = pkg
                    this.name = "$pkg.MainActivity"
                    nonLocalizedLabel = name
                    applicationInfo = ApplicationInfo().apply {
                        packageName = pkg
                        flags = ApplicationInfo.FLAG_INSTALLED
                        nonLocalizedLabel = name
                    }
                }
            }
            shadowPm.addResolveInfoForIntent(mainLauncherIntent, resolveInfo)
        }
    }

    private fun render(darkTheme: Boolean, content: @Composable () -> Unit) {
        composeTestRule.setContent {
            SummaryLogTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            }
        }
    }

    /**
     * Automatically captures all menu screens defined in [AppTab.entries] in Light theme.
     * Any new screen added to [AppTab] will automatically be visited and snapshotted.
     */
    @Test
    fun allMenuScreens_light() {
        render(darkTheme = false) {
            SummaryLogRootScreen()
        }
        for (tab in AppTab.entries) {
            composeTestRule.onNodeWithText(tab.title).performClick()
            composeTestRule.waitForIdle()
            Thread.sleep(100)
            composeTestRule.waitForIdle()
            composeTestRule.onRoot().captureRoboImage("$SCREENSHOT_DIR/screenshot_${tab.screenshotKey}_light.png")
        }
    }

    /**
     * Automatically captures all menu screens defined in [AppTab.entries] in Dark theme.
     * Any new screen added to [AppTab] will automatically be visited and snapshotted.
     */
    @Test
    fun allMenuScreens_dark() {
        render(darkTheme = true) {
            SummaryLogRootScreen()
        }
        for (tab in AppTab.entries) {
            composeTestRule.onNodeWithText(tab.title).performClick()
            composeTestRule.waitForIdle()
            Thread.sleep(100)
            composeTestRule.waitForIdle()
            composeTestRule.onRoot().captureRoboImage("$SCREENSHOT_DIR/screenshot_${tab.screenshotKey}_dark.png")
        }
    }

    @Test
    fun conversationDetailScreen_light() {
        render(darkTheme = false) {
            SummaryLogRootScreen()
        }
        composeTestRule.onNodeWithText(AppTab.CONVERSATIONS.title).performClick()
        composeTestRule.waitForIdle()
        Thread.sleep(100)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Alice Smith").performClick()
        composeTestRule.waitForIdle()
        Thread.sleep(100)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("$SCREENSHOT_DIR/screenshot_conversation_detail_light.png")
    }

    @Test
    fun conversationDetailScreen_dark() {
        render(darkTheme = true) {
            SummaryLogRootScreen()
        }
        composeTestRule.onNodeWithText(AppTab.CONVERSATIONS.title).performClick()
        composeTestRule.waitForIdle()
        Thread.sleep(100)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Alice Smith").performClick()
        composeTestRule.waitForIdle()
        Thread.sleep(100)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("$SCREENSHOT_DIR/screenshot_conversation_detail_dark.png")
    }

    @Test
    fun searchBar_light() {
        composeTestRule.setContent {
            SummaryLogTheme(darkTheme = false) {
                Surface {
                    Box(modifier = Modifier.padding(16.dp)) {
                        NotificationSearchBar(
                            query = "Telegram OTP",
                            onQueryChange = {},
                            placeholderText = "Search notifications..."
                        )
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("$SCREENSHOT_DIR/component_search_bar_light.png")
    }

    @Test
    fun searchBar_dark() {
        composeTestRule.setContent {
            SummaryLogTheme(darkTheme = true) {
                Surface {
                    Box(modifier = Modifier.padding(16.dp)) {
                        NotificationSearchBar(
                            query = "Telegram OTP",
                            onQueryChange = {},
                            placeholderText = "Search notifications..."
                        )
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("$SCREENSHOT_DIR/component_search_bar_dark.png")
    }

    @Test
    fun codeBlock_dark() {
        composeTestRule.setContent {
            SummaryLogTheme(darkTheme = true) {
                Surface {
                    Box(modifier = Modifier.padding(16.dp)) {
                        CodeBlockView(
                            code = "val message = \"SummaryLog Headless Compose\"\nprintln(message)",
                            language = "kotlin"
                        )
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage("$SCREENSHOT_DIR/component_code_block_dark.png")
    }
}
