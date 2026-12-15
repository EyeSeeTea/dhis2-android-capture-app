package org.dhis2.usescases.qrReader

import org.hisp.dhis.android.core.D2
import org.hisp.dhis.android.core.common.State
import org.hisp.dhis.android.core.trackedentity.ownership.ProgramOwner
import org.json.JSONObject

/** Imports explicit ownership from new QR codes. Older codes have no ownership data. */
internal suspend fun saveProgramOwners(d2: D2, tei: JSONObject) {
    val owners = tei.optJSONArray("programOwners") ?: return
    val teiUid = tei.getString("uid")
    val existingPrograms =
        d2.databaseAdapter()
            .rawQuery("SELECT program FROM ProgramOwner WHERE trackedEntityInstance = ?", arrayOf(teiUid))
            .mapNotNull { it["program"] }
            .toSet()

    for (i in 0 until owners.length()) {
        val entry = owners.getJSONObject(i)
        require(entry.getString("trackedEntityInstance") == teiUid) { "QR owner references a different tracked entity" }
        val programUid = entry.getString("program")
        if (programUid !in existingPrograms) {
            val owner = ProgramOwner.builder()
                .program(programUid)
                .trackedEntityInstance(teiUid)
                .ownerOrgUnit(entry.getString("ownerOrgUnit"))
                .syncState(State.valueOf(entry.getString("syncState")))
                .build()
            d2.saveQrObject(owner)
        }
    }
}
