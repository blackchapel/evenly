package vip.blackchapel.evenly.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vip.blackchapel.evenly.ui.navigation.TopDestination

/** Stands in for a tab until its feature is built. */
@Composable
fun PlaceholderScreen(destination: TopDestination) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text(stringResource(destination.label), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(destination.emptyText),
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
