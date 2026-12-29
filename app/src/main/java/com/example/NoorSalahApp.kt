package com.example

import android.app.Application
import android.content.Context
import com.example.audio.QuranAudioPlayer
import com.example.azan.AzanScheduler
import com.example.data.local.PreferencesRepository
import com.example.data.local.SalahDatabase
import com.example.data.location.LocationHelper
import com.example.data.quran.QuranRepository
import com.example.sound.RetroSfx
import com.example.sound.RetroSoundEngine
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val database: SalahDatabase = SalahDatabase.getInstance(context)
    val preferencesRepository: PreferencesRepository = PreferencesRepository(context)
    val soundEngine: RetroSoundEngine = RetroSoundEngine(context.applicationContext)
    val locationHelper: LocationHelper = LocationHelper(context)
    val quranRepository: QuranRepository = QuranRepository(database.quranDao(), okHttpClient)
    val audioPlayer: QuranAudioPlayer = QuranAudioPlayer(
        context = context,
        quranDao = database.quranDao(),
        okHttp = okHttpClient,
        onDownloadFinished = { soundEngine.play(RetroSfx.DOWNLOAD_DONE) },
    )
}

class NoorSalahApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        AzanScheduler.ensureChannel(this)
    }
}
