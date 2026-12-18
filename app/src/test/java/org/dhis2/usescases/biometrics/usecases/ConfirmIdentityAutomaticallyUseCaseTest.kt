package org.dhis2.usescases.biometrics.usecases

import org.dhis2.mobile.commons.biometrics.biometricAttributeId
import org.dhis2.usescases.searchTrackEntity.SearchRepository
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class ConfirmIdentityAutomaticallyUseCaseTest {
    private val repository: SearchRepository = mock()

    private val confirmIdentity = ConfirmIdentityAutomaticallyUseCase(repository)

    @Test
    fun `Should return the GUID of the search result`() {
        val item = givenASearchResultFromTheServer("teiUid", "guid")

        val guid = confirmIdentity(item)

        assertEquals("guid", guid)
    }

    @Test
    fun `Should save the GUID on the TEI`() {
        val item = givenASearchResultFromTheServer("teiUid", "guid")

        confirmIdentity(item)

        verify(repository).updateAttributeValue("teiUid", biometricAttributeId, "guid")
    }
}
