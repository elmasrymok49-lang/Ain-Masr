package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.GeminiClient
import com.example.data.NewsRepository
import com.example.model.Bookmark
import com.example.model.Comment
import com.example.model.HistoryEntry
import com.example.model.NewsArticle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NewsViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = NewsRepository(
        database.newsDao(),
        database.bookmarkDao(),
        database.historyDao(),
        database.commentDao()
    )

    // --- State Flows ---
    val allArticles: StateFlow<List<NewsArticle>> = repository.allArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val breakingNews: StateFlow<List<NewsArticle>> = repository.breakingNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trendingNews: StateFlow<List<NewsArticle>> = repository.trendingNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val editorsPicks: StateFlow<List<NewsArticle>> = repository.editorsPicks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<Bookmark>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkFolders: StateFlow<List<String>> = repository.bookmarkFolders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("عام"))

    val readingHistory: StateFlow<List<HistoryEntry>> = repository.readingHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Current Selection ---
    private val _selectedArticle = MutableStateFlow<NewsArticle?>(null)
    val selectedArticle: StateFlow<NewsArticle?> = _selectedArticle.asStateFlow()

    // --- Search & Filters ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("all") // "all" or specific categories
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _isVoiceSearching = MutableStateFlow(false)
    val isVoiceSearching = _isVoiceSearching.asStateFlow()

    // --- AI Feature States ---
    private val _isSummarizing = MutableStateFlow(false)
    val isSummarizing = _isSummarizing.asStateFlow()

    private val _aiSummary = MutableStateFlow<String?>(null)
    val aiSummary = _aiSummary.asStateFlow()

    private val _isAiGeneratingSuggestions = MutableStateFlow(false)
    val isAiGeneratingSuggestions = _isAiGeneratingSuggestions.asStateFlow()

    private val _aiSuggestionResponse = MutableStateFlow<String?>(null)
    val aiSuggestionResponse = _aiSuggestionResponse.asStateFlow()

    // --- Active Article Comments ---
    private val _activeComments = MutableStateFlow<List<Comment>>(emptyList())
    val activeComments = _activeComments.asStateFlow()

    // --- Live Widgets ---
    private val _marketTickers = MutableStateFlow<List<NewsRepository.MarketTicker>>(emptyList())
    val marketTickers = _marketTickers.asStateFlow()

    private val _goldRates = MutableStateFlow<List<NewsRepository.GoldRate>>(emptyList())
    val goldRates = _goldRates.asStateFlow()

    private val _prayerTimes = MutableStateFlow<List<NewsRepository.PrayerTime>>(emptyList())
    val prayerTimes = _prayerTimes.asStateFlow()

    // --- User Auth & Prefs ---
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _currentUser = MutableStateFlow<String?>("ضيف") // Guest mode is default, can sign in
    val currentUser = _currentUser.asStateFlow()

    private val _currentUserEmail = MutableStateFlow<String?>("")
    val currentUserEmail = _currentUserEmail.asStateFlow()

    private val _currentLanguage = MutableStateFlow("ar") // "ar" or "en"
    val currentLanguage = _currentLanguage.asStateFlow()

    private val _isDarkMode = MutableStateFlow(true) // Force premium AMOLED Dark mode default
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled = _notificationsEnabled.asStateFlow()

    private val _isSplashFinished = MutableStateFlow(false)
    val isSplashFinished = _isSplashFinished.asStateFlow()

    init {
        viewModelScope.launch {
            // First boot checklist
            repository.prepopulateDatabaseIfEmpty()
            // Feed Live Tickers
            _marketTickers.value = repository.getLiveMarketTickers()
            _goldRates.value = repository.getGoldRates()
            _prayerTimes.value = repository.getPrayerTimes()

            // Dynamic live tick effect
            launch {
                while (true) {
                    delay(8000)
                    _marketTickers.value = repository.getLiveMarketTickers()
                    _goldRates.value = repository.getGoldRates()
                }
            }
        }
    }

    fun finishSplash() {
        _isSplashFinished.value = true
    }

    // --- Category and Search Filtering Logic ---
    val filteredArticles: StateFlow<List<NewsArticle>> = combine(
        allArticles,
        searchQuery,
        selectedCategory
    ) { articles, query, cat ->
        var list = articles
        if (cat != "all") {
            list = list.filter { it.category == cat }
        }
        if (query.isNotEmpty()) {
            list = list.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.content.contains(query, ignoreCase = true) ||
                        it.titleEn.contains(query, ignoreCase = true) ||
                        it.contentEn.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- UI State Modifiers ---

    fun selectArticle(article: NewsArticle) {
        _selectedArticle.value = article
        _aiSummary.value = null // reset summary
        if (article != null) {
            viewModelScope.launch {
                repository.incrementViews(article.id)
                repository.addToHistory(article)
                // Load comments reactively
                repository.getComments(article.id).collect {
                    _activeComments.value = it
                }
            }
        }
    }

    fun search(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == "ar") "en" else "ar"
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun toggleNotifications() {
        _notificationsEnabled.value = !_notificationsEnabled.value
    }

    fun simulateVoiceSearch() {
        viewModelScope.launch {
            _isVoiceSearching.value = true
            delay(3000)
            _isVoiceSearching.value = false
            search("العاصمة الإدارية") // Simulates searching for capital
        }
    }

    // --- Database Transactions ---

    fun toggleBookmark(article: NewsArticle, folder: String = "عام") {
        viewModelScope.launch {
            repository.toggleBookmark(article, folderName = folder)
        }
    }

    fun isBookmarked(articleId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(repository.isBookmarked(articleId))
        }
    }

    fun getBookmarkFolder(articleId: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            onResult(repository.getBookmarkFolderForArticle(articleId))
        }
    }

    fun saveBookmarkToFolder(article: NewsArticle, folder: String) {
        viewModelScope.launch {
            repository.addBookmarkToFolder(article, folder)
        }
    }

    fun deleteBookmarkFolder(folderName: String) {
        viewModelScope.launch {
            repository.removeFolder(folderName)
        }
    }

    fun clearReadingHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun addComment(articleId: String, text: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: "ضيف"
            repository.addComment(articleId, user, text)
        }
    }

    fun addLike(articleId: String) {
        viewModelScope.launch {
            repository.addLike(articleId)
            // also update local selection
            _selectedArticle.value?.let {
                if (it.id == articleId) {
                    _selectedArticle.value = it.copy(likesCount = it.likesCount + 1)
                }
            }
        }
    }

    fun addCustomArticle(
        title: String,
        content: String,
        category: String,
        imageUrl: String,
        author: String,
        isBreaking: Boolean
    ) {
        viewModelScope.launch {
            val article = NewsArticle(
                id = "custom_${System.currentTimeMillis()}",
                title = title,
                titleEn = title,
                content = content,
                contentEn = content,
                category = category,
                imageUrl = if (imageUrl.isNotEmpty()) imageUrl else "https://images.unsplash.com/photo-1504711434969-e33886168f5c?q=80&w=600",
                author = author,
                authorEn = author,
                publishDate = "الآن",
                publishDateEn = "Just now",
                readTimeMin = 3,
                viewsCount = 0,
                likesCount = 0,
                isBreaking = isBreaking
            )
            repository.insertCustomArticle(article)
        }
    }

    // --- AI Gemini Interactions ---

    fun generateAiSummary(article: NewsArticle) {
        viewModelScope.launch {
            _isSummarizing.value = true
            _aiSummary.value = null
            val result = GeminiClient.summarizeArticle(article.title, article.content)
            _aiSummary.value = result
            _isSummarizing.value = false
        }
    }

    fun getAiSuggestions(query: String) {
        viewModelScope.launch {
            _isAiGeneratingSuggestions.value = true
            _aiSuggestionResponse.value = null
            val titles = allArticles.value.map { it.title }
            val result = GeminiClient.getAiNewsSuggestions(query, titles)
            _aiSuggestionResponse.value = result
            _isAiGeneratingSuggestions.value = false
        }
    }

    // --- Simulated Auth Systems ---

    fun login(email: String, name: String) {
        _isLoggedIn.value = true
        _currentUser.value = name
        _currentUserEmail.value = email
    }

    fun logout() {
        _isLoggedIn.value = false
        _currentUser.value = "ضيف"
        _currentUserEmail.value = ""
    }
}
