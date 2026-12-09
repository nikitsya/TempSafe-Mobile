package com.example.tempsafemobile.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.tempsafemobile.R
import com.example.tempsafemobile.ui.BackButton

private const val LOGO_URL =
    "https://raw.githubusercontent.com/nikitsya/TempSafe/master/frontend/static/css/tempsafe-logo.png"

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AboutViewModel = viewModel()
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BackButton(onClick = onBack)
            Text(
                stringResource(R.string.about_title),
                style = MaterialTheme.typography.headlineMedium
            )
            AsyncImage(
                model = LOGO_URL,
                contentDescription = stringResource(R.string.about_logo_description),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentScale = ContentScale.Fit,
                placeholder = painterResource(R.drawable.ic_demo_container),
                error = painterResource(R.drawable.ic_demo_container)
            )
            when (val state = viewModel.state) {
                AboutState.Loading -> {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.about_loading))
                }

                is AboutState.Success -> {
                    Text(state.project.name, style = MaterialTheme.typography.titleLarge)
                    Text(state.project.description ?: stringResource(R.string.about_no_description))
                    Text(
                        stringResource(R.string.about_source),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                AboutState.Error -> {
                    Text(stringResource(R.string.about_error))
                    Button(onClick = viewModel::loadProject) { Text(stringResource(R.string.about_retry)) }
                }
            }
        }
    }
}
