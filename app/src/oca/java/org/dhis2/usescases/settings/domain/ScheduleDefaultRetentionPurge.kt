package org.dhis2.usescases.settings.domain

import org.dhis2.bindings.EVERY_30_MIN
import org.dhis2.commons.Constants
import org.dhis2.mobile.commons.domain.PostMetadataSyncAction
import org.dhis2.mobile.commons.providers.PreferenceProvider
import org.dhis2.mobile.commons.providers.TIME_RETENTION_PURGE
import org.dhis2.mobile.sync.data.SyncBackgroundJobAction

// EyeSeeTea customization - Synced Data Retention Purge
/**
 * Makes the periodic retention purge default to every 30 minutes on the OCA flavor.
 *
 * Runs after every successful metadata sync (login included), next to where the app
 * schedules its periodic data/metadata sync jobs:
 * - if the user never chose a purge period, stores [EVERY_30_MIN] as the period, so
 *   Settings shows it and an explicit choice (Manual is stored as
 *   [Constants.TIME_MANUAL]) is never overridden;
 * - if the stored period is not Manual and no periodic purge is enqueued (first run, or
 *   after logout cancelled all work), schedules it. An already enqueued purge is left
 *   alone so its next run is not pushed back.
 */
class ScheduleDefaultRetentionPurge(
    private val preferenceProvider: PreferenceProvider,
    private val syncBackgroundJobAction: SyncBackgroundJobAction,
) : PostMetadataSyncAction {
    override suspend fun invoke(): Result<Unit> =
        runCatching {
            if (!preferenceProvider.contains(TIME_RETENTION_PURGE)) {
                preferenceProvider.setValue(TIME_RETENTION_PURGE, EVERY_30_MIN)
            }

            val purgePeriod = preferenceProvider.getInt(TIME_RETENTION_PURGE, Constants.TIME_MANUAL)
            val notScheduled = syncBackgroundJobAction.getNextRetentionPurge() == null

            if (purgePeriod != Constants.TIME_MANUAL && notScheduled) {
                syncBackgroundJobAction.launchRetentionPurge(purgePeriod.toLong())
            }
        }
}
