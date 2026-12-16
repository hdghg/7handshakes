package io.github.hdghg.sevenhandshakes.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.hdghg.sevenhandshakes.MainTheme
import io.github.hdghg.sevenhandshakes.R
import io.github.hdghg.sevenhandshakes.ui.GoldStar
import io.github.hdghg.sevenhandshakes.ui.GoldStarColor
import io.github.hdghg.sevenhandshakes.ui.HomeTopAppBar
import io.github.hdghg.sevenhandshakes.ui.meLabel
import org.koin.compose.viewmodel.koinViewModel

/** The app's first screen: the stars the selected identity received and gave, and ways to ask for or give more. */
@Composable
fun HomeScreen(
    openIdentities: () -> Unit,
    askForStars: () -> Unit,
    giveStars: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        uiState = uiState,
        openIdentities = openIdentities,
        askForStars = askForStars,
        giveStars = giveStars,
        modifier = modifier,
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    openIdentities: () -> Unit,
    askForStars: () -> Unit,
    giveStars: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { HomeTopAppBar() },
    ) { paddingValues ->
        // Scrolls so the buttons stay reachable on short screens, under the picture.
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            HeaderPicture()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(id = R.dimen.horizontal_margin)),
            ) {
                when (uiState) {
                    HomeUiState.Loading -> CircularProgressIndicator()
                    HomeUiState.NoIdentity -> NoIdentity(openIdentities)
                    is HomeUiState.Balance -> StarBalance(uiState, askForStars, giveStars)
                }
            }
        }
    }
}

/**
 * The app's picture, as on its store page: the ring of seven handshakes in a wider network.
 * Fills the screen's width and keeps its proportions.
 */
@Composable
private fun HeaderPicture(modifier: Modifier = Modifier) {
    val picture = painterResource(id = R.drawable.drawer_header)
    Image(
        painter = picture,
        contentDescription = null, // decorative; the title bar names the screen
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(picture.intrinsicSize.width / picture.intrinsicSize.height),
    )
}

@Composable
private fun NoIdentity(openIdentities: () -> Unit) {
    Text(
        text = stringResource(id = R.string.home_no_identity),
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(24.dp))
    Button(onClick = openIdentities) {
        Text(text = stringResource(id = R.string.home_open_identities), textAlign = TextAlign.Center)
    }
}

@Composable
private fun StarBalance(balance: HomeUiState.Balance, askForStars: () -> Unit, giveStars: () -> Unit) {
    Text(
        text = meLabel(balance.identityName),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(16.dp))
    // The difference is shown without a sign and in the same gold either way:
    // giving more than receiving is a good thing, not a debt.
    Row(verticalAlignment = Alignment.CenterVertically) {
        GoldStar(modifier = Modifier.size(56.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = balance.difference.toString(),
            style = MaterialTheme.typography.displayLarge,
            color = GoldStarColor,
        )
    }
    Text(
        text = stringResource(
            id = when {
                balance.receivedMore -> R.string.home_more_received
                balance.givenMore -> R.string.home_more_given
                else -> R.string.summary_rating_balanced
            },
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    if (balance.givenMore) {
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(id = R.string.home_thanks_generous),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
    }
    Spacer(Modifier.height(24.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
        StarTotal(
            label = stringResource(id = R.string.summary_rating_received),
            stars = balance.received,
            modifier = Modifier.weight(1f),
        )
        StarTotal(
            label = stringResource(id = R.string.summary_rating_given),
            stars = balance.given,
            modifier = Modifier.weight(1f),
        )
    }
    Spacer(Modifier.height(32.dp))
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedButton(onClick = askForStars, modifier = Modifier.weight(1f)) {
            Text(text = stringResource(id = R.string.home_ask_for_stars), textAlign = TextAlign.Center)
        }
        Button(onClick = giveStars, modifier = Modifier.weight(1f)) {
            Text(text = stringResource(id = R.string.home_give_stars), textAlign = TextAlign.Center)
        }
    }
}

/** One of the two totals under the difference: a small gold star, the number of [stars], and [label] below. */
@Composable
private fun StarTotal(label: String, stars: Int, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GoldStar(modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(4.dp))
            Text(text = stars.toString(), style = MaterialTheme.typography.titleLarge)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
private fun HomeBalancePreview() {
    MainTheme {
        Surface {
            HomeContent(
                uiState = HomeUiState.Balance(identityName = "Alice", received = 12, given = 15),
                openIdentities = {},
                askForStars = {},
                giveStars = {},
            )
        }
    }
}

@Preview
@Composable
private fun HomeNoIdentityPreview() {
    MainTheme {
        Surface {
            HomeContent(
                uiState = HomeUiState.NoIdentity,
                openIdentities = {},
                askForStars = {},
                giveStars = {},
            )
        }
    }
}
