package com.example.musicplayer.viewmodel

import android.media.MediaPlayer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.musicplayer.Track
import com.example.musicplayer.data.MusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

// Состояние экрана
data class MusicPlayerState(
    val playlist: List<Track> = emptyList(),
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)

// Намерения пользователя
sealed class MusicPlayerIntent {
    data class SelectTrack(val track: Track) : MusicPlayerIntent()
    object PlayPause : MusicPlayerIntent()
    object NextTrack : MusicPlayerIntent()
    object PreviousTrack : MusicPlayerIntent()
    object LoadTracks : MusicPlayerIntent()
}

class MusicPlayerViewModel(
    private val repository: MusicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MusicPlayerState(isLoading = true))
    val uiState: StateFlow<MusicPlayerState> = _uiState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var currentTrackPath: String? = null

    init {
        handleIntent(MusicPlayerIntent.LoadTracks)
    }

    fun handleIntent(intent: MusicPlayerIntent) {
        when (intent) {
            is MusicPlayerIntent.SelectTrack -> selectTrack(intent.track)
            is MusicPlayerIntent.PlayPause -> playPause()
            is MusicPlayerIntent.NextTrack -> nextTrack()
            is MusicPlayerIntent.PreviousTrack -> previousTrack()
            is MusicPlayerIntent.LoadTracks -> loadTracks()
        }
    }

    private fun loadTracks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.getLocalTracks().collect { tracks ->
                    _uiState.update { state ->
                        state.copy(
                            playlist = tracks,
                            isLoading = false,
                            currentTrack = state.currentTrack ?: tracks.firstOrNull()
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Ошибка загрузки: ${e.message}"
                    )
                }
            }
        }
    }

    private fun selectTrack(track: Track) {
        _uiState.update { it.copy(currentTrack = track) }
        if (_uiState.value.isPlaying) {
            playTrack(track)
        } else {
            releaseMediaPlayer()
        }
    }

    private fun playPause() {
        val state = _uiState.value
        if (state.isPlaying) {
            mediaPlayer?.pause()
            _uiState.update { it.copy(isPlaying = false) }
        } else {
            val track = state.currentTrack
            if (track != null) {
                playTrack(track)
            }
        }
    }

    private fun playTrack(track: Track) {
        if (currentTrackPath == track.path && mediaPlayer != null) {
            mediaPlayer?.start()
            _uiState.update { it.copy(isPlaying = true) }
            return
        }

        try {
            releaseMediaPlayer()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(track.path)
                prepareAsync()
                setOnPreparedListener {
                    it.start()
                    currentTrackPath = track.path
                    _uiState.update { state -> state.copy(isPlaying = true) }
                }
                setOnCompletionListener {
                    _uiState.update { it.copy(isPlaying = false) }
                    nextTrack()
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
            _uiState.update { it.copy(error = "Не удалось воспроизвести трек") }
        }
    }

    private fun nextTrack() {
        val state = _uiState.value
        val currentIndex = state.playlist.indexOf(state.currentTrack)
        if (currentIndex < state.playlist.size - 1) {
            val nextTrack = state.playlist[currentIndex + 1]
            selectTrack(nextTrack)
            if (state.isPlaying) {
                playTrack(nextTrack)
            }
        }
    }

    private fun previousTrack() {
        val state = _uiState.value
        val currentIndex = state.playlist.indexOf(state.currentTrack)
        if (currentIndex > 0) {
            val prevTrack = state.playlist[currentIndex - 1]
            selectTrack(prevTrack)
            if (state.isPlaying) {
                playTrack(prevTrack)
            }
        }
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.release()
        mediaPlayer = null
        currentTrackPath = null
    }

    override fun onCleared() {
        super.onCleared()
        releaseMediaPlayer()
    }
}

// Фабрика для создания ViewModel с параметрами
class MusicPlayerViewModelFactory(private val repository: MusicRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MusicPlayerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MusicPlayerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}