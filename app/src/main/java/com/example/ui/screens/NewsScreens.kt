package com.example.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.Bookmark
import com.example.model.Comment
import com.example.model.NewsArticle
import com.example.data.NewsRepository
import com.example.ui.theme.*
import com.example.viewmodel.NewsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- ROUTING KEYS ---
const val ROUTE_SPLASH = "splash"
const val ROUTE_LOGIN = "login"
const val ROUTE_HOME = "home"
const val ROUTE_DETAILS = "details"
const val ROUTE_SEARCH = "search"
const val ROUTE_SAVED = "saved"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_ADMIN = "admin"

@Composable
fun AppNavigation(
    viewModel: NewsViewModel,
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val layoutDirection = if (viewModel.currentLanguage.collectAsState().value == "ar") {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PremiumBackground)
        ) {
            when (currentRoute) {
                ROUTE_SPLASH -> SplashScreen(viewModel) {
                    viewModel.finishSplash()
                    onNavigate(ROUTE_HOME)
                }
                ROUTE_LOGIN -> LoginScreen(viewModel, onNavigate)
                ROUTE_HOME -> HomeScreen(viewModel, onNavigate)
                ROUTE_DETAILS -> NewsDetailsScreen(viewModel, onNavigate)
                ROUTE_SEARCH -> SearchScreen(viewModel, onNavigate)
                ROUTE_SAVED -> SavedScreen(viewModel, onNavigate)
                ROUTE_SETTINGS -> SettingsScreen(viewModel, onNavigate)
                ROUTE_ADMIN -> AdminDashboardScreen(viewModel, onNavigate)
            }
        }
    }
}

