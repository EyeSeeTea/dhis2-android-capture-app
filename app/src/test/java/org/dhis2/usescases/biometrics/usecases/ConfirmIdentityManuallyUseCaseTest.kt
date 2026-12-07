package org.dhis2.usescases.biometrics.usecases

import org.dhis2.data.biometrics.biometricsClient.models.SimprintsIdentifiedItem
import org.dhis2.mobile.commons.biometrics.biometricAttributeId
import org.dhis2.usescases.searchTrackEntity.SearchRepository
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

class ConfirmIdentityManuallyUseCaseTest {
    private val repository: SearchRepository = mock()

    private val confirmIdentity = ConfirmIdentityManuallyUseCase(repository)
    private val item = givenASearchResultFromTheServer("teiUid", "guid")

    @Test
    fun `Should return the GUID of the search result`() {
        val guid = confirmIdentity(item, listOf(givenABiometricMatch()))

        assertEquals("guid", guid)
    }

    @Test
    fun `Should save the GUID on a biometric match`() {
        confirmIdentity(item, listOf(givenABiometricMatch()))

        verify(repository).updateAttributeValue("teiUid", biometricAttributeId, "guid")
    }

    @Test
    fun `Should not save the GUID on a credential only match`() {
        confirmIdentity(item, listOf(givenACredentialOnlyMatch()))

        verify(repository, never()).updateAttributeValue(any(), any(), any())
    }

    @Test
    fun `Should save the GUID of a TEI without a Simprints match`() {
        confirmIdentity(item, emptyList())

        verify(repository).updateAttributeValue("teiUid", biometricAttributeId, "guid")
    }

    private fun givenABiometricMatch() = givenAMatch(isLinkedToCredential = false, isBiometricMatch = true)

    private fun givenACredentialOnlyMatch() = givenAMatch(isLinkedToCredential = true, isBiometricMatch = false)

    private fun givenAMatch(
        isLinkedToCredential: Boolean,
        isBiometricMatch: Boolean,
    ) = SimprintsIdentifiedItem(
        guid = "guid",
        confidence = 50f,
        isLinkedToCredential = isLinkedToCredential,
        isVerified = false,
        isBiometricMatch = isBiometricMatch,
    )
}
