package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BerthPreference
import com.example.data.FoodPreference
import com.example.data.GenderOption
import com.example.data.IdDocTypes
import com.example.data.PassengerEntity
import com.example.ui.components.EmptyIllustrationCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppCopy
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SpaceGroteskFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengersScreen(
    passengers: List<PassengerEntity>,
    copy: AppCopy,
    onSavePassenger: (PassengerEntity) -> Unit,
    onDeletePassenger: (PassengerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingPassenger by remember { mutableStateOf<PassengerEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = copy.navPassengers,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                        Text(
                            text = "${passengers.size} saved locally",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            editingPassenger = null
                            showEditor = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_passenger_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(copy.addPassenger)
                    }
                }
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Local privacy",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = copy.privacyBanner,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (passengers.isEmpty()) {
                item {
                    EmptyIllustrationCard(
                        title = copy.noPassengersTitle,
                        body = copy.noPassengersBody,
                        ctaLabel = copy.addPassenger,
                        onCtaClick = {
                            editingPassenger = null
                            showEditor = true
                        },
                        ctaTestTag = "empty_add_passenger_button"
                    )
                }
            } else {
                items(passengers, key = { it.id }) { p ->
                    PassengerCard(
                        passenger = p,
                        onEdit = {
                            editingPassenger = p
                            showEditor = true
                        },
                        onDelete = { onDeletePassenger(p) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showEditor) {
        ModalBottomSheet(
            onDismissRequest = { showEditor = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            PassengerEditorSheet(
                initial = editingPassenger,
                copy = copy,
                onDismiss = { showEditor = false },
                onSave = {
                    onSavePassenger(it)
                    showEditor = false
                }
            )
        }
    }
}

@Composable
private fun PassengerCard(
    passenger: PassengerEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val berth = BerthPreference.fromCode(passenger.berthCode)
    val food = FoodPreference.fromCode(passenger.foodCode)
    val gender = GenderOption.fromCode(passenger.genderCode)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("passenger_card_${passenger.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = passenger.fullName,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${passenger.age} yrs · ${gender.label} · ${passenger.nationality}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_passenger_${passenger.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit passenger",
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_passenger_${passenger.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete passenger",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(
                    text = berth.label,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                if (food != FoodPreference.NO_FOOD) {
                    StatusPill(
                        text = food.label,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                if (passenger.idDocType != "None" && passenger.idDocType.isNotBlank()) {
                    StatusPill(
                        text = "ID: ${passenger.idDocType}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PassengerEditorSheet(
    initial: PassengerEntity?,
    copy: AppCopy,
    onDismiss: () -> Unit,
    onSave: (PassengerEntity) -> Unit
) {
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var ageText by remember { mutableStateOf(initial?.age?.toString() ?: "") }
    var gender by remember { mutableStateOf(GenderOption.fromCode(initial?.genderCode ?: "M")) }
    var berth by remember { mutableStateOf(BerthPreference.fromCode(initial?.berthCode ?: "NP")) }
    var food by remember { mutableStateOf(FoodPreference.fromCode(initial?.foodCode ?: "N")) }
    var idDocType by remember { mutableStateOf(initial?.idDocType ?: "None") }
    var errorMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (initial == null) copy.addPassenger else copy.editPassenger,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        OutlinedTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                errorMsg = ""
            },
            label = { Text("Full Name (as on Govt ID)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("passenger_name_input")
        )

        OutlinedTextField(
            value = ageText,
            onValueChange = {
                if (it.length <= 3 && it.all(Char::isDigit)) {
                    ageText = it
                    errorMsg = ""
                }
            },
            label = { Text("Age") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("passenger_age_input")
        )

        Text("Gender", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GenderOption.entries.forEach { g ->
                FilterChip(
                    selected = gender == g,
                    onClick = { gender = g },
                    label = { Text(g.label) },
                    modifier = Modifier.testTag("gender_chip_${g.code}")
                )
            }
        }

        Text("Berth Preference", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BerthPreference.entries.forEach { b ->
                FilterChip(
                    selected = berth == b,
                    onClick = { berth = b },
                    label = { Text(b.label) },
                    modifier = Modifier.testTag("berth_chip_${b.code}")
                )
            }
        }

        Text("Food Choice (for Rajdhani / Shatabdi / Vande Bharat)", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FoodPreference.entries.forEach { f ->
                FilterChip(
                    selected = food == f,
                    onClick = { food = f },
                    label = { Text(f.label) },
                    modifier = Modifier.testTag("food_chip_${f.code}")
                )
            }
        }

        Text("ID Type to Carry (type label only, no ID number stored)", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IdDocTypes.forEach { doc ->
                FilterChip(
                    selected = idDocType == doc,
                    onClick = { idDocType = doc },
                    label = { Text(doc) }
                )
            }
        }

        if (errorMsg.isNotBlank()) {
            Text(
                text = errorMsg,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("passenger_editor_cancel")
            ) {
                Text(copy.cancelLabel)
            }
            Button(
                onClick = {
                    val trimmed = fullName.trim()
                    val age = ageText.toIntOrNull()
                    when {
                        trimmed.length < 2 -> errorMsg = "Enter a valid full name."
                        age == null || age < 1 || age > 120 -> errorMsg = "Enter age between 1 and 120."
                        else -> onSave(
                            PassengerEntity(
                                id = initial?.id ?: 0L,
                                fullName = trimmed,
                                age = age,
                                genderCode = gender.code,
                                berthCode = berth.code,
                                foodCode = food.code,
                                idDocType = idDocType,
                                createdAt = initial?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("passenger_editor_save")
            ) {
                Text(copy.saveLabel)
            }
        }
    }
}
