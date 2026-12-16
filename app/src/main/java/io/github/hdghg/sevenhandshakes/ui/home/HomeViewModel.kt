package io.github.hdghg.sevenhandshakes.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.hdghg.sevenhandshakes.data.IdentityRepository
import io.github.hdghg.sevenhandshakes.data.ReviewRepository
import io.github.hdghg.sevenhandshakes.data.SelectedIdentityRepository
import io.github.hdghg.sevenhandshakes.data.selectedIdentityOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlin.math.abs

sealed interface HomeUiState {
    data object Loading : HomeUiState

    /** There is no identity yet, so there is nobody to hold stars. */
    data object NoIdentity : HomeUiState

    /**
     * The selected identity, named [identityName] (null when its contact has no name),
     * [received] and [given] these many stars in all its reviews.
     */
    data class Balance(val identityName: String?, val received: Int, val given: Int) : HomeUiState {
        /** How far received and given are apart; never negative, [receivedMore] and [givenMore] say which way. */
        val difference: Int get() = abs(received - given)

        val receivedMore: Boolean get() = received > given

        val givenMore: Boolean get() = given > received
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    reviewRepository: ReviewRepository,
    identityRepository: IdentityRepository,
    selectedIdentityRepository: SelectedIdentityRepository,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> =
        combine(
            identityRepository.getIdentitiesStream(),
            selectedIdentityRepository.getSelectedIdentityIdStream(),
        ) { identities, selectedId -> selectedIdentityOf(identities, selectedId) }
            .flatMapLatest { selected ->
                if (selected == null) {
                    flowOf(HomeUiState.NoIdentity)
                } else {
                    reviewRepository.getStarTotalsStream(selected.identity.contactId).map { totals ->
                        HomeUiState.Balance(
                            identityName = selected.contact.displayName,
                            received = totals.received,
                            given = totals.given,
                        )
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HomeUiState.Loading,
            )
}
