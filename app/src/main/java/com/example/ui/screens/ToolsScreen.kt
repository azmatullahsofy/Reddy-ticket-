package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AirlineSeatReclineExtra
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.CoachBerthFinder
import com.example.data.CoachType
import com.example.data.QuotaType
import com.example.data.RailClass
import com.example.data.TatkalFareEstimator
import com.example.ui.components.CoachBayVisualizer
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.util.TatkalTimeUtil
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ToolsScreen(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val isHindi = language == AppLanguage.HI

    // Fare Calculator state
    var railClass by remember { mutableStateOf(RailClass.THIRD_AC) }
    var quota by remember { mutableStateOf(QuotaType.TATKAL) }
    var distanceKm by remember { mutableIntStateOf(1384) }
    var passengersCount by remember { mutableIntStateOf(2) }
    var isSuperfast by remember { mutableStateOf(true) }
    var customBaseFareText by remember { mutableStateOf("") }

    // Berth Finder state
    var coachType by remember { mutableStateOf(CoachType.THIRD_AC) }
    var seatNumberText by remember { mutableStateOf("23") }

    // Booking Date Lookup state
    var lookupDateIso by remember { mutableStateOf(TatkalTimeUtil.offsetDaysIsoIst(10)) }
    var showDatePicker by remember { mutableStateOf(false) }

    val fare = TatkalFareEstimator.estimate(
        railClass = railClass,
        quota = quota,
        distanceKm = distanceKm,
        passengers = passengersCount,
        isSuperfast = isSuperfast,
        customBaseFarePerPax = customBaseFareText.toIntOrNull()
    )

    val seatInt = (seatNumberText.toIntOrNull() ?: 1).coerceIn(1, coachType.maxSeats)
    val berthResult = CoachBerthFinder.lookup(coachType, seatInt)

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 820.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWide) 1120.dp else 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = if (isHindi) "Rail Tools & Calculator" else "Rail Tools & Calculator",
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                    Text(
                        text = if (isHindi) {
                            "Realistic Tatkal fare estimate, coach berth map aur 60-day ARP lookup (offline, 0 permissions)."
                        } else {
                            "Tatkal fare slab estimator, coach berth position map, and 60-day ARP window lookup."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (isWide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        FareCalculatorCard(
                            isHindi = isHindi,
                            railClass = railClass,
                            quota = quota,
                            distanceKm = distanceKm,
                            passengersCount = passengersCount,
                            isSuperfast = isSuperfast,
                            customBaseFareText = customBaseFareText,
                            fare = fare,
                            onSelectClass = { railClass = it },
                            onSelectQuota = {
                                quota = it
                                if (it.isTatkal && passengersCount > 4) passengersCount = 4
                            },
                            onDistanceChange = { distanceKm = it },
                            onPassengersChange = { passengersCount = it },
                            onSuperfastToggle = { isSuperfast = it },
                            onCustomBaseFareChange = { customBaseFareText = it },
                            modifier = Modifier.weight(1.08f)
                        )
                        Column(
                            modifier = Modifier.weight(0.92f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            BerthFinderCard(
                                isHindi = isHindi,
                                coachType = coachType,
                                seatNumberText = seatNumberText,
                                berthResult = berthResult,
                                onSelectCoach = {
                                    coachType = it
                                    if ((seatNumberText.toIntOrNull() ?: 1) > it.maxSeats) {
                                        seatNumberText = it.maxSeats.toString()
                                    }
                                },
                                onSeatChange = { seatNumberText = it }
                            )
                            BookingWindowCard(
                                isHindi = isHindi,
                                lookupDateIso = lookupDateIso,
                                onPickDate = { showDatePicker = true }
                            )
                        }
                    }
                }
            } else {
                item {
                    FareCalculatorCard(
                        isHindi = isHindi,
                        railClass = railClass,
                        quota = quota,
                        distanceKm = distanceKm,
                        passengersCount = passengersCount,
                        isSuperfast = isSuperfast,
                        customBaseFareText = customBaseFareText,
                        fare = fare,
                        onSelectClass = { railClass = it },
                        onSelectQuota = {
                            quota = it
                            if (it.isTatkal && passengersCount > 4) passengersCount = 4
                        },
                        onDistanceChange = { distanceKm = it },
                        onPassengersChange = { passengersCount = it },
                        onSuperfastToggle = { isSuperfast = it },
                        onCustomBaseFareChange = { customBaseFareText = it }
                    )
                }
                item {
                    BerthFinderCard(
                        isHindi = isHindi,
                        coachType = coachType,
                        seatNumberText = seatNumberText,
                        berthResult = berthResult,
                        onSelectCoach = {
                            coachType = it
                            if ((seatNumberText.toIntOrNull() ?: 1) > it.maxSeats) {
                                seatNumberText = it.maxSeats.toString()
                            }
                        },
                        onSeatChange = { seatNumberText = it }
                    )
                }
                item {
                    BookingWindowCard(
                        isHindi = isHindi,
                        lookupDateIso = lookupDateIso,
                        onPickDate = { showDatePicker = true }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = TatkalTimeUtil.millisToUtcDatePicker(lookupDateIso)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            lookupDateIso = TatkalTimeUtil.utcDatePickerToIso(it)
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(if (isHindi) "Band" else "Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FareCalculatorCard(
    isHindi: Boolean,
    railClass: RailClass,
    quota: QuotaType,
    distanceKm: Int,
    passengersCount: Int,
    isSuperfast: Boolean,
    customBaseFareText: String,
    fare: com.example.data.FareBreakdown,
    onSelectClass: (RailClass) -> Unit,
    onSelectQuota: (QuotaType) -> Unit,
    onDistanceChange: (Int) -> Unit,
    onPassengersChange: (Int) -> Unit,
    onSuperfastToggle: (Boolean) -> Unit,
    onCustomBaseFareChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CurrencyRupee,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = if (isHindi) "Tatkal Fare Estimator" else "Tatkal Fare Estimator",
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            // Class chips
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RailClass.entries.forEach { rc ->
                    FilterChip(
                        selected = railClass == rc,
                        onClick = { onSelectClass(rc) },
                        label = {
                            Text(rc.code, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("fare_class_${rc.code}")
                    )
                }
            }

            // Quota chips
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(QuotaType.TATKAL, QuotaType.PREMIUM_TATKAL, QuotaType.GENERAL).forEach { q ->
                    FilterChip(
                        selected = quota == q,
                        onClick = { onSelectQuota(q) },
                        label = { Text(q.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier.testTag("fare_quota_${q.code}")
                    )
                }
            }

            // Distance Slider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isHindi) "Distance (approx)" else "Distance (approx)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "$distanceKm km",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Slider(
                    value = distanceKm.toFloat(),
                    onValueChange = { onDistanceChange((it / 25f).roundToInt() * 25) },
                    valueRange = 100f..2600f,
                    modifier = Modifier.testTag("fare_distance_slider")
                )
            }

            // Travelers Stepper & Superfast toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isHindi) "Yatri:" else "Travelers:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    IconButton(
                        onClick = { if (passengersCount > 1) onPassengersChange(passengersCount - 1) },
                        modifier = Modifier.testTag("fare_pax_minus")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease travelers")
                    }
                    Text(
                        text = "$passengersCount",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    IconButton(
                        onClick = {
                            val maxP = if (quota.isTatkal) 4 else 6
                            if (passengersCount < maxP) onPassengersChange(passengersCount + 1)
                        },
                        modifier = Modifier.testTag("fare_pax_plus")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase travelers")
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Superfast", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = isSuperfast,
                        onCheckedChange = onSuperfastToggle,
                        modifier = Modifier.testTag("fare_superfast_switch")
                    )
                }
            }

            OutlinedTextField(
                value = customBaseFareText,
                onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) onCustomBaseFareChange(it) },
                label = { Text(if (isHindi) "Optional: Custom Base Fare (₹)" else "Optional: Custom Base Fare (₹)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fare_custom_base_input")
            )

            if (!fare.tatkalAllowed) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isHindi) {
                                "Indian Railways First AC (1A) mein Tatkal quota nahi hota."
                            } else {
                                "Indian Railways does not offer Tatkal quota in First AC (1A)."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // Itemized Receipt Breakdown
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FareRow("Base Fare (per pax)", "₹${fare.baseFarePerPax}")
                    if (quota.isTatkal && fare.tatkalAllowed) {
                        FareRow("${quota.label} Charge", "₹${fare.tatkalChargePerPax}", highlight = true)
                    }
                    FareRow("Reservation Fee", "₹${fare.reservationChargePerPax}")
                    if (isSuperfast) FareRow("Superfast Surcharge", "₹${fare.superfastChargePerPax}")
                    if (railClass.isAc) FareRow("GST (5% AC)", "₹${fare.gstPerPax}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Estimated Total (${fare.passengers} pax)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = fare.tatkalRuleLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "₹${fare.grandTotal}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("fare_grand_total")
                        )
                    }
                }
            }

            Text(
                text = "*Estimate based on published Indian Railways charge slabs. Exact fare varies by train; verify on irctc.co.in.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FareRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (highlight) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (highlight) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BerthFinderCard(
    isHindi: Boolean,
    coachType: CoachType,
    seatNumberText: String,
    berthResult: com.example.data.BerthLookupResult,
    onSelectCoach: (CoachType) -> Unit,
    onSeatChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AirlineSeatReclineExtra,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isHindi) "Coach Seat & Berth Finder" else "Coach Seat & Berth Finder",
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CoachType.entries.forEach { ct ->
                    FilterChip(
                        selected = coachType == ct,
                        onClick = { onSelectCoach(ct) },
                        label = { Text(ct.label) },
                        modifier = Modifier.testTag("coach_chip_${ct.code}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = seatNumberText,
                    onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) onSeatChange(it) },
                    label = { Text("Seat No. (1–${coachType.maxSeats})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("berth_seat_input")
                )
                IconButton(
                    onClick = {
                        val cur = (seatNumberText.toIntOrNull() ?: 1)
                        if (cur > 1) onSeatChange((cur - 1).toString())
                    },
                    modifier = Modifier.testTag("berth_seat_prev")
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Previous seat")
                }
                IconButton(
                    onClick = {
                        val cur = (seatNumberText.toIntOrNull() ?: 1)
                        if (cur < coachType.maxSeats) onSeatChange((cur + 1).toString())
                    },
                    modifier = Modifier.testTag("berth_seat_next")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Next seat")
                }
            }

            CoachBayVisualizer(coachType = coachType, result = berthResult)
        }
    }
}

