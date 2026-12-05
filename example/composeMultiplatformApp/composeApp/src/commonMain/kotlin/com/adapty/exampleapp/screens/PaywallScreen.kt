package com.adapty.exampleapp.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adapty.exampleapp.AppUiEvent
import com.adapty.exampleapp.AppUiState
import com.adapty.exampleapp.AppViewModel
import com.adapty.exampleapp.Constants
import com.adapty.exampleapp.Platform
import com.adapty.exampleapp.components.ListActionTile
import com.adapty.exampleapp.components.ListSection
import com.adapty.exampleapp.components.ListTextTile
import com.adapty.exampleapp.getPlatform
import com.adapty.kmp.models.AdaptyUIIOSPresentationStyle


@Composable
fun PaywallsScreen(modifier: Modifier, viewModel: AppViewModel = viewModel()) {
    var showDialog by remember { mutableStateOf(false) }
    var currentPaywallId by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        PaywallsListScreen(
            modifier = Modifier.weight(1f),
            uiState = uiState,
            onUiEvent = viewModel::onUiEvent
        )

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Add and save Paywall") },
                text = {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = currentPaywallId,
                            onValueChange = { currentPaywallId = it },
                            placeholder = { Text("Enter Placement Id") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (currentPaywallId.isNotBlank()) {
                            viewModel.onUiEvent(AppUiEvent.OnNewPaywallIdAdded(currentPaywallId))
                        }
                        showDialog = false
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        Button(
            onClick = { showDialog = true }, modifier =
                Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        ) {
            Text("Add Paywall")
        }
    }
}


@Composable
private fun PaywallsListScreen(
    modifier: Modifier = Modifier,
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit
) {
    LazyColumn(modifier = modifier) {

        item {
            ListSection(headerText = "Controls") {
                ListActionTile(
                    title = "Flow actions",
                    subtitle = uiState.flowActionMode.title,
                    onClick = { onUiEvent(AppUiEvent.OnClickCycleFlowActionMode) }
                )
                ListActionTile(
                    title = "Custom tags",
                    subtitle = uiState.flowTagsPreset.title,
                    onClick = { onUiEvent(AppUiEvent.OnClickCycleFlowTags) }
                )
                ListActionTile(
                    title = "Custom timers",
                    subtitle = uiState.flowTimersPreset.title,
                    onClick = { onUiEvent(AppUiEvent.OnClickCycleFlowTimers) }
                )
                ListActionTile(
                    title = "Custom assets",
                    subtitle = uiState.flowAssetsPreset.title,
                    onClick = { onUiEvent(AppUiEvent.OnClickCycleFlowAssets) }
                )
                ListActionTile(
                    title = "Load timeout",
                    subtitle = uiState.flowLoadTimeout?.toString() ?: "Default (5s)",
                    onClick = { onUiEvent(AppUiEvent.OnClickCycleFlowLoadTimeout) }
                )
                ListActionTile(
                    title = "View locale",
                    subtitle = uiState.customPaywallLocale.ifBlank { "none" },
                    onClick = { onUiEvent(AppUiEvent.OnClickCycleFlowLocale) }
                )
                ListActionTile(
                    title = "Add example_ab_test",
                    onClick = { onUiEvent(AppUiEvent.OnNewPaywallIdAdded(Constants.EXAMPLE_PAYWALL_ID)) }
                )
                ListActionTile(
                    title = "Add no_such_placement",
                    onClick = { onUiEvent(AppUiEvent.OnNewPaywallIdAdded("no_such_placement")) }
                )
                ListActionTile(
                    title = "Present last view",
                    isActive = uiState.lastFlowView != null,
                    onClick = { onUiEvent(AppUiEvent.OnClickPresentLastFlowView) }
                )
                ListActionTile(
                    title = "Destroy again",
                    isActive = uiState.lastFlowView != null,
                    onClick = { onUiEvent(AppUiEvent.OnClickDestroyLastFlowView) }
                )
            }
        }

        items(uiState.savedPaywallIds.toList()) { id ->
            val flow = uiState.savedPaywalls[id]

            ListSection(headerText = "Paywall Id: $id") {
                when {
                    flow == null -> {
                        ListTextTile(
                            title = "Status",
                            subtitle = "Error",
                            subtitleColor = Color.Red
                        )
                    }

                    else -> {
                        ListTextTile(
                            title = "Status",
                            subtitle = "OK",
                            subtitleColor = Color(0xFF32CD32)
                        )
                        ListTextTile(
                            title = "Variation Id",
                            subtitle = flow.variationId
                        )
                        ListTextTile(
                            title = "Variation Name",
                            subtitle = flow.variationName ?: "-"
                        )
                        ListTextTile(
                            title = "Has View",
                            subtitle = "true",
                            subtitleColor = Color(0xFF32CD32)
                        )

                        // Present Native View action
                        ListActionTile(
                            title = "Present Native View",
                            showProgress = uiState.isLoading,
                            onClick = {
                                onUiEvent(
                                    AppUiEvent.OnClickPresentPaywallNativeView(flow = flow)
                                )
                            }
                        )

                        ListActionTile(
                            title = "Present Full Screen",
                            onClick = {
                                onUiEvent(
                                    AppUiEvent.CreateAndPresentPaywallView(
                                        flow = flow,
                                        loadProducts = false,
                                        iosPresentationStyle = AdaptyUIIOSPresentationStyle.FULLSCREEN
                                    )
                                )
                            }
                        )
                        ListActionTile(
                            title = "Present (keep on close)",
                            onClick = { onUiEvent(AppUiEvent.OnClickPresentKeepAliveFlowView(flow = flow)) }
                        )
                        ListActionTile(
                            title = "Present kept view",
                            isActive = uiState.keptAliveFlowView != null,
                            onClick = { onUiEvent(AppUiEvent.OnClickPresentKeptFlowView) }
                        )
                        ListActionTile(
                            title = "Destroy kept view",
                            isActive = uiState.keptAliveFlowView != null,
                            onClick = { onUiEvent(AppUiEvent.OnClickDestroyKeptFlowView) }
                        )
                        ListActionTile(
                            title = "Load Products and Present (FullScreen)",
                            onClick = {
                                onUiEvent(
                                    AppUiEvent.CreateAndPresentPaywallView(
                                        flow = flow,
                                        loadProducts = true,
                                        iosPresentationStyle = AdaptyUIIOSPresentationStyle.FULLSCREEN
                                    )
                                )
                            }
                        )

                        if (getPlatform() == Platform.Ios) {
                            ListActionTile(
                                title = "Present Sheet",
                                onClick = {
                                    onUiEvent(
                                        AppUiEvent.CreateAndPresentPaywallView(
                                            flow = flow,
                                            loadProducts = false,
                                            iosPresentationStyle = AdaptyUIIOSPresentationStyle.PAGESHEET
                                        )
                                    )
                                }
                            )
                            ListActionTile(
                                title = "Load Products and Present (Sheet)",
                                onClick = {
                                    onUiEvent(
                                        AppUiEvent.CreateAndPresentPaywallView(
                                            flow = flow,
                                            loadProducts = true,
                                            iosPresentationStyle = AdaptyUIIOSPresentationStyle.PAGESHEET
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
