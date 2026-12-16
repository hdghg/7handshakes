package io.github.hdghg.sevenhandshakes.ui.other

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.hdghg.sevenhandshakes.MainTheme
import io.github.hdghg.sevenhandshakes.R
import io.github.hdghg.sevenhandshakes.ui.OtherTopAppBar

/** The "Other" tab: a list of the less used screens, each opened on top of this one. */
@Composable
fun OtherScreen(
    openIdentities: () -> Unit,
    openGraphInspection: () -> Unit,
    openExport: () -> Unit,
    openImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { OtherTopAppBar() },
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            OtherItem(Icons.Filled.AccountCircle, R.string.identities_title, openIdentities)
            OtherItem(Icons.Filled.Hub, R.string.graph_inspection_title, openGraphInspection)
            OtherItem(Icons.Filled.FileUpload, R.string.export_title, openExport)
            OtherItem(Icons.Filled.FileDownload, R.string.import_title, openImport)
        }
    }
}

@Composable
private fun OtherItem(icon: ImageVector, @StringRes label: Int, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(text = stringResource(id = label)) },
        leadingContent = { Icon(icon, contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Preview
@Composable
private fun OtherScreenPreview() {
    MainTheme {
        Surface {
            OtherScreen(openIdentities = {}, openGraphInspection = {}, openExport = {}, openImport = {})
        }
    }
}
