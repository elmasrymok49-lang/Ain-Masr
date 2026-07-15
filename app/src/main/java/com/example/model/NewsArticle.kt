package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "news_articles")
data class NewsArticle(
    @PrimaryKey val id: String,
    val title: String,
    val titleEn: String,
    val content: String,
    val contentEn: String,
    val category: String, // politics, economy, tech, sports, world, egypt, health, cars, entertainment
    val imageUrl: String,
    val author: String,
    val authorEn: String,
    val publishDate: String,
    val publishDateEn: String,
    val readTimeMin: Int,
    val viewsCount: Int,
    var likesCount: Int,
    val isBreaking: Boolean = false,
    val isTrending: Boolean = false,
    val isEditorsPick: Boolean = false
) : Serializable

@Entity(tableName = "bookmarks")
data class Bookmark(
    @PrimaryKey val id: String,
    val articleId: String,
    val title: String,
    val category: String,
    val imageUrl: String,
    val folderName: String = "عام", // Custom collections/folders: "عام", "سياسة", "اقتصاد" etc.
    val tag: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "history")
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val articleId: String,
    val title: String,
    val category: String,
    val imageUrl: String,
    val timestamp: Long = System.currentTimeMillis(),
    val progress: Float = 0f // Reading progress from 0.0 to 1.0
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val articleId: String,
    val userName: String,
    val userAvatarUrl: String = "",
    val commentText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val reactions: String = "" // comma separated reactions like "👍,❤️"
)
