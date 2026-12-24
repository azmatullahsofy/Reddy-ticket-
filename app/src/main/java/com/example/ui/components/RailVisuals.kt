package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BerthLookupResult
import com.example.data.CoachType
import com.example.data.IndianStations
import com.example.data.PassengerEntity
import com.example.data.TatkalFareEstimator
import com.example.data.TripEntity
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RailNavyDark
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SignalSaffron
import com.example.ui.theme.SpaceGroteskFamily
import com.example.util.TatkalTimeUtil

/**
 * Realistic Indian Railways boarding-pass style prep card.
 * Clearly labeled as a Preparation Pass (NOT a real booked ticket).
 */
@Composable
fun PrepTicketPassCard(
    trip: TripEntity,
    passengers: List<PassengerEntity>,
    modifier: Modifier = Modifier
) {
    val fare = TatkalFareEstimator.estimate(
        railClass = trip.railClass,
        quota = trip.quota,
        distanceKm = 950,
        passengers = passengers.size.coerceAtLeast(1)
    )
    val openEpoch = if (trip.quota.isTatkal && fare.tatkalAllowed) {
        TatkalTimeUtil.tripOpeningEpochMs(trip.journeyDateIso, trip.railClass.isAc)
    } else null

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Navy Ticket Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RailNavyDark)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ConfirmationNumber,
                            contentDescription = null,
                            tint = Color(0xFFF97316),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "PREP TICKET · ${trip.quota.label.uppercase()}",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.6.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = trip.classCode,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Route Section
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = trip.fromCode.uppercase(),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = IndianStations.displayName(trip.fromCode),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "to",
                            tint = SignalSaffron,
                            modifier = Modifier.size(20.dp)
                        )
                        if (trip.trainNumber.isNotBlank()) {
                            Text(
                                text = "#${trip.trainNumber}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = trip.toCode.uppercase(),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = IndianStations.displayName(trip.toCode),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            textAlign = TextAlign.End
                        )
                    }
                }

                // Metadata Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TicketMetaCell("JOURNEY DATE", TatkalTimeUtil.formatIsoForIrctc(trip.journeyDateIso))
                    TicketMetaCell("PNR STATUS", "TO BE BOOKED", alignEnd = false)
                    TicketMetaCell(
                        "EST. FARE*",
                        if (fare.tatkalAllowed) "₹${fare.grandTotal}" else "N/A (1A)",
                        alignEnd = true
                    )
                }

                if (openEpoch != null) {
                    Text(
                        text = "Opens: ${TatkalTimeUtil.formatShortDateTimeIst(openEpoch)}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Perforated Tear Line with Side Notches
            val bgNotch = MaterialTheme.colorScheme.background
            val dashColor = MaterialTheme.colorScheme.outline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(22.dp)) {
                    val cy = size.height / 2f
                    drawLine(
                        color = dashColor,
                        start = Offset(22f, cy),
                        end = Offset(size.width - 22f, cy),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)
                    )
                    drawCircle(color = bgNotch, radius = 18f, center = Offset(0f, cy))
                    drawCircle(color = bgNotch, radius = 18f, center = Offset(size.width, cy))
                }
            }

            // Footer: Passengers + Readiness Strip + Disclaimer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (passengers.isEmpty()) "No travelers assigned yet"
                            else passengers.joinToString(", ") { "${it.fullName} (${it.age})" },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "PREP CARD ONLY · NOT VALID FOR TRAVEL",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Decorative Readiness Barcode
                    Canvas(
                        modifier = Modifier
                            .width(64.dp)
                            .height(28.dp)
                    ) {
                        val pattern = listOf(3f, 2f, 5f, 2f, 4f, 6f, 2f, 3f, 5f, 2f, 4f)
                        var x = 0f
                        pattern.forEachIndexed { i, w ->
                            if (i % 2 == 0) {
                                drawRect(
                                    color = if (i == 4) SignalEmerald else Color(0xFF334155),
                                    topLeft = Offset(x, 0f),
                                    size = Size(w * 2f, size.height)
                                )
                            }
                            x += w * 2.1f
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketMetaCell(
    label: String,
    value: String,
    alignEnd: Boolean = false
) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Interactive visual railway coach bay map showing exact highlighted seat position.
 */
@Composable
fun CoachBayVisualizer(
    coachType: CoachType,
    result: BerthLookupResult,
    modifier: Modifier = Modifier
) {
    val start = result.bayStartSeat
    val end = result.bayEndSeat
    val seats = (start..end).toList()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${coachType.code} · BAY #${result.bayNumber}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                StatusPill(
                    text = "${result.berthCode} · ${result.berthName}",
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            }

            if (coachType == CoachType.CC) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    seats.take(3).forEach { s ->
                        SeatBox(
                            seat = s,
                            label = if (s == seats.first()) "W" else if (s == seats[1]) "M" else "A",
                            selected = s == result.seatNumber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "AISLE",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    seats.drop(3).forEach { s ->
                        SeatBox(
                            seat = s,
                            label = if (s == seats.last()) "W" else "A",
                            selected = s == result.seatNumber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                val mainCount = if (coachType == CoachType.SECOND_AC) 4 else 6
                val mainSeats = seats.take(mainCount)
                val sideSeats = seats.drop(mainCount)
                val half = mainCount / 2

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Main compartment (left/right facing)
                    Column(
                        modifier = Modifier.weight(2.2f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            mainSeats.take(half).forEachIndexed { idx, s ->
                                val tag = if (coachType == CoachType.SECOND_AC) {
                                    if (idx == 0) "LB" else "UB"
                                } else {
                                    listOf("LB", "MB", "UB").getOrElse(idx) { "B" }
                                }
                                SeatBox(s, tag, s == result.seatNumber, Modifier.weight(1f))
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            mainSeats.drop(half).forEachIndexed { idx, s ->
                                val tag = if (coachType == CoachType.SECOND_AC) {
                                    if (idx == 0) "LB" else "UB"
                                } else {
                                    listOf("LB", "MB", "UB").getOrElse(idx) { "B" }
                                }
                                SeatBox(s, tag, s == result.seatNumber, Modifier.weight(1f))
                            }
                        }
                    }

                    // Aisle strip
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(86.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(72.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), CircleShape)
                        )
                    }

                    // Side berths
                    Column(
                        modifier = Modifier.weight(0.95f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sideSeats.getOrNull(0)?.let { s ->
                            SeatBox(s, "SL", s == result.seatNumber, Modifier.fillMaxWidth())
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        sideSeats.getOrNull(1)?.let { s ->
                            SeatBox(s, "SU", s == result.seatNumber, Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            Text(
                text = result.note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SeatBox(
    seat: Int,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) SignalSaffron else MaterialTheme.colorScheme.surface
    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
    val border = if (selected) SignalSaffron else MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(10.dp))
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = seat.toString(),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = fg
        )
        Text(
            text = label,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 9.sp,
            color = fg.copy(alpha = 0.85f)
        )
    }
}
