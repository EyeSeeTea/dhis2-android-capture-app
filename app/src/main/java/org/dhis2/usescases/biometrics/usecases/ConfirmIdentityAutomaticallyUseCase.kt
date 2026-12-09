package org.dhis2.usescases.biometrics.usecases

import org.dhis2.mobile.commons.biometrics.biometricAttributeId
import org.dhis2.usescases.searchTrackEntity.SearchRepository
import org.dhis2.usescases.searchTrackEntity.SearchTeiModel

/**
 * Confirms, without asking the user, the only search result that Simprints ID has verified.
 * The GUID comes from the search result, because the TEI may not be on the device.
 */
class ConfirmIdentityAutomaticallyUseCase(
    private val repository: SearchRepository,
) {
    operator fun invoke(item: SearchTeiModel): String {
        val guid = item.biometricsGuid() ?: ""
        repository.updateAttributeValue(item.tei.uid, biometricAttributeId, guid)

        return guid
    }
}
