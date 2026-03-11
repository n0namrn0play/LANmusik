package com.example.musicplayer.data

import android.content.Context
import android.database.Cursor
import android.provider.MediaStore
import com.example.musicplayer.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class MusicRepository(private val context: Context) {

    fun getLocalTracks(): Flow<List<Track>> = flow {
        val tracks = mutableListOf<Track>()

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 0"
        val collectionUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val cursor: Cursor? = context.contentResolver.query(
            collectionUri,
            projection,
            selection,
            null,
            null
        )

        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val pathColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)

            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val title = it.getString(titleColumn) ?: "Неизвестно"
                val artist = it.getString(artistColumn) ?: "Неизвестный артист"
                val duration = it.getLong(durationColumn)
                val path = it.getString(pathColumn)

                if (path != null) {
                    tracks.add(Track(id, title, artist, duration, path))
                }
            }
        }

        emit(tracks)
    }.flowOn(Dispatchers.IO)
}