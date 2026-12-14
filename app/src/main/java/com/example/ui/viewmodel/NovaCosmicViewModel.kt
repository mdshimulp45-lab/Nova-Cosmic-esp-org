package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.ReceivableRecord
import com.example.data.repository.ReceivableRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RecordFilter {
    ALL,
    DUE_ONLY,
    PAID
}

data class SummaryMetrics(
    val totalReceivable: Double = 0.0,
    val totalReceived: Double = 0.0,
    val remainingDue: Double = 0.0,
    val dueCount: Int = 0,
    val paidCount: Int = 0,
    val totalCount: Int = 0
) {
    val collectionProgress: Float
        get() = if (totalReceivable <= 0.0) 0f
        else (totalReceived / totalReceivable).toFloat().coerceIn(0f, 1f)
}

data class NovaCosmicUiState(
    val isLoading: Boolean = true,
    val summary: SummaryMetrics = SummaryMetrics(),
    val visibleRecords: List<ReceivableRecord> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: RecordFilter = RecordFilter.ALL,
    val isEditorOpen: Boolean = false,
    val editingRecord: ReceivableRecord? = null,
    val paymentTarget: ReceivableRecord? = null,
    val deleteTarget: ReceivableRecord? = null,
    val proofViewerRecord: ReceivableRecord? = null,
    val isDarkThemeOverride: Boolean? = null,
    val snackbarMessage: String? = null
)

private data class FilterAndModalState(
    val searchQuery: String = "",
    val selectedFilter: RecordFilter = RecordFilter.ALL,
    val isEditorOpen: Boolean = false,
    val editingRecord: ReceivableRecord? = null,
    val paymentTarget: ReceivableRecord? = null,
    val deleteTarget: ReceivableRecord? = null,
    val proofViewerRecord: ReceivableRecord? = null,
    val isDarkThemeOverride: Boolean? = null,
    val snackbarMessage: String? = null,
    val isSeeded: Boolean = false
)

class NovaCosmicViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ReceivableRepository = ReceivableRepository(
        context = application,
        dao = AppDatabase.getInstance(application).receivableDao()
    )

    private val localUiState = MutableStateFlow(FilterAndModalState())

    val uiState: StateFlow<NovaCosmicUiState> = combine(
        repository.allRecords,
        localUiState
    ) { records, ui ->
        val totalReceivable = records.sumOf { it.tkAmount }
        val totalReceived = records.sumOf { it.paidAmount }
        val remainingDue = (totalReceivable - totalReceived).coerceAtLeast(0.0)
        val dueCount = records.count { !it.isPaid }
        val paidCount = records.count { it.isPaid }

        val query = ui.searchQuery.trim().lowercase()
        val filtered = records.filter { record ->
            val matchesFilter = when (ui.selectedFilter) {
                RecordFilter.ALL -> true
                RecordFilter.DUE_ONLY -> !record.isPaid
                RecordFilter.PAID -> record.isPaid
            }
            val matchesQuery = query.isEmpty() ||
                record.squadName.lowercase().contains(query) ||
                record.transactionId.lowercase().contains(query) ||
                record.note.lowercase().contains(query)
            matchesFilter && matchesQuery
        }

        NovaCosmicUiState(
            isLoading = !ui.isSeeded,
            summary = SummaryMetrics(
                totalReceivable = totalReceivable,
                totalReceived = totalReceived,
                remainingDue = remainingDue,
                dueCount = dueCount,
                paidCount = paidCount,
                totalCount = records.size
            ),
            visibleRecords = filtered,
            searchQuery = ui.searchQuery,
            selectedFilter = ui.selectedFilter,
            isEditorOpen = ui.isEditorOpen,
            editingRecord = ui.editingRecord,
            paymentTarget = ui.paymentTarget,
            deleteTarget = ui.deleteTarget,
            proofViewerRecord = ui.proofViewerRecord,
            isDarkThemeOverride = ui.isDarkThemeOverride,
            snackbarMessage = ui.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NovaCosmicUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSampleDataSeeded()
            localUiState.update { it.copy(isSeeded = true) }
        }
    }

    fun onSearchQueryChange(query: String) {
        localUiState.update { it.copy(searchQuery = query) }
    }

    fun onFilterSelected(filter: RecordFilter) {
        localUiState.update { it.copy(selectedFilter = filter) }
    }

    fun toggleTheme(currentlyDark: Boolean) {
        localUiState.update { it.copy(isDarkThemeOverride = !currentlyDark) }
    }

    fun openAddEditor() {
        localUiState.update { it.copy(isEditorOpen = true, editingRecord = null) }
    }

    fun openEditEditor(record: ReceivableRecord) {
        localUiState.update { it.copy(isEditorOpen = true, editingRecord = record) }
    }

    fun closeEditor() {
        localUiState.update { it.copy(isEditorOpen = false, editingRecord = null) }
    }

    fun openPaymentDialog(record: ReceivableRecord) {
        localUiState.update { it.copy(paymentTarget = record) }
    }

    fun closePaymentDialog() {
        localUiState.update { it.copy(paymentTarget = null) }
    }

    fun openDeleteConfirmation(record: ReceivableRecord) {
        localUiState.update { it.copy(deleteTarget = record) }
    }

    fun closeDeleteConfirmation() {
        localUiState.update { it.copy(deleteTarget = null) }
    }

    fun openProofViewer(record: ReceivableRecord) {
        localUiState.update { it.copy(proofViewerRecord = record) }
    }

    fun closeProofViewer() {
        localUiState.update { it.copy(proofViewerRecord = null) }
    }

    fun clearSnackbar() {
        localUiState.update { it.copy(snackbarMessage = null) }
    }

    suspend fun persistPickedProof(uri: Uri): String? {
        return repository.persistPickedProof(uri)
    }

    fun saveRecord(
        existingRecord: ReceivableRecord?,
        squadName: String,
        tkAmount: Double,
        paidAmount: Double,
        transactionId: String,
        note: String,
        proofImageUri: String?
    ) {
        viewModelScope.launch {
            repository.saveRecord(
                existingRecord = existingRecord,
                squadName = squadName,
                tkAmount = tkAmount,
                paidAmount = paidAmount,
                transactionId = transactionId,
                note = note,
                proofImageUri = proofImageUri
            )
            val actionMsg = if (existingRecord == null) {
                "Added $squadName to ledger"
            } else {
                "Updated $squadName"
            }
            localUiState.update {
                it.copy(
                    isEditorOpen = false,
                    editingRecord = null,
                    snackbarMessage = actionMsg
                )
            }
        }
    }

    fun addPayment(record: ReceivableRecord, amount: Double, updatedTransactionId: String?) {
        viewModelScope.launch {
            repository.addPayment(record, amount, updatedTransactionId)
            localUiState.update {
                it.copy(
                    paymentTarget = null,
                    snackbarMessage = "Payment recorded for ${record.squadName}"
                )
            }
        }
    }

    fun markAsPaid(record: ReceivableRecord) {
        viewModelScope.launch {
            repository.markAsPaid(record)
            localUiState.update {
                it.copy(snackbarMessage = "${record.squadName} marked as Paid (পরিশোধিত)")
            }
        }
    }

    fun confirmDelete(record: ReceivableRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
            localUiState.update {
                it.copy(
                    deleteTarget = null,
                    snackbarMessage = "Deleted ${record.squadName}"
                )
            }
        }
    }
}
