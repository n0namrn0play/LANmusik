package com.example.musicplayer.ui.theme.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.musicplayer.Track
import com.example.musicplayer.viewmodel.MusicPlayerIntent
import com.example.musicplayer.viewmodel.MusicPlayerViewModel

@Composable
fun MusicPlayerScreen(viewModel: MusicPlayerViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (uiState.error != null) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = uiState.error!!, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { viewModel.handleIntent(MusicPlayerIntent.LoadTracks) }) {
                    Text("Попробовать снова")
                }
            }
        } else if (uiState.playlist.isEmpty()) {
            Text(
                text = "Музыка не найдена",
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TrackList(
                    playlist = uiState.playlist,
                    currentTrack = uiState.currentTrack,
                    onTrackClick = { track ->
                        viewModel.handleIntent(MusicPlayerIntent.SelectTrack(track))
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                NowPlayingBar(
                    currentTrack = uiState.currentTrack,
                    isPlaying = uiState.isPlaying,
                    onPlayPauseClick = {
                        viewModel.handleIntent(MusicPlayerIntent.PlayPause)
                    },
                    onNextClick = {
                        viewModel.handleIntent(MusicPlayerIntent.NextTrack)
                    },
                    onPreviousClick = {
                        viewModel.handleIntent(MusicPlayerIntent.PreviousTrack)
                    }
                )
            }
        }
    }
}

@Composable
fun ColumnScope.TrackList(
    playlist: List<Track>,
    currentTrack: Track?,
    onTrackClick: (Track) -> Unit
) {
    LazyColumn(
        modifier = Modifier.weight(7f)
    ) {
        items(playlist) { track ->
            TrackItem(
                track = track,
                isCurrent = track == currentTrack,
                onClick = { onTrackClick(track) }
            )
        }
    }
}

@Composable
fun TrackItem(track: Track, isCurrent: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (isCurrent) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Now playing"
                )
            }
        }
    }
}

@Composable
fun ColumnScope.NowPlayingBar(
    currentTrack: Track?,
    isPlaying: Boolean,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(3f)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = currentTrack?.title ?: "Нет трека",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = currentTrack?.artist ?: "Неизвестный артист",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPreviousClick) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Предыдущий",
                    modifier = Modifier.size(48.dp)
                )
            }

            IconButton(onClick = onPlayPauseClick) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Пауза" else "Воспроизвести",
                    modifier = Modifier.size(64.dp)
                )
            }

            IconButton(onClick = onNextClick) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Следующий",
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}
