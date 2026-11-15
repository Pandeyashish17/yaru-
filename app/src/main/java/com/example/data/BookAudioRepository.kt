package com.example.data

import android.content.Context
import com.example.model.BookAudioTrack
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.io.File
import java.util.concurrent.TimeUnit

object BookAudioRepository {

    @Volatile
    private var cachedTracks: List<BookAudioTrack>? = null

    @Volatile
    private var cachedByChapter: Map<Int, List<BookAudioTrack>>? = null

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun getAllTracks(context: Context): List<BookAudioTrack> {
        cachedTracks?.let { return it }
        synchronized(this) {
            cachedTracks?.let { return it }
            val loaded = mutableListOf<BookAudioTrack>()
            try {
                val jsonString = context.applicationContext.assets
                    .open("book_audio_tracks.json")
                    .bufferedReader()
                    .use { it.readText() }
                val array = JSONArray(jsonString)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val chapterNum = obj.optInt("chapterNumber", -1)
                    val trackNum = obj.optInt("trackNumber", -1)
                    val title = obj.optString("title", "Track $trackNum").trim()
                    val url = obj.optString("url", "").trim()
                    if (chapterNum > 0 && trackNum > 0 && url.isNotEmpty()) {
                        loaded.add(
                            BookAudioTrack(
                                chapterNumber = chapterNum,
                                trackNumber = trackNum,
                                title = title,
                                url = url
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            cachedTracks = loaded
            cachedByChapter = loaded.groupBy { it.chapterNumber }
            return loaded
        }
    }

    fun getTracksForChapter(context: Context, chapterNumber: Int): List<BookAudioTrack> {
        if (cachedByChapter == null) {
            getAllTracks(context)
        }
        return cachedByChapter?.get(chapterNumber).orEmpty()
    }

    private fun getAudioDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, "book_audio")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getLocalAudioFile(context: Context, track: BookAudioTrack): File {
        return File(getAudioDir(context), "ch_${track.chapterNumber}_track_${track.trackNumber}.mp3")
    }

    fun isTrackDownloaded(context: Context, track: BookAudioTrack): Boolean {
        val file = getLocalAudioFile(context, track)
        return file.exists() && file.length() > 1024L
    }

    fun getDownloadedTrackNumbers(context: Context): Set<Int> {
        val tracks = getAllTracks(context)
        val dir = getAudioDir(context)
        val existingNames = dir.list()?.toHashSet() ?: emptySet()
        val downloaded = HashSet<Int>(tracks.size)
        for (track in tracks) {
            val fileName = "ch_${track.chapterNumber}_track_${track.trackNumber}.mp3"
            if (existingNames.contains(fileName)) {
                val file = File(dir, fileName)
                if (file.length() > 1024L) {
                    downloaded.add(track.trackNumber)
                }
            }
        }
        return downloaded
    }

    fun downloadTrack(context: Context, track: BookAudioTrack): Boolean {
        val destFile = getLocalAudioFile(context, track)
        if (destFile.exists() && destFile.length() > 1024L) {
            return true
        }
        val tempFile = File(getAudioDir(context), "${destFile.name}.part")
        return try {
            if (tempFile.exists()) tempFile.delete()
            val request = Request.Builder()
                .url(track.url)
                .header("User-Agent", "Mozilla/5.0")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return false
                val body = response.body ?: return false
                body.byteStream().use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
            if (tempFile.exists() && tempFile.length() > 1024L) {
                if (destFile.exists()) destFile.delete()
                if (!tempFile.renameTo(destFile)) {
                    tempFile.copyTo(destFile, overwrite = true)
                    tempFile.delete()
                }
                true
            } else {
                tempFile.delete()
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            if (tempFile.exists()) tempFile.delete()
            false
        }
    }

    fun deleteTrack(context: Context, track: BookAudioTrack): Boolean {
        val file = getLocalAudioFile(context, track)
        return !file.exists() || file.delete()
    }
}
