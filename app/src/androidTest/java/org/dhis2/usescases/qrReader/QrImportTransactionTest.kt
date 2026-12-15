package org.dhis2.usescases.qrReader

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.hisp.dhis.android.core.arch.db.access.internal.AppDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QrImportTransactionTest {
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
        database.openHelper.writableDatabase.execSQL("CREATE TABLE qr_transaction_probe (id INTEGER PRIMARY KEY, value TEXT NOT NULL)")
        database.openHelper.writableDatabase.execSQL("INSERT INTO qr_transaction_probe VALUES (1, 'before')")
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun lateFailureRollsBackNewAndUpdatedRows() {
        try {
            runBlocking {
                database.runQrImport {
                    database.openHelper.writableDatabase.execSQL("UPDATE qr_transaction_probe SET value = 'changed' WHERE id = 1")
                    database.openHelper.writableDatabase.execSQL("INSERT INTO qr_transaction_probe VALUES (2, 'new')")
                    throw IllegalStateException("late import failure")
                }
            }
            fail("Expected the transaction to fail")
        } catch (error: IllegalStateException) {
            assertEquals("late import failure", error.message)
        }
        assertEquals(listOf("1:before"), readRows())
    }

    @Test
    fun successfulImportCommitsAllRows() {
        runBlocking {
            database.runQrImport {
                database.openHelper.writableDatabase.execSQL("UPDATE qr_transaction_probe SET value = 'changed' WHERE id = 1")
                database.openHelper.writableDatabase.execSQL("INSERT INTO qr_transaction_probe VALUES (2, 'new')")
            }
        }
        assertEquals(listOf("1:changed", "2:new"), readRows())
    }

    private fun readRows(): List<String> =
        database.openHelper.readableDatabase.query("SELECT id, value FROM qr_transaction_probe ORDER BY id").use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add("${cursor.getInt(0)}:${cursor.getString(1)}")
                }
            }
        }
}
