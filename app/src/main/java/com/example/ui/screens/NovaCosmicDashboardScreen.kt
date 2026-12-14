package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.ReceivableRecord
import com.example.ui.components.AddPaymentDialog
import com.example.ui.components.ProofPreviewPayload
import com.example.ui.components.ProofViewerDialog
import com.example.ui.components.ReceivableCard
import com.example.ui.components.RecordEditorSheet
import com.example.ui.components.SummaryHeroCard
import com.example.ui.theme.LocalCosmicColors
import com.example.ui.theme.NovaViolet
import com.example.ui.viewmodel.NovaCosmicViewModel
import com.example.ui.viewmodel.RecordFilter

@Composable
fun NovaCosmicDashboardScreen(
    viewModel: NovaCosmicViewModel,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val cosmicColors = LocalCosmicColors.current
    var editorProofPreview by remember { mutableStateOf<ProofPreviewPayload?>(null) }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openAddEditor() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.add_record),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                modifier = Modifier.testTag("add_record_fab")
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Brand Header
                item(key = "brand_header") {
                    NovaCosmicTopBar(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { viewModel.toggleTheme(isDarkTheme) }
                    )
                }

                // Top Summary Hero Section (মোট পাবো, মোট পেয়েছি, বাকি পাবো)
                item(key = "summary_hero") {
                    SummaryHeroCard(summary = state.summary)
                }

                // Dedicated "কার কার থেকে টাকা পাবো" Section Header
                item(key = "receivable_section_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.section_receivable_list_bn),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = stringResource(R.string.section_receivable_list_en),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (state.summary.dueCount > 0) {
                                    cosmicColors.dueContainer
                                } else {
                                    cosmicColors.paidContainer
                                }
                            ) {
                                Text(
                                    text = if (state.summary.dueCount > 0) {
                                        "${state.summary.dueCount}টি বাকি"
                                    } else {
                                        "সব পরিশোধিত"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (state.summary.dueCount > 0) {
                                        cosmicColors.dueAccent
                                    } else {
                                        cosmicColors.paidAccent
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // Search Bar (SQUAD NAME or TRANSACTION ID)
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.search_hint),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { viewModel.onSearchQueryChange("") },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("clear_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.cd_clear_search)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_input")
                        )

                        // Quick Filter Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = state.selectedFilter == RecordFilter.ALL,
                                onClick = { viewModel.onFilterSelected(RecordFilter.ALL) },
                                label = {
                                    Text("${stringResource(R.string.filter_all)} (${state.summary.totalCount})")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("filter_all_chip")
                            )

                            FilterChip(
                                selected = state.selectedFilter == RecordFilter.DUE_ONLY,
                                onClick = { viewModel.onFilterSelected(RecordFilter.DUE_ONLY) },
                                label = {
                                    Text("${stringResource(R.string.filter_due)} (${state.summary.dueCount})")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = cosmicColors.dueContainer,
                                    selectedLabelColor = cosmicColors.dueAccent
                                ),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("filter_due_chip")
                            )

                            FilterChip(
                                selected = state.selectedFilter == RecordFilter.PAID,
                                onClick = { viewModel.onFilterSelected(RecordFilter.PAID) },
                                label = {
                                    Text("${stringResource(R.string.filter_paid)} (${state.summary.paidCount})")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = cosmicColors.paidContainer,
                                    selectedLabelColor = cosmicColors.paidAccent
                                ),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("filter_paid_chip")
                            )
                        }
                    }
                }

                // Receivable Items or Empty State
                if (!state.isLoading && state.visibleRecords.isEmpty()) {
                    item(key = "empty_state") {
                        EmptyReceivableState(
                            hasActiveFilters = state.searchQuery.isNotBlank() ||
                                state.selectedFilter != RecordFilter.ALL,
                            onResetFilters = {
                                viewModel.onSearchQueryChange("")
                                viewModel.onFilterSelected(RecordFilter.ALL)
                            },
                            onAddRecord = { viewModel.openAddEditor() }
                        )
                    }
                } else {
                    items(
                        items = state.visibleRecords,
                        key = { it.id }
                    ) { record ->
                        ReceivableCard(
                            record = record,
                            onAddPayment = { viewModel.openPaymentDialog(record) },
                            onMarkPaid = { viewModel.markAsPaid(record) },
                            onEdit = { viewModel.openEditEditor(record) },
                            onDelete = { viewModel.openDeleteConfirmation(record) },
                            onViewProof = { viewModel.openProofViewer(record) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    // Add / Update Record Modal Bottom Sheet
    if (state.isEditorOpen) {
        RecordEditorSheet(
            editingRecord = state.editingRecord,
            onDismiss = { viewModel.closeEditor() },
            onPersistPickedImage = { uri -> viewModel.persistPickedProof(uri) },
            onSave = { squadName, tkAmount, paidAmount, txId, note, proofUri ->
                viewModel.saveRecord(
                    existingRecord = state.editingRecord,
                    squadName = squadName,
                    tkAmount = tkAmount,
                    paidAmount = paidAmount,
                    transactionId = txId,
                    note = note,
                    proofImageUri = proofUri
                )
            },
            onPreviewImage = { uri, squad, txId, tk, paid, noteText ->
                editorProofPreview = ProofPreviewPayload(
                    imageUri = uri,
                    squadName = squad,
                    transactionId = txId,
                    tkAmount = tk,
                    paidAmount = paid,
                    note = noteText
                )
            }
        )
    }

    // Add Payment Dialog
    state.paymentTarget?.let { target ->
        AddPaymentDialog(
            record = target,
            onDismiss = { viewModel.closePaymentDialog() },
            onConfirmPayment = { amount, updatedTxId ->
                viewModel.addPayment(target, amount, updatedTxId)
            }
        )
    }

    // Delete Confirmation Dialog
    state.deleteTarget?.let { target ->
        DeleteConfirmationDialog(
            record = target,
            onDismiss = { viewModel.closeDeleteConfirmation() },
            onConfirmDelete = { viewModel.confirmDelete(target) }
        )
    }

    // Full-Screen Proof Image Viewer (from list card or editor preview)
    val activeProofPayload = state.proofViewerRecord?.let { rec ->
        rec.proofImageUri?.let { path ->
            ProofPreviewPayload(
                imageUri = path,
                squadName = rec.squadName,
                transactionId = rec.transactionId,
                tkAmount = rec.tkAmount,
                paidAmount = rec.paidAmount,
                note = rec.note
            )
        }
    } ?: editorProofPreview

    activeProofPayload?.let { payload ->
        ProofViewerDialog(
            payload = payload,
            onDismiss = {
                viewModel.closeProofViewer()
                editorProofPreview = null
            }
        )
    }
}

@Composable
private fun NovaCosmicTopBar(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, NovaViolet, CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_nova_cosmic_crest_1797268431065),
                    contentDescription = stringResource(R.string.cd_brand_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column {
                Text(
                    text = stringResource(R.string.brand_header),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.brand_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "Toggle Light or Dark Theme",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun EmptyReceivableState(
    hasActiveFilters: Boolean,
    onResetFilters: () -> Unit,
    onAddRecord: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_receivable_state"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (hasActiveFilters) Icons.Rounded.ReceiptLong else Icons.Rounded.Wallet,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = if (hasActiveFilters) {
                    "কোনো হিসাব পাওয়া যায়নি"
                } else {
                    "এখনো কোনো পাওনা হিসাব নেই"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (hasActiveFilters) {
                    "No matching squad or transaction ID found. Try clearing your search or filter."
                } else {
                    "Tap + নতুন হিসাব below to track squad dues, payments received, and proof images."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = if (hasActiveFilters) onResetFilters else onAddRecord,
                modifier = Modifier.height(48.dp)
            ) {
                if (!hasActiveFilters) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(if (hasActiveFilters) "Show All · সব দেখুন" else stringResource(R.string.add_record))
            }
        }
    }
}

@Composable
private fun DeleteConfirmationDialog(
    record: ReceivableRecord,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "হিসাব মুছে ফেলবেন?",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Text(
                text = "Remove ${record.squadName} (${record.transactionId}) from Nova Cosmic? This cannot be undone.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_delete_button")
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
