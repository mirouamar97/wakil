package app.wakil.agent.ui.jobs

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import app.wakil.agent.R

@Composable
fun JobsScreen(viewModel: JobsViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.jobs_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        item {
            Button(onClick = viewModel::refresh) {
                Text(text = stringResource(R.string.jobs_refresh))
            }
        }

        if (state.isLoading) {
            item { CircularProgressIndicator() }
        }

        state.error?.let { message ->
            item {
                Text(
                    text = stringResource(R.string.jobs_error, message),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        items(state.offers) { offer ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = offer.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                    )
                    Text(
                        text = stringResource(R.string.jobs_metadata, offer.source, offer.score),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = offer.text,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 4,
                    )
                    Button(onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, offer.url.toUri())
                        context.startActivity(intent)
                    }) {
                        Text(text = stringResource(R.string.jobs_open))
                    }
                }
            }
        }
    }
}
