package com.example.data

import com.example.model.Bookmark
import com.example.model.Comment
import com.example.model.HistoryEntry
import com.example.model.NewsArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class NewsRepository(
    private val newsDao: NewsDao,
    private val bookmarkDao: BookmarkDao,
    private val historyDao: HistoryDao,
    private val commentDao: CommentDao
) {
    val allArticles: Flow<List<NewsArticle>> = newsDao.getAllArticles()
    val breakingNews: Flow<List<NewsArticle>> = newsDao.getBreakingNews()
    val trendingNews: Flow<List<NewsArticle>> = newsDao.getTrendingNews()
    val editorsPicks: Flow<List<NewsArticle>> = newsDao.getEditorsPicks()
    val bookmarks: Flow<List<Bookmark>> = bookmarkDao.getAllBookmarks()
    val bookmarkFolders: Flow<List<String>> = bookmarkDao.getBookmarkFolders()
    val readingHistory: Flow<List<HistoryEntry>> = historyDao.getHistory()

    fun getArticlesByCategory(category: String): Flow<List<NewsArticle>> {
        return newsDao.getArticlesByCategory(category)
    }

    suspend fun getArticleById(id: String): NewsArticle? = withContext(Dispatchers.IO) {
        newsDao.getArticleById(id)
    }

    suspend fun toggleBookmark(article: NewsArticle, folderName: String = "عام", tag: String = "") = withContext(Dispatchers.IO) {
        val existing = bookmarkDao.getBookmarkByArticleId(article.id)
        if (existing != null) {
            bookmarkDao.deleteBookmark(article.id)
        } else {
            bookmarkDao.insertBookmark(
                Bookmark(
                    id = article.id,
                    articleId = article.id,
                    title = article.title,
                    category = article.category,
                    imageUrl = article.imageUrl,
                    folderName = folderName,
                    tag = tag
                )
            )
        }
    }

    suspend fun isBookmarked(articleId: String): Boolean = withContext(Dispatchers.IO) {
        bookmarkDao.getBookmarkByArticleId(articleId) != null
    }

    suspend fun getBookmarkFolderForArticle(articleId: String): String? = withContext(Dispatchers.IO) {
        bookmarkDao.getBookmarkByArticleId(articleId)?.folderName
    }

    suspend fun addBookmarkToFolder(article: NewsArticle, folderName: String) = withContext(Dispatchers.IO) {
        bookmarkDao.insertBookmark(
            Bookmark(
                id = article.id,
                articleId = article.id,
                title = article.title,
                category = article.category,
                imageUrl = article.imageUrl,
                folderName = folderName
            )
        )
    }

    suspend fun removeFolder(folderName: String) = withContext(Dispatchers.IO) {
        bookmarkDao.deleteFolder(folderName)
    }

    suspend fun addToHistory(article: NewsArticle) = withContext(Dispatchers.IO) {
        historyDao.insertHistoryEntry(
            HistoryEntry(
                articleId = article.id,
                title = article.title,
                category = article.category,
                imageUrl = article.imageUrl,
                progress = 0f
            )
        )
    }

    suspend fun updateReadingProgress(articleId: String, progress: Float) = withContext(Dispatchers.IO) {
        historyDao.updateProgress(articleId, progress, System.currentTimeMillis())
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        historyDao.clearHistory()
    }

    fun getComments(articleId: String): Flow<List<Comment>> {
        return commentDao.getCommentsForArticle(articleId)
    }

    suspend fun addComment(articleId: String, userName: String, text: String) = withContext(Dispatchers.IO) {
        commentDao.insertComment(
            Comment(
                articleId = articleId,
                userName = userName,
                commentText = text,
                userAvatarUrl = ""
            )
        )
    }

    suspend fun addLike(articleId: String) = withContext(Dispatchers.IO) {
        val article = newsDao.getArticleById(articleId)
        if (article != null) {
            val updated = article.copy(likesCount = article.likesCount + 1)
            newsDao.updateArticle(updated)
        }
    }

    suspend fun incrementViews(articleId: String) = withContext(Dispatchers.IO) {
        val article = newsDao.getArticleById(articleId)
        if (article != null) {
            val updated = article.copy(viewsCount = article.viewsCount + 1)
            newsDao.updateArticle(updated)
        }
    }

    suspend fun insertCustomArticle(article: NewsArticle) = withContext(Dispatchers.IO) {
        newsDao.insertArticles(listOf(article))
    }

    suspend fun prepopulateDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val current = newsDao.getAllArticles().first()
        if (current.isEmpty()) {
            newsDao.insertArticles(mockArticles)
        }
    }

    // Dynamic Live Services / Widgets Data Models
    data class MarketTicker(val name: String, val price: Double, val change: Double)
    data class GoldRate(val type: String, val priceEgp: Double, val change: Double)
    data class PrayerTime(val name: String, val time: String)

    fun getLiveMarketTickers(): List<MarketTicker> {
        val base = listOf(
            MarketTicker("EGX 30", 28540.30, 1.24),
            MarketTicker("EGX 70", 6480.12, -0.45),
            MarketTicker("USD / EGP", 47.92, -0.15),
            MarketTicker("EUR / EGP", 51.35, 0.08),
            MarketTicker("SAR / EGP", 12.77, 0.01)
        )
        // Add tiny random fluctuation for premium real-time feel
        return base.map {
            val fluctuation = (Math.random() - 0.5) * 0.1
            val finalPrice = Math.round((it.price + fluctuation) * 100.0) / 100.0
            val finalChange = Math.round((it.change + (fluctuation / it.price * 100)) * 100.0) / 100.0
            it.copy(price = finalPrice, change = finalChange)
        }
    }

    fun getGoldRates(): List<GoldRate> {
        val base = listOf(
            GoldRate("عيار 24", 3650.0, 15.0),
            GoldRate("عيار 21", 3193.0, 10.0),
            GoldRate("عيار 18", 2737.0, 8.0),
            GoldRate("الجنيه الذهب", 25544.0, 80.0)
        )
        return base.map {
            val fluctuation = (Math.random() - 0.4) * 5
            val finalPrice = Math.round((it.priceEgp + fluctuation)) * 1.0
            val finalChange = Math.round((it.change + fluctuation) * 10.0) / 10.0
            it.copy(priceEgp = finalPrice, change = finalChange)
        }
    }

    fun getPrayerTimes(): List<PrayerTime> {
        return listOf(
            PrayerTime("الفجر", "04:12 ص"),
            PrayerTime("الشروق", "05:54 ص"),
            PrayerTime("الظهر", "12:05 م"),
            PrayerTime("العصر", "03:41 م"),
            PrayerTime("المغرب", "07:12 م"),
            PrayerTime("العشاء", "08:44 م")
        )
    }

    companion object {
        private val mockArticles = listOf(
            NewsArticle(
                id = "art_1",
                title = "الرئيس السيسي يفتتح مجمع الصناعات التكنولوجية المتكامل بالعاصمة الإدارية الجديدة",
                titleEn = "President El-Sisi Inaugurates Integrated Tech Industries Complex in New Administrative Capital",
                content = "شهد السيد الرئيس عبد الفتاح السيسي اليوم افتتاح مجمع الصناعات التكنولوجية المتكامل بالعاصمة الإدارية الجديدة، والذي يعد صرحاً صناعياً وعلمياً واعداً يهدف إلى توطين أحدث التقنيات الرقمية وتطبيقات الذكاء الاصطناعي في مصر.\n\nوأكد الرئيس خلال كلمته الافتتاحية أن الدولة المصرية ماضية بقوة نحو التحول الرقمي الشامل، وتقديم كل الدعم للمبتكرين والشركات التكنولوجية لتحقيق تنمية مستدامة تليق بجمهورية مصر الجديدة.\n\nويشمل المجمع مراكز بحوث وتطوير متقدمة، خطوط إنتاج للوحات الإلكترونية الذكية، ومراكز بيانات مجهزة بأحدث وسائل الأمان والحوسبة السحابية لخدمة مختلف الهيئات الحكومية والخاصة.",
                contentEn = "President Abdel Fattah El-Sisi witnessed today the inauguration of the Integrated Technological Industries Complex in the New Administrative Capital. This promising industrial and scientific landmark aims to localize advanced digital technologies and AI applications in Egypt.\n\nThe President emphasized that the Egyptian state is forging ahead toward comprehensive digital transformation and offering full support to innovators.",
                category = "egypt",
                imageUrl = "https://images.unsplash.com/photo-1541872703-74c5e44368f9?q=80&w=600",
                author = "أحمد المنشاوي",
                authorEn = "Ahmed El-Menshawy",
                publishDate = "منذ ساعة",
                publishDateEn = "1 hour ago",
                readTimeMin = 4,
                viewsCount = 1420,
                likesCount = 385,
                isBreaking = true,
                isTrending = true
            ),
            NewsArticle(
                id = "art_2",
                title = "البنك المركزي يطلق حزمة تحفيزية لدعم التحول الرقمي والشركات الناشئة بـ 15 مليار جنيه",
                titleEn = "Central Bank Launches EGP 15B Incentive Package for Startups & Digitalization",
                content = "أعلن البنك المركزي المصري عن إطلاق مبادرة تمويلية كبرى تبلغ قيمتها 15 مليار جنيه مصري تهدف إلى دعم الشركات الناشئة والصغيرة العاملة في قطاعات التكنولوجيا المالية والابتكار الرقمي.\n\nوتتضمن الحزمة تسهيلات ائتمانية بأسعار فائدة تفضيلية، بالإضافة إلى توفير حاضنات أعمال ومسرعات بالتعاون مع البنوك الوطنية والمؤسسات الاستثمارية الكبرى لتسهيل نفاذ المبتكرين للتمويل وتوسيع نطاق أعمالهم محلياً ودولياً.",
                contentEn = "The Central Bank of Egypt announced the launch of a major financing initiative worth EGP 15 billion aimed at supporting startups and small enterprises working in fintech and digital innovation.\n\nThe package includes credit facilities with preferential interest rates and business incubators.",
                category = "economy",
                imageUrl = "https://images.unsplash.com/photo-1590283603385-17ffb3a7f29f?q=80&w=600",
                author = "منى الشافعي",
                authorEn = "Mona El-Shafei",
                publishDate = "منذ ساعتين",
                publishDateEn = "2 hours ago",
                readTimeMin = 3,
                viewsCount = 980,
                likesCount = 210,
                isBreaking = true,
                isEditorsPick = true
            ),
            NewsArticle(
                id = "art_3",
                title = "المتحف المصري الكبير يستقبل وفوداً عالمية بارزة في جولة تفقدية لقاعات العرض الجديدة",
                titleEn = "Grand Egyptian Museum Welcomes VIP International Delegations",
                content = "استقبل المتحف المصري الكبير اليوم عدداً من وزراء الثقافة والسفراء العرب والأجانب في جولة تفقدية شاملة للتعرف على آخر التجهيزات والقطع الأثرية التي تم ترتيبها بقاعات العرض الرئيسية والبهو العظيم تمهيداً للافتتاح الكلي والنهائي للمتحف.\n\nوأعرب الحاضرون عن انبهارهم الشديد بالتقنيات البصرية والصوتية المستخدمة لعرض تاريخ الحضارة المصرية القديمة، فضلاً عن التصميم المعماري الإبداعي للمتحف الذي يعتبر أكبر متاحف الآثار في العالم والمخصص لحضارة واحدة.",
                contentEn = "The Grand Egyptian Museum received today international VIP delegations, including culture ministers and ambassadors, on an inspection tour of the new display halls in preparation for the historic official grand opening.",
                category = "egypt",
                imageUrl = "https://images.unsplash.com/photo-1539650116574-8efeb43e2750?q=80&w=600",
                author = "كريم ممدوح",
                authorEn = "Karim Mamdouh",
                publishDate = "منذ 4 ساعات",
                publishDateEn = "4 hours ago",
                readTimeMin = 5,
                viewsCount = 1850,
                likesCount = 492,
                isTrending = true,
                isEditorsPick = true
            ),
            NewsArticle(
                id = "art_4",
                title = "وزارة الاتصالات توقع شراكة إستراتيجية لتدريب 50 ألف كادر في علوم الذكاء الاصطناعي",
                titleEn = "Ministry of Communications Signs Deal to Train 50K Professionals in AI",
                content = "وقعت وزارة الاتصالات وتكنولوجيا المعلومات بروتوكول تعاون مشترك مع تحالف تكنولوجي عالمي لإطلاق المبادرة الوطنية الكبرى لبناء القدرات الرقمية في مجال الذكاء الاصطناعي وهندسة البيانات.\n\nوتهدف المبادرة إلى توفير برامج تدريبية تخصصية مجانية ومعتمدة لنحو 50 ألف شاب مصري من مختلف الجامعات، بهدف سد الفجوة المهارية وتهيئة الكفاءات الوطنية لتلبية الاحتياجات المتزايدة لأسواق العمل المحلية والإقليمية والدولية.",
                contentEn = "The Ministry of Communications and Information Technology signed a joint protocol with a global tech alliance to launch a national initiative for building digital capabilities in AI.",
                category = "tech",
                imageUrl = "https://images.unsplash.com/photo-1677442136019-21780efad99a?q=80&w=600",
                author = "سارة حسن",
                authorEn = "Sarah Hassan",
                publishDate = "منذ 5 ساعات",
                publishDateEn = "5 hours ago",
                readTimeMin = 3,
                viewsCount = 760,
                likesCount = 189,
                isEditorsPick = true
            ),
            NewsArticle(
                id = "art_5",
                title = "المنتخب المصري يستعد لمواجهة مصيرية لحسم بطاقة التأهل للأدوار الإقصائية",
                titleEn = "Egypt National Team Prepares for Crucial Match to Secure Knockout Stage",
                content = "يخوض المنتخب المصري الوطني لكرة القدم مساء اليوم حصته التدريبية الأخيرة قبل مواجهته المرتقبة أمام نظيره السنغالي، في لقاء القمة الإفريقية لحسم صدارة المجموعة والتأهل رسمياً للأدوار الإقصائية.\n\nوأكد المدير الفني للمنتخب أن الروح المعنوية للاعبين مرتفعة للغاية، وهم عازمون على بذل أقصى جهد لإسعاد الملايين من الجماهير المصرية العريقة وتقديم أداء مشرف يعكس مكانة الكرة المصرية السمراء.",
                contentEn = "The Egypt national football team will undergo its final training session tonight ahead of the crucial match to secure its spot in the final African knockout stage.",
                category = "sports",
                imageUrl = "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?q=80&w=600",
                author = "محمد عادل",
                authorEn = "Mohamed Adel",
                publishDate = "منذ ساعة",
                publishDateEn = "1 hour ago",
                readTimeMin = 2,
                viewsCount = 2100,
                likesCount = 840,
                isTrending = true
            ),
            NewsArticle(
                id = "art_6",
                title = "بدء تشغيل أول مصنع إقليمي للسيارات الكهربائية الصديقة للبيئة بالمنطقة الاقتصادية لقناة السويس",
                titleEn = "First Regional EV Factory Starts Production in Suez Canal Economic Zone",
                content = "أعلنت الهيئة العامة للمنطقة الاقتصادية لقناة السويس عن بدء التشغيل التجريبي لأول مصنع لإنتاج السيارات الكهربائية الصديقة للبيئة بالتعاون مع كبرى الشركات الآسيوية الرائدة.\n\nويهدف المصنع الجديد إلى إنتاج وتجميع سيارات ركوب وحافلات ذكية تعتمد كلياً على الطاقة الكهربائية بمكونات محلية تتجاوز 45٪ في مرحلتها الأولى، مما يساهم بشكل فاعل في تقليل الانبعاثات الكربونية ودعم الإستراتيجية الوطنية للطاقة الخضراء.",
                contentEn = "The General Authority of the Suez Canal Economic Zone announced the trial run of the first factory producing environment-friendly electric vehicles in cooperation with leading Asian corporations.",
                category = "cars",
                imageUrl = "https://images.unsplash.com/photo-1563720223185-11003d516935?q=80&w=600",
                author = "خالد صبري",
                authorEn = "Khaled Sabry",
                publishDate = "منذ يوم",
                publishDateEn = "1 day ago",
                readTimeMin = 4,
                viewsCount = 1150,
                likesCount = 345,
                isEditorsPick = false
            ),
            NewsArticle(
                id = "art_7",
                title = "قمة المناخ الإقليمية بالقاهرة تبحث سبل التحول السريع نحو استخدام الهيدروجين الأخضر",
                titleEn = "Regional Climate Summit in Cairo Discusses Fast Green Hydrogen Transition",
                content = "انطلقت اليوم بالقاهرة فعاليات قمة المناخ الإقليمية للشرق الأوسط وشمال إفريقيا بمشاركة خبراء ومستثمرين لمناقشة سبل تعزيز الاستثمارات في مجال الهيدروجين الأخضر والحد من الآثار البيئية السلبية للتغيرات المناخية على القطاعات الحيوية.",
                contentEn = "The Middle East and North Africa Regional Climate Summit kicked off in Cairo today with key participants discussing steps toward a green hydrogen transition.",
                category = "world",
                imageUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?q=80&w=600",
                author = "عمر فاروق",
                authorEn = "Omar Farouk",
                publishDate = "منذ يومين",
                publishDateEn = "2 days ago",
                readTimeMin = 3,
                viewsCount = 630,
                likesCount = 95,
                isBreaking = false
            ),
            NewsArticle(
                id = "art_8",
                title = "مهرجان القاهرة السينمائي الدولي يعلن عودة متميزة للأفلام الروائية العربية المبتكرة",
                titleEn = "Cairo International Film Festival Announces Comeback of Innovative Arabic Movies",
                content = "أعلنت إدارة مهرجان القاهرة السينمائي الدولي في مؤتمر صحفي كبير عن الأفلام والفعاليات الفنية الجديدة للدورة القادمة، والتي تشهد مشاركة قياسية للأفلام الروائية العربية القصيرة والطويلة التي تناقش قضايا اجتماعية بأسلوب فني مبدع وجريء.",
                contentEn = "The Cairo International Film Festival management announced a rich array of Arabic movies and workshops for its upcoming elegant season.",
                category = "entertainment",
                imageUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?q=80&w=600",
                author = "نادين رأفت",
                authorEn = "Nadeen Raafat",
                publishDate = "منذ يومين",
                publishDateEn = "2 days ago",
                readTimeMin = 4,
                viewsCount = 890,
                likesCount = 280,
                isTrending = false
            )
        )
    }
}
