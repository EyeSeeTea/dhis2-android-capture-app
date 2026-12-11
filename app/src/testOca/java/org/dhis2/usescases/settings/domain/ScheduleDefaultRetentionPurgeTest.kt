package org.dhis2.usescases.settings.domain

import kotlinx.coroutines.test.runTest
import org.dhis2.bindings.EVERY_30_MIN
import org.dhis2.bindings.EVERY_HOUR
import org.dhis2.commons.Constants
import org.dhis2.mobile.commons.providers.PreferenceProvider
import org.dhis2.mobile.commons.providers.TIME_RETENTION_PURGE
import org.dhis2.mobile.sync.data.SyncBackgroundJobAction
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

// EyeSeeTea customization - Synced Data Retention Purge
class ScheduleDefaultRetentionPurgeTest {
    private val preferenceProvider: PreferenceProvider = mock()
    private val syncBackgroundJobAction: SyncBackgroundJobAction = mock()

    private val scheduleDefaultRetentionPurge =
        ScheduleDefaultRetentionPurge(
            preferenceProvider = preferenceProvider,
            syncBackgroundJobAction = syncBackgroundJobAction,
        )

    @Test
    fun `stores and schedules a 30 minute purge when the user never chose a period`() =
        runTest {
            whenever(preferenceProvider.contains(TIME_RETENTION_PURGE)) doReturn false
            whenever(preferenceProvider.getInt(TIME_RETENTION_PURGE, Constants.TIME_MANUAL)) doReturn EVERY_30_MIN
            whenever(syncBackgroundJobAction.getNextRetentionPurge()) doReturn null

            val result = scheduleDefaultRetentionPurge()

            assertEquals(Result.success(Unit), result)
            verify(preferenceProvider).setValue(TIME_RETENTION_PURGE, EVERY_30_MIN)
            verify(syncBackgroundJobAction).launchRetentionPurge(EVERY_30_MIN.toLong())
        }

    @Test
    fun `keeps an explicit Manual choice`() =
        runTest {
            whenever(preferenceProvider.contains(TIME_RETENTION_PURGE)) doReturn true
            whenever(
                preferenceProvider.getInt(TIME_RETENTION_PURGE, Constants.TIME_MANUAL),
            ) doReturn Constants.TIME_MANUAL
            whenever(syncBackgroundJobAction.getNextRetentionPurge()) doReturn null

            val result = scheduleDefaultRetentionPurge()

            assertEquals(Result.success(Unit), result)
            verify(preferenceProvider, never()).setValue(any(), any())
            verify(syncBackgroundJobAction, never()).launchRetentionPurge(any())
        }

    @Test
    fun `reschedules the stored period when no purge is enqueued`() =
        runTest {
            whenever(preferenceProvider.contains(TIME_RETENTION_PURGE)) doReturn true
            whenever(preferenceProvider.getInt(TIME_RETENTION_PURGE, Constants.TIME_MANUAL)) doReturn EVERY_HOUR
            whenever(syncBackgroundJobAction.getNextRetentionPurge()) doReturn null

            val result = scheduleDefaultRetentionPurge()

            assertEquals(Result.success(Unit), result)
            verify(preferenceProvider, never()).setValue(any(), any())
            verify(syncBackgroundJobAction).launchRetentionPurge(EVERY_HOUR.toLong())
        }

    @Test
    fun `leaves an already enqueued purge untouched`() =
        runTest {
            whenever(preferenceProvider.contains(TIME_RETENTION_PURGE)) doReturn true
            whenever(preferenceProvider.getInt(TIME_RETENTION_PURGE, Constants.TIME_MANUAL)) doReturn EVERY_HOUR
            whenever(syncBackgroundJobAction.getNextRetentionPurge()) doReturn NEXT_PURGE_MILLIS

            val result = scheduleDefaultRetentionPurge()

            assertEquals(Result.success(Unit), result)
            verify(preferenceProvider, never()).setValue(any(), any())
            verify(syncBackgroundJobAction, never()).launchRetentionPurge(any())
        }

    private companion object {
        const val NEXT_PURGE_MILLIS = 1_700_000_000_000L
    }
}
