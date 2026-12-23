package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import com.example.data.IndianStations
import com.example.data.PassengerEntity
import com.example.data.PaymentMethod
import com.example.data.QuotaType
import com.example.data.RailClass
import com.example.data.TripEntity
import com.example.ui.components.EmptyIllustrationCard
import com.example.ui.components.RouteHeadline
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppCopy
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.util.TatkalTimeUtil

private enum class TripFilter(val label: String) {
    ALL("All"),
    AC_TATKAL("AC · 10 AM"),
    SL_TATKAL("SL · 11 AM"),
    GENERAL("General")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreen(
    trips: List<TripEntity>,
    passengers: List<PassengerEntity>,
    activeTripId: Long,
    copy: AppCopy,
    autoOpenNewEditor: Boolean,
    onAutoOpenConsumed: () -> Unit,
    onSaveTrip: (TripEntity, makeActive: Boolean) -> Unit,
    onDuplicateTrip: (TripEntity) -> Unit,
    onDeleteTrip: (TripEntity) -> Unit,
    onSetActiveTrip: (Long) -> Unit,
    onLaunchDeckForTrip: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(TripFilter.ALL) }
    var editingTrip by remember { mutableStateOf<TripEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    if (autoOpenNewEditor && !showEditor) {
        editingTrip = null
        showEditor = true
        onAutoOpenConsumed()
    }

    val filteredTrips = remember(trips, selectedFilter) {
        when (selectedFilter) {
            TripFilter.ALL -> trips
            TripFilter.AC_TATKAL -> trips.filter { it.quota.isTatkal && it.railClass.isAc }
            TripFilter.SL_TATKAL -> trips.filter { it.quota.isTatkal && !it.railClass.isAc }
            TripFilter.GENERAL -> trips.filter { !it.quota.isTatkal }
        }
    }

    val effectiveActiveId = trips.firstOrNull { it.id == activeTripId }?.id ?: trips.firstOrNull()?.id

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
                            text = copy.navTrips,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                        Text(
                            text = "${trips.size} saved journey plan(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            editingTrip = null
                            showEditor = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_trip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(copy.addTrip)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TripFilter.entries.forEach { f ->
                        FilterChip(
                            selected = selectedFilter == f,
                            onClick = { selectedFilter = f },
                            label = { Text(f.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("trip_filter_${f.name.lowercase()}")
                        )
                    }
                }
            }

            if (filteredTrips.isEmpty()) {
                item {
                    EmptyIllustrationCard(
                        title = if (trips.isEmpty()) copy.noTripTitle else "No Trips Match Filter",
                        body = if (trips.isEmpty()) copy.noTripBody
                        else "Try another class filter or create a new journey preset.",
                        ctaLabel = copy.addTrip,
                        onCtaClick = {
                            editingTrip = null
                            showEditor = true
                        },
                        ctaTestTag = "empty_add_trip_button"
                    )
                }
            } else {
                items(filteredTrips, key = { it.id }) { trip ->
                    val assignedCount = trip.passengerIds().count { id ->
                        passengers.any { it.id == id }
                    }
                    TripCard(
                        trip = trip,
                        isActive = trip.id == effectiveActiveId,
                        assignedCount = assignedCount,
                        copy = copy,
                        onSetActive = { onSetActiveTrip(trip.id) },
                        onLaunchDeck = { onLaunchDeckForTrip(trip.id) },
                        onEdit = {
                            editingTrip = trip
                            showEditor = true
                        },
                        onDuplicate = { onDuplicateTrip(trip) },
                        onDelete = { onDeleteTrip(trip) }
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
            TripEditorSheet(
                initial = editingTrip,
                allPassengers = passengers,
                copy = copy,
                onDismiss = { showEditor = false },
                onSave = { savedTrip, makeActive ->
                    onSaveTrip(savedTrip, makeActive)
                    showEditor = false
                }
            )
        }
    }
}

@Composable
private fun TripCard(
    trip: TripEntity,
    isActive: Boolean,
    assignedCount: Int,
    copy: AppCopy,
    onSetActive: () -> Unit,
    onLaunchDeck: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val openEpoch = if (trip.quota.isTatkal) {
        TatkalTimeUtil.tripOpeningEpochMs(trip.journeyDateIso, trip.railClass.isAc)
    } else null

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trip_card_${trip.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isActive) {
                        StatusPill(
                            text = copy.activeBadge,
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    }
                    StatusPill(
                        text = "${trip.classCode} · ${trip.quotaCode}",
                        containerColor = if (trip.quota.isTatkal) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (trip.quota.isTatkal) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_trip_${trip.id}")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit trip", modifier = Modifier.size(19.dp))
                    }
                    IconButton(
                        onClick = onDuplicate,
                        modifier = Modifier.testTag("duplicate_trip_${trip.id}")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate trip", modifier = Modifier.size(19.dp))
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_trip_${trip.id}")
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete trip",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            RouteHeadline(fromCode = trip.fromCode, toCode = trip.toCode)

            Text(
                text = buildString {
                    append(TatkalTimeUtil.formatIsoDisplay(trip.journeyDateIso))
                    if (trip.trainNumber.isNotBlank()) append(" · #${trip.trainNumber}")
                    if (trip.trainName.isNotBlank()) append(" ${trip.trainName}")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (openEpoch != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Opens: ${TatkalTimeUtil.formatShortDateTimeIst(openEpoch)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Group,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$assignedCount traveler(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = trip.paymentMethod.label.substringBefore(" "),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isActive) {
                    OutlinedButton(
                        onClick = onSetActive,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("set_active_trip_${trip.id}")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(copy.setActiveLabel)
                    }
                }
                Button(
                    onClick = onLaunchDeck,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("launch_deck_trip_${trip.id}")
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(copy.actionSpeedDeck)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TripEditorSheet(
    initial: TripEntity?,
    allPassengers: List<PassengerEntity>,
    copy: AppCopy,
    onDismiss: () -> Unit,
    onSave: (TripEntity, makeActive: Boolean) -> Unit
) {
    var fromCode by remember { mutableStateOf(initial?.fromCode ?: "") }
    var toCode by remember { mutableStateOf(initial?.toCode ?: "") }
    var boardingCode by remember { mutableStateOf(initial?.boardingCode ?: "") }
    var journeyDateIso by remember {
        mutableStateOf(initial?.journeyDateIso ?: TatkalTimeUtil.offsetDaysIsoIst(1))
    }
    var trainNumber by remember { mutableStateOf(initial?.trainNumber ?: "") }
    var trainName by remember { mutableStateOf(initial?.trainName ?: "") }
    var railClass by remember { mutableStateOf(initial?.railClass ?: RailClass.THIRD_AC) }
    var quota by remember { mutableStateOf(initial?.quota ?: QuotaType.TATKAL) }
    var paymentMethod by remember { mutableStateOf(initial?.paymentMethod ?: PaymentMethod.UPI) }
    var upiHandle by remember { mutableStateOf(initial?.upiHandle ?: "") }
    var prepNote by remember { mutableStateOf(initial?.prepNote ?: "") }
    var selectedPassengerIds by remember {
        mutableStateOf(initial?.passengerIds()?.toSet() ?: emptySet())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var focusedStationField by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf("") }

    val openPreviewEpoch = if (quota.isTatkal) {
        TatkalTimeUtil.tripOpeningEpochMs(journeyDateIso, railClass.isAc)
    } else null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (initial == null) copy.addTrip else copy.editTrip,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        // From / Swap / To
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = fromCode,
                onValueChange = {
                    fromCode = it.uppercase().take(6)
                    focusedStationField = "from"
                    errorMsg = ""
                },
                label = { Text("From") },
                placeholder = { Text("NDLS") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier
                    .weight(1f)
                    .testTag("trip_from_input")
            )
            IconButton(
                onClick = {
                    val tmp = fromCode
                    fromCode = toCode
                    toCode = tmp
                },
                modifier = Modifier.testTag("trip_swap_stations")
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap stations")
            }
            OutlinedTextField(
                value = toCode,
                onValueChange = {
                    toCode = it.uppercase().take(6)
                    focusedStationField = "to"
                    errorMsg = ""
                },
                label = { Text("To") },
                placeholder = { Text("MMCT") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier
                    .weight(1f)
                    .testTag("trip_to_input")
            )
        }

        // Quick station suggestions
        val suggestions = when (focusedStationField) {
            "to" -> IndianStations.search(toCode)
            else -> IndianStations.search(fromCode)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            suggestions.take(6).forEach { st ->
                FilterChip(
                    selected = false,
                    onClick = {
                        if (focusedStationField == "to") {
                            toCode = st.code
                            focusedStationField = null
                        } else {
                            fromCode = st.code
                            focusedStationField = "to"
                        }
                        errorMsg = ""
                    },
                    label = {
                        Text(
                            text = "${st.code} · ${st.city}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }
        }

        // Journey Date Button
        OutlinedButton(
            onClick = { showDatePicker = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("trip_date_picker_button")
        ) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Journey Date: ${TatkalTimeUtil.formatIsoDisplay(journeyDateIso)}")
        }

        AnimatedVisibility(visible = openPreviewEpoch != null) {
            openPreviewEpoch?.let { epoch ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "${if (railClass.isAc) "AC" else "SL/2S"} Tatkal opens: ${TatkalTimeUtil.formatShortDateTimeIst(epoch)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Train Number & Name
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = trainNumber,
                onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) trainNumber = it },
                label = { Text("Train No.") },
                placeholder = { Text("12952") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(0.45f)
                    .testTag("trip_train_no_input")
            )
            OutlinedTextField(
                value = trainName,
                onValueChange = { trainName = it },
                label = { Text("Train Name (opt)") },
                placeholder = { Text("Rajdhani Exp") },
                singleLine = true,
                modifier = Modifier
                    .weight(0.55f)
                    .testTag("trip_train_name_input")
            )
        }

        OutlinedTextField(
            value = boardingCode,
            onValueChange = { boardingCode = it.uppercase().take(6) },
            label = { Text("Boarding Station (optional, if different)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trip_boarding_input")
        )

        // Class Picker
        Text("Travel Class (auto-sets 10 AM AC / 11 AM SL)", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RailClass.entries.forEach { rc ->
                FilterChip(
                    selected = railClass == rc,
                    onClick = { railClass = rc },
                    label = {
                        Text(
                            text = "${rc.code} (${if (rc.isAc) "10AM" else "11AM"})",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp
                        )
                    },
                    modifier = Modifier.testTag("class_chip_${rc.code}")
                )
            }
        }

        // Quota Picker
        Text("Quota", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuotaType.entries.forEach { qt ->
                FilterChip(
                    selected = quota == qt,
                    onClick = { quota = qt },
                    label = { Text("${qt.label} (${qt.code})") },
                    modifier = Modifier.testTag("quota_chip_${qt.code}")
                )
            }
        }

        // Assign Passengers
        Text(
            text = "Assign Travelers (${selectedPassengerIds.size}${if (quota.isTatkal) "/4 max" else ""})",
            style = MaterialTheme.typography.titleSmall
        )
        if (allPassengers.isEmpty()) {
            Text(
                text = "Add travelers in the Travelers tab to attach them here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                allPassengers.forEach { p ->
                    val chosen = selectedPassengerIds.contains(p.id)
                    FilterChip(
                        selected = chosen,
                        onClick = {
                            selectedPassengerIds = selectedPassengerIds.toMutableSet().apply {
                                if (!add(p.id)) remove(p.id)
                            }
                        },
                        label = { Text("${p.fullName} (${p.age})") },
                        modifier = Modifier.testTag("assign_passenger_${p.id}")
                    )
                }
            }
            if (quota.isTatkal && selectedPassengerIds.size > 4) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = copy.maxTatkalWarn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Payment Method Preference (NO sensitive credentials!)
        Text("Preferred Payment Method", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PaymentMethod.entries.forEach { pm ->
                FilterChip(
                    selected = paymentMethod == pm,
                    onClick = { paymentMethod = pm },
                    label = { Text(pm.label.substringBefore(" (")) },
                    modifier = Modifier.testTag("payment_chip_${pm.code}")
                )
            }
        }

        if (paymentMethod == PaymentMethod.UPI) {
            OutlinedTextField(
                value = upiHandle,
                onValueChange = { upiHandle = it.trim() },
                label = { Text("UPI ID / VPA for 1-tap copy (optional)") },
                placeholder = { Text("yourname@okaxis") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trip_upi_input")
            )
        }

        Text(
            text = copy.securityNotePayment,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = prepNote,
            onValueChange = { prepNote = it },
            label = { Text("Quick Prep Note (optional)") },
            placeholder = { Text("Keep eWallet funded / check platform") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trip_note_input")
        )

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
                    .testTag("trip_editor_cancel")
            ) {
                Text(copy.cancelLabel)
            }
            Button(
                onClick = {
                    val f = fromCode.trim().uppercase()
                    val t = toCode.trim().uppercase()
                    when {
                        f.length < 2 -> errorMsg = "Enter a valid origin station code."
                        t.length < 2 -> errorMsg = "Enter a valid destination station code."
                        f == t -> errorMsg = "Origin and destination cannot be the same."
                        else -> onSave(
                            TripEntity(
                                id = initial?.id ?: 0L,
                                title = "$f → $t",
                                fromCode = f,
                                toCode = t,
                                boardingCode = boardingCode.trim().uppercase(),
                                journeyDateIso = journeyDateIso,
                                trainNumber = trainNumber.trim(),
                                trainName = trainName.trim(),
                                classCode = railClass.code,
                                quotaCode = quota.code,
                                paymentMethodCode = paymentMethod.code,
                                upiHandle = upiHandle.trim(),
                                prepNote = prepNote.trim(),
                                passengerIdsCsv = selectedPassengerIds.joinToString(","),
                                createdAt = initial?.createdAt ?: System.currentTimeMillis()
                            ),
                            initial == null
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("trip_editor_save")
            ) {
                Text(copy.saveLabel)
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = TatkalTimeUtil.millisToUtcDatePicker(journeyDateIso)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            journeyDateIso = TatkalTimeUtil.utcDatePickerToIso(it)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(copy.cancelLabel)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
