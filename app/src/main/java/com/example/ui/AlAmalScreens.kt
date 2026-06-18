package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import java.text.SimpleDateFormat
import java.util.*

// Core Brand Cyan Paint Color
val AlAmalCyan = Color(0xFF00BFFF)
val AlAmalDarkNavy = Color(0xFF0C1921)
val AlAmalSoftBlue = Color(0xFFE1F5FE)

// Helper formatting date
fun formatTimestamp(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return formatter.format(Date(millis))
}

@Composable
fun AlAmalAppContent(viewModel: AlAmalViewModel) {
    val currentView by viewModel.currentScreen.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val statusMsg by viewModel.statusMessage.collectAsState()
    val errorMsg by viewModel.errorMessage.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (currentView) {
            "SPLASH" -> SplashScreen(
                onLoaded = { viewModel.navigateTo("LOGIN") }
            )
            "LOGIN" -> LoginScreen(viewModel)
            "REGISTER" -> RegisterScreen(viewModel)
            "RESET" -> ResetPasswordScreen(viewModel)
            else -> {
                // Main Authenticated Scaffold
                Scaffold(
                    topBar = {
                        if (currentView != "MAIN") {
                            AlAmalTopAppBar(
                                userName = currentUser?.fullName ?: "زائر",
                                userRole = currentUser?.role ?: "CUSTOMER",
                                currentScreen = currentView,
                                onLogout = { viewModel.executeLogout() },
                                onGoBack = { viewModel.goBack() }
                            )
                        }
                    },
                    bottomBar = {
                        if (currentView in listOf("MAIN", "NOTIFICATIONS", "REPORTS", "AUDIT_LOGS", "ADMIN_CONSOLE")) {
                            AlAmalBottomNavigationBar(currentView) { target ->
                                viewModel.navigateTo(target)
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentView,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screen_transit"
                        ) { screen ->
                            when (screen) {
                                "MAIN" -> HomeScreen(viewModel)
                                "SERVICE_SCREEN" -> ServiceScreen(viewModel)
                                "TRANSFER" -> TransferScreen(viewModel)
                                "AGENTS" -> AgentsScreen(viewModel)
                                "REPORTS" -> ReportsScreen(viewModel)
                                "NOTIFICATIONS" -> NotificationsScreen(viewModel)
                                "AUDIT_LOGS" -> AuditLogsScreen(viewModel)
                                "ADMIN_CONSOLE" -> AdminConsoleScreen(viewModel)
                            }
                        }

                        // Overlay Alerts for User Messages
                        statusMsg?.let { msg ->
                            StatusAlertBanner(message = msg, isError = false, onDismiss = { viewModel.clearFeedback() })
                        }
                        errorMsg?.let { msg ->
                            StatusAlertBanner(message = msg, isError = true, onDismiss = { viewModel.clearFeedback() })
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// A. SPLASH SCREEN (شاشة الترحيب)
// ==========================================
@Composable
fun SplashScreen(onLoaded: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2200)
        onLoaded()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF003853), Color(0xFF0C1921), Color(0xFF1E2F3A))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            // Glowing Custom Canvas Logo
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color.White.copy(alpha = 0.05f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Communication Signal Wave Simulation
                Canvas(modifier = Modifier.size(110.dp)) {
                    drawCircle(
                        color = AlAmalCyan,
                        radius = size.minDimension / 2.2f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
                    )
                    drawCircle(
                        color = AlAmalCyan.copy(alpha = 0.5f),
                        radius = size.minDimension / 1.6f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                    // Centered stylized communication towers + digital transaction flow
                    drawCircle(
                        color = Color.White,
                        radius = 16.dp.toPx()
                    )
                }
                Icon(
                    imageVector = Icons.Default.Transform,
                    contentDescription = null,
                    tint = AlAmalCyan,
                    modifier = Modifier.size(45.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Brand Typography
            Text(
                text = "الأمل تيليكوم",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "بوابتك الآمنة للمدفوعات الرقمية وصرف الحوالات",
                fontSize = 14.sp,
                color = AlAmalCyan,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(100.dp))
            // Loading Ring
            CircularProgressIndicator(
                color = AlAmalCyan,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }

        Text(
            text = "إصدار v2.0 • محمي برقم سري",
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        )
    }
}

// ==========================================
// B. LOGIN SCREEN (شاشة تسجيل الدخول)
// ==========================================
@Composable
fun LoginScreen(viewModel: AlAmalViewModel) {
    val phone by viewModel.loginPhone.collectAsState()
    val password by viewModel.loginPassword.collectAsState()

    var showPass by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AlAmalDarkNavy)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Smaller Brand Header
            Card(
                colors = CardDefaults.cardColors(containerColor = AlAmalCyan.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = AlAmalCyan,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "تسجيل الدخول",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "منظومة الأمل تيليكوم للخدمات المالية السريعة",
                fontSize = 13.sp,
                color = Color.LightGray,
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Inputs Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.End // RTL Flow
                ) {
                    Text(
                        text = "رقم الهاتف",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AlAmalDarkNavy
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { viewModel.loginPhone.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_phone_input")
                            .align(Alignment.CenterHorizontally),
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = AlAmalCyan) },
                        placeholder = { Text("مثال: 777777777", textAlign = TextAlign.End) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "كلمة المرور",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AlAmalDarkNavy
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { viewModel.loginPassword.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                            .align(Alignment.CenterHorizontally),
                        leadingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    imageVector = if (showPass) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = AlAmalCyan
                                )
                            }
                        },
                        visualTransformation = if (showPass) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        placeholder = { Text("أدخل كلمة المرور الخاصة بك", textAlign = TextAlign.End) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "نسيت كلمة المرور؟",
                        color = AlAmalCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.navigateTo("RESET") }
                            .padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Login Action Button (Cyan Gradient lookalike)
                    Button(
                        onClick = { viewModel.executeLogin() },
                        colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_submit_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("تسجيل الدخول الآمن", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "أنشئ حساباً جديداً",
                    color = AlAmalCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { viewModel.navigateTo("REGISTER") }
                )
                Text(text = " ليس لديك حساب؟ ", color = Color.White)
            }

            Spacer(modifier = Modifier.height(30.dp))

            // QUICK DEMO AUTOLOGIN CARD FOR TESTERS (MANDATORY IN AI STUDIO PREVIEWS TO UNLOCK SERVICES!)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🔑 نظام تجريبي سريع للتقييم",
                        color = AlAmalCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                viewModel.loginPhone.value = "777777777"
                                viewModel.loginPassword.value = "admin123"
                                viewModel.executeLogin()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan.copy(alpha = 0.2f)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("مدير النظام", color = Color.White, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                viewModel.loginPhone.value = "775555555"
                                viewModel.loginPassword.value = "agent123"
                                viewModel.executeLogin()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("الوكيل الافتراضي", color = Color.White, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                viewModel.loginPhone.value = "770000000"
                                viewModel.loginPassword.value = "user123"
                                viewModel.executeLogin()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("عميل عادي", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// C. REGISTER SCREEN (شاشة تسجيل حساب جديد)
// ==========================================
@Composable
fun RegisterScreen(viewModel: AlAmalViewModel) {
    val phone by viewModel.regPhone.collectAsState()
    val fullName by viewModel.regFullName.collectAsState()
    val password by viewModel.regPassword.collectAsState()
    val role by viewModel.regRole.collectAsState()

    var showPass by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AlAmalDarkNavy)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "إنشاء حساب في الأمل",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "يرجى ملء البيانات التالية للانضمام إلينا",
                fontSize = 12.sp,
                color = Color.LightGray,
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    // Full Name
                    Text(text = "الاسم الكامل", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { viewModel.regFullName.value = it },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null, tint = AlAmalCyan) },
                        placeholder = { Text("ادخل الاسم الثلاثي", textAlign = TextAlign.End) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Phone
                    Text(text = "رقم الهاتف", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { viewModel.regPhone.value = it },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = AlAmalCyan) },
                        placeholder = { Text("مثال: 777123456", textAlign = TextAlign.End) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Password
                    Text(text = "كلمة المرور", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { viewModel.regPassword.value = it },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    imageVector = if (showPass) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = AlAmalCyan
                                )
                            }
                        },
                        visualTransformation = if (showPass) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        placeholder = { Text("يجب ألا تقل عن 6 خانات", textAlign = TextAlign.End) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Role Picker
                    Text(text = "نوع الحساب", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("CUSTOMER" to "مشترك عادي", "AGENT" to "وكيل", "ADMIN" to "مسؤول").forEach { (roleKey, roleLabel) ->
                            val isSelected = role == roleKey
                            Button(
                                onClick = { viewModel.regRole.value = roleKey },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) AlAmalCyan else Color.LightGray.copy(alpha = 0.3f),
                                    contentColor = if (isSelected) Color.White else Color.DarkGray
                                ),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(roleLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { viewModel.executeRegister() },
                        colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("إنشاء الحساب الآمن", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "سجل دخولك هنا",
                    color = AlAmalCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { viewModel.navigateTo("LOGIN") }
                )
                Text(text = " لديك حساب بالفعل؟ ", color = Color.White)
            }
        }
    }
}

// ==========================================
// D. FORGOT/RESET PASSWORD SCREEN (استعادة كلمة المرور)
// ==========================================
@Composable
fun ResetPasswordScreen(viewModel: AlAmalViewModel) {
    val phone by viewModel.resetPhone.collectAsState()
    val pin by viewModel.resetPin.collectAsState()
    val newPassword by viewModel.resetNewPassword.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AlAmalDarkNavy),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "استعادة كلمة المرور",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "التحقق السريع وحفظ البيانات الأمنية",
                fontSize = 12.sp,
                color = AlAmalCyan,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(text = "رقم الهاتف المسجل", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { viewModel.resetPhone.value = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("مثال: 777777777", textAlign = TextAlign.End) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = "رمز الأمان السري OTP (الافتراضي 1234)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { viewModel.resetPin.value = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("أدخل الكود المكون من 4 أرقام", textAlign = TextAlign.End) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = "كلمة المرور الجديدة", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { viewModel.resetNewPassword.value = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("الرجاء كتابة كلمة مرور قوية", textAlign = TextAlign.End) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { viewModel.executeResetPassword() },
                        colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("تغيير كلمة المرور وتفعيلها", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.navigateTo("LOGIN") },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("العودة لصفحة تسجيل الدخول", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// E. TOP APP BAR (شريط العنوان الاحترافي)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlAmalTopAppBar(
    userName: String,
    userRole: String,
    currentScreen: String,
    onLogout: () -> Unit,
    onGoBack: () -> Unit
) {
    val rtlDirection = androidx.compose.ui.unit.LayoutDirection.Rtl

    val screenTitle = when(currentScreen) {
        "MAIN" -> "الرئيسية • الأمل تيليكوم"
        "SERVICE_SCREEN" -> "تنفيذ الخدمة الرقمية"
        "TRANSFER" -> "بوابة الحوالات النقدية"
        "AGENTS" -> "إدارة وكلاء المبيعات"
        "REPORTS" -> "المبيعات والتقارير المالية"
        "NOTIFICATIONS" -> "تنبيهات النظام والإشعارات"
        "AUDIT_LOGS" -> "سجل الأمان والعمليات (Audit)"
        "ADMIN_CONSOLE" -> "لوحة تحكم مدير النظام"
        else -> "الأمل تيليكوم"
    }

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = AlAmalDarkNavy,
            titleContentColor = Color.White
        ),
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(screenTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (userRole == "ADMIN") "مدير النظام" else if (userRole == "AGENT") "الوكيل" else "مشترك عادي",
                        color = AlAmalCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("• $userName", color = Color.LightGray, fontSize = 11.sp)
                }
            }
        },
        navigationIcon = {
            if (currentScreen != "MAIN") {
                IconButton(onClick = onGoBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            } else {
                Icon(
                    Icons.Default.Widgets,
                    contentDescription = null,
                    tint = AlAmalCyan,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        },
        actions = {
            IconButton(onClick = onLogout) {
                Icon(Icons.Default.PowerSettingsNew, contentDescription = "Logout", tint = Color.Red)
            }
        }
    )
}

// ==========================================
// F. BOTTOM NAVIGATION BAR
// ==========================================
@Composable
fun AlAmalBottomNavigationBar(currentScreen: String, onNavigate: (String) -> Unit) {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
        shadowElevation = 16.dp,
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        NavigationBar(
            containerColor = Color.White,
            contentColor = Color(0xFF94A3B8),
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            NavigationBarItem(
                selected = currentScreen == "MAIN",
                onClick = { onNavigate("MAIN") },
                label = { Text("الرئيسية", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AlAmalCyan,
                    selectedTextColor = AlAmalCyan,
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFF94A3B8),
                    indicatorColor = AlAmalCyan.copy(alpha = 0.12f)
                )
            )
            NavigationBarItem(
                selected = currentScreen == "NOTIFICATIONS",
                onClick = { onNavigate("NOTIFICATIONS") },
                label = { Text("الإشعارات", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AlAmalCyan,
                    selectedTextColor = AlAmalCyan,
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFF94A3B8),
                    indicatorColor = AlAmalCyan.copy(alpha = 0.12f)
                )
            )
            NavigationBarItem(
                selected = currentScreen == "REPORTS",
                onClick = { onNavigate("REPORTS") },
                label = { Text("التقارير", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Analytics, contentDescription = null) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AlAmalCyan,
                    selectedTextColor = AlAmalCyan,
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFF94A3B8),
                    indicatorColor = AlAmalCyan.copy(alpha = 0.12f)
                )
            )
            NavigationBarItem(
                selected = currentScreen == "AUDIT_LOGS",
                onClick = { onNavigate("AUDIT_LOGS") },
                label = { Text("الأمان", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Security, contentDescription = null) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AlAmalCyan,
                    selectedTextColor = AlAmalCyan,
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFF94A3B8),
                    indicatorColor = AlAmalCyan.copy(alpha = 0.12f)
                )
            )
            NavigationBarItem(
                selected = currentScreen == "ADMIN_CONSOLE",
                onClick = { onNavigate("ADMIN_CONSOLE") },
                label = { Text("الإدارة", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.SettingsInputComponent, contentDescription = null) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AlAmalCyan,
                    selectedTextColor = AlAmalCyan,
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFF94A3B8),
                    indicatorColor = AlAmalCyan.copy(alpha = 0.12f)
                )
            )
        }
    }
}

// ==========================================
// G. HOME SCREEN INTERFACE
// ==========================================
@Composable
fun HomeScreen(viewModel: AlAmalViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allServices by viewModel.allServices.collectAsState()
    val transactions by viewModel.myTransactions.collectAsState()

    var showWalletDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)), // Slate light background conforming to High Density Design
        horizontalAlignment = Alignment.End, // RTL alignment
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Curved Immersive Purple/Cyan Top Header Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF00BFFF), Color(0xFF009ACD))
                        ),
                        shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
                    )
                    .padding(bottom = 44.dp, top = 24.dp, start = 20.dp, end = 20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Profile Row & Secondary Fast Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Options: Settings ⚙️ and Notifications 🔔 as described in template
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { viewModel.executeLogout() },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)), RoundedCornerShape(12.dp))
                            ) {
                                Text("⚙️", fontSize = 16.sp)
                            }
                            IconButton(
                                onClick = { viewModel.navigateTo("NOTIFICATIONS") },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)), RoundedCornerShape(12.dp))
                            ) {
                                Text("🔔", fontSize = 16.sp)
                            }
                        }

                        // Profile Avatar & Welcome Label
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "مرحباً بك،",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = currentUser?.fullName ?: "أحمد محمد اليافعي",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("👤", fontSize = 20.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Main App branding header
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "الأمل تيليكوم",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "AL-AMAL TELECOM SERVICES",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        // 2. Overlapping Balance Card with green active status pill
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9)), // slate-100
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-32).dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // "نشط" Active pill badge
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF0FDF4), RoundedCornerShape(100.dp))
                                .border(BorderStroke(1.dp, Color(0xFFDCFCE7)), RoundedCornerShape(100.dp))
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "نشط",
                                color = Color(0xFF16A34A),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "الرصيد المتاح (ريال)",
                            color = Color(0xFF64748B), // Slate-500
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // "شحن رصيد" Action button
                        Button(
                            onClick = {
                                viewModel.walletOperationType.value = "DEPOSIT"
                                showWalletDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BFFF)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "شحن رصيد",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        val formattedBalance = String.format("%,.2f", currentUser?.balance ?: 0.0)
                        Text(
                            text = formattedBalance,
                            color = Color(0xFF1E293B), // slate-800
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    if (currentUser?.role in listOf("AGENT", "ADMIN")) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFFF1F5F9))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${currentUser?.profitBalance ?: 0.0} ريال",
                                color = Color(0xFF16A34A),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "حساب عمولات الأرباح:",
                                color = Color(0xFF64748B),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // 3. Quick Operator 4-Grid Header (adjusted offset for mt overlap balance card)
        item {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-16).dp)
            ) {
                Text(
                    text = "بوابة الخدمات والاتصالات السريعة 📱",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = "اختر مزود الخدمة لتسديد فوري أو شحن رصيد مباشر",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }
        }

        // 4. Quick Operator 4-Grid Options Rows
        item {
            val networks = allServices
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-16).dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Col 1: Yemen Mobile
                val ym = networks.find { it.id == "yemen_mobile" }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(BorderStroke(1.dp, Color(0xFFF1F5F9)), RoundedCornerShape(16.dp))
                        .clickable { ym?.let { viewModel.selectService(it) } }
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(Color(0xFFFF0000), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "يمن\nموبايل",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 11.sp
                            )
                        }
                        Text(
                            text = "يمن موبايل",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF334155),
                            maxLines = 1
                        )
                    }
                }

                // Col 2: Sabafon
                val saba = networks.find { it.id == "sabafon" }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(BorderStroke(1.dp, Color(0xFFF1F5F9)), RoundedCornerShape(16.dp))
                        .clickable { saba?.let { viewModel.selectService(it) } }
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(Color(0xFFD4AF37), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "SBA",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = "سبأفون",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF334155),
                            maxLines = 1
                        )
                    }
                }

                // Col 3: YOU
                val you = networks.find { it.id == "you" }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(BorderStroke(1.dp, Color(0xFFF1F5F9)), RoundedCornerShape(16.dp))
                        .clickable { you?.let { viewModel.selectService(it) } }
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(Color(0xFFFFCC00), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "YOU",
                                color = Color.Black,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = "يو",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF334155),
                            maxLines = 1
                        )
                    }
                }

                // Col 4: Y
                val ytel = networks.find { it.id == "y" }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(BorderStroke(1.dp, Color(0xFFF1F5F9)), RoundedCornerShape(16.dp))
                        .clickable { ytel?.let { viewModel.selectService(it) } }
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(Color(0xFF0055AA), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Y",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = "واي",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF334155),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 5. Electronic / Utility Services Section
        item {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-8).dp)
            ) {
                Text(
                    text = "الخدمات الإلكترونية 🌐",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
            }
        }

        // 6. Styled List of Utility Payments
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-8).dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val nonTelecom = allServices.filter { it.category != "TELECOM" }
                nonTelecom.forEach { service ->
                    val (emojiBg, emoji, desc) = when (service.id) {
                        "water" -> Triple(Color(0xFFEFF6FF), "💧", "سداد فواتير المياه لجميع المحافظات")
                        "electricity" -> Triple(Color(0xFFFEF9C3), "⚡", "الكهرباء التجارية والحكومية")
                        "internet" -> Triple(Color(0xFFFAF5FF), "🌐", "ADSL, FTTH, 4G WiMAX تسديد اشتراكات")
                        "fixed_line" -> Triple(Color(0xFFEFF6FF), "📞", "سداد الهاتف الثابت والخطوط الأرضية")
                        "school_fees" -> Triple(Color(0xFFF0FDF4), "🎓", "تسديد رسوم الجامعات والمدارس")
                        "gov_fees" -> Triple(Color(0xFFFFF1F2), "🏛️", "سداد الرسوم الحكومية والأحوال المدنية")
                        else -> Triple(Color(0xFFF1F5F9), "⚙️", "تنفيذ المعاملات والمدفوعات المتنوعة")
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectService(service) },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack, // acts as left navigation pointer in RTL
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color(0xFF94A3B8)
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Text(
                                    text = service.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = desc,
                                    fontSize = 10.sp,
                                    color = Color(0xFF64748B)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(emojiBg, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }

                // styled Remittance row
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.navigateTo("TRANSFER") },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF94A3B8)
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = "سداد الحوالات المالية 💸",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = "إرسال واستلام حوالات فورية وسريعة",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFEAFAF1), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("💸", fontSize = 18.sp)
                        }
                    }
                }

                // Agents Portal row (conditional on Admin)
                if (currentUser?.role == "ADMIN") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo("AGENTS") },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color(0xFF94A3B8)
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Text(
                                    text = "بوابة الوكلاء واللوحة الإشرافية 🤝",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = "تعديل نسب العمولات وإدارة أرصدة ومبيعات الوكلاء",
                                    fontSize = 10.sp,
                                    color = Color(0xFF64748B)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFFFEF3C7), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🤝", fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }

        // 7. Statement Transactions Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "آخر العمليات والواردات 📑",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
            }
        }

        if (transactions.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "لا توجد أي معاملات سابقة بعد في هذا الحساب.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(transactions.take(6)) { tx ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    TransactionListItem(tx)
                }
            }
        }

        // Beautiful bottom margin spacer for scrollability above Navigation Bar
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Interactive Wallet Dialog (إجراء إيداع أو سحب أو تحويل مباشر)
    if (showWalletDialog) {
        val opType by viewModel.walletOperationType.collectAsState()
        val amountStr by viewModel.walletAmountText.collectAsState()
        val recPhone by viewModel.walletTransferReceiverPhone.collectAsState()

        AlertDialog(
            onDismissRequest = { showWalletDialog = false },
            title = {
                Text(
                    text = when(opType) {
                        "DEPOSIT" -> "إيداع فوري رصيد بالمحفظة"
                        "WITHDRAW" -> "طلب سحب نقدي رصيد"
                        else -> "تحويل مباشر من محفظتك"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("المبلغ بالريال اليمني", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { viewModel.walletAmountText.value = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("مثال: 5000", textAlign = TextAlign.End) },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        )
                    )

                    if (opType == "TRANSFER") {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("رقم الهاتف للمحفظة المستلمة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = recPhone,
                            onValueChange = { viewModel.walletTransferReceiverPhone.value = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("مثال: 770000000", textAlign = TextAlign.End) }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitWalletOperation()
                        showWalletDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan)
                ) {
                    Text("تنفيذ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWalletDialog = false }) {
                    Text("إلغاء الصك")
                }
            }
        )
    }
}

// ==========================================
// H. TRANSACTION RENDER COMPONENT
// ==========================================
@Composable
fun TransactionListItem(tx: TransactionEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F5F7)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            // Amount representation
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = "${tx.amount} YER",
                    fontWeight = FontWeight.Bold,
                    color = if (tx.type in listOf("DEPOSIT", "RETR_DISB", "TRANSFER_RECEIVE", "COMMISSION")) Color(0xFF00C853) else Color.Red,
                    fontSize = 14.sp
                )
                Text(
                    text = formatTimestamp(tx.timestamp),
                    fontSize = 9.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Operation Label details
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = tx.serviceName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AlAmalDarkNavy
                )
                Text(
                    text = "مرجع: ${tx.referenceNumber} • ${tx.packageName}",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.End
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Dot Color representing Status
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        if (tx.status == "SUCCESS") Color(0xFF00C853) else Color.Yellow,
                        CircleShape
                    )
            )
        }
    }
}

