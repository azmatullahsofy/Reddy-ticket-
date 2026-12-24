package com.example.data

import kotlin.math.ceil
import kotlin.math.roundToInt

data class TrainPreset(
    val number: String,
    val name: String,
    val fromCode: String,
    val toCode: String,
    val defaultClass: RailClass,
    val distanceKm: Int,
    val departureHint: String
)

object PopularTrains {
    val list: List<TrainPreset> = listOf(
        TrainPreset("12952", "Mumbai Tejas Rajdhani", "NDLS", "MMCT", RailClass.THIRD_AC, 1384, "16:55"),
        TrainPreset("12302", "Howrah Rajdhani Exp", "NDLS", "HWH", RailClass.THIRD_AC, 1451, "16:50"),
        TrainPreset("22436", "Vande Bharat Exp", "NDLS", "BSB", RailClass.CHAIR_CAR, 759, "06:00"),
        TrainPreset("12002", "Bhopal Shatabdi Exp", "NDLS", "RKMP", RailClass.CHAIR_CAR, 709, "06:00"),
        TrainPreset("12622", "Tamil Nadu Express", "NDLS", "MAS", RailClass.SLEEPER, 2182, "21:05"),
        TrainPreset("12628", "Karnataka Express", "NDLS", "SBC", RailClass.SLEEPER, 2419, "20:20"),
        TrainPreset("12904", "Golden Temple Mail", "ASR", "MMCT", RailClass.THIRD_AC, 1893, "18:55"),
        TrainPreset("12394", "Sampoorna Kranti Exp", "NDLS", "RJPB", RailClass.SLEEPER, 1004, "17:30"),
        TrainPreset("12802", "Purushottam Express", "NDLS", "BBS", RailClass.THIRD_AC, 1796, "22:40"),
        TrainPreset("12430", "Lucknow AC SF Exp", "NDLS", "LKO", RailClass.THIRD_AC, 513, "23:25"),
        TrainPreset("12556", "Gorakhdham Express", "NDLS", "GKP", RailClass.SLEEPER, 749, "16:35"),
        TrainPreset("12260", "Sealdah Duronto Exp", "NDLS", "SDAH", RailClass.SECOND_AC, 1451, "19:45")
    )
}

data class FareBreakdown(
    val railClass: RailClass,
    val quota: QuotaType,
    val distanceKm: Int,
    val passengers: Int,
    val tatkalAllowed: Boolean,
    val baseFarePerPax: Int,
    val tatkalChargePerPax: Int,
    val reservationChargePerPax: Int,
    val superfastChargePerPax: Int,
    val gstPerPax: Int,
    val totalPerPax: Int,
    val grandTotal: Int,
    val tatkalRuleLabel: String
)

/**
 * Estimates fares using published Indian Railways class charge slabs (approximate base rate per km,
 * official Tatkal percentage + min/max caps, reservation fee, superfast fee, and 5% AC GST).
 * Always verify final exact fare on the official IRCTC portal.
 */
object TatkalFareEstimator {
    fun estimate(
        railClass: RailClass,
        quota: QuotaType,
        distanceKm: Int,
        passengers: Int,
        isSuperfast: Boolean = true,
        customBaseFarePerPax: Int? = null
    ): FareBreakdown {
        val km = distanceKm.coerceIn(50, 4500)
        val pax = passengers.coerceIn(1, if (quota.isTatkal) 4 else 6)
        val tatkalAllowed = !(quota.isTatkal && railClass == RailClass.FIRST_AC)

        val basePerKm = when (railClass) {
            RailClass.FIRST_AC -> 3.05
            RailClass.EXEC_CHAIR -> 2.80
            RailClass.SECOND_AC -> 1.85
            RailClass.THIRD_AC -> 1.28
            RailClass.THIRD_ECONOMY -> 1.15
            RailClass.CHAIR_CAR -> 1.22
            RailClass.SLEEPER -> 0.50
            RailClass.SECOND_SITTING -> 0.30
        }

        val minBaseFare = when (railClass) {
            RailClass.FIRST_AC -> 1080
            RailClass.EXEC_CHAIR -> 750
            RailClass.SECOND_AC -> 620
            RailClass.THIRD_AC -> 430
            RailClass.THIRD_ECONOMY -> 390
            RailClass.CHAIR_CAR -> 260
            RailClass.SLEEPER -> 125
            RailClass.SECOND_SITTING -> 50
        }

        val baseFare = customBaseFarePerPax?.coerceAtLeast(30)
            ?: roundTo5((km * basePerKm).roundToInt().coerceAtLeast(minBaseFare))

        val reservation = when (railClass) {
            RailClass.FIRST_AC -> 60
            RailClass.SECOND_AC, RailClass.EXEC_CHAIR -> 50
            RailClass.THIRD_AC, RailClass.THIRD_ECONOMY, RailClass.CHAIR_CAR -> 40
            RailClass.SLEEPER -> 20
            RailClass.SECOND_SITTING -> 15
        }

        val superfast = if (!isSuperfast) 0 else when (railClass) {
            RailClass.FIRST_AC, RailClass.SECOND_AC, RailClass.EXEC_CHAIR -> 75
            RailClass.THIRD_AC, RailClass.THIRD_ECONOMY, RailClass.CHAIR_CAR -> 45
            RailClass.SLEEPER -> 30
            RailClass.SECOND_SITTING -> 15
        }

        val (tatkalPct, tatkalMin, tatkalMax, ruleText) = when (railClass) {
            RailClass.FIRST_AC -> Quad(0.0, 0, 0, "Not available in First AC (1A)")
            RailClass.EXEC_CHAIR -> Quad(0.30, 400, 500, "30% of base (Min ₹400 / Max ₹500)")
            RailClass.SECOND_AC -> Quad(0.30, 400, 500, "30% of base (Min ₹400 / Max ₹500)")
            RailClass.THIRD_AC -> Quad(0.30, 300, 400, "30% of base (Min ₹300 / Max ₹400)")
            RailClass.THIRD_ECONOMY -> Quad(0.30, 300, 400, "30% of base (Min ₹300 / Max ₹400)")
            RailClass.CHAIR_CAR -> Quad(0.30, 125, 225, "30% of base (Min ₹125 / Max ₹225)")
            RailClass.SLEEPER -> Quad(0.30, 100, 200, "30% of base (Min ₹100 / Max ₹200)")
            RailClass.SECOND_SITTING -> Quad(0.10, 10, 15, "10% of base (Min ₹10 / Max ₹15)")
        }

        val tatkalCharge = if (quota.isTatkal && tatkalAllowed) {
            val raw = (baseFare * tatkalPct).roundToInt().coerceIn(tatkalMin, tatkalMax)
            if (quota == QuotaType.PREMIUM_TATKAL) (raw * 1.25).roundToInt() else raw
        } else 0

        val subtotal = baseFare + tatkalCharge + reservation + superfast
        val gst = if (railClass.isAc) ceil(subtotal * 0.05).toInt() else 0
        val totalPerPax = subtotal + gst

        return FareBreakdown(
            railClass = railClass,
            quota = quota,
            distanceKm = km,
            passengers = pax,
            tatkalAllowed = tatkalAllowed,
            baseFarePerPax = baseFare,
            tatkalChargePerPax = tatkalCharge,
            reservationChargePerPax = reservation,
            superfastChargePerPax = superfast,
            gstPerPax = gst,
            totalPerPax = totalPerPax,
            grandTotal = totalPerPax * pax,
            tatkalRuleLabel = if (quota == QuotaType.PREMIUM_TATKAL && tatkalAllowed) {
                "Dynamic pricing (starts above $ruleText)"
            } else ruleText
        )
    }

