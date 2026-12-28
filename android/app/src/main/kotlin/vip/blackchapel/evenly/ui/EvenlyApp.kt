package vip.blackchapel.evenly.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import vip.blackchapel.evenly.R
import vip.blackchapel.evenly.domain.auth.Account
import vip.blackchapel.evenly.domain.auth.AuthState
import vip.blackchapel.evenly.ui.account.AccountScreen
import vip.blackchapel.evenly.ui.auth.AuthViewModel
import vip.blackchapel.evenly.ui.auth.SignInScreen
import vip.blackchapel.evenly.ui.navigation.TopDestination
import vip.blackchapel.evenly.ui.screens.PlaceholderScreen

private const val ACCOUNT_ROUTE = "account"

/** Nothing in the app is reachable until someone is signed in. */
@Composable
fun EvenlyApp(auth: AuthViewModel = hiltViewModel()) {
    val authState by auth.authState.collectAsStateWithLifecycle()
    val signInState by auth.signInState.collectAsStateWithLifecycle()

    when (val state = authState) {
        AuthState.Loading -> Surface(Modifier.fillMaxSize()) {
            Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
        AuthState.SignedOut -> SignInScreen(signInState, onContinue = auth::signIn)
        is AuthState.SignedIn -> MainTabs(state.account, onSignOut = auth::signOut)
    }
}

@Composable
private fun MainTabs(account: Account, onSignOut: () -> Unit) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                TopDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = entry?.destination?.hierarchy?.any { it.route == destination.route } == true,
                        onClick = {
                            // Each tab keeps its own back stack, so detail screens stay in their tab.
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(stringResource(destination.label)) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = TopDestination.HOME.route,
            modifier = Modifier.padding(padding),
        ) {
            TopDestination.entries.forEach { destination ->
                if (destination == TopDestination.HOME) {
                    // A graph of its own, so the account screen stays inside the Home tab.
                    navigation(startDestination = "${destination.route}/start", route = destination.route) {
                        composable("${destination.route}/start") {
                            PlaceholderScreen(destination) {
                                IconButton(onClick = { navController.navigate(ACCOUNT_ROUTE) }) {
                                    Icon(
                                        Icons.Outlined.AccountCircle,
                                        contentDescription = stringResource(R.string.account_title),
                                    )
                                }
                            }
                        }
                        composable(ACCOUNT_ROUTE) {
                            AccountScreen(account, onBack = { navController.popBackStack() }, onSignOut = onSignOut)
                        }
                    }
                } else {
                    composable(destination.route) { PlaceholderScreen(destination) }
                }
            }
        }
    }
}
