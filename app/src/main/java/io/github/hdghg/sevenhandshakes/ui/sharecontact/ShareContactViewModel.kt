package io.github.hdghg.sevenhandshakes.ui.sharecontact

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.hdghg.sevenhandshakes.MyAppDestinationsArgs
import io.github.hdghg.sevenhandshakes.data.ContactRepository
import io.github.hdghg.sevenhandshakes.data.IdentityRepository
import io.github.hdghg.sevenhandshakes.data.SelectedIdentityRepository
import io.github.hdghg.sevenhandshakes.data.selectedIdentityOf
import io.github.hdghg.sevenhandshakes.data.share.ContactLink
import io.github.hdghg.sevenhandshakes.data.share.SharedContact
import io.github.hdghg.sevenhandshakes.data.source.contact.ContactRecord
import io.github.hdghg.sevenhandshakes.ui.newcontact.NO_CONTACT_ID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface ShareContactUiState {
    data object Loading : ShareContactUiState

    /** The contact asked for does not exist, or, for the selected identity, there is no identity. */
    data object NotFound : ShareContactUiState

    data class Ready(
        val contact: ContactRecord,
        /** True when the contact is one of the user's own identities. */
        val isOwn: Boolean,
        /** The [ContactLink] to show and send, or null when the contact cannot be put in one. */
        val link: String?,
    ) : ShareContactUiState
}

/**
 * Shares one contact: the one with the screen's optional contact id argument, or without it,
 * the selected identity's own contact, so others can add the user and send them stars.
 */
class ShareContactViewModel(
    contactRepository: ContactRepository,
    identityRepository: IdentityRepository,
    selectedIdentityRepository: SelectedIdentityRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val contactId: Int? =
        savedStateHandle.get<Int>(MyAppDestinationsArgs.CONTACT_ID_ARG)?.takeIf { it != NO_CONTACT_ID }

    private val identities = identityRepository.getIdentitiesStream()

    private val contact: Flow<ContactRecord?> =
        if (contactId != null) {
            contactRepository.getContactStream(contactId)
        } else {
            combine(identities, selectedIdentityRepository.getSelectedIdentityIdStream()) { all, selectedId ->
                selectedIdentityOf(all, selectedId)?.contact
            }
        }

    val uiState: StateFlow<ShareContactUiState> =
        combine(contact, identities.map { all -> all.map { it.identity.contactId }.toSet() }) { contact, ownIds ->
            if (contact == null) {
                ShareContactUiState.NotFound
            } else {
                ShareContactUiState.Ready(
                    contact = contact,
                    isOwn = contact.id in ownIds,
                    link = ContactLink.encode(
                        SharedContact(publicKey = contact.publicKey, name = contact.name, email = contact.email),
                    ),
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ShareContactUiState.Loading,
        )
}
