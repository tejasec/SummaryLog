package com.ts.summarylog.ai

import com.ts.summarylog.NotificationItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPrioritizerTest {

    private fun createNotification(
        id: Long,
        appName: String = "TestApp",
        title: String = "Title",
        text: String = "Notification body text",
        timestamp: Long = id * 1000L
    ) = NotificationItem(
        id = id,
        packageName = "com.test.$appName".lowercase(),
        appName = appName,
        title = title,
        text = text,
        timestamp = timestamp
    )

    @Test
    fun emptyList_returnsEmpty() {
        val result = NotificationPrioritizer.prioritize("Find my code", emptyList(), 250)
        assertTrue(result.isEmpty())
    }

    @Test
    fun genericQuery_returnsChronologicalRecentItems() {
        val list = (1L..50L).map { createNotification(id = it) }
        val result = NotificationPrioritizer.prioritize("summarize", list, 10)

        assertEquals(10, result.size)
        assertEquals(1L, result.first().id) // list had 1L..50L, take(10) returns first 10
    }

    @Test
    fun smartKeyword_prioritizesOlderMatchingNotification() {
        val now = System.currentTimeMillis()
        val recentUnrelated = (1L..30L).map {
            createNotification(
                id = it,
                appName = "Weather",
                title = "Forecast",
                text = "Sunny day ahead $it",
                timestamp = now - (it * 60_000L)
            )
        }

        // An older notification from 5 hours ago
        val olderBankAlert = createNotification(
            id = 999L,
            appName = "Chase Bank",
            title = "Security Alert",
            text = "Your verification code is 849201 for wire transfer",
            timestamp = now - (5 * 3600_000L)
        )

        val allNotifications = recentUnrelated + olderBankAlert

        val result = NotificationPrioritizer.prioritize(
            query = "What is my Chase Bank verification code?",
            notifications = allNotifications,
            limit = 5
        )

        assertEquals(5, result.size)
        // The older bank alert must be prioritized to position 0 because it matched app, title, and OTP regex
        assertEquals(999L, result.first().id)
        assertEquals("Chase Bank", result.first().appName)
    }

    @Test
    fun otpBonus_prioritizesOtpDigitsWhenQueryMentionsOtp() {
        val now = System.currentTimeMillis()
        val item1 = createNotification(
            id = 1L,
            appName = "Twitter",
            title = "New follower",
            text = "John followed you",
            timestamp = now - 1000L
        )
        val item2 = createNotification(
            id = 2L,
            appName = "SMS",
            title = "Verification",
            text = "Your login OTP is 392019",
            timestamp = now - 5000L
        )

        val result = NotificationPrioritizer.prioritize(
            query = "what is my OTP?",
            notifications = listOf(item1, item2),
            limit = 2
        )

        assertEquals(2L, result.first().id)
    }

    @Test
    fun contextLimits_respectedAcrossOptions() {
        val pool = (1L..1200L).map { createNotification(id = it) }

        val limits = listOf(50, 100, 250, 500, 750, 1000)
        for (limit in limits) {
            val result = NotificationPrioritizer.prioritize("hello world", pool, limit)
            assertEquals("Expected $limit items for limit $limit", limit, result.size)
        }
    }

    @Test
    fun deduplication_ensuresNoDuplicateIds() {
        val now = System.currentTimeMillis()
        val item1 = createNotification(id = 1L, appName = "Slack", title = "Work", text = "Important meeting", timestamp = now)
        val item2 = createNotification(id = 2L, appName = "Gmail", title = "Bill", text = "Receipt", timestamp = now - 1000L)
        val item3 = createNotification(id = 3L, appName = "Slack", title = "General", text = "Random chat", timestamp = now - 2000L)

        val result = NotificationPrioritizer.prioritize(
            query = "Slack meeting",
            notifications = listOf(item1, item2, item3),
            limit = 10
        )

        val ids = result.map { it.id }
        assertEquals(ids.distinct().size, ids.size)
    }
}
