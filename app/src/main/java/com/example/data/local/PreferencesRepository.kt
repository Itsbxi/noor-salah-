package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AsrSchool
import com.example.data.model.AzanSoundStyle
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerName
import com.example.data.model.QuranReciter
import com.example.data.model.QuranTranslation
import com.example.sound.SoundPack
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.salahPrefs: DataStore<Preferences> by preferencesDataStore(name = "noor_salah_prefs")

data class UserPreferences(
    val palette: AppThemePalette = AppThemePalette.EMERALD,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val soundEnabled: Boolean = true,
    val soundPack: SoundPack = SoundPack.CHIPTUNE,
    val soundVolume: Float = 0.65f,
    val cityName: String = "San Francisco",
    val latitude: Double = 37.7749,
    val longitude: Double = -122.4194,
    val timeZoneId: String = "America/Los_Angeles",
    val calcMethod: CalculationMethod = CalculationMethod.ISNA,
    val asrSchool: AsrSchool = AsrSchool.STANDARD,
    val azanSoundStyle: AzanSoundStyle = AzanSoundStyle.MELODIC,
    val azanLeadMinutes: Int = 0,
    val enabledAzanPrayers: Set<PrayerName> = PrayerName.obligatory.toSet(),
    val arabicFontSizeSp: Float = 28f,
    val selectedTranslation: QuranTranslation = QuranTranslation.ENGLISH_SAHIH,
    val showTransliteration: Boolean = true,
    val showTranslation: Boolean = true,
    val selectedReciter: QuranReciter = QuranReciter.ALAFASY,
    val lastReadSurah: Int = 1,
    val use24Hour: Boolean = false,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val PALETTE = stringPreferencesKey("palette")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_PACK = stringPreferencesKey("sound_pack")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LAT = doublePreferencesKey("lat")
        val LNG = doublePreferencesKey("lng")
        val TZ_ID = stringPreferencesKey("tz_id")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_SCHOOL = stringPreferencesKey("asr_school")
        val AZAN_STYLE = stringPreferencesKey("azan_style")
        val AZAN_LEAD = intPreferencesKey("azan_lead")
        val AZAN_FAJR = booleanPreferencesKey("azan_fajr")
        val AZAN_DHUHR = booleanPreferencesKey("azan_dhuhr")
        val AZAN_ASR = booleanPreferencesKey("azan_asr")
        val AZAN_MAGHRIB = booleanPreferencesKey("azan_maghrib")
        val AZAN_ISHA = booleanPreferencesKey("azan_isha")
        val ARABIC_FONT = floatPreferencesKey("arabic_font")
        val TRANSLATION = stringPreferencesKey("translation")
        val SHOW_TRANSLIT = booleanPreferencesKey("show_translit")
        val SHOW_TRANS = booleanPreferencesKey("show_trans")
        val RECITER = stringPreferencesKey("reciter")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val USE_24H = booleanPreferencesKey("use_24h")
    }

    val preferencesFlow: Flow<UserPreferences> = context.salahPrefs.data.map { p ->
        val enabled = buildSet {
            if (p[Keys.AZAN_FAJR] != false) add(PrayerName.FAJR)
            if (p[Keys.AZAN_DHUHR] != false) add(PrayerName.DHUHR)
            if (p[Keys.AZAN_ASR] != false) add(PrayerName.ASR)
            if (p[Keys.AZAN_MAGHRIB] != false) add(PrayerName.MAGHRIB)
            if (p[Keys.AZAN_ISHA] != false) add(PrayerName.ISHA)
        }
        UserPreferences(
            palette = AppThemePalette.fromId(p[Keys.PALETTE] ?: AppThemePalette.EMERALD.id),
            themeMode = ThemeMode.fromId(p[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.id),
            soundEnabled = p[Keys.SOUND_ENABLED] ?: true,
            soundPack = SoundPack.fromId(p[Keys.SOUND_PACK] ?: SoundPack.CHIPTUNE.id),
            soundVolume = p[Keys.SOUND_VOLUME] ?: 0.65f,
            cityName = p[Keys.CITY_NAME] ?: "San Francisco",
            latitude = p[Keys.LAT] ?: 37.7749,
            longitude = p[Keys.LNG] ?: -122.4194,
            timeZoneId = p[Keys.TZ_ID] ?: java.util.TimeZone.getDefault().id,
            calcMethod = CalculationMethod.fromId(p[Keys.CALC_METHOD] ?: CalculationMethod.ISNA.id),
            asrSchool = AsrSchool.fromId(p[Keys.ASR_SCHOOL] ?: AsrSchool.STANDARD.id),
            azanSoundStyle = AzanSoundStyle.fromId(p[Keys.AZAN_STYLE] ?: AzanSoundStyle.MELODIC.id),
            azanLeadMinutes = p[Keys.AZAN_LEAD] ?: 0,
            enabledAzanPrayers = enabled,
            arabicFontSizeSp = p[Keys.ARABIC_FONT] ?: 28f,
            selectedTranslation = QuranTranslation.fromCode(p[Keys.TRANSLATION] ?: QuranTranslation.ENGLISH_SAHIH.code),
            showTransliteration = p[Keys.SHOW_TRANSLIT] ?: true,
            showTranslation = p[Keys.SHOW_TRANS] ?: true,
            selectedReciter = QuranReciter.fromId(p[Keys.RECITER] ?: QuranReciter.ALAFASY.id),
            lastReadSurah = p[Keys.LAST_SURAH] ?: 1,
            use24Hour = p[Keys.USE_24H] ?: false,
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setPalette(palette: AppThemePalette) {
        context.salahPrefs.edit { it[Keys.PALETTE] = palette.id }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.salahPrefs.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.salahPrefs.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSoundPack(pack: SoundPack) {
        context.salahPrefs.edit { it[Keys.SOUND_PACK] = pack.id }
    }

    suspend fun setSoundVolume(vol: Float) {
        context.salahPrefs.edit { it[Keys.SOUND_VOLUME] = vol.coerceIn(0f, 1f) }
    }

    suspend fun setLocation(city: String, lat: Double, lng: Double, timeZoneId: String) {
        context.salahPrefs.edit {
            it[Keys.CITY_NAME] = city
            it[Keys.LAT] = lat
            it[Keys.LNG] = lng
            it[Keys.TZ_ID] = timeZoneId
        }
    }

    suspend fun setCalcMethod(method: CalculationMethod) {
        context.salahPrefs.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun setAsrSchool(school: AsrSchool) {
        context.salahPrefs.edit { it[Keys.ASR_SCHOOL] = school.id }
    }

    suspend fun setAzanSoundStyle(style: AzanSoundStyle) {
        context.salahPrefs.edit { it[Keys.AZAN_STYLE] = style.id }
    }

    suspend fun setAzanLeadMinutes(minutes: Int) {
        context.salahPrefs.edit { it[Keys.AZAN_LEAD] = minutes }
    }

    suspend fun setAzanEnabled(prayer: PrayerName, enabled: Boolean) {
        val key = when (prayer) {
            PrayerName.FAJR -> Keys.AZAN_FAJR
            PrayerName.DHUHR -> Keys.AZAN_DHUHR
            PrayerName.ASR -> Keys.AZAN_ASR
            PrayerName.MAGHRIB -> Keys.AZAN_MAGHRIB
            PrayerName.ISHA -> Keys.AZAN_ISHA
            PrayerName.SUNRISE -> return
        }
        context.salahPrefs.edit { it[key] = enabled }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.salahPrefs.edit { it[Keys.ARABIC_FONT] = sizeSp.coerceIn(20f, 42f) }
    }

    suspend fun setTranslation(translation: QuranTranslation) {
        context.salahPrefs.edit { it[Keys.TRANSLATION] = translation.code }
    }

    suspend fun setShowTransliteration(show: Boolean) {
        context.salahPrefs.edit { it[Keys.SHOW_TRANSLIT] = show }
    }

    suspend fun setShowTranslation(show: Boolean) {
        context.salahPrefs.edit { it[Keys.SHOW_TRANS] = show }
    }

    suspend fun setReciter(reciter: QuranReciter) {
        context.salahPrefs.edit { it[Keys.RECITER] = reciter.id }
    }

    suspend fun setLastReadSurah(number: Int) {
        context.salahPrefs.edit { it[Keys.LAST_SURAH] = number }
    }

    suspend fun setUse24Hour(use24h: Boolean) {
        context.salahPrefs.edit { it[Keys.USE_24H] = use24h }
    }
}