// ==========================================
// I. SERVICE RECHARGE / PAYMENTS DIALOG PANEL
// ==========================================
@Composable
fun ServiceScreen(viewModel: AlAmalViewModel) {
    val service by viewModel.selectedService.collectAsState()
    val packages by viewModel.selectedServicePackages.collectAsState()
    val selectedPkg by viewModel.selectedPackage.collectAsState()
    val targetPhone by viewModel.serviceTargetNumber.collectAsState()
    val manualAmount by viewModel.serviceAmountText.collectAsState()

    val isTelecom = service?.category == "TELECOM"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.End
    ) {
        // Cyan custom service logo box
        Card(
            colors = CardDefaults.cardColors(containerColor = AlAmalDarkNavy),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = service?.name ?: "",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (isTelecom) "مزود باقات واتصالات الجيل الرابع" else "بوابة الفواتير والدفع والرسوم",
                        fontSize = 11.sp,
                        color = AlAmalCyan
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(AlAmalCyan.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isTelecom) Icons.Default.SignalCellularAlt else Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = AlAmalCyan
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Target service fields
        Text(
            text = if (isTelecom) "رقم هاتف المستفيد" else "رقم الحساب / كود الفاتورة أو الاشتراك",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = AlAmalDarkNavy
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = targetPhone,
            onValueChange = { viewModel.serviceTargetNumber.value = it },
            placeholder = { Text(if (isTelecom) "مثال: 777112233" else "رقم المستفيد", textAlign = TextAlign.End) },
            leadingIcon = { Icon(Icons.Default.ContactMail, contentDescription = null, tint = AlAmalCyan) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("service_target_phone"),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (packages.isNotEmpty()) {
            Text(
                text = "اختر الباقة المناسبة",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AlAmalDarkNavy
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                packages.forEach { pkg ->
                    val isChosen = selectedPkg?.id == pkg.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectedPackage.value = pkg },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isChosen) AlAmalSoftBlue else Color.White
                        ),
                        border = BorderStroke(1.2.dp, if (isChosen) AlAmalCyan else Color(0xFFE2EFF5))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Column(horizontalAlignment = Alignment.Start) {
                                Text("${pkg.price} ريال YER", fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(pkg.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                                Text(pkg.description, fontSize = 10.sp, color = Color.Gray, textAlign = TextAlign.End)
                            }
                        }
                    }
                }
            }
        }

        // Manual amount if no package is chosen (for manual flex recharges)
        if (selectedPkg == null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "أو أدخل مبلغاً مخصصاً يدوياً (بالريال)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AlAmalDarkNavy
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = manualAmount,
                onValueChange = { viewModel.serviceAmountText.value = it },
                placeholder = { Text("ادخل المبلغ بالريال اليمني", textAlign = TextAlign.End) },
                leadingIcon = { Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = AlAmalCyan) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Confirm processing
        Button(
            onClick = { viewModel.submitServiceOperation() },
            colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("service_submit_payment"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("تأكيد دفع الفاتورة والشحن الآن", fontSize = 16.sp, fgColor = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// Text color utility hack since modern buttons expect composable styling
@Composable fun Text(text: String, fontSize: androidx.compose.ui.unit.TextUnit, fgColor: Color, fontWeight: FontWeight) {
    Text(text = text, fontSize = fontSize, color = fgColor, fontWeight = fontWeight)
}

// ==========================================
// J. REMITTANCES PANEL (إرسال واستلام الحوالات)
// ==========================================
@Composable
fun TransferScreen(viewModel: AlAmalViewModel) {
    var activeTab by remember { mutableStateOf("SEND") }

    val name by viewModel.remReceiverName.collectAsState()
    val phone by viewModel.remReceiverPhone.collectAsState()
    val amountStr by viewModel.remAmountText.collectAsState()

    val secretSearch by viewModel.remSecretFilter.collectAsState()
    val receiverPhoneConfirm by viewModel.remDisbursePhoneVerify.collectAsState()

    val allRemittances by viewModel.allTransfers.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        // Tab Headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { activeTab = "HISTORY" },
                colors = ButtonDefaults.buttonColors(containerColor = if (activeTab == "HISTORY") AlAmalCyan else Color.LightGray.copy(alpha = 0.3f)),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("تتبع السجل", fontSize = 11.sp, color = if (activeTab == "HISTORY") Color.White else Color.DarkGray)
            }
            Button(
                onClick = { activeTab = "RECEIVE" },
                colors = ButtonDefaults.buttonColors(containerColor = if (activeTab == "RECEIVE") AlAmalCyan else Color.LightGray.copy(alpha = 0.3f)),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("استلام كاش", fontSize = 11.sp, color = if (activeTab == "RECEIVE") Color.White else Color.DarkGray)
            }
            Button(
                onClick = { activeTab = "SEND" },
                colors = ButtonDefaults.buttonColors(containerColor = if (activeTab == "SEND") AlAmalCyan else Color.LightGray.copy(alpha = 0.3f)),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("إرسال حوالة", fontSize = 11.sp, color = if (activeTab == "SEND") Color.White else Color.DarkGray)
            }
        }

        when (activeTab) {
            "SEND" -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFECEFF1)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("اسم المستلم الثلاثي", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { viewModel.remReceiverName.value = it },
                            placeholder = { Text("أدخل الاسم بالكامل كما في وثيقة الهوية", textAlign = TextAlign.End) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("رقم هاتف المستلم", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { viewModel.remReceiverPhone.value = it },
                            placeholder = { Text("مثال: 777123456", textAlign = TextAlign.End) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("المبلغ المراد إرساله (YER)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = amountStr,
                            onValueChange = { viewModel.remAmountText.value = it },
                            placeholder = { Text("مثال: 30000", textAlign = TextAlign.End) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        // Estimating Fee live
                        val valueParsed = amountStr.toDoubleOrNull() ?: 0.0
                        if (valueParsed > 0) {
                            Text(
                                "رسوم حوالات الأمل المخفضة (1%): ${valueParsed * 0.01} ريال. الإجمالي الدفعة: ${valueParsed * 1.01} ريال يمني.",
                                fontSize = 11.sp,
                                color = AlAmalCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.submitSendRemittance() },
                            colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("إرسال الحوالة وتوليد الكود")
                        }
                    }
                }
            }
            "RECEIVE" -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFECEFF1)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("كود الحوالة السري (6 خانات)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = secretSearch,
                            onValueChange = { viewModel.remSecretFilter.value = it },
                            placeholder = { Text("مثال: AX75T2", textAlign = TextAlign.End) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("رقم هاتف المستلم لتأكيد الهوية", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = receiverPhoneConfirm,
                            onValueChange = { viewModel.remDisbursePhoneVerify.value = it },
                            placeholder = { Text("مثال: 777123456", textAlign = TextAlign.End) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.submitReceiveRemittance() },
                            colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("صرف وقبض الحوالة كاش")
                        }
                    }
                }
            }
            "HISTORY" -> {
                if (allRemittances.isEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                        Text("لا توجد أي حوالات صادرة أو واردة مسجلة بالنظام حالياً.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(20.dp), textAlign = TextAlign.Center)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(allRemittances) { rem ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFF1F5F7)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.End) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .background(if (rem.status == "PENDING") Color.Yellow else Color.Green, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(if (rem.status == "PENDING") "معلقة" else "مستلمة رصيد", fontSize = 10.sp, color = AlAmalDarkNavy)
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        Text(rem.receiverName, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("كود الحوالة السري: ${rem.secretCode}", color = AlAmalCyan, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                    Text("المبلغ النقدي: ${rem.amount} ريال (رسوم الحوالة المتكاملة: ${rem.fee} ريال)", fontSize = 11.sp, color = Color.Gray)
                                    Text("المرسل: ${rem.senderPhone} • هاتف المستلم: ${rem.receiverPhone}", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// K. AGENTS SCREEN (إدارة الوكلاء)
// ==========================================
@Composable
fun AgentsScreen(viewModel: AlAmalViewModel) {
    val agents by viewModel.allAgents.collectAsState()

    val name by viewModel.agentName.collectAsState()
    val phone by viewModel.agentPhoneInput.collectAsState()
    val location by viewModel.agentLocation.collectAsState()
    val balanceStr by viewModel.agentBalanceInput.collectAsState()
    val commissionStr by viewModel.agentCommissionInput.collectAsState()

    var showAddAgentDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { showAddAgentDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan)
            ) {
                Text("إضافة وكيل جديد")
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("قائمة الوكلاء الرسميين المعتمدين", fontWeight = FontWeight.Bold, color = AlAmalDarkNavy)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (agents.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("لا يوجد أي وكلاء مسجلين بالنظام حالياً.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(agents) { agent ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F7)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.End) {
                            Text(agent.name, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy, fontSize = 14.sp)
                            Text("رقم هاتف الوكيل المفعل: ${agent.phone} • ${agent.location}", fontSize = 11.sp, color = Color.Gray)
                            Text("رصيد محفظة الوكيل الإلكترونية: ${agent.balance} ريال • عمولة البيع: ${agent.commissionPercent}%", fontSize = 11.sp, color = AlAmalCyan, fontWeight = FontWeight.Bold)

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.toggleAgentStatus(agent.phone, agent.status) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (agent.status == "ACTIVE") Color.Red else Color.Green),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(if (agent.status == "ACTIVE") "إيقاف وتجميد الحساب" else "تفعيل الوكيل", fontSize = 10.sp, color = Color.White)
                                }

                                Button(
                                    onClick = { viewModel.adjustAgentCommission(agent.phone, agent.commissionPercent + 0.2) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AlAmalDarkNavy),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("زيادة نسبة العمولة +0.2%", fontSize = 10.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddAgentDialog) {
        AlertDialog(
            onDismissRequest = { showAddAgentDialog = false },
            title = { Text("تعيين وكيل تسويق جديد", fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            text = {
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("اسم الوكيل التجاري")
                    OutlinedTextField(value = name, onValueChange = { viewModel.agentName.value = it }, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("رقم الهاتف")
                    OutlinedTextField(value = phone, onValueChange = { viewModel.agentPhoneInput.value = it }, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("الموقع الجغرافي / المدينة")
                    OutlinedTextField(value = location, onValueChange = { viewModel.agentLocation.value = it }, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("الرصيد الممنوح (YER)")
                    OutlinedTextField(value = balanceStr, onValueChange = { viewModel.agentBalanceInput.value = it }, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("نسبة مبيعات عمولة الوكيل (%)")
                    OutlinedTextField(value = commissionStr, onValueChange = { viewModel.agentCommissionInput.value = it }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitAddAgent()
                        showAddAgentDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan)
                ) {
                    Text("إقرار ومحافظة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAgentDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

// ==========================================
// L. ACTIONS REPORTS (سجل وقائمة التقارير المالية المتكاملة)
// ==========================================
@Composable
fun ReportsScreen(viewModel: AlAmalViewModel) {
    val contextUser by viewModel.currentUser.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()

    val mySalesCount = transactions.size
    val myTotalVolume = transactions.sumOf { it.amount }
    // Simulated profits
    val estimatedProfits = transactions.sumOf { tx ->
        if (tx.type == "COMMISSION") tx.amount else tx.amount * 0.015
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AlAmalDarkNavy),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.End) {
                    Text("تقرير كشف الأرباح والمبيعات للنظام 📈", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AlAmalCyan)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("إجمالي حجم التدفقات المالية: $myTotalVolume ريال يمني", color = Color.White, fontSize = 14.sp)
                    Text("إجمالي عدد المبيعات والعمليات الناجحة: $mySalesCount عملية", color = Color.White, fontSize = 14.sp)
                    Text("صافي الأرباح المحاسبية المتولدة: $estimatedProfits ريال", color = AlAmalCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Text("سجلات مبيعات النظام الموحدة", fontWeight = FontWeight.Bold, color = AlAmalDarkNavy, fontSize = 15.sp)
        }

        if (transactions.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("لا توجد مبيعات مسجلة في التقارير بعد.", color = Color.Gray)
                }
            }
        } else {
            items(transactions) { tx ->
                TransactionListItem(tx)
            }
        }
    }
}

// ==========================================
// M. SYSTEM NOTIFICATIONS HISTORY PANEL (التنبيهات والإعلانات)
// ==========================================
@Composable
fun NotificationsScreen(viewModel: AlAmalViewModel) {
    val alerts by viewModel.allNotifications.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text("إعلانات وإشعارات منظومة الأمل الرئيسية 🔔", fontWeight = FontWeight.Bold, color = AlAmalDarkNavy, fontSize = 16.sp)
            }
        }

        if (alerts.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("سجل الإشعارات فارغ اليوم.", color = Color.Gray)
                }
            }
        } else {
            items(alerts) { alert ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2EFF5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatTimestamp(alert.timestamp),
                                fontSize = 9.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(alert.title, fontWeight = FontWeight.Bold, color = AlAmalDarkNavy, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = alert.message,
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// N. AUDIT LOGS SCREEN (سجلات الحماية والأمان)
// ==========================================
@Composable
fun AuditLogsScreen(viewModel: AlAmalViewModel) {
    val logs by viewModel.allAuditLogs.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text("سجلات الحماية وتتبع العمليات (Audit Logs) 🛡️", fontWeight = FontWeight.Bold, color = AlAmalDarkNavy, fontSize = 16.sp)
            }
        }

        items(logs) { log ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFFFEBEE)), // Red alert look for audit trails
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(log.ipAddress, fontSize = 9.sp, color = AlAmalCyan)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(log.action, fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(log.details, fontSize = 11.sp, color = AlAmalDarkNavy, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                    Text("اسم المستخدم: ${log.userPhone} • وقت العملية: ${formatTimestamp(log.timestamp)}", fontSize = 9.sp, color = Color.Gray)
                }
            }
        }
    }
}

// ==========================================
// O. ADMIN CONSOLE SCREEN (لوحة تحكم الإدارة لـ بث الإعلانات)
// ==========================================
@Composable
fun AdminConsoleScreen(viewModel: AlAmalViewModel) {
    val userRole by viewModel.currentUser.collectAsState()

    val title by viewModel.promoTitle.collectAsState()
    val msg by viewModel.promoMessage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.End
    ) {
        Text("بث إشعار ترويجي / إعلان أمني 📣", fontWeight = FontWeight.Bold, color = AlAmalDarkNavy, fontSize = 16.sp)
        Text("سيتم إرسال هذا التنبيه لجميع الوكلاء والمستخدمين النشطين في التطبيق فوراً", fontSize = 11.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFECEFF1)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.End) {
                Text("عنوان الإشعار", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = title,
                    onValueChange = { viewModel.promoTitle.value = it },
                    placeholder = { Text("مثال: عروض شحن باقات فورجي من الأمل", textAlign = TextAlign.End) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("تفاصيل الإشعار", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = msg,
                    onValueChange = { viewModel.promoMessage.value = it },
                    placeholder = { Text("اكتب تفاصيل العرض والأسعار الجديدة للزبائن والوكلاء", textAlign = TextAlign.End) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = { viewModel.broadcastPromoAlert() },
                    colors = ButtonDefaults.buttonColors(containerColor = AlAmalCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("بث الإشعار فورياً في ثوانٍ")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // System Health / Security Parameters Info
        Card(
            colors = CardDefaults.cardColors(containerColor = AlAmalDarkNavy),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.End) {
                Text("معايير وقواعد الحماية للنظام 🛡️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("• تفعيل كلمة مرور مشفرة محلياً (SHA-256)", color = Color.LightGray, fontSize = 11.sp, textAlign = TextAlign.End)
                Text("• حظر وتجميد العمليات المشبوهة أو السحب الزائد", color = Color.LightGray, fontSize = 11.sp, textAlign = TextAlign.End)
                Text("• تدقيق وتأمين الحوالات برقم سري OTP فريد من ست خانات", color = Color.LightGray, fontSize = 11.sp, textAlign = TextAlign.End)
                Text("• تتبع Audit Trail تفصيلي بالـ IP لسلامة تدفق الحسابات والملايين والريالات", color = Color.LightGray, fontSize = 11.sp, textAlign = TextAlign.End)
            }
        }
    }
}

// ==========================================
// P. STATUS ALERT BANNER (تأكيدات الأخطاء والتنفيذ)
// ==========================================
@Composable
fun StatusAlertBanner(message: String, isError: Boolean, onDismiss: () -> Unit) {
    LaunchedEffect(message) {
        kotlinx.coroutines.delay(3500)
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(
                if (isError) Color(0xFFD32F2F) else Color(0xFF388E3C),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onDismiss() }
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
            Icon(
                imageVector = if (isError) Icons.Default.Error else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
