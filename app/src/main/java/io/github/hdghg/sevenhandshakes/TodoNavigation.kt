package io.github.hdghg.sevenhandshakes

import android.net.Uri
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import io.github.hdghg.sevenhandshakes.MyAppDestinationsArgs.CONTACT_ID_ARG
import io.github.hdghg.sevenhandshakes.MyAppDestinationsArgs.CONTACT_LINK_ARG
import io.github.hdghg.sevenhandshakes.MyAppDestinationsArgs.END_KEY_ARG
import io.github.hdghg.sevenhandshakes.MyAppDestinationsArgs.FILE_URI_ARG
import io.github.hdghg.sevenhandshakes.MyAppDestinationsArgs.REVIEW_ID_ARG
import io.github.hdghg.sevenhandshakes.MyAppDestinationsArgs.REVIEW_LINK_ARG
import io.github.hdghg.sevenhandshakes.MyAppDestinationsArgs.TASK_ID_ARG
import io.github.hdghg.sevenhandshakes.MyScreens.ADD_EDIT_TASK_SCREEN
import io.github.hdghg.sevenhandshakes.MyScreens.TASK_DETAIL_SCREEN
import io.github.hdghg.sevenhandshakes.ui.AppTab

/**
 * Screens used in [MyAppDestinations]
 */
private object MyScreens {
    const val HOME_SCREEN = "home"
    const val OTHER_SCREEN = "other"
    const val SHARE_CONTACT_SCREEN = "shareContact"
    const val FEED_SCREEN = "feed"
    const val TASK_DETAIL_SCREEN = "task"
    const val ADD_EDIT_TASK_SCREEN = "addEditTask"
    const val ADD_GRATITUDE_SCREEN = "addGratitude"
    const val CONTACTS_SCREEN = "contacts"
    const val ADD_EDIT_CONTACT_SCREEN = "addEditContact"
    const val CONTACT_DETAIL_SCREEN = "contact"
    const val REVIEW_DETAIL_SCREEN = "review"
    const val REVIEW_LINK_SCREEN = "reviewLink"
    const val CONTACT_LINK_SCREEN = "contactLink"
    const val IDENTITIES_SCREEN = "identities"
    const val ADD_EDIT_IDENTITY_SCREEN = "addEditIdentity"
    const val EXPORT_SCREEN = "export"
    const val IMPORT_SCREEN = "import"
    const val IMPORT_SELECTION_SCREEN = "importSelection"
    const val GRAPH_INSPECTION_SCREEN = "graphInspection"
    const val REVIEW_REQUEST_SCREEN = "reviewRequest"
}

/**
 * Arguments used in [MyAppDestinations] routes
 */
object MyAppDestinationsArgs {
    const val TASK_ID_ARG = "taskId"
    const val CONTACT_ID_ARG = "contactId"

    /** Id of a review in the review table. */
    const val REVIEW_ID_ARG = "reviewId"

    /** A review link another app asked to open; see ReviewLink. */
    const val REVIEW_LINK_ARG = "link"

    /** A contact link another app asked to open; see ContactLink. */
    const val CONTACT_LINK_ARG = "contactLink"

    /** Public key of the contact the connection inspector opens with at the ends of the paths. */
    const val END_KEY_ARG = "endKey"

    /** Content uri of the file picked for import. */
    const val FILE_URI_ARG = "fileUri"
}

/**
 * Destinations used in the [MainActivity]
 */
object MyAppDestinations {
    const val HOME_ROUTE = MyScreens.HOME_SCREEN
    const val OTHER_ROUTE = MyScreens.OTHER_SCREEN

    /** Shares the contact with the optional [CONTACT_ID_ARG]; without it, the selected identity's own contact. */
    const val SHARE_CONTACT_ROUTE = "${MyScreens.SHARE_CONTACT_SCREEN}?$CONTACT_ID_ARG={$CONTACT_ID_ARG}"
    const val FEED_ROUTE = MyScreens.FEED_SCREEN
    const val ADD_GRATITUDE_ROUTE = MyScreens.ADD_GRATITUDE_SCREEN
    const val CONTACTS_ROUTE = MyScreens.CONTACTS_SCREEN

    /** Adds a contact, or edits the one with the optional [CONTACT_ID_ARG]. */
    const val ADD_EDIT_CONTACT_ROUTE = "${MyScreens.ADD_EDIT_CONTACT_SCREEN}?$CONTACT_ID_ARG={$CONTACT_ID_ARG}"
    const val CONTACT_DETAIL_ROUTE = "${MyScreens.CONTACT_DETAIL_SCREEN}/{$CONTACT_ID_ARG}"
    const val REVIEW_DETAIL_ROUTE = "${MyScreens.REVIEW_DETAIL_SCREEN}/{$REVIEW_ID_ARG}"
    const val REVIEW_LINK_ROUTE = "${MyScreens.REVIEW_LINK_SCREEN}?$REVIEW_LINK_ARG={$REVIEW_LINK_ARG}"
    const val CONTACT_LINK_ROUTE = "${MyScreens.CONTACT_LINK_SCREEN}?$CONTACT_LINK_ARG={$CONTACT_LINK_ARG}"
    const val IDENTITIES_ROUTE = MyScreens.IDENTITIES_SCREEN
    const val ADD_EDIT_IDENTITY_ROUTE = MyScreens.ADD_EDIT_IDENTITY_SCREEN
    const val EXPORT_ROUTE = MyScreens.EXPORT_SCREEN
    const val IMPORT_ROUTE = MyScreens.IMPORT_SCREEN
    const val REVIEW_REQUEST_ROUTE = MyScreens.REVIEW_REQUEST_SCREEN

