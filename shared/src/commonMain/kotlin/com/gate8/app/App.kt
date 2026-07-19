package com.gate8.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import com.gate8.app.network.Gate8ApiClient
import com.gate8.app.ui.MainViewModel
import com.gate8.app.ui.UiState
import androidx.compose.runtime.LaunchedEffect
import gate8mobile.shared.generated.resources.Res
import gate8mobile.shared.generated.resources.compose_multiplatform
import com.gate8.app.ui.LlmScreen
import com.gate8.app.ui.TtsScreen


@Composable
@OptIn(ExperimentalMaterial3Api::class)
@Preview
fun App() {
    val apiClient = remember { Gate8ApiClient() }
    val viewModel = remember { MainViewModel(apiClient) }
    val state by viewModel.uiState.collectAsState()

    // DIAGNOSTIC LOG: This will print every single time the UI tries to redraw itself
    println("GATE8 UI TRACKER: Current composition state is -> $state")

    // Safely trigger the network fetch ONLY after the UI is ready and listening
    LaunchedEffect(Unit) {
        viewModel.loadModels()
    }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Gate8 AI Hub") },
                    actions = {
                        IconButton(onClick = { viewModel.loadModels() }) {
                            Icon(Icons.Default.Build, contentDescription = "Refresh models")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                when (val currentState = state) {
                    is UiState.Loading -> {
                        CircularProgressIndicator()
                    }
                    is UiState.Success -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(currentState.models) { model ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Text(
                                            text = model.id,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "Owned by: ${model.owned_by ?: "unknown"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is UiState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = currentState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = { viewModel.loadModels() }) {
                                Text("Retry Connection")
                            }
                        }
                    }
                }
            }
        }
    }
}