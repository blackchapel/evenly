package vip.blackchapel.evenly.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.graphics.vector.ImageVector
import vip.blackchapel.evenly.R

/** The bottom tabs. Adding a tab means adding an entry here. */
enum class TopDestination(
    val route: String,
    @StringRes val label: Int,
    @StringRes val emptyText: Int,
    val icon: ImageVector,
) {
    HOME("home", R.string.tab_home, R.string.empty_home, Icons.Outlined.Home),
    ACTIVITY("activity", R.string.tab_activity, R.string.empty_activity, Icons.AutoMirrored.Outlined.ReceiptLong),
    SHARED("shared", R.string.tab_shared, R.string.empty_shared, Icons.Outlined.Group),
    INSIGHTS("insights", R.string.tab_insights, R.string.empty_insights, Icons.Outlined.BarChart),
    BILLS("bills", R.string.tab_bills, R.string.empty_bills, Icons.Outlined.EventNote),
}
