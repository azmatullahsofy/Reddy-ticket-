package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BerthPreference
import com.example.data.GenderOption
import com.example.data.IndianStations
import com.example.ui.TatkalUiState
import com.example.ui.components.EmptyIllustrationCard
import com.example.ui.components.PrepTicketPassCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppCopy
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.util.TatkalTimeUtil
import kotlinx.coroutines.delay
import java.util.Locale

private data class DeckFieldItem(
    val key: String,
    val label: String,
    val value: String,
    val hint: String = ""
)

private val preRushChecklistItems = listOf(
    "net" to "High-speed internet / 5G or Wi-Fi verified",
    "login" to "Log into official irctc.co.in 2 mins before opening",
    "aadhaar" to "IRCTC account Aadhaar verified for Tatkal",
    "wallet" to "eWallet balance / UPI app ready"
)

@Composable
fun SpeedDeckScreen(
    state: TatkalUiState,
    copy: AppCopy,
    onToggleDeckItem: (String) -> Unit,
    onResetChecked: () -> Unit,
    onToggleChecklist: (String) -> Unit,
    onAddFirstTrip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trip = state.activeTrip
    val passengers = state.activeTripPassengers

    // Interactive Practice Rush Simulator (counts down 10.0s -> 0.0s locally)
    var practiceRunning by remember { mutableStateOf(false) }
    var practiceTenths by remember { mutableIntStateOf(100) }

    LaunchedEffect(practiceRunning) {
        if (practiceRunning) {
            practiceTenths = 100
            while (practiceTenths > 0 && practiceRunning) {
                delay(100L)
                practiceTenths -= 1
            }
            practiceRunning = false
        }
    }

    val deckItems = mutableListOf<DeckFieldItem>()
    if (trip != null) {
        deckItems.add(DeckFieldItem("from", "FROM STATION", trip.fromCode, IndianStations.displayName(trip.fromCode)))
        deckItems.add(DeckFieldItem("to", "TO STATION", trip.toCode, IndianStations.displayName(trip.toCode)))
        if (trip.boardingCode.isNotBlank()) {
            deckItems.add(DeckFieldItem("boarding", "BOARDING", trip.boardingCode, IndianStations.displayName(trip.boardingCode)))
        }
        deckItems.add(
            DeckFieldItem(
                "date",
                "JOURNEY DATE (IRCTC)",
                TatkalTimeUtil.formatIsoForIrctc(trip.journeyDateIso),
                TatkalTimeUtil.formatIsoDisplay(trip.journeyDateIso)
            )
        )
        if (trip.trainNumber.isNotBlank()) {
            deckItems.add(DeckFieldItem("train", "TRAIN NUMBER", trip.trainNumber, trip.trainName.ifBlank { "Express" }))
        }
        deckItems.add(DeckFieldItem("class_quota", "CLASS & QUOTA", "${trip.classCode} / ${trip.quotaCode}", trip.railClass.label))
        passengers.forEachIndexed { idx, p ->
            val gender = GenderOption.fromCode(p.genderCode).code
            val berth = BerthPreference.fromCode(p.berthCode).label
            deckItems.add(
                DeckFieldItem(
                    key = "pax_name_${p.id}",
                    label = "TRAVELER ${idx + 1} NAME",
                    value = p.fullName,
                    hint = "${p.age} yrs · $gender · $berth"
                )
            )
            deckItems.add(
                DeckFieldItem(
                    key = "pax_age_${p.id}",
                    label = "TRAVELER ${idx + 1} AGE",
                    value = p.age.toString(),
                    hint = "Gender: $gender"
                )
            )
        }
        if (trip.upiHandle.isNotBlank()) {
            deckItems.add(
                DeckFieldItem(
                    key = "upi",
                    label = "UPI ID / VPA",
                    value = trip.upiHandle,
                    hint = trip.paymentMethod.label
                )
            )
        }
    }

    val doneCount = deckItems.count { state.checkedDeckKeys.contains(it.key) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = copy.deckTitle,
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = if (trip != null) {
                                    "${trip.fromCode}→${trip.toCode} · ${trip.classCode} · ${if (trip.railClass.isAc) "10:00 AM" else "11:00 AM"} IST"
                                } else copy.deckSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondary
                        ) {
                            Text(
                                text = TatkalTimeUtil.formatIstClock(state.nowIstEpochMs, includeTenths = true),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("deck_ist_clock")
                            )
                        }
                    }

                    if (deckItems.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { doneCount.toFloat() / deckItems.size.coerceAtLeast(1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = MaterialTheme.colorScheme.tertiary,
                                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)
                            )
                            Text(
                                text = "$doneCount/${deckItems.size} ready",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            IconButton(
                                onClick = onResetChecked,
                                modifier = Modifier.testTag("deck_reset_copied")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Reset checked markers",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Practice 10s Rush Drill Card
                item {
                    val secText = String.format(Locale.US, "%.1fs", practiceTenths / 10f)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = if (practiceRunning) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else if (practiceTenths == 0) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (practiceRunning) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Column {
                                    Text(
                                        text = if (practiceRunning) "RUSH PRACTICE LIVE!"
                                        else if (practiceTenths == 0) "WINDOW OPEN! (Practice)"
                                        else "10s Rush Practice Drill",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Countdown: $secText",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    if (practiceRunning) {
                                        practiceRunning = false
                                        practiceTenths = 100
                                    } else {
                                        onResetChecked()
                                        practiceRunning = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("practice_rush_button")
                            ) {
                                Icon(
                                    imageVector = if (practiceRunning) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (practiceRunning) "Stop" else "Start")
                            }
                        }
                    }
                }

                if (trip == null) {
                    item {
                        EmptyIllustrationCard(
                            title = copy.noTripTitle,
                            body = copy.noTripBody,
                            ctaLabel = copy.addFirstTrip,
                            onCtaClick = onAddFirstTrip,
                            ctaTestTag = "deck_add_first_trip"
                        )
                    }
                } else {
                    item {
                        PrepTicketPassCard(trip = trip, passengers = passengers)
                    }

                    item {
                        Text(
                            text = "Tap each field to mark DONE as you enter it manually on official irctc.co.in.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    items(deckItems, key = { it.key }) { item ->
                        val checked = state.checkedDeckKeys.contains(item.key)
                        DeckFieldTile(
                            item = item,
                            checked = checked,
                            onClick = { onToggleDeckItem(item.key) }
                        )
                    }

                    if (trip.prepNote.isNotBlank()) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                            ) {
                                Text(
                                    text = "Note: ${trip.prepNote}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = copy.checklistTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            preRushChecklistItems.forEach { (key, label) ->
                                val checked = state.checkedPreFlightKeys.contains(key)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onToggleChecklist(key) }
                                        .padding(vertical = 2.dp)
                                        .testTag("checklist_row_$key"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { onToggleChecklist(key) }
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = "Official portal: www.irctc.co.in (open manually in your browser)",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun DeckFieldTile(
    item: DeckFieldItem,
    checked: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.tertiary
        else MaterialTheme.colorScheme.outlineVariant,
        label = "deck_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f)
        else MaterialTheme.colorScheme.surface,
        label = "deck_bg"
    )

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = bgColor,
        border = BorderStroke(if (checked) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("copy_tile_${item.key}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.label,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = item.value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (item.hint.isNotBlank()) {
                    Text(
                        text = item.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (checked) {
                StatusPill(
                    text = "DONE",
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = "Mark ${item.label} done",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
