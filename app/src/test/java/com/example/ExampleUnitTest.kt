package com.example

import com.example.data.local.ProofImageStorage
import com.example.data.model.ReceivableRecord
import com.example.ui.util.CurrencyFormatter
import com.example.ui.viewmodel.SummaryMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `receivable record calculates remaining due and paid status`() {
        val partial = ReceivableRecord(
            squadName = "Team Nova",
            tkAmount = 5000.0,
            paidAmount = 1800.0,
            transactionId = "TRX-1001",
            note = "Slot Fee"
        )
        assertEquals(3200.0, partial.remainingDue, 0.001)
        assertFalse(partial.isPaid)

        val settled = partial.copy(paidAmount = 5000.0)
        assertEquals(0.0, settled.remainingDue, 0.001)
        assertTrue(settled.isPaid)

        val overpaid = partial.copy(paidAmount = 5500.0)
        assertEquals(0.0, overpaid.remainingDue, 0.001)
        assertTrue(overpaid.isPaid)
    }

    @Test
    fun `summary metrics computes collection progress accurately`() {
        val summary = SummaryMetrics(
            totalReceivable = 11500.0,
            totalReceived = 6000.0,
            remainingDue = 5500.0,
            dueCount = 2,
            paidCount = 1,
            totalCount = 3
        )
        assertEquals(6000f / 11500f, summary.collectionProgress, 0.0001f)

        val emptySummary = SummaryMetrics()
        assertEquals(0f, emptySummary.collectionProgress, 0.0001f)
    }

    @Test
    fun `currency formatter formats taka cleanly`() {
        assertEquals("৳3,500", CurrencyFormatter.formatTaka(3500.0))
        assertEquals("৳1,250.5", CurrencyFormatter.formatTaka(1250.5))
        assertEquals("৳0", CurrencyFormatter.formatTaka(0.0))
        assertEquals("1500", CurrencyFormatter.formatInputNumber(1500.0))
        assertEquals("1500.75", CurrencyFormatter.formatInputNumber(1500.75))
    }

    @Test
    fun `bundled sample proof drawables resolve correctly`() {
        assertNotNull(ProofImageStorage.resolveDrawableResId("drawable://img_proof_tournament_slot"))
        assertNotNull(ProofImageStorage.resolveDrawableResId("drawable://img_proof_jersey_order"))
        assertNotNull(ProofImageStorage.resolveDrawableResId("drawable://img_proof_bkash_receipt"))
        assertNull(ProofImageStorage.resolveDrawableResId("drawable://unknown"))
    }
}