// ==========================================
// 1. SPLASH SCREEN
// ==========================================
@Composable
fun SplashScreen(viewModel: NewsViewModel, onFinished: () -> Unit) {
    val scale = remember { Animatable(0f) }
    val opacity = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)
            )
        }
        scope.launch {
            opacity.animateTo(1f, animationSpec = tween(1500))
        }
        delay(2800)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground),
        contentAlignment = Alignment.Center
    ) {
        // Subtle Egyptian background pattern / light rays
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.08f)
                .drawBehind {
                    drawCircle(
                        color = PremiumPrimary,
                        radius = size.width / 1.5f,
                        center = Offset(size.width / 2, size.height / 3)
                    )
                }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            // Animated Logo Ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .border(2.dp, Brush.linearGradient(listOf(PremiumPrimary, GoldColor)), CircleShape)
                    .background(PremiumSurface)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_news_logo),
                    contentDescription = "Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(150.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Text glowing animations
            Text(
                text = "عين مصر الإخبارية",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(opacity.value)
                    .testTag("splash_title")
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "AIN MISR NEWS",
                color = PremiumAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(opacity.value)
            )

            Spacer(modifier = Modifier.height(64.dp))

            // Premium pulsing indicator
            CircularProgressIndicator(
                color = PremiumPrimary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "جاري الاتصال بالخادم الآمن...",
                color = TextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ==========================================
// 2. LOGIN & REGISTER SCREEN
// ==========================================
@Composable
fun LoginScreen(viewModel: NewsViewModel, onNavigate: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isRegistering by remember { mutableStateOf(false) }
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Mini header
            Image(
                painter = painterResource(id = R.drawable.ic_news_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .border(1.dp, PremiumAccent, CircleShape)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isRegistering) "إنشاء حساب جديد" else "تسجيل الدخول الفاخر",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (isRegistering) "انضم للنخبة الإخبارية في مصر" else "مرحباً بك في عالم الصحافة الحصرية والتحليل الذكي",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // Textfields with custom shapes
            if (isRegistering) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم الكامل", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = PremiumPrimary,
                        unfocusedBorderColor = PremiumSurface,
                        focusedContainerColor = PremiumSurface,
                        unfocusedContainerColor = PremiumSurface
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_name_input"),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PremiumAccent) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("البريد الإلكتروني", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PremiumPrimary,
                    unfocusedBorderColor = PremiumSurface,
                    focusedContainerColor = PremiumSurface,
                    unfocusedContainerColor = PremiumSurface
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_email_input"),
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PremiumAccent) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("كلمة المرور", color = TextSecondary) },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PremiumPrimary,
                    unfocusedBorderColor = PremiumSurface,
                    focusedContainerColor = PremiumSurface,
                    unfocusedContainerColor = PremiumSurface
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_password_input"),
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PremiumAccent) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Remember me & Forgot Pass
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        colors = CheckboxDefaults.colors(checkedColor = PremiumPrimary)
                    )
                    Text("تذكرني", color = TextSecondary, fontSize = 12.sp)
                }

                TextButton(onClick = {
                    Toast.makeText(context, "تم إرسال رابط استعادة كلمة المرور لبريدك", Toast.LENGTH_LONG).show()
                }) {
                    Text("نسيت كلمة المرور؟", color = PremiumAccent, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main CTA Button
            Button(
                onClick = {
                    if (email.isEmpty() || password.isEmpty() || (isRegistering && name.isEmpty())) {
                        Toast.makeText(context, "يرجى ملء جميع الحقول أولاً", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (isRegistering) {
                        showOtpDialog = true
                    } else {
                        viewModel.login(email, if (email.contains("@")) email.substringBefore("@") else "مستخدم")
                        Toast.makeText(context, "تم تسجيل الدخول بنجاح", Toast.LENGTH_SHORT).show()
                        onNavigate(ROUTE_HOME)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("auth_submit_button")
            ) {
                Text(
                    text = if (isRegistering) "تأكيد وإنشاء الحساب" else "تسجيل الدخول",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Guest Mode
            OutlinedButton(
                onClick = {
                    viewModel.login("guest@ainmisr.eg", "ضيف زائر")
                    Toast.makeText(context, "تم الدخول كضيف", Toast.LENGTH_SHORT).show()
                    onNavigate(ROUTE_HOME)
                },
                border = BorderStroke(1.dp, PremiumAccent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("تصفح كضيف زائر", color = PremiumAccent, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Google / FB/ Apple
            Text("أو الدخول السريع عبر", color = TextMuted, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SocialLoginButton(icon = Icons.Default.Email, "Google") {
                    viewModel.login("google@gmail.com", "حساب جوجل")
                    onNavigate(ROUTE_HOME)
                }
                SocialLoginButton(icon = Icons.Default.Person, "Facebook") {
                    viewModel.login("facebook@fb.com", "حساب فيسبوك")
                    onNavigate(ROUTE_HOME)
                }
                SocialLoginButton(icon = Icons.Default.Star, "Apple") {
                    viewModel.login("apple@apple.com", "حساب آبل")
                    onNavigate(ROUTE_HOME)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Toggle login/register
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isRegistering) "لديك حساب بالفعل؟" else "ليس لديك حساب؟",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                TextButton(onClick = { isRegistering = !isRegistering }) {
                    Text(
                        text = if (isRegistering) "سجل دخولك" else "سجل الآن",
                        color = PremiumAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    // OTP Verification Dialog
    if (showOtpDialog) {
        AlertDialog(
            onDismissRequest = { showOtpDialog = false },
            containerColor = PremiumSurface,
            title = {
                Text("رمز التحقق OTP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, textAlign = TextAlign.Center)
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "تم إرسال رمز تحقق مؤلف من 4 أرقام إلى بريدك الإلكتروني $email لضمان أمان حسابك الإخباري.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = otpCode,
                        onValueChange = { if (it.length <= 4) otpCode = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PremiumAccent,
                            unfocusedBorderColor = PremiumBackground
                        ),
                        placeholder = { Text("0000", color = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.width(120.dp),
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 20.sp, letterSpacing = 8.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (otpCode.length == 4) {
                            showOtpDialog = false
                            viewModel.login(email, name)
                            Toast.makeText(context, "تم التحقق وإنشاء الحساب بنجاح!", Toast.LENGTH_SHORT).show()
                            onNavigate(ROUTE_HOME)
                        } else {
                            Toast.makeText(context, "الرمز المدخل غير صالح", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary)
                ) {
                    Text("تأكيد الرمز", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOtpDialog = false }) {
                    Text("إلغاء", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun SocialLoginButton(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(PremiumSurface)
            .clickable { onClick() }
            .border(1.dp, PremiumSurface, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = desc, tint = Color.White, modifier = Modifier.size(28.dp))
    }
}

// ==========================================
// 3. HOME SCREEN
// ==========================================
@Composable
fun HomeScreen(viewModel: NewsViewModel, onNavigate: (String) -> Unit) {
    val breakingNewsList by viewModel.breakingNews.collectAsState()
    val filteredArticlesList by viewModel.filteredArticles.collectAsState()
    val marketTickersList by viewModel.marketTickers.collectAsState()
    val goldRatesList by viewModel.goldRates.collectAsState()
    val prayerTimesList by viewModel.prayerTimes.collectAsState()
    val selectedCat by viewModel.selectedCategory.collectAsState()
    val isVoiceSearchingState by viewModel.isVoiceSearching.collectAsState()
    val searchQueryText by viewModel.searchQuery.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = PremiumBackground,
        bottomBar = {
            BottomNavigationBar(currentRoute = ROUTE_HOME, onNavigate = onNavigate)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header
            item {
                HomeHeader(viewModel, onNavigate)
            }

            // Ticker widgets row
            item {
                TickerWidgetsSection(marketTickersList, goldRatesList, prayerTimesList)
            }

            // Breaking News Slider
            if (breakingNewsList.isNotEmpty()) {
                item {
                    Text(
                        text = "عاجل ومباشر 🔴",
                        color = PremiumAccent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    BreakingNewsSlider(breakingNewsList) { article ->
                        viewModel.selectArticle(article)
                        onNavigate(ROUTE_DETAILS)
                    }
                }
            }

            // Category Bar
            item {
                CategoryTabsRow(selectedCat) { cat ->
                    viewModel.selectCategory(cat)
                }
            }

            // Live TV Floating Badge simulation
            item {
                LiveTvBanner()
            }

            // Feed Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (searchQueryText.isNotEmpty()) "نتائج البحث" else "آخر الأخبار والتغطيات",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (filteredArticlesList.isNotEmpty() && searchQueryText.isEmpty()) {
                        Text(
                            text = "${filteredArticlesList.size} مقالاً",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // News Feed Cards
            if (filteredArticlesList.isEmpty()) {
                item {
                    EmptyStatePlaceholder(
                        title = "لا توجد أخبار حالياً",
                        subtitle = "يرجى التحقق من الكلمة المفتاحية أو تغيير التصنيف المحدد."
                    )
                }
            } else {
                items(filteredArticlesList, key = { it.id }) { article ->
                    NewsFeedCard(article) {
                        viewModel.selectArticle(article)
                        onNavigate(ROUTE_DETAILS)
                    }
                }
            }
        }
    }

    // Voice searching dialog ripple simulation
    if (isVoiceSearchingState) {
        VoiceSearchDialog {
            viewModel.simulateVoiceSearch()
        }
    }
}

@Composable
fun HomeHeader(viewModel: NewsViewModel, onNavigate: (String) -> Unit) {
    val loggedIn by viewModel.isLoggedIn.collectAsState()
    val username by viewModel.currentUser.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_news_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .border(1.dp, PremiumAccent, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "عين مصر",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "الإخبارية Al-Ain",
                    color = PremiumAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Admin Panel shortcut
            IconButton(
                onClick = { onNavigate(ROUTE_ADMIN) },
                modifier = Modifier
                    .size(40.dp)
                    .background(PremiumSurface, CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                    .testTag("admin_nav_button")
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = Color.White, modifier = Modifier.size(20.dp))
            }

            // Quick search
            IconButton(
                onClick = { onNavigate(ROUTE_SEARCH) },
                modifier = Modifier
                    .size(40.dp)
                    .background(PremiumSurface, CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(20.dp))
            }

            // User Avatar Click
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PremiumPrimary)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                    .clickable {
                        if (loggedIn) {
                            onNavigate(ROUTE_SETTINGS)
                        } else {
                            onNavigate(ROUTE_LOGIN)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (loggedIn) {
                    Text(
                        text = username?.take(1)?.uppercase() ?: "ض",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                } else {
                    Icon(Icons.Default.Person, contentDescription = "Login", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun TickerWidgetsSection(
    marketTickers: List<NewsRepository.MarketTicker>,
    goldRates: List<NewsRepository.GoldRate>,
    prayerTimes: List<NewsRepository.PrayerTime>
) {
    var activeWidgetIndex by remember { mutableStateOf(0) } // 0: Market, 1: Gold, 2: Prayers

    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        // Toggle widgets row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WidgetTabButton("البورصة والعملات", activeWidgetIndex == 0) { activeWidgetIndex = 0 }
            WidgetTabButton("أسعار الذهب بمصر", activeWidgetIndex == 1) { activeWidgetIndex = 1 }
            WidgetTabButton("مواقيت الصلاة القاهرية", activeWidgetIndex == 2) { activeWidgetIndex = 2 }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Content
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (activeWidgetIndex) {
                0 -> {
                    items(marketTickers) { ticker ->
                        TickerCard(name = ticker.name, price = "${ticker.price}", change = ticker.change, isGold = false)
                    }
                }
                1 -> {
                    items(goldRates) { gold ->
                        TickerCard(name = gold.type, price = "${gold.priceEgp} ج.م", change = gold.change, isGold = true)
                    }
                }
                2 -> {
                    items(prayerTimes) { prayer ->
                        PrayerCard(name = prayer.name, time = prayer.time)
                    }
                }
            }
        }
    }
}

@Composable
fun WidgetTabButton(text: String, isActive: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) PremiumPrimary else PremiumSurface)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = if (isActive) Color.White else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TickerCard(name: String, price: String, change: Double, isGold: Boolean) {
    val changeColor = if (change >= 0) DarkGreen else Color.Red
    val changeText = if (change >= 0) "+$change%" else "$change%"

    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(135.dp)
            .border(1.dp, PremiumSurface.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isGold) Icons.Default.Star else Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = if (isGold) GoldColor else PremiumAccent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = name, color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = price, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = changeText, color = changeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PrayerCard(name: String, time: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(100.dp)
            .border(1.dp, PremiumSurface.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = name, color = TextSecondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = time, color = GoldColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
fun BreakingNewsSlider(articles: List<NewsArticle>, onArticleClick: (NewsArticle) -> Unit) {
    var currentIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            currentIndex = (currentIndex + 1) % articles.size
        }
    }

    val activeArticle = articles.getOrNull(currentIndex) ?: return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onArticleClick(activeArticle) }
    ) {
        AsyncImage(
            model = activeArticle.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Glassmorphic dark overlay gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.95f)),
                        startY = 100f
                    )
                )
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(PremiumPrimary)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("عاجل", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = activeArticle.author, color = TextSecondary, fontSize = 10.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = activeArticle.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Carousel dots
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                articles.forEachIndexed { idx, _ ->
                    Box(
                        modifier = Modifier
                            .size(if (idx == currentIndex) 16.dp else 6.dp, 6.dp)
                            .clip(CircleShape)
                            .background(if (idx == currentIndex) PremiumPrimary else TextMuted)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryTabsRow(selectedCategory: String, onCategorySelected: (String) -> Unit) {
    val categories = listOf(
        Pair("all", "الكل"),
        Pair("egypt", "مصر 🇪🇬"),
        Pair("politics", "سياسة ⚖️"),
        Pair("economy", "اقتصاد 📈"),
        Pair("tech", "تكنولوجيا 💻"),
        Pair("sports", "رياضة ⚽"),
        Pair("cars", "سيارات 🚗"),
        Pair("world", "العالم 🌍"),
        Pair("health", "صحة 🏥"),
        Pair("entertainment", "فن وثقافة 🎬")
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(categories) { cat ->
            val isSelected = cat.first == selectedCategory
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) PremiumPrimary else PremiumSurface)
                    .border(
                        1.dp,
                        if (isSelected) PremiumAccent else PremiumSurface.copy(alpha = 0.5f),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { onCategorySelected(cat.first) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = cat.second,
                    color = if (isSelected) Color.White else TextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun LiveTvBanner() {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumPrimary.copy(alpha = 0.15f)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .border(1.dp, PremiumPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(PremiumAccent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("البث التلفزيوني المباشر 📺", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("تابع التغطيات الإخبارية المباشرة بجودة عالية", color = TextSecondary, fontSize = 11.sp)
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(PremiumPrimary)
                    .clickable { /* Simulate TV live connection */ }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("شاهد الآن", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun NewsFeedCard(article: NewsArticle, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .border(1.dp, PremiumSurface.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag("news_item_${article.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // News Image
            AsyncImage(
                model = article.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PremiumSurface)
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = getArabicCategoryName(article.category),
                            color = PremiumAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = article.publishDate, color = TextMuted, fontSize = 10.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = article.title,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "✍️ ${article.author}", color = TextSecondary, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "👁️ ${article.viewsCount}", color = TextMuted, fontSize = 10.sp)
                        Text(text = "❤️ ${article.likesCount}", color = TextMuted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

fun getArabicCategoryName(cat: String): String {
    return when (cat) {
        "egypt" -> "مصر"
        "politics" -> "سياسة"
        "economy" -> "اقتصاد"
        "tech" -> "تكنولوجيا"
        "sports" -> "رياضة"
        "cars" -> "سيارات"
        "world" -> "عالم"
        "health" -> "صحة"
        "entertainment" -> "فن وثقافة"
        else -> "عام"
    }
}

@Composable
fun EmptyStatePlaceholder(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Info, contentDescription = null, tint = PremiumAccent, modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = subtitle, color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

// ==========================================
// 4. NEWS DETAILS SCREEN
// ==========================================
@Composable
fun NewsDetailsScreen(viewModel: NewsViewModel, onNavigate: (String) -> Unit) {
    val article by viewModel.selectedArticle.collectAsState()
    val isBookmarkedState = remember { mutableStateOf(false) }
    val isPlayingTts = remember { mutableStateOf(false) }
    val activeCommentsList by viewModel.activeComments.collectAsState()
    val isSummarizingState by viewModel.isSummarizing.collectAsState()
    val aiSummaryText by viewModel.aiSummary.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var commentInputText by remember { mutableStateOf("") }
    var userFontSizeScale by remember { mutableStateOf(14f) }

    val currentArticle = article ?: return

    // Run effect to query bookmarks
    LaunchedEffect(currentArticle) {
        viewModel.isBookmarked(currentArticle.id) {
            isBookmarkedState.value = it
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = PremiumBackground,
        topBar = {
            DetailsTopBar(
                title = getArabicCategoryName(currentArticle.category),
                isBookmarked = isBookmarkedState.value,
                onBack = { onNavigate(ROUTE_HOME) },
                onBookmarkToggle = {
                    viewModel.toggleBookmark(currentArticle)
                    isBookmarkedState.value = !isBookmarkedState.value
                    Toast.makeText(
                        context,
                        if (isBookmarkedState.value) "تم حفظ المقال للمطالعة دون إنترنت" else "تم إزالة المقال من المحفوظات",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onShare = {
                    Toast.makeText(context, "تم نسخ رابط الخبر لمشاركته!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Parallax image cover
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    AsyncImage(
                        model = currentArticle.imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, PremiumBackground.copy(alpha = 0.95f))
                                )
                            )
                    )
                }
            }

            // Meta row (author, date, view count)
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = currentArticle.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 28.sp,
                        modifier = Modifier.testTag("details_article_title")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(PremiumAccent)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = currentArticle.author, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = "محرر عين مصر", color = TextSecondary, fontSize = 10.sp)
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = currentArticle.publishDate, color = TextSecondary, fontSize = 11.sp)
                            Text(text = "وقت القراءة: ${currentArticle.readTimeMin} دقائق", color = TextMuted, fontSize = 10.sp)
                        }
                    }

                    Divider(color = PremiumSurface, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))
                }
            }

            // Audio Player simulation (TTS)
            item {
                TTSPlayerWidget(isPlayingTts.value) {
                    isPlayingTts.value = !isPlayingTts.value
                    Toast.makeText(context, if (isPlayingTts.value) "تم تشغيل القراءة الصوتية الاصطناعية" else "تم إيقاف القراءة الصوتية", Toast.LENGTH_SHORT).show()
                }
            }

            // Custom tools (Font resize)
            item {
                FontSizeController(fontSize = userFontSizeScale) {
                    userFontSizeScale = it
                }
            }

            // AI summary panel (Powered by Gemini!)
            item {
                AiSummaryPanel(
                    isSummarizing = isSummarizingState,
                    summaryText = aiSummaryText,
                    onSummarize = {
                        viewModel.generateAiSummary(currentArticle)
                    }
                )
            }

            // Body content
            item {
                Text(
                    text = currentArticle.content,
                    color = Color.White,
                    fontSize = userFontSizeScale.sp,
                    lineHeight = (userFontSizeScale * 1.6f).sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Likes/Reactions trigger
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.addLike(currentArticle.id)
                            Toast.makeText(context, "شكرًا لتفاعلك!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PremiumSurface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = PremiumAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("أعجبني (${currentArticle.likesCount})", color = Color.White, fontSize = 12.sp)
                    }

                    // Copy Link
                    OutlinedButton(
                        onClick = {
                            Toast.makeText(context, "تم نسخ رابط الخبر بنجاح!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PremiumSurface)
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("نسخ الرابط", color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            // Related section title
            item {
                Text(
                    text = "التعليقات والمناقشات (${activeCommentsList.size})",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Interactive Comment Input
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentInputText,
                        onValueChange = { commentInputText = it },
                        placeholder = { Text("شارك برأيك في هذا الخبر بكل موضوعية...", color = TextMuted, fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PremiumAccent,
                            unfocusedBorderColor = PremiumSurface,
                            focusedContainerColor = PremiumSurface,
                            unfocusedContainerColor = PremiumSurface
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("comment_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (commentInputText.isNotEmpty()) {
                                viewModel.addComment(currentArticle.id, commentInputText)
                                commentInputText = ""
                                Toast.makeText(context, "تم نشر تعليقك فوراً بنجاح!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(PremiumPrimary, CircleShape)
                            .testTag("comment_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Lazy lists of Comments
            if (activeCommentsList.isEmpty()) {
                item {
                    Text(
                        text = "كن أول من يعلق على هذا الخبر الهام.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(activeCommentsList) { comment ->
                    CommentItemRow(comment)
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun DetailsTopBar(
    title: String,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onShare: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(PremiumBackground)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onBack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Row {
            IconButton(onClick = { onBookmarkToggle() }) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (isBookmarked) GoldColor else Color.White
                )
            }
            IconButton(onClick = { onShare() }) {
                Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
            }
        }
    }
}

@Composable
fun TTSPlayerWidget(isPlaying: Boolean, onPlayToggle: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .border(1.dp, PremiumSurface, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onPlayToggle() },
                    modifier = Modifier
                        .size(44.dp)
                        .background(PremiumPrimary, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("استمع إلى تفاصيل المقال 🎧", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        text = if (isPlaying) "جاري تشغيل القارئ الصوتي المتميز للخبر..." else "توليد قراءة صوتية باللغة العربية الفصحى",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Animated Visualizer Simulation
            if (isPlaying) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    AnimatedVisualizerBar(delayMs = 0)
                    AnimatedVisualizerBar(delayMs = 200)
                    AnimatedVisualizerBar(delayMs = 400)
                    AnimatedVisualizerBar(delayMs = 100)
                }
            }
        }
    }
}

@Composable
fun AnimatedVisualizerBar(delayMs: Int) {
    val infiniteTransition = rememberInfiniteTransition()
    val heightScale by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, delayMillis = delayMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .width(3.dp)
            .height(heightScale.dp)
            .background(PremiumAccent, RoundedCornerShape(2.dp))
    )
}

@Composable
fun FontSizeController(fontSize: Float, onFontSizeChanged: (Float) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("حجم الخط القارئ", color = TextSecondary, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("أ", color = Color.White, fontSize = 12.sp, modifier = Modifier.clickable { onFontSizeChanged(12f) })
                Slider(
                    value = fontSize,
                    onValueChange = { onFontSizeChanged(it) },
                    valueRange = 12f..24f,
                    colors = SliderDefaults.colors(
                        thumbColor = PremiumAccent,
                        activeTrackColor = PremiumPrimary,
                        inactiveTrackColor = PremiumSurface
                    ),
                    modifier = Modifier
                        .width(180.dp)
                        .padding(horizontal = 12.dp)
                )
                Text("أ", color = Color.White, fontSize = 20.sp, modifier = Modifier.clickable { onFontSizeChanged(24f) })
            }
        }
    }
}

@Composable
fun AiSummaryPanel(
    isSummarizing: Boolean,
    summaryText: String?,
    onSummarize: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumPrimary.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(1.dp, PremiumAccent.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldColor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("الملخص الذكي (Gemini AI) 🤖", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                if (summaryText == null && !isSummarizing) {
                    Button(
                        onClick = { onSummarize() },
                        colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("ai_summarize_button")
                    ) {
                        Text("لخص بالذكاء الاصطناعي", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (isSummarizing) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = PremiumAccent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("جاري صياغة ملخص تنفيذي بالذكاء الاصطناعي...", color = TextSecondary, fontSize = 12.sp)
                }
            }

            if (summaryText != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = summaryText,
                    color = Color.White,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.testTag("ai_summary_content")
                )
            }
        }
    }
}

@Composable
fun CommentItemRow(comment: Comment) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(PremiumPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = comment.userName.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = comment.userName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Text(text = "الآن", color = TextMuted, fontSize = 10.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = comment.commentText, color = TextSecondary, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "👍 أعجبني", color = TextMuted, fontSize = 10.sp, modifier = Modifier.clickable { })
                Text(text = "💬 رد", color = TextMuted, fontSize = 10.sp, modifier = Modifier.clickable { })
            }
        }
    }
}

// ==========================================
// 5. SEARCH SCREEN
// ==========================================
@Composable
fun SearchScreen(viewModel: NewsViewModel, onNavigate: (String) -> Unit) {
    val searchQueryText by viewModel.searchQuery.collectAsState()
    val isAiGeneratingState by viewModel.isAiGeneratingSuggestions.collectAsState()
    val aiResponseText by viewModel.aiSuggestionResponse.collectAsState()
    val filteredArticlesList by viewModel.filteredArticles.collectAsState()
    val context = LocalContext.current

    val trendingKeywords = listOf("العاصمة الإدارية", "البنك المركزي", "قناة السويس", "الأهلي والزمالك", "المتحف المصري الكبير")

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = PremiumBackground,
        bottomBar = {
            BottomNavigationBar(currentRoute = ROUTE_SEARCH, onNavigate = onNavigate)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQueryText,
                    onValueChange = { viewModel.search(it) },
                    placeholder = { Text("ابحث عن أي حدث، مقال، أو موضوع...", color = TextMuted, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PremiumAccent) },
                    trailingIcon = {
                        if (searchQueryText.isNotEmpty()) {
                            IconButton(onClick = { viewModel.search("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                            }
                        } else {
                            IconButton(onClick = { viewModel.simulateVoiceSearch() }) {
                                Icon(Icons.Default.Mic, contentDescription = "Voice", tint = PremiumAccent)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = PremiumAccent,
                        unfocusedBorderColor = PremiumSurface,
                        focusedContainerColor = PremiumSurface,
                        unfocusedContainerColor = PremiumSurface
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_text_input")
                )
            }

            // AI suggestions panel
            Card(
                colors = CardDefaults.cardColors(containerColor = PremiumPrimary.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .border(1.dp, PremiumAccent.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("مستشار الأخبار الذكي AI 🤖", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        if (searchQueryText.isNotEmpty() && !isAiGeneratingState) {
                            Button(
                                onClick = { viewModel.getAiSuggestions(searchQueryText) },
                                colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("اسأل المستشار الذكي", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (isAiGeneratingState) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = PremiumAccent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري استخلاص التوصيات الإخبارية من المستشار الذكي...", color = TextSecondary, fontSize = 12.sp)
                        }
                    }

                    if (aiResponseText != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = aiResponseText!!,
                            color = Color.White,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    } else if (searchQueryText.isEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("اكتب استفساراً كـ \"توقعات الاقتصاد المصري\" ثم اسأل المستشار للحصول على خلاصة وتحليل وافي.", color = TextMuted, fontSize = 11.sp)
                    }
                }
            }

            // Trending block
            if (searchQueryText.isEmpty()) {
                Text(
                    text = "الكلمات الأكثر بحثاً بمصر ⚡",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )

                FlowRowLayout(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    spacing = 8.dp
                ) {
                    trendingKeywords.forEach { keyword ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(PremiumSurface)
                                .clickable { viewModel.search(keyword) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(text = keyword, color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                // News list filtered
                LazyColumn(modifier = Modifier.weight(1f)) {
                    if (filteredArticlesList.isEmpty()) {
                        item {
                            EmptyStatePlaceholder(
                                title = "لا توجد نتائج مطابقة",
                                subtitle = "عذراً، لم نجد أي محتوى يطابق بحثك. جرب كلمات مفتاحية عامة."
                            )
                        }
                    } else {
                        items(filteredArticlesList, key = { it.id }) { article ->
                            NewsFeedCard(article) {
                                viewModel.selectArticle(article)
                                onNavigate(ROUTE_DETAILS)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Custom flow-like wrap layout helper
@Composable
fun FlowRowLayout(
    modifier: Modifier = Modifier,
    spacing: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit
) {
    // Basic implementation since standard FlowRow is part of experimental layout
    Box(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
        }
    }
}

@Composable
fun VoiceSearchDialog(onDismiss: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    AlertDialog(
        onDismissRequest = { onDismiss() },
        containerColor = PremiumSurface,
        title = {
            Text("جاري الاستماع لصوتك 🎙️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("تحدث الآن، محرك البحث الذكي لعين مصر يقوم بالتقاط نبرات صوتك وتحليلها فورياً...", color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(32.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(100.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size((60 * pulseScale).dp)
                            .clip(CircleShape)
                            .background(PremiumPrimary.copy(alpha = 0.3f))
                    )
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(PremiumPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        },
        confirmButton = {}
    )
}

// ==========================================
// 6. BOOKMARKS (SAVED) SCREEN
// ==========================================
@Composable
fun SavedScreen(viewModel: NewsViewModel, onNavigate: (String) -> Unit) {
    val bookmarkList by viewModel.bookmarks.collectAsState()
    val bookmarkFoldersList by viewModel.bookmarkFolders.collectAsState()
    val allArticlesList by viewModel.allArticles.collectAsState()

    var activeFolder by remember { mutableStateOf("عام") }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var newFolderNameInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = PremiumBackground,
        bottomBar = {
            BottomNavigationBar(currentRoute = ROUTE_SAVED, onNavigate = onNavigate)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("المطالعة دون اتصال 📥", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = { showCreateFolderDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .background(PremiumSurface, CircleShape)
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = "New Folder", tint = Color.White)
                }
            }

            // Collection folders horizontal row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(bookmarkFoldersList) { folder ->
                    val isSelected = folder == activeFolder
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) PremiumPrimary else PremiumSurface)
                            .clickable { activeFolder = folder }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.FolderOpen else Icons.Default.Folder,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = folder, color = if (isSelected) Color.White else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Filtered bookmarked articles
            val filteredBookmarks = bookmarkList.filter { it.folderName == activeFolder }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (filteredBookmarks.isEmpty()) {
                    item {
                        EmptyStatePlaceholder(
                            title = "هذه المجموعة فارغة",
                            subtitle = "احفظ المقالات الإخبارية في هذه المجموعة لتظهر لك فوراً للمطالعة دون إنترنت."
                        )
                    }
                } else {
                    items(filteredBookmarks, key = { it.id }) { bookmark ->
                        val matchedArticle = allArticlesList.find { it.id == bookmark.articleId }
                        BookmarkCardRow(bookmark, matchedArticle, onNavigate, viewModel)
                    }
                }
            }
        }
    }

    if (showCreateFolderDialog) {
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            containerColor = PremiumSurface,
            title = { Text("إنشاء مجموعة جديدة", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    Text("صنف محفوظاتك ليسهل عليك تصفحها لاحقاً دون اتصال بالإنترنت.", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newFolderNameInput,
                        onValueChange = { newFolderNameInput = it },
                        placeholder = { Text("مثال: الاقتصاد المصري", color = TextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PremiumAccent,
                            unfocusedBorderColor = PremiumBackground
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newFolderNameInput.isNotEmpty()) {
                            // Dummy trigger to register custom bookmark folders or bookmarks
                            activeFolder = newFolderNameInput
                            showCreateFolderDialog = false
                            newFolderNameInput = ""
                            Toast.makeText(context, "تم إنشاء المجموعة بنجاح!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary)
                ) {
                    Text("إنشاء", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) {
                    Text("إلغاء", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun BookmarkCardRow(
    bookmark: Bookmark,
    article: NewsArticle?,
    onNavigate: (String) -> Unit,
    viewModel: NewsViewModel
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .border(1.dp, PremiumSurface.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .clickable {
                if (article != null) {
                    viewModel.selectArticle(article)
                    onNavigate(ROUTE_DETAILS)
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = bookmark.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(75.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = getArabicCategoryName(bookmark.category), color = PremiumAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = bookmark.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Delete bookmark
            IconButton(onClick = {
                if (article != null) {
                    viewModel.toggleBookmark(article)
                }
            }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted)
            }
        }
    }
}

// ==========================================
// 7. SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(viewModel: NewsViewModel, onNavigate: (String) -> Unit) {
    val loggedIn by viewModel.isLoggedIn.collectAsState()
    val username by viewModel.currentUser.collectAsState()
    val email by viewModel.currentUserEmail.collectAsState()
    val language by viewModel.currentLanguage.collectAsState()
    val notifications by viewModel.notificationsEnabled.collectAsState()
    val isDarkState by viewModel.isDarkMode.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isCleaningCache by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = PremiumBackground,
        bottomBar = {
            BottomNavigationBar(currentRoute = ROUTE_SETTINGS, onNavigate = onNavigate)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "الإعدادات الفاخرة ⚙️",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Auth profile card
            Card(
                colors = CardDefaults.cardColors(containerColor = PremiumSurface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(1.dp, PremiumSurface, RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(PremiumPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = username?.take(1)?.uppercase() ?: "ض",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = username ?: "ضيف زائر", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(text = if (loggedIn) email ?: "" else "لم تسجل دخولك بعد", color = TextSecondary, fontSize = 12.sp)
                    }

                    if (loggedIn) {
                        IconButton(onClick = {
                            viewModel.logout()
                            Toast.makeText(context, "تم تسجيل الخروج", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = PremiumAccent)
                        }
                    } else {
                        Button(
                            onClick = { onNavigate(ROUTE_LOGIN) },
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("دخول", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Settings options list
            Text("تفضيلات التطبيق", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            SettingsToggleRow(
                icon = Icons.Default.Language,
                title = "لغة التطبيق (اللغة الحالية)",
                subtitle = if (language == "ar") "العربية" else "English",
                onClick = { viewModel.toggleLanguage() }
            )

            SettingsSwitchRow(
                icon = Icons.Default.Notifications,
                title = "إشعارات الأخبار العاجلة",
                subtitle = "تنبيهات فورية بأهم الأحداث والقرارات الرسمية بمصر",
                checked = notifications,
                onCheckedChange = { viewModel.toggleNotifications() }
            )

            SettingsSwitchRow(
                icon = Icons.Default.Brightness4,
                title = "مظهر AMOLED الداكن الفاخر",
                subtitle = "تقليل استهلاك البطارية وحماية وراحة العينين",
                checked = isDarkState,
                onCheckedChange = { viewModel.toggleDarkMode() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("النظام والتخزين", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            SettingsActionRow(
                icon = Icons.Default.Cached,
                title = "تنظيف التخزين المؤقت للصور",
                subtitle = "مساحة التخزين المؤقتة الحالية: 24.5 MB",
                isLoading = isCleaningCache
            ) {
                isCleaningCache = true
                scope.launch {
                    delay(2000)
                    isCleaningCache = false
                    Toast.makeText(context, "تم مسح وتصفية الذاكرة المؤقتة بنجاح!", Toast.LENGTH_SHORT).show()
                }
            }

            SettingsActionRow(
                icon = Icons.Default.History,
                title = "مسح سجل تصفح الأخبار",
                subtitle = "سيتم تصفير إحصائيات القراءة الخاصة بك بالكامل",
                isLoading = false
            ) {
                viewModel.clearReadingHistory()
                Toast.makeText(context, "تم مسح سجل القراءة والتاريخ بنجاح", Toast.LENGTH_SHORT).show()
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("حول الوكالة الإخبارية", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            SettingsSimpleRow(title = "شروط الاستخدام وسياسة الخصوصية", icon = Icons.Default.PrivacyTip)
            SettingsSimpleRow(title = "تواصل مع الإدارة والتحرير لعين مصر", icon = Icons.Default.ContactMail)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "عين مصر الإخبارية - إصدار 1.0.0 (بناء مؤسسي)",
                color = TextMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SettingsToggleRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = PremiumAccent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = subtitle, color = TextSecondary, fontSize = 11.sp)
                }
            }
            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = TextMuted)
        }
    }
}

@Composable
fun SettingsSwitchRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = PremiumAccent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = subtitle, color = TextSecondary, fontSize = 11.sp)
                }
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = PremiumAccent, checkedTrackColor = PremiumPrimary))
        }
    }
}

@Composable
fun SettingsActionRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, isLoading: Boolean, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { if (!isLoading) onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = PremiumAccent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = subtitle, color = TextSecondary, fontSize = 11.sp)
                }
            }

            if (isLoading) {
                CircularProgressIndicator(color = PremiumAccent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            } else {
                Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = TextMuted)
            }
        }
    }
}

@Composable
fun SettingsSimpleRow(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = title, color = Color.White, fontSize = 13.sp)
            }
            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = TextMuted)
        }
    }
}

// ==========================================
// 8. ADMIN DASHBOARD SCREEN
// ==========================================
@Composable
fun AdminDashboardScreen(viewModel: NewsViewModel, onNavigate: (String) -> Unit) {
    val articlesList by viewModel.allArticles.collectAsState()
    val commentsList by viewModel.activeComments.collectAsState()

    var showPostArticleDialog by remember { mutableStateOf(false) }
    var articleTitleInput by remember { mutableStateOf("") }
    var articleContentInput by remember { mutableStateOf("") }
    var articleCategoryInput by remember { mutableStateOf("egypt") }
    var articleAuthorInput by remember { mutableStateOf("") }
    var articleImageUrlInput by remember { mutableStateOf("") }
    var articleIsBreakingInput by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = PremiumBackground,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(PremiumSurface)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onNavigate(ROUTE_HOME) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("لوحة تحكم عين مصر 👑", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Stats Grid
            Text("إحصائيات وتحليلات القراءة الحية 📊", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AdminStatCard("إجمالي المشاهدات", "24.2K", "+12%", Modifier.weight(1f))
                AdminStatCard("إجمالي التفاعلات", "8.9K", "+5%", Modifier.weight(1f))
                AdminStatCard("المقالات المنشورة", "${articlesList.size}", "نشط", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Canvas Graph Plot (Simulated Analytics telemetry)
            Card(
                colors = CardDefaults.cardColors(containerColor = PremiumSurface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .border(1.dp, PremiumSurface, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("منحنى التصفح الأسبوعي للجمهور", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    // Pure Canvas Custom Drawing
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    ) {
                        val points = listOf(20f, 60f, 40f, 80f, 50f, 90f, 100f)
                        val widthBetween = size.width / (points.size - 1)
                        val maxVal = 120f
                        val path = Path()

                        points.forEachIndexed { idx, value ->
                            val x = idx * widthBetween
                            val y = size.height - (value / maxVal * size.height)
                            if (idx == 0) {
                                path.moveTo(x, y)
                            } else {
                                path.lineTo(x, y)
                            }
                            drawCircle(color = PremiumPrimary, radius = 4f, center = Offset(x, y))
                        }

                        drawPath(
                            path = path,
                            color = PremiumAccent,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Actions Block
            Text("إدارة المنشورات ومحتوى الوكالة", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(12.dp))

            // Post new article button
            Button(
                onClick = { showPostArticleDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("admin_post_article_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("تحرير ونشر خبر عاجل جديد", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fast Push notify dialog
            Button(
                onClick = {
                    Toast.makeText(context, "تم إرسال إشعار عاجل فوري لكافة الهواتف النشطة بمصر!", Toast.LENGTH_LONG).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PremiumSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Default.SendTimeExtension, contentDescription = null, tint = GoldColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text("إرسال إشعار دفع (Push Notify) فوري للجمهور", color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Backup & restore controls
            Card(
                colors = CardDefaults.cardColors(containerColor = PremiumCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("سلامة قاعدة البيانات والنسخ الاحتياطي", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { Toast.makeText(context, "تم إنشاء نسخة احتياطية آمنة بنجاح!", Toast.LENGTH_SHORT).show() },
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumSurface),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("نسخ احتياطي", color = TextSecondary, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { Toast.makeText(context, "تم استعادة قاعدة البيانات لآخر حالة سليمة!", Toast.LENGTH_SHORT).show() },
                            colors = ButtonDefaults.buttonColors(containerColor = PremiumSurface),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("استعادة البيانات", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    if (showPostArticleDialog) {
        AlertDialog(
            onDismissRequest = { showPostArticleDialog = false },
            containerColor = PremiumSurface,
            title = { Text("تحرير ونشر مقال إخباري", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = articleTitleInput,
                        onValueChange = { articleTitleInput = it },
                        label = { Text("عنوان الخبر", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = PremiumAccent, unfocusedBorderColor = PremiumBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_article_title_input")
                    )

                    OutlinedTextField(
                        value = articleContentInput,
                        onValueChange = { articleContentInput = it },
                        label = { Text("تفاصيل المقال والخبر الهام", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = PremiumAccent, unfocusedBorderColor = PremiumBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    )

                    OutlinedTextField(
                        value = articleAuthorInput,
                        onValueChange = { articleAuthorInput = it },
                        label = { Text("اسم المحرر الكاتب", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = PremiumAccent, unfocusedBorderColor = PremiumBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Category dropdown simplified
                    OutlinedTextField(
                        value = articleCategoryInput,
                        onValueChange = { articleCategoryInput = it },
                        label = { Text("الفئة (egypt, politics, economy, tech, sports, cars)", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = PremiumAccent, unfocusedBorderColor = PremiumBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = articleImageUrlInput,
                        onValueChange = { articleImageUrlInput = it },
                        label = { Text("رابط صورة الخبر (اختياري)", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = PremiumAccent, unfocusedBorderColor = PremiumBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = articleIsBreakingInput,
                            onCheckedChange = { articleIsBreakingInput = it },
                            colors = CheckboxDefaults.colors(checkedColor = PremiumPrimary)
                        )
                        Text("تعليم الخبر كـ عاجل فوري 🚨", color = Color.White, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (articleTitleInput.isNotEmpty() && articleContentInput.isNotEmpty() && articleAuthorInput.isNotEmpty()) {
                            viewModel.addCustomArticle(
                                title = articleTitleInput,
                                content = articleContentInput,
                                category = articleCategoryInput,
                                imageUrl = articleImageUrlInput,
                                author = articleAuthorInput,
                                isBreaking = articleIsBreakingInput
                            )
                            showPostArticleDialog = false
                            // Clear inputs
                            articleTitleInput = ""
                            articleContentInput = ""
                            articleAuthorInput = ""
                            articleIsBreakingInput = false
                            Toast.makeText(context, "تم تحرير الخبر وإدراجه حياً بقاعدة البيانات!", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "يرجى تعبئة كافة الحقول الرئيسية أولاً", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary),
                    modifier = Modifier.testTag("admin_post_confirm_button")
                ) {
                    Text("نشر الآن", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPostArticleDialog = false }) {
                    Text("إلغاء", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun AdminStatCard(title: String, valStr: String, trend: String, modifier: Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PremiumSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, color = TextSecondary, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = valStr, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = trend, color = if (trend.contains("-")) Color.Red else DarkGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// BOTTOM NAVIGATION BAR
// ==========================================
@Composable
fun BottomNavigationBar(currentRoute: String, onNavigate: (String) -> Unit) {
    var showLiveDialog by remember { mutableStateOf(false) }

    Surface(
        color = PremiumSurface,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .border(width = 0.5.dp, color = Color.White.copy(alpha = 0.08f)),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .padding(bottom = 6.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab 1: Home
            BottomTabItem(
                icon = Icons.Default.Home,
                label = "الرئيسية",
                isSelected = currentRoute == ROUTE_HOME,
                onClick = { onNavigate(ROUTE_HOME) },
                modifier = Modifier.testTag("nav_home")
            )

            // Tab 2: Search/Sections
            BottomTabItem(
                icon = Icons.Default.Search,
                label = "أقسام",
                isSelected = currentRoute == ROUTE_SEARCH,
                onClick = { onNavigate(ROUTE_SEARCH) },
                modifier = Modifier.testTag("nav_search")
            )

            // Central Tab 3: LIVE Broadcast Floating Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .offset(y = (-10).dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(PremiumPrimary)
                        .clickable { showLiveDialog = true }
                        .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "بث مباشر",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = "بث مباشر",
                    color = PremiumAccent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 12.dp)
                )
            }

            // Tab 4: Saved/Bookmarks
            BottomTabItem(
                icon = Icons.Default.Bookmark,
                label = "المحفوظات",
                isSelected = currentRoute == ROUTE_SAVED,
                onClick = { onNavigate(ROUTE_SAVED) },
                modifier = Modifier.testTag("nav_saved")
            )

            // Tab 5: Account/Settings
            BottomTabItem(
                icon = Icons.Default.Person,
                label = "حسابي",
                isSelected = currentRoute == ROUTE_SETTINGS,
                onClick = { onNavigate(ROUTE_SETTINGS) },
                modifier = Modifier.testTag("nav_settings")
            )
        }
    }

    if (showLiveDialog) {
        LiveBroadcastDialog(onDismiss = { showLiveDialog = false })
    }
}

@Composable
fun BottomTabItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(60.dp)
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) PremiumAccent else TextSecondary.copy(alpha = 0.6f),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isSelected) PremiumAccent else TextSecondary.copy(alpha = 0.6f),
            fontSize = 9.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun LiveBroadcastDialog(onDismiss: () -> Unit) {
    var isMuted by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var activeViewerCount by remember { mutableStateOf(12840) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            activeViewerCount += (Math.random() * 20 - 10).toInt()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PremiumSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(PremiumAccent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "البث المباشر - عين مصر",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Simulated Video Player Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black)
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1541872703-74c5e440d4f9?auto=format&fit=crop&q=80&w=600",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().alpha(0.6f)
                    )

                    // Video Controls overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        // LIVE badge
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .clip(RoundedCornerShape(6.dp))
                                .background(PremiumPrimary)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "مباشر",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // Viewer Count badge
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(10.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "$activeViewerCount",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Center Play/Pause
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                .align(Alignment.Center)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Bottom Mute/Unmute
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                .align(Alignment.BottomEnd)
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "التغطية الخاصة: المشروعات القومية وتأثيرها الاستثماري بمصر",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "تبث القناة حالياً مباشرة لمناقشة أبعاد الخطة التنموية في مجالات الطاقة المستدامة والنقل الذكي.",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PremiumPrimary)
            ) {
                Text("إغلاق البث", color = Color.White)
            }
        }
    )
}
