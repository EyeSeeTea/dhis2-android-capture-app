package org.dhis2.di

import org.dhis2.mobile.commons.domain.PostMetadataSyncAction
import org.dhis2.mobile.sync.RetentionPurgeCapability
import org.dhis2.usescases.settings.domain.ScheduleDefaultRetentionPurge
import org.koin.dsl.module

/**
 * Post-metadata-sync actions of the OCA flavor.
 *
 * The file must exist in every flavor source set so that `KoinInitialization` can
 * register the module unconditionally.
 */
val postMetadataSyncModule =
    module {
        // EyeSeeTea customization - Synced Data Retention Purge
        factory<List<PostMetadataSyncAction>> {
            if (RetentionPurgeCapability.IS_ENABLED) {
                listOf(ScheduleDefaultRetentionPurge(get(), get()))
            } else {
                emptyList()
            }
        }
    }
