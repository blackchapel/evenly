package vip.blackchapel.evenly.ui.auth

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vip.blackchapel.evenly.R
import vip.blackchapel.evenly.domain.auth.SignInFailure

/** The welcome screen from the approved mockup. The card's figures are an illustration. */
@Composable
fun SignInScreen(state: SignInUiState, onContinue: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.safeDrawingPadding()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                PreviewCard()
                Text(
                    stringResource(R.string.sign_in_title),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 24.dp, bottom = 10.dp),
                )
                Text(
                    stringResource(R.string.sign_in_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onContinue,
                    enabled = !state.busy,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp).heightIn(min = 52.dp),
                ) {
                    if (state.busy) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(R.string.sign_in_google), fontWeight = FontWeight.Bold)
                    }
                }
                state.failure?.let {
                    Text(
                        stringResource(it.message),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewCard() {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(stringResource(R.string.preview_label), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.preview_amount),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 14.dp).height(10.dp).clip(RoundedCornerShape(9.dp)),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(Modifier.weight(0.68f).fillMaxHeight().background(MaterialTheme.colorScheme.tertiaryContainer))
                Box(
                    Modifier.weight(0.32f).fillMaxHeight()
                        .background(Color.White.copy(alpha = 0.55f)),
                )
            }
            Text(
                stringResource(R.string.preview_legend),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 12.dp).align(Alignment.Start),
            )
        }
    }
}

@get:StringRes
private val SignInFailure.message: Int
    get() = when (this) {
        SignInFailure.NO_ACCOUNT -> R.string.error_no_account
        SignInFailure.NOT_ALLOWED -> R.string.error_not_allowed
        SignInFailure.OFFLINE -> R.string.error_offline
        SignInFailure.NOT_CONFIGURED -> R.string.error_not_configured
        SignInFailure.CANCELLED, SignInFailure.UNKNOWN -> R.string.error_unknown
    }
