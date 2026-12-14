package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ProofImageStorage
import com.example.data.model.ReceivableRecord
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCosmicColors
import com.example.ui.util.CurrencyFormatter
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordEditorSheet(
    editingRecord: ReceivableRecord?,
    onDismiss: () -> Unit,
    onPersistPickedImage: suspend (Uri) -> String?,
    onSave: (
        squadName: String,
        tkAmount: Double,
        paidAmount: Double,
        transactionId: String,
        note: String,
        proofImageUri: String?
    ) -> Unit,
    onPreviewImage: (String, String, String, Double, Double, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val cosmicColors = LocalCosmicColors.current

    var squadName by remember(editingRecord) {
        mutableStateOf(editingRecord?.squadName ?: "")
    }
    var tkAmountText by remember(editingRecord) {
        mutableStateOf(
            editingRecord?.let { CurrencyFormatter.formatInputNumber(it.tkAmount) } ?: ""
        )
    }
    var paidAmountText by remember(editingRecord) {
        mutableStateOf(
            editingRecord?.let { CurrencyFormatter.formatInputNumber(it.paidAmount) } ?: "0"
        )
    }
    var transactionId by remember(editingRecord) {
        mutableStateOf(editingRecord?.transactionId ?: "")
    }
    var note by remember(editingRecord) {
        mutableStateOf(editingRecord?.note ?: "")
    }
    var proofImageUri by remember(editingRecord) {
        mutableStateOf(editingRecord?.proofImageUri)
    }
    var isPickingImage by remember { mutableStateOf(false) }

    var squadError by remember { mutableStateOf<String?>(null) }
    var tkError by remember { mutableStateOf<String?>(null) }
    var paidError by remember { mutableStateOf<String?>(null) }

    val parsedTk = tkAmountText.toDoubleOrNull() ?: 0.0
    val parsedPaid = paidAmountText.toDoubleOrNull() ?: 0.0
    val autoRemaining = (parsedTk - parsedPaid).coerceAtLeast(0.0)
    val isOverpaid = parsedTk > 0.0 && parsedPaid > parsedTk

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isPickingImage = true
            coroutineScope.launch {
                val savedPath = onPersistPickedImage(uri)
                if (savedPath != null) {
                    proofImageUri = savedPath
                }
                isPickingImage = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (editingRecord == null) {
                            stringResource(R.string.add_record)
                        } else {
                            stringResource(R.string.edit_record)
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (editingRecord == null) {
                            "নতুন পাওনা হিসাব যোগ করুন"
                        } else {
                            "বিদ্যমান হিসাব পরিবর্তন করুন"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_editor_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog)
                    )
                }
            }

            // SQUAD NAME
            OutlinedTextField(
                value = squadName,
                onValueChange = {
                    squadName = it
                    squadError = null
                },
                label = { Text(stringResource(R.string.label_squad_name)) },
                placeholder = { Text("e.g. Team Nova / Rahim") },
                isError = squadError != null,
                supportingText = squadError?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("squad_name_input")
            )

            // TK AMOUNT + PAID AMOUNT
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = tkAmountText,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            tkAmountText = input
                            tkError = null
                        }
                    },
                    label = { Text(stringResource(R.string.label_tk_amount)) },
                    placeholder = { Text("0") },
                    prefix = { Text("৳ ", fontFamily = JetBrainsMonoFontFamily) },
                    isError = tkError != null,
                    supportingText = tkError?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tk_amount_input")
                )

                OutlinedTextField(
                    value = paidAmountText,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            paidAmountText = input
                            paidError = null
                        }
                    },
                    label = { Text(stringResource(R.string.label_paid_amount)) },
                    placeholder = { Text("0") },
                    prefix = { Text("৳ ", fontFamily = JetBrainsMonoFontFamily) },
                    isError = paidError != null,
                    supportingText = paidError?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("paid_amount_input")
                )
            }

            // বাকি পাবো (Auto Remaining) Live Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (autoRemaining <= 0.009 && parsedTk > 0.0) {
                    cosmicColors.paidContainer
                } else {
                    cosmicColors.dueContainer
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (autoRemaining <= 0.009 && parsedTk > 0.0) {
                        cosmicColors.paidAccent.copy(alpha = 0.45f)
                    } else {
                        cosmicColors.dueAccent.copy(alpha = 0.45f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.label_auto_remaining),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isOverpaid) {
                                "Paid exceeds total by ${CurrencyFormatter.formatTaka(parsedPaid - parsedTk)}"
                            } else if (autoRemaining <= 0.009 && parsedTk > 0.0) {
                                "পরিশোধিত (Fully Paid)"
                            } else {
                                "TK AMOUNT - PAID AMOUNT"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatTaka(autoRemaining),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (autoRemaining <= 0.009 && parsedTk > 0.0) {
                            cosmicColors.paidAccent
                        } else {
                            cosmicColors.dueAccent
                        },
                        modifier = Modifier.testTag("auto_remaining_preview")
                    )
                }
            }

            // TRANSACTION ID
            OutlinedTextField(
                value = transactionId,
                onValueChange = { transactionId = it },
                label = { Text(stringResource(R.string.label_transaction_id)) },
                placeholder = { Text("e.g. TRX-8841 / bKash ID") },
                singleLine = true,
                trailingIcon = {
                    TextButton(
                        onClick = {
                            val randomNum = Random.nextInt(1000, 9999)
                            transactionId = "TRX-NC$randomNum"
                        },
                        modifier = Modifier.testTag("generate_tx_id_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Auto", style = MaterialTheme.typography.labelMedium)
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_id_input")
            )

            // NOTE / REASON (কিসের টাকা)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.label_note_reason)) },
                placeholder = { Text("e.g. Tournament slot, Custom jersey, Advance…") },
                minLines = 2,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_reason_input")
            )

            // REASON / PROOF IMAGE
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.label_proof_image),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val coilModel = ProofImageStorage.resolveCoilModel(proofImageUri)
                if (coilModel != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .clickable {
                                        proofImageUri?.let { path ->
                                            onPreviewImage(
                                                path,
                                                squadName.ifBlank { "Proof Preview" },
                                                transactionId,
                                                parsedTk,
                                                parsedPaid,
                                                note
                                            )
                                        }
                                    }
                            ) {
                                AsyncImage(
                                    model = coilModel,
                                    contentDescription = stringResource(R.string.cd_proof_thumbnail),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Fullscreen,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Full View",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("change_proof_image_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.action_change_image))
                                }

                                OutlinedButton(
                                    onClick = { proofImageUri = null },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("remove_proof_image_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.action_remove_image),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isPickingImage,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("attach_proof_image_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPickingImage) "Saving image…" else stringResource(R.string.action_attach_image),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Save / Update Action
            Button(
                onClick = {
                    val trimmedName = squadName.trim()
                    val tk = tkAmountText.toDoubleOrNull()
                    val paid = if (paidAmountText.isBlank()) 0.0 else paidAmountText.toDoubleOrNull()

                    var valid = true
                    if (trimmedName.isEmpty()) {
                        squadError = "Squad or person name is required"
                        valid = false
                    }
                    if (tk == null || tk <= 0.0) {
                        tkError = "Enter an amount > 0"
                        valid = false
                    }
                    if (paid == null || paid < 0.0) {
                        paidError = "Enter 0 or positive amount"
                        valid = false
                    }

                    if (valid && tk != null && paid != null) {
                        onSave(
                            trimmedName,
                            tk,
                            paid,
                            transactionId.trim().ifBlank { "TRX-${Random.nextInt(1000, 9999)}" },
                            note.trim(),
                            proofImageUri
                        )
                    }
                },
                enabled = !isPickingImage,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_record_button")
            ) {
                Text(
                    text = if (editingRecord == null) {
                        stringResource(R.string.action_save_record)
                    } else {
                        stringResource(R.string.action_update_record)
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
