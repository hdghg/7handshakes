package io.github.hdghg.sevenhandshakes.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import io.github.hdghg.sevenhandshakes.MyAppDestinations
import io.github.hdghg.sevenhandshakes.R

/** The app's top-level screens, one button each in the bottom bar, in this order. */
enum class AppTab(val route: String, @StringRes val label: Int, val icon: ImageVector) {
    Stars(MyAppDestinations.HOME_ROUTE, R.string.nav_stars, Icons.Filled.Star),
    Gratitudes(MyAppDestinations.FEED_ROUTE, R.string.nav_gratitudes, Icons.Filled.VolunteerActivism),
    Contacts(MyAppDestinations.CONTACTS_ROUTE, R.string.contacts_title, Icons.Filled.People),
    Other(MyAppDestinations.OTHER_ROUTE, R.string.nav_other, Icons.Filled.MoreHoriz),
    ;

    companion object {
        /** The tab whose screen has [route], or null for screens that are not a tab. */
        fun ofRoute(route: String?): AppTab? = entries.find { it.route == route }
    }
}

/** The bar of tab buttons at the bottom of the tab screens; [selected] is highlighted. */
@Composable
fun AppBottomBar(selected: AppTab?, onSelect: (AppTab) -> Unit, modifier: Modifier = Modifier) {
    NavigationBar(modifier = modifier) {
        AppTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(text = stringResource(id = tab.label), textAlign = TextAlign.Center) },
            )
        }
    }
}
