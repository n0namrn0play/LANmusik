package com.example.musicplayer

// Data class для хранения информации о треке
data class Track(
    val id: Long,              // Уникальный ID из MediaStore
    val title: String,         // Название песни
    val artist: String,        // Исполнитель
    val duration: Long,        // Длительность в миллисекундах
    val path: String           // Путь к файлу на телефоне
)