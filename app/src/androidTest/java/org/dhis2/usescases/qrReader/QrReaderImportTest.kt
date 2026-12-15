package org.dhis2.usescases.qrReader

import io.reactivex.schedulers.Schedulers
import org.dhis2.commons.schedulers.SchedulerProvider
import org.hisp.dhis.android.core.D2Manager
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

class QrReaderImportTest {
    @Test
    fun malformedEnrollmentRollsBackTheEntityAndSkipsNavigation() {
        val d2 = D2Manager.getD2()
        val schedulers =
            object : SchedulerProvider {
                override fun computation() = Schedulers.trampoline()

                override fun io() = Schedulers.trampoline()

                override fun ui() = Schedulers.trampoline()
            }
        val view = mock<QrReaderContracts.View>()
        val presenter = QrReaderPresenterImpl(d2, schedulers)
        val uid = "QrTest00001"
        val entity = d2.trackedEntityModule().trackedEntityInstances().uid(uid)
        assertFalse(entity.blockingExists())
        presenter.init(view)
        val owner =
            JSONObject()
                .put("trackedEntityInstance", uid)
                .put("ownerOrgUnit", "WAjjFMDJKcx")
                .put("program", "IpHINAT79UW")
                .put("syncState", "SYNCED")
        val identification =
            JSONObject()
                .put("programOwners", JSONArray().put(owner))
                .put("uid", uid)
                .put("trackedEntityType", "nEenWmSyUEp")
                .put("organisationUnit", "WAjjFMDJKcx")
                .put("syncState", "TO_POST")
                .put("aggregatedSyncState", "TO_POST")
        presenter.handleTeiInfo(identification)
        presenter.handleEnrollmentInfo(
            JSONArray().put(JSONObject().put("uid", "QrEnroll001").put("enrollmentDate", "invalid-date")),
        )

        presenter.download()

        verify(view).showImportError()
        verify(view, never()).goToDashBoard(uid)
        assertFalse(entity.blockingExists())

        // The same identification page must still be importable after the failed scan.
        val retry = QrReaderPresenterImpl(d2, schedulers)
        retry.init(view)
        retry.handleTeiInfo(identification)
        retry.download()

        verify(view).goToDashBoard(uid)
        val saved = d2.trackedEntityModule().trackedEntityInstances().withProgramOwners().uid(uid).blockingGet()
        assertEquals("TO_POST", saved?.syncState()?.name)
        assertEquals("WAjjFMDJKcx", saved?.programOwners()?.single()?.ownerOrgUnit())
    }
}
