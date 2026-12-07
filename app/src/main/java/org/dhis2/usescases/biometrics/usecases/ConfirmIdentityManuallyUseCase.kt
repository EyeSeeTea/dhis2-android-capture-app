package org.dhis2.usescases.biometrics.usecases

import org.dhis2.data.biometrics.biometricsClient.models.SimprintsIdentifiedItem
import org.dhis2.mobile.commons.biometrics.biometricAttributeId
import org.dhis2.usescases.searchTrackEntity.SearchRepository
import org.dhis2.usescases.searchTrackEntity.SearchTeiModel

/**
 * Confirms the search result chosen by the user. A credential only match is not saved on the TEI.
 * The GUID comes from the search result, because the TEI may not be on the device.
 */
class ConfirmIdentityManuallyUseCase(
    private val repository: SearchRepository,
) {
    operator fun invoke(
        item: SearchTeiModel,
        simprintsItems: List<SimprintsIdentifiedItem>,
    ): String {
        val guid = item.biometricsGuid() ?: ""
        val isCredentialOnlyMatch =
            simprintsItems.find { it.guid == guid }?.isCredentialOnlyMatch ?: false

        if (!isCredentialOnlyMatch) {
            repository.updateAttributeValue(item.tei.uid, biometricAttributeId, guid)
        }

        return guid
    }
}
