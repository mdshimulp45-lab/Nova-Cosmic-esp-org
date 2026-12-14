package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.ProofImageStorage
import com.example.data.local.ReceivableDao
import com.example.data.model.ReceivableRecord
import kotlinx.coroutines.flow.Flow

class ReceivableRepository(
    private val context: Context,
    private val dao: ReceivableDao
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val allRecords: Flow<List<ReceivableRecord>> = dao.observeAll()

    suspend fun ensureSampleDataSeeded() {
        val alreadySeeded = prefs.getBoolean(KEY_SAMPLE_SEEDED, false)
        if (alreadySeeded) return

        if (dao.count() == 0) {
            val now = System.currentTimeMillis()
            val samples = listOf(
                ReceivableRecord(
                    squadName = "Team Apex Legends",
                    tkAmount = 3500.0,
                    paidAmount = 1500.0,
                    transactionId = "TRX-NV8841",
                    note = "PMGC Scrims Entry & Slot #14 Confirmation",
                    proofImageUri = "drawable://img_proof_tournament_slot",
                    createdAt = now - 86_400_000L * 2,
                    updatedAt = now - 3_600_000L * 4
                ),
                ReceivableRecord(
                    squadName = "Vortex Esports BD",
                    tkAmount = 6000.0,
                    paidAmount = 2500.0,
                    transactionId = "TRX-BK5520",
                    note = "Custom Squad Jersey (5 pcs) + Print Advance",
                    proofImageUri = "drawable://img_proof_jersey_order",
                    createdAt = now - 86_400_000L * 3,
                    updatedAt = now - 3_600_000L * 12
                ),
                ReceivableRecord(
                    squadName = "Shadow Strikers",
                    tkAmount = 2000.0,
                    paidAmount = 2000.0,
                    transactionId = "TRX-NG3109",
                    note = "Weekend Clash Slot & Winner Pass Settlement",
                    proofImageUri = "drawable://img_proof_bkash_receipt",
                    createdAt = now - 86_400_000L * 5,
                    updatedAt = now - 86_400_000L * 1
                )
            )
            dao.insertAll(samples)
        }
        prefs.edit().putBoolean(KEY_SAMPLE_SEEDED, true).apply()
    }

    suspend fun persistPickedProof(uri: Uri): String? {
        return ProofImageStorage.persistPickedImage(context, uri)
    }

    suspend fun saveRecord(
        existingRecord: ReceivableRecord?,
        squadName: String,
        tkAmount: Double,
        paidAmount: Double,
        transactionId: String,
        note: String,
        proofImageUri: String?
    ) {
        val now = System.currentTimeMillis()
        if (existingRecord == null) {
            dao.insert(
                ReceivableRecord(
                    squadName = squadName.trim(),
                    tkAmount = tkAmount,
                    paidAmount = paidAmount,
                    transactionId = transactionId.trim(),
                    note = note.trim(),
                    proofImageUri = proofImageUri,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            if (existingRecord.proofImageUri != proofImageUri) {
                ProofImageStorage.deleteLocalProofIfOwned(context, existingRecord.proofImageUri)
            }
            dao.update(
                existingRecord.copy(
                    squadName = squadName.trim(),
                    tkAmount = tkAmount,
                    paidAmount = paidAmount,
                    transactionId = transactionId.trim(),
                    note = note.trim(),
                    proofImageUri = proofImageUri,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun addPayment(
        record: ReceivableRecord,
        paymentAmount: Double,
        updatedTransactionId: String? = null
    ) {
        if (paymentAmount <= 0.0) return
        val newPaid = record.paidAmount + paymentAmount
        val nextTxId = updatedTransactionId?.trim()?.takeIf { it.isNotEmpty() } ?: record.transactionId
        dao.update(
            record.copy(
                paidAmount = newPaid,
                transactionId = nextTxId,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markAsPaid(record: ReceivableRecord) {
        if (record.isPaid) return
        dao.update(
            record.copy(
                paidAmount = record.tkAmount,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteRecord(record: ReceivableRecord) {
        dao.delete(record)
        ProofImageStorage.deleteLocalProofIfOwned(context, record.proofImageUri)
    }

    companion object {
        private const val PREFS_NAME = "nova_cosmic_prefs"
        private const val KEY_SAMPLE_SEEDED = "is_initial_data_seeded_v1"
    }
}
