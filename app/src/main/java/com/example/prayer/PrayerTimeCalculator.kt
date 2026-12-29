package com.example.prayer

import com.example.data.model.AsrSchool
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerName
import com.example.data.model.PrayerTimeEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure offline astronomical prayer time & Qibla calculator based on
 * Jean Meeus solar position equations and standard Islamic calculation conventions.
 */
object PrayerTimeCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    fun calculateDailyTimes(
        year: Int,
        month: Int, // 1..12
        day: Int,   // 1..31
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod,
        asrSchool: AsrSchool,
        use24Hour: Boolean = false,
        nowMillis: Long = System.currentTimeMillis(),
    ): List<PrayerTimeEntry> {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val dayCal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(dayCal.timeInMillis) / 3_600_000.0
        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        val (decl, eqTime) = sunPosition(jd + 0.5)
        val solarNoonHours = 12.0 + tzOffsetHours - longitude / 15.0 - eqTime

        val fajrOffset = sunAngleTimeOffset(method.fajrAngle, latitude, decl)
        val sunriseOffset = sunAngleTimeOffset(0.833, latitude, decl)
        val asrOffset = asrTimeOffset(asrSchool.shadowFactor, latitude, decl)
        val sunsetOffset = sunriseOffset
        val ishaHours = if (method.ishaMinutesAfterMaghrib != null) {
            solarNoonHours + sunsetOffset + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            val angle = method.ishaAngle ?: 17.0
            solarNoonHours + sunAngleTimeOffset(angle, latitude, decl)
        }

        val hoursMap = listOf(
            PrayerName.FAJR to (solarNoonHours - fajrOffset),
            PrayerName.SUNRISE to (solarNoonHours - sunriseOffset),
            PrayerName.DHUHR to (solarNoonHours + 0.0167), // slight 1-min safety after zenith
            PrayerName.ASR to (solarNoonHours + asrOffset),
            PrayerName.MAGHRIB to (solarNoonHours + sunsetOffset),
            PrayerName.ISHA to ishaHours,
        )

        val formatter = SimpleDateFormat(
            if (use24Hour) "HH:mm" else "h:mm a",
            Locale.getDefault(),
        ).apply { timeZone = tz }

        val entries = hoursMap.map { (prayer, hours) ->
            val epoch = hoursToEpoch(year, month, day, hours, tz)
            PrayerTimeEntry(
                prayer = prayer,
                epochMillis = epoch,
                formattedTime = formatter.format(Date(epoch)),
                isPassed = epoch <= nowMillis,
            )
        }

        // Determine the single next obligatory prayer (or highlight Fajr if all passed)
        val nextIndex = entries.indexOfFirst { it.prayer.isObligatory && it.epochMillis > nowMillis }
        return entries.mapIndexed { idx, entry ->
            entry.copy(isNext = idx == nextIndex)
        }
    }

    fun formatTime(epochMillis: Long, timeZoneId: String, use24Hour: Boolean = false): String {
        val formatter = SimpleDateFormat(
            if (use24Hour) "HH:mm" else "h:mm a",
            Locale.getDefault(),
        ).apply { timeZone = TimeZone.getTimeZone(timeZoneId) }
        return formatter.format(Date(epochMillis))
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val dLng = Math.toRadians(KAABA_LNG - longitude)
        val y = sin(dLng)
        val x = cos(lat1) * tan(lat2) - sin(lat1) * cos(dLng)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun distanceToKaabaKm(latitude: Double, longitude: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLng = Math.toRadians(KAABA_LNG - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return earthRadiusKm * c
    }

    /**
     * Converts a Gregorian date to a human-readable Hijri (Islamic tabular) date string.
     */
    fun getHijriDateString(calendar: Calendar): String {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)
        val jd = gregorianToJd(year, month, day)

        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0).toInt()) * (floor((50 * l2) / 17719.0).toInt()) +
            (floor(l2 / 5670.0).toInt()) * (floor((43 * l2) / 15238.0).toInt())
        val l3 = l2 - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val hMonth = floor((24 * l3) / 709.0).toInt()
        val hDay = l3 - floor((709 * hMonth) / 24.0).toInt()
        val hYear = 30 * n + j - 30

        val monthNames = arrayOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah",
        )
        val monthName = monthNames.getOrElse(hMonth - 1) { "Muharram" }
        return "$hDay $monthName $hYear AH"
    }

    private fun gregorianToJd(y: Int, m: Int, d: Int): Int {
        val a = (14 - m) / 12
        val y2 = y + 4800 - a
        val m2 = m + 12 * a - 3
        return d + (153 * m2 + 2) / 5 + 365 * y2 + y2 / 4 - y2 / 100 + y2 / 400 - 32045
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dSin(g) + 0.020 * dSin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = dAtan2(dCos(e) * dSin(l), dCos(l)) / 15.0
        val decl = dAsin(dSin(e) * dSin(l))
        val eqTime = (q / 15.0) - fixHour(ra)
        return decl to eqTime
    }

    private fun sunAngleTimeOffset(angle: Double, lat: Double, decl: Double): Double {
        val num = -dSin(angle) - dSin(lat) * dSin(decl)
        val den = dCos(lat) * dCos(decl)
        val ratio = (num / den).coerceIn(-0.9999, 0.9999)
        return Math.toDegrees(acos(ratio)) / 15.0
    }

    private fun asrTimeOffset(shadowFactor: Int, lat: Double, decl: Double): Double {
        val angle = -dAcot(shadowFactor + dTan(kotlin.math.abs(lat - decl)))
        return sunAngleTimeOffset(angle, lat, decl)
    }

    private fun hoursToEpoch(year: Int, month: Int, day: Int, hours: Double, tz: TimeZone): Long {
        val normalized = fixHour(hours)
        val totalMinutes = Math.round(normalized * 60.0).toInt()
        val hh = (totalMinutes / 60).coerceIn(0, 23)
        val mm = (totalMinutes % 60).coerceIn(0, 59)
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hh)
            set(Calendar.MINUTE, mm)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun dSin(deg: Double) = sin(Math.toRadians(deg))
    private fun dCos(deg: Double) = cos(Math.toRadians(deg))
    private fun dTan(deg: Double) = tan(Math.toRadians(deg))
    private fun dAsin(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun dAtan2(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun dAcot(x: Double) = Math.toDegrees(atan(1.0 / x))

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(a: Double): Double {
        val res = a - 24.0 * floor(a / 24.0)
        return if (res < 0) res + 24.0 else res
    }
}
