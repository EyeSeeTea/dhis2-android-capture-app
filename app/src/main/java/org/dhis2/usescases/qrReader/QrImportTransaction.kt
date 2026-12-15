package org.dhis2.usescases.qrReader

import androidx.room.RoomDatabase
import androidx.room.withTransaction
import org.hisp.dhis.android.core.D2
import org.hisp.dhis.android.core.common.CoreObject

internal suspend fun RoomDatabase.runQrImport(block: suspend () -> Unit) {
    withTransaction { block() }
}

internal suspend inline fun <reified T : CoreObject> D2.saveQrObject(value: T) {
    checkNotNull(databaseAdapter().upsertObject(value, T::class)) {
        "No database store for ${T::class.simpleName}"
    }
}
