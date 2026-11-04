package com.ts.summarylog.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NotificationDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: NotificationDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.notificationDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun getRecentNotifications_limitsResultsCorrectly() = runBlocking {
        val now = System.currentTimeMillis()
        (1..50).forEach { i ->
            dao.insert(
                NotificationEntity(
                    packageName = "com.test.app$i",
                    appName = "App $i",
                    title = "Title $i",
                    text = "Message $i",
                    timestamp = now + (i * 1000L)
                )
            )
        }

        val top10 = dao.getRecentNotifications(10).first()
        assertEquals(10, top10.size)
        // Ordered timestamp DESC, so latest is App 50
        assertEquals("App 50", top10.first().appName)

        val sync25 = dao.getRecentNotificationsSync(25)
        assertEquals(25, sync25.size)
        assertEquals("App 50", sync25.first().appName)
    }
}
