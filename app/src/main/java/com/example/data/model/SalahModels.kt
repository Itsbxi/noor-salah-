package com.example.data.model

enum class PrayerName(
    val displayName: String,
    val arabicName: String,
    val isObligatory: Boolean = true,
) {
    FAJR("Fajr", "الفجر"),
    SUNRISE("Sunrise", "الشروق", isObligatory = false),
    DHUHR("Dhuhr", "الظهر"),
    ASR("Asr", "العصر"),
    MAGHRIB("Maghrib", "المغرب"),
    ISHA("Isha", "العشاء");

    companion object {
        val obligatory: List<PrayerName> = entries.filter { it.isObligatory }
        fun fromKey(key: String): PrayerName = entries.firstOrNull { it.name == key } ?: FAJR
    }
}

enum class PrayerStatus(val code: Int, val label: String) {
    UNLOGGED(0, "Not logged"),
    ON_TIME(1, "On time"),
    LATE(2, "Late / Qada"),
    MISSED(3, "Missed");

    companion object {
        fun fromCode(code: Int): PrayerStatus = entries.firstOrNull { it.code == code } ?: UNLOGGED
    }
}

enum class CalculationMethod(
    val id: String,
    val displayName: String,
    val fajrAngle: Double,
    val ishaAngle: Double? = null,
    val ishaMinutesAfterMaghrib: Int? = null,
) {
    MWL("mwl", "Muslim World League", 18.0, ishaAngle = 17.0),
    ISNA("isna", "ISNA (North America)", 15.0, ishaAngle = 15.0),
    UMM_AL_QURA("umm_al_qura", "Umm al-Qura (Makkah)", 18.5, ishaMinutesAfterMaghrib = 90),
    EGYPT("egypt", "Egyptian General Authority", 19.5, ishaAngle = 17.5),
    KARACHI("karachi", "Univ. of Islamic Sciences (Karachi)", 18.0, ishaAngle = 18.0),
    TEHRAN("tehran", "Inst. of Geophysics (Tehran)", 17.7, ishaAngle = 14.0);

    companion object {
        fun fromId(id: String): CalculationMethod = entries.firstOrNull { it.id == id } ?: ISNA
    }
}

enum class AsrSchool(val id: String, val displayName: String, val shadowFactor: Int) {
    STANDARD("standard", "Standard (Shafi'i, Maliki, Hanbali)", 1),
    HANAFI("hanafi", "Hanafi", 2);

    companion object {
        fun fromId(id: String): AsrSchool = entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

enum class AzanSoundStyle(val id: String, val displayName: String, val subtitle: String) {
    MELODIC("melodic", "Melodic Hijaz Chime", "Warm Maqam-inspired harmonic call"),
    TAKBIR("takbir", "Soft Takbir Tone", "Gentle three-note reminder"),
    BELL("bell", "Quiet Bell", "Minimal serene chime"),
    SILENT("silent", "Silent / Vibrate", "Notification banner only");

    companion object {
        fun fromId(id: String): AzanSoundStyle = entries.firstOrNull { it.id == id } ?: MELODIC
    }
}

data class PrayerTimeEntry(
    val prayer: PrayerName,
    val epochMillis: Long,
    val formattedTime: String,
    val isNext: Boolean = false,
    val isPassed: Boolean = false,
)

data class CityPreset(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
)

val WORLD_CITIES: List<CityPreset> = listOf(
    CityPreset("Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
    CityPreset("Madinah", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
    CityPreset("San Francisco", "USA", 37.7749, -122.4194, "America/Los_Angeles"),
    CityPreset("New York", "USA", 40.7128, -74.0060, "America/New_York"),
    CityPreset("Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
    CityPreset("London", "United Kingdom", 51.5072, -0.1276, "Europe/London"),
    CityPreset("Paris", "France", 48.8566, 2.3522, "Europe/Paris"),
    CityPreset("Istanbul", "Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
    CityPreset("Cairo", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
    CityPreset("Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
    CityPreset("Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
    CityPreset("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
    CityPreset("Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
    CityPreset("Tokyo", "Japan", 35.6762, 139.6503, "Asia/Tokyo"),
)

enum class QuranTranslation(val code: String, val label: String, val apiEdition: String) {
    ENGLISH_SAHIH("en_sahih", "Saheeh Int'l", "en.sahih"),
    ENGLISH_YUSUF("en_yusuf", "Yusuf Ali", "en.yusufali"),
    FRENCH("fr_hamid", "Français", "fr.hamidullah");

    companion object {
        fun fromCode(code: String): QuranTranslation =
            entries.firstOrNull { it.code == code } ?: ENGLISH_SAHIH
    }
}

enum class QuranReciter(val id: String, val displayName: String, val style: String) {
    ALAFASY("ar.alafasy", "Mishary Alafasy", "Murattal • Warm & melodic"),
    ABDUL_BASIT("ar.abdulbasitmurattal", "Abdul Basit", "Murattal • Classic resonant"),
    HUSARY("ar.husary", "Mahmoud Al-Husary", "Murattal • Clear measured pace");

    companion object {
        fun fromId(id: String): QuranReciter = entries.firstOrNull { it.id == id } ?: ALAFASY
    }
}

data class AyahItem(
    val numberInSurah: Int,
    val arabic: String,
    val transliteration: String,
    val translations: Map<QuranTranslation, String>,
)

data class SurahSummary(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val meaningEnglish: String,
    val revelationType: String,
    val ayahCount: Int,
    val hasBundledText: Boolean = false,
)