@Composable
private fun BookingWindowCard(
    isHindi: Boolean,
    lookupDateIso: String,
    onPickDate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val acOpen = TatkalTimeUtil.tripOpeningEpochMs(lookupDateIso, isAc = true)
    val slOpen = TatkalTimeUtil.tripOpeningEpochMs(lookupDateIso, isAc = false)
    val general60Open = TatkalTimeUtil.offsetIsoDays(lookupDateIso, -60)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = if (isHindi) "Booking Open Date Finder" else "Booking Open Date Finder",
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            OutlinedButton(
                onClick = onPickDate,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("lookup_date_button")
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Journey: ${TatkalTimeUtil.formatIsoDisplay(lookupDateIso)}")
            }

            acOpen?.let {
                WindowResultRow("AC Tatkal (2A/3A/3E/CC/EC)", TatkalTimeUtil.formatShortDateTimeIst(it), MaterialTheme.colorScheme.secondary)
            }
            slOpen?.let {
                WindowResultRow("Non-AC Tatkal (SL / 2S)", TatkalTimeUtil.formatShortDateTimeIst(it), MaterialTheme.colorScheme.primary)
            }
            WindowResultRow("General Quota (60-day ARP)", "$general60Open, 08:00 AM IST", MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
private fun WindowResultRow(
    title: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = accent.copy(alpha = 0.08f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            StatusPill(
                text = "IST",
                containerColor = accent.copy(alpha = 0.16f),
                contentColor = accent
            )
        }
    }
}