    /** The connection inspector; opened from a contact, the optional [END_KEY_ARG] fills its ends. */
    const val GRAPH_INSPECTION_ROUTE = "${MyScreens.GRAPH_INSPECTION_SCREEN}?$END_KEY_ARG={$END_KEY_ARG}"
    const val IMPORT_SELECTION_ROUTE = "${MyScreens.IMPORT_SELECTION_SCREEN}?$FILE_URI_ARG={$FILE_URI_ARG}"
}

/**
 * Models the navigation actions in the app.
 */
class MyAppNavigationActions(private val navController: NavHostController) {
    /**
     * Shows the screen of [tab]. Each tab keeps its own back stack: the one left behind is saved
     * and the one of [tab] restored, and Back from any tab returns to the first one.
     */
    fun navigateToTab(tab: AppTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToIdentities() {
        navController.navigate(MyAppDestinations.IDENTITIES_ROUTE)
    }

    fun navigateToExport() {
        navController.navigate(MyAppDestinations.EXPORT_ROUTE)
    }

    fun navigateToImport() {
        navController.navigate(MyAppDestinations.IMPORT_ROUTE)
    }

    /** Opens the connection inspector with empty fields. */
    fun navigateToGraphInspection() {
        navController.navigate(MyScreens.GRAPH_INSPECTION_SCREEN)
    }

    /**
     * Opens the connection inspector on top of the current screen, so Back returns to it,
     * with the selected identity in the middle and the contact with [endKey] at the ends.
     */
    fun navigateToGraphInspection(endKey: String) {
        navController.navigate("${MyScreens.GRAPH_INSPECTION_SCREEN}?$END_KEY_ARG=${Uri.encode(endKey)}")
    }

    fun navigateToImportSelection(fileUri: Uri) {
        navController.navigate("${MyScreens.IMPORT_SELECTION_SCREEN}?$FILE_URI_ARG=${Uri.encode(fileUri.toString())}")
    }

    fun navigateToAddEditIdentity() {
        navController.navigate(MyAppDestinations.ADD_EDIT_IDENTITY_ROUTE)
    }

    fun navigateToAddContact() {
        navController.navigate(MyScreens.ADD_EDIT_CONTACT_SCREEN)
    }

    fun navigateToEditContact(contactId: Int) {
        navController.navigate("${MyScreens.ADD_EDIT_CONTACT_SCREEN}?$CONTACT_ID_ARG=$contactId")
    }

    fun navigateToContactDetail(contactId: Int) {
        navController.navigate("${MyScreens.CONTACT_DETAIL_SCREEN}/$contactId")
    }

    fun navigateToReviewDetail(reviewId: Int) {
        navController.navigate("${MyScreens.REVIEW_DETAIL_SCREEN}/$reviewId")
    }

    fun navigateToReviewLink(link: String) {
        navController.navigate("${MyScreens.REVIEW_LINK_SCREEN}?$REVIEW_LINK_ARG=${Uri.encode(link)}")
    }

    /** Shows the review a link held in place of the link's own screen, so Back does not return to that. */
    fun navigateFromReviewLinkToDetail(reviewId: Int) {
        navController.navigate("${MyScreens.REVIEW_DETAIL_SCREEN}/$reviewId") {
            popUpTo(MyAppDestinations.REVIEW_LINK_ROUTE) { inclusive = true }
        }
    }

    fun navigateToContactLink(link: String) {
        navController.navigate("${MyScreens.CONTACT_LINK_SCREEN}?$CONTACT_LINK_ARG=${Uri.encode(link)}")
    }

    /** Shows the contact a link held in place of the link's own screen, so Back does not return to that. */
    fun navigateFromContactLinkToDetail(contactId: Int) {
        navController.navigate("${MyScreens.CONTACT_DETAIL_SCREEN}/$contactId") {
            popUpTo(MyAppDestinations.CONTACT_LINK_ROUTE) { inclusive = true }
        }
    }

    /**
     * Returns to the Stars screen, closing every screen above it without saving them,
     * so the tabs they were in start from their own screen next time.
     */
    fun navigateToHome() {
        if (!navController.popBackStack(MyAppDestinations.HOME_ROUTE, inclusive = false)) {
            // Not on the back stack, which cannot happen while it is the start screen; open it anyway.
            navController.navigate(MyAppDestinations.HOME_ROUTE) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            }
        }
    }

    fun navigateToTaskDetail(taskId: String) {
        navController.navigate("$TASK_DETAIL_SCREEN/$taskId")
    }

    fun navigateToAddEditTask(title: Int, taskId: String?) {
        navController.navigate(
            "$ADD_EDIT_TASK_SCREEN/$title".let {
                if (taskId != null) "$it?$TASK_ID_ARG=$taskId" else it
            },
        )
    }

    /** Opens the share screen for the contact with [contactId], or for the selected identity when it is null. */
    fun navigateToShareContact(contactId: Int? = null) {
        navController.navigate(
            if (contactId == null) {
                MyScreens.SHARE_CONTACT_SCREEN
            } else {
                "${MyScreens.SHARE_CONTACT_SCREEN}?$CONTACT_ID_ARG=$contactId"
            },
        )
    }

    fun navigateToReviewRequest() {
        navController.navigate(MyAppDestinations.REVIEW_REQUEST_ROUTE)
    }

    fun navigateToAddGratitude() {
        navController.navigate(
            MyScreens.ADD_GRATITUDE_SCREEN,
        )
    }
}