    private fun roundTo5(value: Int): Int = ((value + 2) / 5) * 5

    private data class Quad(val pct: Double, val min: Int, val max: Int, val text: String)
}

enum class CoachType(val code: String, val label: String, val maxSeats: Int, val seatsPerBay: Int) {
    SL("SL", "Sleeper (72)", 72, 8),
    THIRD_AC("3A", "AC 3-Tier (64)", 64, 8),
    SECOND_AC("2A", "AC 2-Tier (46)", 46, 6),
    CC("CC", "Chair Car (78)", 78, 5)
}

data class BerthLookupResult(
    val seatNumber: Int,
    val bayNumber: Int,
    val berthCode: String,
    val berthName: String,
    val slotInBay: Int, // 0..seatsPerBay-1
    val bayStartSeat: Int,
    val bayEndSeat: Int,
    val note: String
)

object CoachBerthFinder {
    fun lookup(coachType: CoachType, rawSeat: Int): BerthLookupResult {
        val seat = rawSeat.coerceIn(1, coachType.maxSeats)
        val bayIdx = (seat - 1) / coachType.seatsPerBay
        val slot = (seat - 1) % coachType.seatsPerBay
        val bayStart = bayIdx * coachType.seatsPerBay + 1
        val bayEnd = ((bayIdx + 1) * coachType.seatsPerBay).coerceAtMost(coachType.maxSeats)

        return when (coachType) {
            CoachType.SL, CoachType.THIRD_AC -> {
                val (code, name, note) = when (slot) {
                    0, 3 -> Triple("LB", "Lower Berth", "Best for comfort & easy access")
                    1, 4 -> Triple("MB", "Middle Berth", "Folds during daytime (06:00–22:00)")
                    2, 5 -> Triple("UB", "Upper Berth", "Quiet, sleep anytime")
                    6 -> Triple("SL", "Side Lower", "Window view, full length")
                    else -> Triple("SU", "Side Upper", "Private upper side berth")
                }
                BerthLookupResult(seat, bayIdx + 1, code, name, slot, bayStart, bayEnd, note)
            }

            CoachType.SECOND_AC -> {
                val (code, name, note) = when (slot) {
                    0, 2 -> Triple("LB", "Lower Berth", "Spacious curtain-side lower berth")
                    1, 3 -> Triple("UB", "Upper Berth", "Wide upper berth")
                    4 -> Triple("SL", "Side Lower", "Large window side lower")
                    else -> Triple("SU", "Side Upper", "Private side upper")
                }
                BerthLookupResult(seat, bayIdx + 1, code, name, slot, bayStart, bayEnd, note)
            }

            CoachType.CC -> {
                val (code, name, note) = when (slot) {
                    0, 4 -> Triple("WS", "Window Seat", "Window side (3+2 layout)")
                    1 -> Triple("MS", "Middle Seat", "Between window & aisle")
                    else -> Triple("AS", "Aisle Seat", "Easy legroom & exit access")
                }
                BerthLookupResult(seat, bayIdx + 1, code, name, slot, bayStart, bayEnd, note)
            }
        }
    }
}
