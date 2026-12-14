package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "receivable_records")
data class ReceivableRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val squadName: String,
    val tkAmount: Double,
    val paidAmount: Double,
    val transactionId: String,
    val note: String,
    val proofImageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val remainingDue: Double
        get() = (tkAmount - paidAmount).coerceAtLeast(0.0)

    val isPaid: Boolean
        get() = remainingDue <= 0.009
}
