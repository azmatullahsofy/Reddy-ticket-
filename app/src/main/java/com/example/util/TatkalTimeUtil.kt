package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object TatkalTimeUtil {
    val IST_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    private fun istCalendar(epochMs: Long = System.currentTimeMillis()): Calendar =
        Calendar.getInstance(IST_ZONE).apply { timeInMillis = epochMs }

    fun formatIstClock(epochMs: Long, includeTenths: Boolean = false): String {
        val cal = istCalendar(epochMs)
        val hh = cal.get(Calendar.HOUR_OF_DAY)
        val mm = cal.get(Calendar.MINUTE)
        val ss = cal.get(Calendar.SECOND)
        return if (includeTenths) {
            val d = cal.get(Calendar.MILLISECOND) / 100
            String.format(Locale.US, "%02d:%02d:%02d.%d", hh, mm, ss, d)
        } else {
            String.format(Locale.US, "%02d:%02d:%02d", hh, mm, ss)
        }
    }

    fun formatIstDate(epochMs: Long): String {
        val fmt = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return fmt.format(epochMs)
    }

    fun todayIsoIst(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return fmt.format(System.currentTimeMillis())
    }

    fun offsetDaysIsoIst(daysFromToday: Int): String {
        val cal = istCalendar()
        cal.add(Calendar.DAY_OF_YEAR, daysFromToday)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return fmt.format(cal.timeInMillis)
    }

    fun parseIsoToEpochMidnightIst(isoDate: String): Long? {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = IST_ZONE
                isLenient = false
            }
            fmt.parse(isoDate)?.time
        } catch (_: Exception) {
            null
        }
    }

    fun formatIsoDisplay(isoDate: String): String {
        val epoch = parseIsoToEpochMidnightIst(isoDate) ?: return isoDate
        val fmt = SimpleDateFormat("dd MMM yyyy (EEE)", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return fmt.format(epoch)
    }

    fun offsetIsoDays(isoDate: String, deltaDays: Int): String {
        val epoch = parseIsoToEpochMidnightIst(isoDate) ?: return isoDate
        val cal = istCalendar(epoch)
        cal.add(Calendar.DAY_OF_YEAR, deltaDays)
        val fmt = SimpleDateFormat("dd MMM yyyy (EEE)", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return fmt.format(cal.timeInMillis)
    }

    fun formatIsoForIrctc(isoDate: String): String {
        val epoch = parseIsoToEpochMidnightIst(isoDate) ?: return isoDate
        val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return fmt.format(epoch)
    }

    /**
     * Calculates the exact next daily Tatkal opening window in IST.
     * AC Classes: 10:00 AM IST | Non-AC Classes (SL/2S): 11:00 AM IST.
     * If current time is within the 30-min active window (e.g., 10:00-10:30), returns live=true.
     */
    data class SlotWindowInfo(
        val targetEpochMs: Long,
        val remainingMs: Long,
        val isLiveWindow: Boolean,
        val isTomorrow: Boolean,
        val windowHourIst: Int
    )

    fun nextDailySlotWindow(isAc: Boolean, nowMs: Long = System.currentTimeMillis()): SlotWindowInfo {
        val hour = if (isAc) 10 else 11
        val cal = istCalendar(nowMs)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val todayOpenMs = cal.timeInMillis
        val liveEndMs = todayOpenMs + 30 * 60_000L

        return when {
            nowMs < todayOpenMs -> SlotWindowInfo(
                targetEpochMs = todayOpenMs,
                remainingMs = todayOpenMs - nowMs,
                isLiveWindow = false,
                isTomorrow = false,
                windowHourIst = hour
            )
            nowMs <= liveEndMs -> SlotWindowInfo(
                targetEpochMs = todayOpenMs,
                remainingMs = liveEndMs - nowMs,
                isLiveWindow = true,
                isTomorrow = false,
                windowHourIst = hour
            )
            else -> {
                cal.add(Calendar.DAY_OF_YEAR, 1)
                val tomorrowOpenMs = cal.timeInMillis
                SlotWindowInfo(
                    targetEpochMs = tomorrowOpenMs,
                    remainingMs = tomorrowOpenMs - nowMs,
                    isLiveWindow = false,
                    isTomorrow = true,
                    windowHourIst = hour
                )
            }
        }
    }

    /**
     * Indian Railways rule: Tatkal opens 1 day prior to journey date from train origin station
     * at 10:00 AM IST (AC) or 11:00 AM IST (SL / 2S).
     */
    fun tripOpeningEpochMs(journeyDateIso: String, isAc: Boolean): Long? {
        val midnight = parseIsoToEpochMidnightIst(journeyDateIso) ?: return null
        val cal = istCalendar(midnight)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        cal.set(Calendar.HOUR_OF_DAY, if (isAc) 10 else 11)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun formatShortDateTimeIst(epochMs: Long): String {
        val fmt = SimpleDateFormat("dd MMM, hh:mm a 'IST'", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return fmt.format(epochMs)
    }

    fun formatCountdown(ms: Long): String {
        val totalSeconds = abs(ms) / 1000L
        val days = totalSeconds / 86_400L
        val hours = (totalSeconds % 86_400L) / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L
        return if (days > 0) {
            String.format(Locale.US, "%dd %02dh %02dm", days, hours, minutes)
        } else {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        }
    }

    fun millisToUtcDatePicker(isoDate: String): Long {
        val parts = isoDate.split("-")
        if (parts.size != 3) return System.currentTimeMillis()
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(parts[0].toIntOrNull() ?: 2026, (parts[1].toIntOrNull() ?: 1) - 1, parts[2].toIntOrNull() ?: 1)
        }
        return cal.timeInMillis
    }

    fun utcDatePickerToIso(utcMillis: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(utcMillis)
    }
}
