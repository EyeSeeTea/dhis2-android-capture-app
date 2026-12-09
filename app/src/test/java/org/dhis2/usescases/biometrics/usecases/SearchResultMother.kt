package org.dhis2.usescases.biometrics.usecases

import org.dhis2.mobile.commons.biometrics.biometricAttributeId
import org.dhis2.tracker.input.model.TrackerInputType
import org.dhis2.tracker.search.model.TrackedEntitySearchItemAttributeDomain
import org.dhis2.tracker.search.model.TrackedEntitySearchItemResult
import org.dhis2.usescases.searchTrackEntity.SearchTeiModel
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock

fun givenASearchResultFromTheServer(
    teiUid: String,
    guid: String,
): SearchTeiModel {
    val searchResult: TrackedEntitySearchItemResult = mock { on { uid } doReturn teiUid }

    return SearchTeiModel().apply {
        tei = searchResult
        addToAllAttributes(
            "Biometrics",
            TrackedEntitySearchItemAttributeDomain(
                attribute = biometricAttributeId,
                displayName = "Biometrics",
                displayFormName = "Biometrics",
                value = guid,
                valueType = TrackerInputType.TEXT,
                displayInList = false,
                optionSet = null,
            ),
        )
    }
}
