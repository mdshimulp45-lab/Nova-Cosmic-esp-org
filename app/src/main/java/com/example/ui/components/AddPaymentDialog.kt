package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ReceivableRecord
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCosmicColors
import com.example.ui.util.CurrencyFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddPaymentDialog(
    record: ReceivableRecord,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double, updatedTxId: String?) -> Unit
) {
    val cosmicColors = LocalCosmicColors.current
    var paymentText by remember(record) { mutableStateOf("") }
    var txIdText by remember(record) { mutableStateOf(record.transactionId) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedPayment = paymentText.toDoubleOrNull() ?: 0.0
    val projectedDue = (record.remainingDue - parsedPayment).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "টাকা জমা · Add Payment",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = record.squadName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("বর্তমান বাকি (Current Due):", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = CurrencyFormatter.formatTaka(record.remainingDue),
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = cosmicColors.dueAccent
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("জমার পর বাকি (After Payment):", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = CurrencyFormatter.formatTaka(projectedDue),
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (projectedDue <= 0.009) cosmicColors.paidAccent else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = paymentText,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            paymentText = input
                            errorText = null
                        }
                    },
                    label = { Text("কত টাকা দিলো (Amount Received ৳)") },
                    placeholder = { Text("0") },
                    prefix = { Text("৳ ", fontFamily = JetBrainsMonoFontFamily) },
                    isError = errorText != null,
                    supportingText = errorText?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_amount_input")
                )

                // Quick amount chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(500.0, 1000.0).forEach { preset ->
                        FilterChip(
                            selected = parsedPayment == preset,
                            onClick = {
                                paymentText = CurrencyFormatter.formatInputNumber(preset)
                                errorText = null
                            },
                            label = {
                                Text(
                                    text = "+${CurrencyFormatter.formatTaka(preset)}",
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                        )
                    }
                    if (record.remainingDue > 0.0) {
                        FilterChip(
                            selected = parsedPayment == record.remainingDue,
                            onClick = {
                                paymentText = CurrencyFormatter.formatInputNumber(record.remainingDue)
                                errorText = null
                            },
                            label = {
                                Text(
                                    text = "Full (${CurrencyFormatter.formatTaka(record.remainingDue)})",
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = txIdText,
                    onValueChange = { txIdText = it },
                    label = { Text("TRANSACTION ID (Optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_tx_id_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = paymentText.toDoubleOrNull()
                    if (amount == null || amount <= 0.0) {
                        errorText = "Enter amount > 0"
                    } else {
                        onConfirmPayment(amount, txIdText)
                    }
                },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_add_payment_button")
            ) {
                Text("জমা করুন · Save")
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
