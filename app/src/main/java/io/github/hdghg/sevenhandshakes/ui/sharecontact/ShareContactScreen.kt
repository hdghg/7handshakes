package io.github.hdghg.sevenhandshakes.ui.sharecontact

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.hdghg.sevenhandshakes.MainTheme
import io.github.hdghg.sevenhandshakes.R
import io.github.hdghg.sevenhandshakes.data.source.contact.ContactRecord
import io.github.hdghg.sevenhandshakes.ui.BackTopAppBar
import io.github.hdghg.sevenhandshakes.ui.QrCode
import io.github.hdghg.sevenhandshakes.ui.contactLabel
import io.github.hdghg.sevenhandshakes.ui.copyLinkAsRichText
import io.github.hdghg.sevenhandshakes.ui.shareAsFile
import io.github.hdghg.sevenhandshakes.ui.shareLinkAsText
import org.koin.compose.viewmodel.koinViewModel

/**
 * Shares a contact: its link as a QR code to scan, with its name and email written below so whoever
 * scans it can check they got the right one, and the other ways to send the link.
 */
@Composable
fun ShareContactScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShareContactViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val ready = uiState as? ShareContactUiState.Ready
    // What a link sent as formatted text reads: the contact as it is shown everywhere.
    val label = ready?.let { contactLabel(it.contact) }.orEmpty()
    ShareContactContent(
        uiState = uiState,
        onBack = onBack,
        shareAsLink = { ready?.link?.let { shareLinkAsText(context, it) } },
        copyAsRichText = { ready?.link?.let { copyLinkAsRichText(context, it, label) } },
        shareAsFile = ::shareAsFile,
        modifier = modifier,
    )
}

@Composable
private fun ShareContactContent(
    uiState: ShareContactUiState,
    onBack: () -> Unit,
    shareAsLink: () -> Unit,
    copyAsRichText: () -> Unit,
    shareAsFile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val margin = dimensionResource(id = R.dimen.horizontal_margin)
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { BackTopAppBar(title = stringResource(id = R.string.contact_share), onBack = onBack) },
    ) { paddingValues ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = margin),
        ) {
            when (uiState) {
                ShareContactUiState.Loading -> CircularProgressIndicator()
                ShareContactUiState.NotFound -> Message(stringResource(id = R.string.contact_not_found))
                is ShareContactUiState.Ready -> if (uiState.link == null) {
                    ContactDetails(uiState.contact)
                    Spacer(Modifier.height(16.dp))
                    Message(stringResource(id = R.string.share_contact_cannot))
                } else {
                    ShareReady(uiState, uiState.link, shareAsLink, copyAsRichText, shareAsFile)
                }
            }
        }
    }
}

@Composable
private fun ShareReady(
    state: ShareContactUiState.Ready,
    link: String,
    shareAsLink: () -> Unit,
    copyAsRichText: () -> Unit,
    shareAsFile: () -> Unit,
) {
    val margin = dimensionResource(id = R.dimen.horizontal_margin)
    Message(
        stringResource(id = if (state.isOwn) R.string.share_contact_hint_own else R.string.share_contact_hint),
    )
    Spacer(Modifier.height(16.dp))
    QrCode(
        content = link,
        contentDescription = stringResource(id = R.string.contact_qr_description),
        modifier = Modifier
            .padding(horizontal = margin)
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
    )
    Spacer(Modifier.height(16.dp))
    ContactDetails(state.contact)
    Spacer(Modifier.height(24.dp))
    HorizontalDivider()
    Text(
        text = stringResource(id = R.string.share_contact_other_ways),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = margin, vertical = margin / 2),
    )
    ShareOption(Icons.Filled.Link, R.string.share_as_link, shareAsLink)
    ShareOption(Icons.Filled.ContentCopy, R.string.copy_as_rich_text, copyAsRichText)
    ShareOption(Icons.AutoMirrored.Filled.InsertDriveFile, R.string.share_as_file, shareAsFile)
}

/** The name and email the link holds, written out so whoever scans the code can check them. */
@Composable
private fun ContactDetails(contact: ContactRecord) {
    val name = contact.name?.takeIf { it.isNotBlank() }
    val email = contact.email?.takeIf { it.isNotBlank() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(horizontal = dimensionResource(id = R.dimen.horizontal_margin)),
    ) {
        if (name == null && email == null) {
            Text(text = stringResource(id = R.string.contact_unknown), style = MaterialTheme.typography.titleLarge)
        }
        if (name != null) {
            Text(text = name, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        }
        if (email != null) {
            Text(
                text = email,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = dimensionResource(id = R.dimen.horizontal_margin)),
    )
}

@Composable
private fun ShareOption(icon: ImageVector, @StringRes label: Int, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(text = stringResource(id = label)) },
        leadingContent = { Icon(icon, contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Preview
@Composable
private fun ShareContactScreenPreview() {
    MainTheme {
        Surface {
            ShareContactContent(
                uiState = ShareContactUiState.Ready(
                    contact = ContactRecord(
                        id = 1,
                        publicKey = "MCowBQYDK2VwAyEAabcdefghijklmnopqrstuvwxyz0123456789ABCD",
                        name = "Alice",
                        isFavorite = false,
                        isIgnored = false,
                        email = "alice@example.com",
                    ),
                    isOwn = true,
                    link = "hs7://contact/AQ",
                ),
                onBack = {},
                shareAsLink = {},
                copyAsRichText = {},
                shareAsFile = {},
            )
        }
    }
}
