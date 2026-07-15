package com.example.data

import androidx.room.*
import com.example.model.Bookmark
import com.example.model.Comment
import com.example.model.HistoryEntry
import com.example.model.NewsArticle
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Query("SELECT * FROM news_articles")
    fun getAllArticles(): Flow<List<NewsArticle>>

    @Query("SELECT * FROM news_articles WHERE id = :id LIMIT 1")
    suspend fun getArticleById(id: String): NewsArticle?

    @Query("SELECT * FROM news_articles WHERE category = :category")
    fun getArticlesByCategory(category: String): Flow<List<NewsArticle>>

    @Query("SELECT * FROM news_articles WHERE isBreaking = 1")
    fun getBreakingNews(): Flow<List<NewsArticle>>

    @Query("SELECT * FROM news_articles WHERE isTrending = 1")
    fun getTrendingNews(): Flow<List<NewsArticle>>

    @Query("SELECT * FROM news_articles WHERE isEditorsPick = 1")
    fun getEditorsPicks(): Flow<List<NewsArticle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<NewsArticle>)

    @Update
    suspend fun updateArticle(article: NewsArticle)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<Bookmark>>

    @Query("SELECT * FROM bookmarks WHERE articleId = :articleId LIMIT 1")
    suspend fun getBookmarkByArticleId(articleId: String): Bookmark?

    @Query("SELECT DISTINCT folderName FROM bookmarks")
    fun getBookmarkFolders(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: Bookmark)

    @Query("DELETE FROM bookmarks WHERE articleId = :articleId")
    suspend fun deleteBookmark(articleId: String)

    @Query("DELETE FROM bookmarks WHERE folderName = :folderName")
    suspend fun deleteFolder(folderName: String)
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    fun getHistory(): Flow<List<HistoryEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryEntry(entry: HistoryEntry)

    @Query("DELETE FROM history")
    suspend fun clearHistory()

    @Query("UPDATE history SET progress = :progress, timestamp = :timestamp WHERE articleId = :articleId")
    suspend fun updateProgress(articleId: String, progress: Float, timestamp: Long)
}

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE articleId = :articleId ORDER BY timestamp DESC")
    fun getCommentsForArticle(articleId: String): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)
}
