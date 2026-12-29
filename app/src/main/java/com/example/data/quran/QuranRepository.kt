package com.example.data.quran

import com.example.data.local.CachedSurahEntity
import com.example.data.local.QuranDao
import com.example.data.model.AyahItem
import com.example.data.model.QuranTranslation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

/**
 * Fetches full Surah Arabic text + translations from AlQuran Cloud API and caches
 * them in Room SQLite for full offline access. Falls back seamlessly to bundled Surahs.
 */
class QuranRepository(
    private val quranDao: QuranDao,
    private val okHttp: OkHttpClient,
) {
    suspend fun loadSurahAyahs(
        surahNumber: Int,
        translation: QuranTranslation,
    ): Result<List<AyahItem>> = withContext(Dispatchers.IO) {
        // 1. Always return bundled authentic complete Surahs instantaneously
        BundledQuranData.surahs[surahNumber]?.let { return@withContext Result.success(it) }

        // 2. Check local Room cache
        val cached = quranDao.getCachedSurah(surahNumber, translation.code)
        if (cached != null) {
            runCatching { decodeAyahs(cached.ayahsJson, translation) }
                .onSuccess { return@withContext Result.success(it) }
        }

        // 3. Fetch live from AlQuran Cloud public API
        runCatching {
            val editions = "quran-uthmani,en.transliteration,${translation.apiEdition}"
            val req = Request.Builder()
                .url("https://api.alquran.cloud/v1/surah/$surahNumber/editions/$editions")
                .build()
            val body = okHttp.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                resp.body?.string() ?: error("Empty response")
            }
            val root = JSONObject(body)
            val data = root.getJSONArray("data")
            val arabicAyahs = data.getJSONObject(0).getJSONArray("ayahs")
            val translitAyahs = data.getJSONObject(1).getJSONArray("ayahs")
            val transAyahs = data.getJSONObject(2).getJSONArray("ayahs")

            val result = mutableListOf<AyahItem>()
            for (i in 0 until arabicAyahs.length()) {
                val ar = arabicAyahs.getJSONObject(i)
                val tr = if (i < translitAyahs.length()) translitAyahs.getJSONObject(i).optString("text") else ""
                val tx = if (i < transAyahs.length()) transAyahs.getJSONObject(i).optString("text") else ""
                result.add(
                    AyahItem(
                        numberInSurah = ar.getInt("numberInSurah"),
                        arabic = ar.getString("text"),
                        transliteration = tr,
                        translations = mapOf(translation to tx),
                    )
                )
            }
            quranDao.upsertCachedSurah(
                CachedSurahEntity(
                    surahNumber = surahNumber,
                    translationCode = translation.code,
                    ayahsJson = encodeAyahs(result, translation),
                )
            )
            result
        }
    }

    private fun encodeAyahs(items: List<AyahItem>, translation: QuranTranslation): String {
        val arr = JSONArray()
        for (item in items) {
            arr.put(
                JSONObject().apply {
                    put("n", item.numberInSurah)
                    put("ar", item.arabic)
                    put("tr", item.transliteration)
                    put("tx", item.translations[translation].orEmpty())
                }
            )
        }
        return arr.toString()
    }

    private fun decodeAyahs(json: String, translation: QuranTranslation): List<AyahItem> {
        val arr = JSONArray(json)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    AyahItem(
                        numberInSurah = obj.getInt("n"),
                        arabic = obj.getString("ar"),
                        transliteration = obj.optString("tr"),
                        translations = mapOf(translation to obj.optString("tx")),
                    )
                )
            }
        }
    }
}
