package kz.qarjyflow.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kz.qarjyflow.R
import kz.qarjyflow.domain.model.AppError
import kz.qarjyflow.ui.theme.QarjyTheme

/** Планшетте мазмұн тым созылып кетпеуі үшін ені 600dp-мен шектеледі. */
fun Modifier.contentWidth(): Modifier = this.fillMaxWidth().widthIn(max = 600.dp)

/** Жүктеу күйі: экран ортасында индикатор. */
@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyMedium)
    }
}

/** Қате күйі: иконка, хабарлама және «Қайталау» батырмасы. */
@Composable
fun ErrorView(error: AppError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MessageView(
        icon = Icons.Default.CloudOff,
        title = stringResource(error.messageRes()),
        modifier = modifier,
        action = {
            Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
        }
    )
}

/** Бос тізім күйі. */
@Composable
fun EmptyView(title: String, text: String? = null, modifier: Modifier = Modifier) {
    MessageView(icon = Icons.Default.Inbox, title = title, text = text, modifier = modifier)
}

@Composable
private fun MessageView(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    text: String? = null,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        if (text != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (action != null) {
            Spacer(Modifier.height(20.dp))
            action()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorViewPreview() {
    QarjyTheme { ErrorView(AppError.NO_INTERNET, onRetry = {}) }
}

@Preview(showBackground = true)
@Composable
private fun EmptyViewPreview() {
    QarjyTheme { EmptyView("Әзірге операция жоқ", "«+» батырмасымен қосыңыз") }
}
