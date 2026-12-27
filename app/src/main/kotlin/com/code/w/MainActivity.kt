package com.code.w

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.code.w.common.model.DatabaseKeys
import com.code.w.common.model.ServiceType
import com.code.w.model.SupportRequest
import com.code.w.ui.LiveChatSupportButton
import com.code.w.util.PrepareZipResult
import com.code.w.util.ProcessedReceipt
import com.code.w.util.SmartDataRestoreManager
import com.code.w.viewmodel.UserSupportViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =========================================================================
// PhoneClone Design System (Material 3 • Indigo & Cyan • Obsidian / Light)
// =========================================================================
@Immutable
data class PhoneClonePalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val primary: Color,
    val primaryBright: Color,
    val secondary: Color,
    val secondaryBright: Color,
    val violetAccent: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val borderSubtle: Color,
    val borderAccent: Color
)

private val PhoneCloneDarkPalette = PhoneClonePalette(
    isDark = true,
    background = Color(0xFF090D16),
    surface = Color(0xFF111827),
    surfaceElevated = Color(0xFF1B2436),
    primary = Color(0xFF6366F1),
    primaryBright = Color(0xFF818CF8),
    secondary = Color(0xFF06B6D4),
    secondaryBright = Color(0xFF22D3EE),
    violetAccent = Color(0xFF8B5CF6),
    success = Color(0xFF10B981),
    warning = Color(0xFFF59E0B),
    danger = Color(0xFFEF4444),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    borderSubtle = Color(0x18FFFFFF),
    borderAccent = Color(0x666366F1)
)

private val PhoneCloneLightPalette = PhoneClonePalette(
    isDark = false,
    background = Color(0xFFF4F7FB),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEEF2F9),
    primary = Color(0xFF4F46E5),
    primaryBright = Color(0xFF6366F1),
    secondary = Color(0xFF0891B2),
    secondaryBright = Color(0xFF06B6D4),
    violetAccent = Color(0xFF7C3AED),
    success = Color(0xFF059669),
    warning = Color(0xFFD97706),
    danger = Color(0xFFDC2626),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF64748B),
    borderSubtle = Color(0xFFE2E8F0),
    borderAccent = Color(0x664F46E5)
)

private val LocalPhoneClonePalette = staticCompositionLocalOf { PhoneCloneDarkPalette }

private val AppColors: PhoneClonePalette
    @Composable get() = LocalPhoneClonePalette.current

class MainActivity : ComponentActivity() {

    private val incomingSharedUri = MutableStateFlow<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }

        handleIncomingShareIntent(intent)

        val sharedPreferences = getSharedPreferences("support_prefs", Context.MODE_PRIVATE)
        val savedRequestId = sharedPreferences.getString("last_request_id", null)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                PhoneCloneTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = AppColors.background
                    ) {
                        val sharedUri by incomingSharedUri.collectAsState()
                        AppNavigationRouter(
                            initialRequestId = savedRequestId,
                            sharedUri = sharedUri,
                            onSharedUriConsumed = { incomingSharedUri.value = null }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingShareIntent(intent)
    }

    private fun handleIncomingShareIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND) {
            val sharedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            } ?: intent.clipData?.let { clip ->
                if (clip.itemCount > 0) clip.getItemAt(0).uri else null
            }

            if (sharedUri != null) {
                incomingSharedUri.value = sharedUri
            }
        }
    }
}

@Composable
fun PhoneCloneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) PhoneCloneDarkPalette else PhoneCloneLightPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            background = palette.background,
            surface = palette.surface,
            primary = palette.primary,
            secondary = palette.secondary,
            tertiary = palette.violetAccent,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated
        )
    } else {
        lightColorScheme(
            background = palette.background,
            surface = palette.surface,
            primary = palette.primary,
            secondary = palette.secondary,
            tertiary = palette.violetAccent,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated
        )
    }

    CompositionLocalProvider(LocalPhoneClonePalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
}

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(AppColors.primary, AppColors.secondary)
) {
    val palette = AppColors
    val shape = RoundedCornerShape(16.dp)
    val bgBrush = if (enabled) {
        Brush.horizontalGradient(colors)
    } else {
        Brush.horizontalGradient(listOf(palette.surfaceElevated, palette.surfaceElevated))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(bgBrush)
            .clickable(enabled = enabled && !isLoading) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (enabled) Color.White else palette.textSecondary
            )
        }
    }
}

@Composable
fun ContactSupportWaitingButton(
    requestId: String,
    phoneNumber: String,
    statusLabel: String = ""
) {
    if (requestId.isBlank()) return
    LiveChatSupportButton(
        requestId = requestId,
        phoneNumber = phoneNumber
    )
}

@Composable
fun AppNavigationRouter(
    initialRequestId: String?,
    sharedUri: Uri?,
    onSharedUriConsumed: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: UserSupportViewModel = viewModel()
    var currentRequestId by remember { mutableStateOf(initialRequestId) }
    val requestState by viewModel.currentRequest.collectAsState()
    val attachedReceipt by viewModel.attachedReceipt.collectAsState()
    val isSharedFromExternal by viewModel.isSharedFromExternalApp.collectAsState()
    val isProcessingFile by viewModel.isProcessingFile.collectAsState()
    val isUploading by viewModel.isUploading.collectAsState()
    val isRequestDeleted by viewModel.isRequestDeleted.collectAsState()

    LaunchedEffect(sharedUri) {
        sharedUri?.let { uri ->
            viewModel.processReceiptUri(context, uri, fromExternalShare = true) { success ->
                Toast.makeText(
                    context,
                    if (success) "تم استلام الإشعار" else "ملف غير مدعوم أو أكبر من 5MB",
                    Toast.LENGTH_SHORT
                ).show()
                onSharedUriConsumed()
            }
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(AppColors.background)) {
                TopHeaderBar()
                if (currentRequestId != null && requestState != null) {
                    StepperComponent(
                        currentStatus = requestState!!.status,
                        issueType = requestState!!.issueType
                    )
                }
            }
        },
        bottomBar = { BottomFooterComponent() },
        containerColor = AppColors.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Crossfade(targetState = currentRequestId, label = "MainRouter") { id ->
                if (id == null) {
                    SubmissionScreen(
                        viewModel = viewModel,
                        onSuccess = { createdId ->
                            val prefs = context.getSharedPreferences("support_prefs", Context.MODE_PRIVATE)
                            prefs.edit().putString("last_request_id", createdId).apply()
                            currentRequestId = createdId
                        }
                    )
                } else {
                    TrackingScreen(
                        requestId = id,
                        viewModel = viewModel,
                        requestState = requestState,
                        isRequestDeleted = isRequestDeleted,
                        attachedReceipt = attachedReceipt,
                        isSharedFromExternal = isSharedFromExternal,
                        isProcessingFile = isProcessingFile,
                        isUploading = isUploading,
                        onClearSession = {
                            val prefs = context.getSharedPreferences("support_prefs", Context.MODE_PRIVATE)
                            prefs.edit().remove("last_request_id").apply()
                            viewModel.resetSessionState()
                            currentRequestId = null
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TopHeaderBar() {
    val palette = AppColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(listOf(palette.primary, palette.secondary))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = "مركز الخدمات",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
        }

        Surface(
            color = palette.primary.copy(alpha = 0.14f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, palette.primaryBright.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(palette.secondaryBright, CircleShape)
                )
                Text(
                    text = "متصل",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.secondaryBright
                )
            }
        }
    }
}

@Composable
fun StepperComponent(
    currentStatus: SupportRequest.Status,
    issueType: String = SupportRequest.DEFAULT_ISSUE_TYPE
) {
    val palette = AppColors
    val serviceType = remember(issueType) { ServiceType.fromTitle(issueType) }
    val steps = serviceType.stepperSteps
    val isRejected = currentStatus == SupportRequest.Status.REJECTED

    val activeIndex = if (serviceType == ServiceType.REMOTE_APP_ACTIVATION) {
        when (currentStatus) {
            SupportRequest.Status.SUBMITTED, SupportRequest.Status.REJECTED -> 0
            SupportRequest.Status.PRE_APPROVED -> 1
            SupportRequest.Status.APPROVED, SupportRequest.Status.RECEIPT_SUBMITTED -> 2
            SupportRequest.Status.PROCESSING -> 3
            SupportRequest.Status.COMPLETED -> steps.lastIndex
        }
    } else if (serviceType.requiresDeposit) {
        when (currentStatus) {
            SupportRequest.Status.SUBMITTED, SupportRequest.Status.REJECTED -> 0
            SupportRequest.Status.PRE_APPROVED -> 1
            SupportRequest.Status.APPROVED, SupportRequest.Status.RECEIPT_SUBMITTED -> 2
            SupportRequest.Status.PROCESSING -> 3
            SupportRequest.Status.COMPLETED -> steps.lastIndex
        }
    } else {
        when (currentStatus) {
            SupportRequest.Status.SUBMITTED, SupportRequest.Status.REJECTED -> 0
            SupportRequest.Status.PRE_APPROVED -> 1
            SupportRequest.Status.APPROVED,
            SupportRequest.Status.RECEIPT_SUBMITTED,
            SupportRequest.Status.PROCESSING -> 2
            SupportRequest.Status.COMPLETED -> steps.lastIndex
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, step ->
                val isCompleted = !isRejected && (index < activeIndex || currentStatus == SupportRequest.Status.COMPLETED)
                val isCurrent = index == activeIndex
                val stepColor = when {
                    isRejected && isCurrent -> palette.danger
                    isCompleted -> palette.secondary
                    isCurrent -> palette.primaryBright
                    else -> palette.textSecondary.copy(alpha = 0.35f)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = index < steps.lastIndex)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(
                                    when {
                                        isCompleted -> palette.secondary
                                        isCurrent -> stepColor.copy(alpha = 0.2f)
                                        else -> Color.Transparent
                                    },
                                    CircleShape
                                )
                                .border(1.5.dp, stepColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            } else if (isRejected && isCurrent) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = palette.danger,
                                    modifier = Modifier.size(13.dp)
                                )
                            } else {
                                Text(
                                    text = (index + 1).toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrent) stepColor else palette.textSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isRejected && isCurrent) "مرفوض" else step,
                            fontSize = 10.sp,
                            fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Normal,
                            color = when {
                                isRejected && isCurrent -> palette.danger
                                isCurrent -> palette.textPrimary
                                isCompleted -> palette.secondaryBright
                                else -> palette.textSecondary
                            }
                        )
                    }

                    if (index < steps.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .padding(bottom = 14.dp),
                            thickness = 1.5.dp,
                            color = if (index < activeIndex && !isRejected) palette.secondary else palette.borderSubtle
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PulseIndicator(color: Color, sizeDp: Int = 18) {
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "PulseProgress"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "PulseAlpha"
    )

    Box(modifier = Modifier.size(sizeDp.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = color,
                radius = (size.minDimension / 2) * progress,
                alpha = alpha,
                style = Stroke(2.dp.toPx())
            )
            drawCircle(color = color, radius = 4.dp.toPx())
        }
    }
}

@Composable
fun BottomFooterComponent() {
    val palette = AppColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "وكالة ناسا • عبدالله التميمي",
            fontSize = 11.sp,
            color = palette.textSecondary.copy(alpha = 0.7f)
        )
    }
}

// =========================================================================
// 0. الصفحة الرئيسية: اختيار الخدمة + رقم الهاتف (بسيطة ومباشرة بأسلوب PhoneClone)
// =========================================================================
@Composable
fun SubmissionScreen(viewModel: UserSupportViewModel, onSuccess: (String) -> Unit) {
    val context = LocalContext.current
    val palette = AppColors
    var phone by remember { mutableStateOf("") }
    var selectedService by remember { mutableStateOf<ServiceType?>(null) }
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val isReady = selectedService != null && phone.length == 9

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "اختر الخدمة",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ServiceType.entries.forEach { service ->
                        val isSelected = selectedService == service
                        Surface(
                            color = if (isSelected) palette.primary.copy(alpha = 0.14f) else palette.surfaceElevated,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) palette.primaryBright else palette.borderSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedService = service }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = service.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) palette.textPrimary else palette.textSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .background(
                                            if (isSelected) palette.primary else Color.Transparent,
                                            CircleShape
                                        )
                                        .border(
                                            width = 1.5.dp,
                                            color = if (isSelected) palette.primary else palette.textSecondary.copy(alpha = 0.5f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { input ->
                        val digitsOnly = input.filter { it.isDigit() }
                        if (digitsOnly.length <= 9 && (digitsOnly.isEmpty() || digitsOnly.startsWith("7"))) {
                            phone = digitsOnly
                        }
                    },
                    enabled = selectedService != null,
                    label = { Text("رقم الهاتف") },
                    placeholder = { Text("7xxxxxxxx") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = if (selectedService != null) palette.secondaryBright else palette.textSecondary
                        )
                    },
                    trailingIcon = {
                        Text(
                            text = "${phone.length}/9",
                            fontSize = 12.sp,
                            color = if (phone.length == 9) palette.secondaryBright else palette.textSecondary,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.primaryBright,
                        unfocusedBorderColor = palette.borderSubtle,
                        disabledBorderColor = palette.borderSubtle,
                        focusedContainerColor = palette.surfaceElevated,
                        unfocusedContainerColor = palette.surfaceElevated,
                        disabledContainerColor = palette.surfaceElevated.copy(alpha = 0.5f),
                        focusedLabelColor = palette.primaryBright,
                        unfocusedLabelColor = palette.textSecondary
                    )
                )

                if (isSubmitting) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = palette.primaryBright,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp
                        )
                    }
                } else {
                    GradientActionButton(
                        text = "متابعة",
                        enabled = isReady,
                        isLoading = false,
                        onClick = {
                            val chosen = selectedService ?: return@GradientActionButton
                            if (phone.length == 9 && phone.startsWith("7")) {
                                viewModel.sendSupportRequest(
                                    phoneNumber = phone,
                                    issueType = chosen.title,
                                    onSuccess = onSuccess,
                                    onFailure = {
                                        Toast.makeText(context, "تحقق من اتصال الإنترنت", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }

        UserRequestsHistoryCard(onSelectRequest = onSuccess)
    }
}

@Composable
fun UserRequestsHistoryCard(onSelectRequest: (String) -> Unit) {
    val palette = AppColors
    var historyList by remember { mutableStateOf<List<SupportRequest>>(emptyList()) }

    LaunchedEffect(Unit) {
        val auth = FirebaseAuth.getInstance()
        fun attachHistory(uid: String) {
            val ref = FirebaseDatabase.getInstance().getReference(DatabaseKeys.NODE_REQUESTS)
                .orderByChild(DatabaseKeys.FIELD_OWNER_UID)
                .equalTo(uid)

            ref.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = snapshot.children.mapNotNull { snap ->
                        val id = snap.child(DatabaseKeys.FIELD_ID).getValue(String::class.java) ?: snap.key.orEmpty()
                        val phone = snap.child(DatabaseKeys.FIELD_PHONE_NUMBER).getValue(String::class.java).orEmpty()
                        val issueType = snap.child(DatabaseKeys.FIELD_ISSUE_TYPE).getValue(String::class.java)
                            ?: SupportRequest.DEFAULT_ISSUE_TYPE
                        val statusStr = snap.child(DatabaseKeys.FIELD_STATUS).getValue(String::class.java) ?: "SUBMITTED"
                        val status = runCatching { SupportRequest.Status.valueOf(statusStr) }
                            .getOrDefault(SupportRequest.Status.SUBMITTED)
                        val createdAt = snap.child(DatabaseKeys.FIELD_CREATED_AT).getValue(Long::class.java) ?: 0L
                        if (phone.isBlank()) null else SupportRequest(
                            id = id,
                            phoneNumber = phone,
                            issueType = issueType,
                            status = status,
                            createdAt = createdAt
                        )
                    }.sortedByDescending { it.createdAt }
                    historyList = list
                }
                override fun onCancelled(error: DatabaseError) {
                    historyList = emptyList()
                }
            })
        }

        val currentUid = auth.currentUser?.uid
        if (currentUid != null) {
            attachHistory(currentUid)
        } else {
            auth.signInAnonymously().addOnSuccessListener { result ->
                result.user?.uid?.let { attachHistory(it) }
            }
        }
    }

    if (historyList.isNotEmpty()) {
        val sdf = remember { SimpleDateFormat("MM/dd • hh:mm a", Locale.US) }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "السجل",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textSecondary
                )
                historyList.take(5).forEach { item ->
                    Surface(
                        color = palette.surfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectRequest(item.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.phoneNumber,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = palette.textPrimary
                                )
                                if (item.createdAt > 0L) {
                                    Text(
                                        text = sdf.format(Date(item.createdAt)),
                                        fontSize = 11.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Surface(
                                color = when (item.status) {
                                    SupportRequest.Status.COMPLETED -> palette.success.copy(alpha = 0.16f)
                                    SupportRequest.Status.REJECTED -> palette.danger.copy(alpha = 0.16f)
                                    else -> palette.primary.copy(alpha = 0.16f)
                                },
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = when (item.status) {
                                        SupportRequest.Status.COMPLETED -> "مكتمل"
                                        SupportRequest.Status.REJECTED -> "مرفوض"
                                        else -> "نشط"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (item.status) {
                                        SupportRequest.Status.COMPLETED -> palette.success
                                        SupportRequest.Status.REJECTED -> palette.danger
                                        else -> palette.primaryBright
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrackingScreen(
    requestId: String,
    viewModel: UserSupportViewModel,
    requestState: SupportRequest?,
    isRequestDeleted: Boolean,
    attachedReceipt: ProcessedReceipt?,
    isSharedFromExternal: Boolean,
    isProcessingFile: Boolean,
    isUploading: Boolean,
    onClearSession: () -> Unit
) {
    LaunchedEffect(requestId) {
        viewModel.startObservingRequest(requestId)
    }

    // في حال تم حذف الطلب من الأدمن أو لم يعد موجوداً -> العودة التلقائية للصفحة الرئيسية بدون انهيار
    LaunchedEffect(isRequestDeleted) {
        if (isRequestDeleted) {
            onClearSession()
        }
    }

    val activeScreenKey: String? = remember(requestState) {
        val req = requestState ?: return@remember null
        if (req.forcedScreen.isNotBlank()) {
            return@remember req.forcedScreen
        }
        val isRemoteActivation = req.issueType == ServiceType.REMOTE_APP_ACTIVATION.title
        when (req.status) {
            SupportRequest.Status.SUBMITTED -> DatabaseKeys.SCREEN_WAITING
            SupportRequest.Status.REJECTED -> DatabaseKeys.SCREEN_REJECTED
            SupportRequest.Status.PRE_APPROVED -> {
                if (isRemoteActivation) DatabaseKeys.SCREEN_REMOTE_WIZARD else DatabaseKeys.SCREEN_REVIEW_TIMER
            }
            SupportRequest.Status.APPROVED -> {
                if (isRemoteActivation && req.activationZipUrl.isNotBlank()) {
                    DatabaseKeys.SCREEN_ZIP_RESTORE
                } else {
                    DatabaseKeys.SCREEN_DEPOSIT
                }
            }
            SupportRequest.Status.RECEIPT_SUBMITTED -> DatabaseKeys.SCREEN_DEPOSIT_REVIEW
            SupportRequest.Status.PROCESSING -> {
                if (isRemoteActivation && req.activationZipUrl.isNotBlank()) {
                    DatabaseKeys.SCREEN_ZIP_RESTORE
                } else {
                    DatabaseKeys.SCREEN_PROCESSING
                }
            }
            SupportRequest.Status.COMPLETED -> DatabaseKeys.SCREEN_COMPLETED
        }
    }

    Crossfade(targetState = activeScreenKey, label = "StatusRouter") { screenKey ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            when (screenKey) {
                DatabaseKeys.SCREEN_WAITING -> {
                    WaitingApprovalScreen(
                        request = requestState,
                        attachedReceipt = attachedReceipt,
                        onCancelSession = onClearSession
                    )
                }

                DatabaseKeys.SCREEN_REJECTED -> {
                    RejectedScreen(
                        request = requestState,
                        onClearSession = onClearSession
                    )
                }

                DatabaseKeys.SCREEN_REVIEW_TIMER -> {
                    ReviewTimerScreen(
                        request = requestState,
                        attachedReceipt = attachedReceipt
                    )
                }

                DatabaseKeys.SCREEN_REMOTE_WIZARD -> {
                    RemoteAppActivationWizardScreen(
                        requestId = requestId,
                        request = requestState,
                        viewModel = viewModel,
                        isSubmittingStep = isUploading
                    )
                }

                DatabaseKeys.SCREEN_DEPOSIT -> {
                    OfficialDepositScreen(
                        requestId = requestId,
                        request = requestState,
                        viewModel = viewModel,
                        attachedReceipt = attachedReceipt,
                        isSharedFromExternal = isSharedFromExternal,
                        isProcessingFile = isProcessingFile,
                        isUploading = isUploading
                    )
                }

                DatabaseKeys.SCREEN_DEPOSIT_REVIEW -> {
                    DepositUnderReviewScreen(request = requestState)
                }

                DatabaseKeys.SCREEN_PROCESSING -> {
                    ProcessingProblemScreen(request = requestState)
                }

                DatabaseKeys.SCREEN_ZIP_RESTORE -> {
                    RemoteZipRestoreScreen(request = requestState)
                }

                DatabaseKeys.SCREEN_CUSTOM_INPUT -> {
                    CustomInputScreen(
                        requestId = requestId,
                        request = requestState,
                        viewModel = viewModel,
                        isSubmitting = isUploading
                    )
                }

                DatabaseKeys.SCREEN_COMPLETED -> {
                    CompletedSuccessScreen(
                        request = requestState,
                        onEndSession = onClearSession
                    )
                }

                null -> {
                    CircularProgressIndicator(
                        color = AppColors.primaryBright,
                        modifier = Modifier.size(38.dp),
                        strokeWidth = 3.dp
                    )
                }

                else -> {
                    WaitingApprovalScreen(
                        request = requestState,
                        attachedReceipt = attachedReceipt,
                        onCancelSession = onClearSession
                    )
                }
            }
        }
    }
}

// 1. شاشة انتظار الموافقة (الأزرار مخفية تلقائياً أثناء الانتظار إلا بأمر الأدمن)
@Composable
fun WaitingApprovalScreen(
    request: SupportRequest?,
    attachedReceipt: ProcessedReceipt?,
    onCancelSession: () -> Unit
) {
    val palette = AppColors
    val showActions = request?.showWaitingActions == true

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .background(palette.primary.copy(alpha = 0.12f), CircleShape)
                    .border(1.5.dp, palette.primaryBright.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = palette.secondaryBright,
                    modifier = Modifier.size(56.dp),
                    strokeWidth = 3.dp
                )
                PulseIndicator(color = palette.primaryBright, sizeDp = 22)
            }

            Text(
                text = "بانتظار الموافقة",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )

            Surface(
                color = palette.surfaceElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.borderAccent)
            ) {
                Text(
                    text = request?.phoneNumber.orEmpty(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.secondaryBright,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                )
            }

            if (attachedReceipt != null) {
                Surface(
                    color = palette.primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = attachedReceipt.fileName,
                        fontSize = 12.sp,
                        color = palette.primaryBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (showActions) {
                ContactSupportWaitingButton(
                    requestId = request?.id.orEmpty(),
                    phoneNumber = request?.phoneNumber.orEmpty()
                )

                TextButton(onClick = onCancelSession) {
                    Text("إلغاء الطلب", fontSize = 13.sp, color = palette.textSecondary)
                }
            }
        }
    }
}

// 2. شاشة الرفض
@Composable
fun RejectedScreen(
    request: SupportRequest?,
    onClearSession: () -> Unit
) {
    val palette = AppColors
    val reason = request?.rejectionReason?.takeIf { it.isNotBlank() }
        ?: request?.adminNotes?.takeIf { it.isNotBlank() }
        ?: "تعذر قبول الطلب"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(palette.danger.copy(alpha = 0.14f), CircleShape)
                    .border(1.5.dp, palette.danger, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = palette.danger,
                    modifier = Modifier.size(34.dp)
                )
            }

            Text(
                text = "تم رفض الطلب",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = palette.danger
            )

            Surface(
                color = palette.surfaceElevated,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = reason,
                    fontSize = 14.sp,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }

            ContactSupportWaitingButton(
                requestId = request?.id.orEmpty(),
                phoneNumber = request?.phoneNumber.orEmpty()
            )

            GradientActionButton(
                text = "طلب جديد",
                onClick = onClearSession
            )
        }
    }
}

// 3. شاشة عداد المراجعة (الأزرار مخفية طوال فترة العداد حتى ينتهي الوقت أو بأمر الأدمن)
@Composable
fun ReviewTimerScreen(
    request: SupportRequest?,
    attachedReceipt: ProcessedReceipt?
) {
    val palette = AppColors
    val endTime = request?.timerEndTime ?: 0L
    val totalSeconds = (request?.timerTotalSeconds ?: 1800L).coerceAtLeast(60L)
    var isTimerFinished by remember(endTime) { mutableStateOf(false) }
    val showActions = isTimerFinished || (request?.showWaitingActions == true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "جاري المراجعة",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )

            ProfessionalCountdownWidget(
                endTime = endTime,
                totalSeconds = totalSeconds,
                labelText = request?.phoneNumber.orEmpty(),
                onTimerFinished = { isTimerFinished = true }
            )

            if (attachedReceipt != null) {
                Text(
                    text = attachedReceipt.fileName,
                    fontSize = 12.sp,
                    color = palette.secondaryBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showActions) {
                ContactSupportWaitingButton(
                    requestId = request?.id.orEmpty(),
                    phoneNumber = request?.phoneNumber.orEmpty()
                )
            }
        }
    }
}

// 4. شاشة الإيداع (إخفاء الأزرار تلقائياً أثناء قراءة أو رفع الملف)
@Composable
fun OfficialDepositScreen(
    requestId: String,
    request: SupportRequest?,
    viewModel: UserSupportViewModel,
    attachedReceipt: ProcessedReceipt?,
    isSharedFromExternal: Boolean,
    isProcessingFile: Boolean,
    isUploading: Boolean
) {
    val context = LocalContext.current
    val palette = AppColors
    var showPreviewDialog by remember { mutableStateOf(false) }
    val isBusyWaiting = isProcessingFile || isUploading

    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.processReceiptUri(context, it, fromExternalShare = false) { success ->
                if (!success) {
                    Toast.makeText(context, "الحد الأقصى 5MB (PDF أو صورة)", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.processReceiptUri(context, it, fromExternalShare = false) { success ->
                if (!success) {
                    Toast.makeText(context, "الحد الأقصى 5MB (صورة)", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val amountText = request?.bankDetails?.takeIf { it.isNotBlank() } ?: "—"
    val remoteConfig = remember { FirebaseRemoteConfig.getInstance() }
    var bankName by remember {
        mutableStateOf(remoteConfig.getString("deposit_bank_name").ifBlank { "شركة العمقي للصرافة" })
    }
    var accountName by remember {
        mutableStateOf(remoteConfig.getString("deposit_account_name").ifBlank { "عبدالله سعيد عبدالله علاوه التميمي" })
    }
    var accountNumber by remember {
        mutableStateOf(remoteConfig.getString("deposit_account_number").ifBlank { "254293617" })
    }

    LaunchedEffect(Unit) {
        remoteConfig.setConfigSettingsAsync(remoteConfigSettings { minimumFetchIntervalInSeconds = 3600 })
        remoteConfig.fetchAndActivate().addOnSuccessListener {
            bankName = remoteConfig.getString("deposit_bank_name").ifBlank { "شركة العمقي للصرافة" }
            accountName = remoteConfig.getString("deposit_account_name").ifBlank { "عبدالله سعيد عبدالله علاوه التميمي" }
            accountNumber = remoteConfig.getString("deposit_account_number").ifBlank { "254293617" }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val depositNotConfirmedNote = request?.rejectionReason?.takeIf { it.isNotBlank() }
        if (depositNotConfirmedNote != null) {
            Surface(
                color = palette.danger.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = depositNotConfirmedNote,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.danger,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        val logoResId = remember {
                            context.resources.getIdentifier("bank_logo", "drawable", context.packageName)
                        }
                        if (logoResId != 0) {
                            Image(
                                painter = painterResource(id = logoResId),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                        Text(
                            text = bankName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }

                    Surface(
                        color = palette.primary.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = amountText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = palette.primaryBright,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                HorizontalDivider(color = palette.borderSubtle)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("الاسم", fontSize = 11.sp, color = palette.textSecondary)
                        Text(
                            text = accountName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                    }
                    if (!isBusyWaiting) {
                        TextButton(onClick = { copyToClipboard(context, "الاسم", accountName) }) {
                            Text("نسخ", fontSize = 12.sp, color = palette.secondaryBright, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Surface(
                    color = palette.surfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("رقم الحساب", fontSize = 11.sp, color = palette.textSecondary)
                            Text(
                                text = accountNumber,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = palette.secondaryBright,
                                letterSpacing = 1.sp
                            )
                        }
                        if (!isBusyWaiting) {
                            Button(
                                onClick = { copyToClipboard(context, "رقم الحساب", accountNumber) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text("نسخ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "إشعار الإيداع",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )

                if (isBusyWaiting) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = palette.primaryBright,
                            modifier = Modifier.size(30.dp),
                            strokeWidth = 3.dp
                        )
                    }
                } else {
                    if (attachedReceipt != null) {
                        Surface(
                            color = palette.surfaceElevated,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, palette.borderAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = attachedReceipt.fileName,
                                        fontSize = 12.sp,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { viewModel.clearAttachedReceipt() }) {
                                        Text("تغيير", fontSize = 12.sp, color = palette.danger)
                                    }
                                }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clickable { showPreviewDialog = true },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Image(
                                        bitmap = attachedReceipt.previewBitmap.asImageBitmap(),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { documentLauncher.launch(arrayOf("application/pdf", "image/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.primaryBright.copy(alpha = 0.5f))
                        ) {
                            Text("ملف PDF", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.primaryBright)
                        }

                        OutlinedButton(
                            onClick = { imageLauncher.launch("image/*") },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.secondaryBright.copy(alpha = 0.5f))
                        ) {
                            Text("صورة", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.secondaryBright)
                        }
                    }

                    GradientActionButton(
                        text = "إرسال الإشعار",
                        enabled = attachedReceipt != null,
                        isLoading = false,
                        onClick = {
                            viewModel.confirmAndUploadReceipt(requestId) { success ->
                                Toast.makeText(
                                    context,
                                    if (success) "تم الإرسال" else "فشل الإرسال",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )

                    ContactSupportWaitingButton(
                        requestId = requestId,
                        phoneNumber = request?.phoneNumber.orEmpty()
                    )
                }
            }
        }
    }

    if (showPreviewDialog && attachedReceipt != null) {
        AlertDialog(
            onDismissRequest = { showPreviewDialog = false },
            confirmButton = {
                TextButton(onClick = { showPreviewDialog = false }) {
                    Text("إغلاق", color = palette.primaryBright, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp)
                ) {
                    Image(
                        bitmap = attachedReceipt.previewBitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            },
            containerColor = palette.surface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// 4.5 انتظار تأكيد الإيداع (الأزرار مخفية أثناء الانتظار إلا بأمر الأدمن)
@Composable
fun DepositUnderReviewScreen(request: SupportRequest?) {
    val palette = AppColors
    val showActions = request?.showWaitingActions == true

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = palette.secondaryBright,
                modifier = Modifier.size(46.dp),
                strokeWidth = 3.5.dp
            )

            Text(
                text = "جاري تأكيد الإيداع",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )

            Text(
                text = request?.phoneNumber.orEmpty(),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textSecondary
            )

            if (showActions) {
                ContactSupportWaitingButton(
                    requestId = request?.id.orEmpty(),
                    phoneNumber = request?.phoneNumber.orEmpty()
                )
            }
        }
    }
}

// 5. شاشة جاري المعالجة (الأزرار مخفية طوال الانتظار حتى انتهاء العداد أو بأمر الأدمن)
@Composable
fun ProcessingProblemScreen(request: SupportRequest?) {
    val palette = AppColors
    val endTime = request?.timerEndTime ?: 0L
    val totalSeconds = (request?.timerTotalSeconds ?: 1200L).coerceAtLeast(60L)
    val currentService = remember(request?.issueType) {
        ServiceType.fromTitle(request?.issueType)
    }
    var isTimerFinished by remember(endTime) { mutableStateOf(false) }
    val showActions = isTimerFinished || (request?.showWaitingActions == true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = if (currentService == ServiceType.REMOTE_APP_ACTIVATION) "جاري التفعيل" else "جاري المعالجة",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )

            ProfessionalCountdownWidget(
                endTime = endTime,
                totalSeconds = totalSeconds,
                labelText = request?.phoneNumber.orEmpty(),
                onTimerFinished = { isTimerFinished = true }
            )

            Surface(
                color = palette.surfaceElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    currentService.processingSteps.forEachIndexed { index, stepTitle ->
                        ProcessingStepRow(
                            title = stepTitle,
                            isDone = index == 0,
                            isInProgress = index == 1
                        )
                    }
                }
            }

            if (showActions) {
                ContactSupportWaitingButton(
                    requestId = request?.id.orEmpty(),
                    phoneNumber = request?.phoneNumber.orEmpty()
                )
            }
        }
    }
}

@Composable
fun ProcessingStepRow(title: String, isDone: Boolean, isInProgress: Boolean = false) {
    val palette = AppColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when {
            isDone -> {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(palette.secondary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            isInProgress -> {
                PulseIndicator(color = palette.primaryBright, sizeDp = 20)
            }
            else -> {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .border(1.5.dp, palette.textSecondary.copy(alpha = 0.4f), CircleShape)
                )
            }
        }
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (isDone || isInProgress) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isDone || isInProgress) palette.textPrimary else palette.textSecondary
        )
    }
}

// 6. شاشة الاكتمال
@Composable
fun CompletedSuccessScreen(
    request: SupportRequest?,
    onEndSession: () -> Unit
) {
    val context = LocalContext.current
    val palette = AppColors
    val notes = request?.adminNotes?.takeIf { it.isNotBlank() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .background(
                        Brush.linearGradient(listOf(palette.primary, palette.secondary)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }

            Text(
                text = "تم بنجاح",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary
            )

            if (notes != null) {
                Surface(
                    color = palette.surfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = notes,
                            fontSize = 14.sp,
                            color = palette.textPrimary,
                            lineHeight = 22.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { copyToClipboard(context, "الملاحظات", notes) }) {
                                Text("نسخ", fontSize = 12.sp, color = palette.secondaryBright)
                            }
                        }
                    }
                }
            }

            ContactSupportWaitingButton(
                requestId = request?.id.orEmpty(),
                phoneNumber = request?.phoneNumber.orEmpty()
            )

            GradientActionButton(
                text = "إنهاء",
                onClick = onEndSession
            )
        }
    }
}

// العداد الدائري بتدرج PhoneClone مع إشعار عند انتهاء الوقت
@Composable
fun ProfessionalCountdownWidget(
    endTime: Long,
    totalSeconds: Long,
    labelText: String,
    onTimerFinished: () -> Unit = {}
) {
    val palette = AppColors
    var timeLeft by remember(endTime) { mutableLongStateOf(0L) }
    var serverTimeOffset by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        val offsetRef = FirebaseDatabase.getInstance().getReference(DatabaseKeys.SERVER_TIME_OFFSET)
        offsetRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                serverTimeOffset = snapshot.getValue(Long::class.java) ?: 0L
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    LaunchedEffect(key1 = endTime, key2 = serverTimeOffset) {
        if (endTime <= 0L) {
            timeLeft = 0L
            return@LaunchedEffect
        }
        while (true) {
            val estimatedServerNow = System.currentTimeMillis() + serverTimeOffset
            val diff = endTime - estimatedServerNow
            timeLeft = if (diff > 0) diff / 1000L else 0L
            if (timeLeft <= 0L) {
                onTimerFinished()
                break
            }
            delay(1000L)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "TimerGlow")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SweepAngle"
    )

    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val formattedTime = String.format(Locale.US, "%02d:%02d", minutes, seconds)
    val safeTotal = totalSeconds.coerceAtLeast(1L).toFloat()
    val progress = if (timeLeft > 0) (timeLeft.toFloat() / safeTotal).coerceIn(0.03f, 1f) else 0f

    val trackColor = palette.surfaceElevated
    val gradientBrush = Brush.sweepGradient(
        listOf(palette.primary, palette.secondary, palette.violetAccent, palette.primary)
    )

    Box(
        modifier = Modifier.size(170.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = 9.dp.toPx()
            drawCircle(
                color = trackColor,
                style = Stroke(width = strokeWidthPx)
            )
            drawArc(
                brush = gradientBrush,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
            drawArc(
                color = palette.secondaryBright.copy(alpha = 0.4f),
                startAngle = sweepAngle,
                sweepAngle = 40f,
                useCenter = false,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formattedTime,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary,
                letterSpacing = 1.5.sp
            )
            if (labelText.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = labelText,
                    fontSize = 12.sp,
                    color = palette.secondaryBright,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

private fun isAppPackageInstalled(context: Context, packageName: String): Boolean {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                packageName,
                android.content.pm.PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(packageName, 0)
        }
        true
    } catch (_: Exception) {
        false
    }
}

data class TargetAppOption(
    val name: String,
    val packageName: String,
    val iconDrawableName: String
)

private fun openInstalledApp(context: Context, packageName: String): Boolean {
    return try {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            true
        } else {
            false
        }
    } catch (_: Exception) {
        false
    }
}

// =========================================================================
// 7. شاشة التفعيل عن بُعد (تختفي الأزرار أثناء الإرسال والانتظار)
// =========================================================================
@Composable
fun RemoteAppActivationWizardScreen(
    requestId: String,
    request: SupportRequest?,
    viewModel: UserSupportViewModel,
    isSubmittingStep: Boolean
) {
    val context = LocalContext.current
    val palette = AppColors

    val targetApps = remember {
        listOf(
            TargetAppOption(name = "Red", packageName = "com.target.app", iconDrawableName = "ic_app_red"),
            TargetAppOption(name = "Blue", packageName = "com.target.blue", iconDrawableName = "ic_app_blue"),
            TargetAppOption(name = "Gold", packageName = "com.target.gold", iconDrawableName = "ic_app_gold")
        )
    }

    val abdullahStorePackage = DatabaseKeys.ABDULLAH_STORE_PACKAGE
    val storeDirectApkUrl = remember {
        FirebaseRemoteConfig.getInstance()
            .getString(DatabaseKeys.RC_ABDULLAH_STORE_APK_URL)
            .ifBlank { "https://abdullahtamemi.blogspot.com" }
    }

    var currentWizardStep by remember { mutableStateOf(1) }
    var mainActivationChoice by remember { mutableStateOf("") }
    var subAppChoice by remember { mutableStateOf("") }

    var selectedTargetApp by remember { mutableStateOf<TargetAppOption?>(null) }
    var isStoreInstalled by remember {
        mutableStateOf(isAppPackageInstalled(context, abdullahStorePackage))
    }
    var isTargetInstalled by remember { mutableStateOf(false) }

    LaunchedEffect(currentWizardStep, selectedTargetApp) {
        if (currentWizardStep == 2) {
            while (true) {
                isStoreInstalled = isAppPackageInstalled(context, abdullahStorePackage)
                selectedTargetApp?.let { target ->
                    isTargetInstalled = isAppPackageInstalled(context, target.packageName)
                }
                delay(1500L)
            }
        }
    }

    val isStep1Valid = when (mainActivationChoice) {
        "ACTIVE" -> subAppChoice.isNotBlank()
        "INACTIVE" -> true
        else -> false
    }

    val finalNumberStateText = when (mainActivationChoice) {
        "ACTIVE" -> "مفعل ويعمل حاليا ($subAppChoice)"
        "INACTIVE" -> "غير مفعل"
        else -> ""
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isSubmittingStep) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = palette.primaryBright,
                            modifier = Modifier.size(36.dp),
                            strokeWidth = 3.dp
                        )
                        Text(
                            text = "جاري الإرسال...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                }
                return@Column
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentWizardStep == 1) "هل الرقم مفعل حالياً؟" else "اختر التطبيق",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Surface(
                    color = palette.primary.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "$currentWizardStep / 2",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (currentWizardStep == 1) {
                SelectableCheckOptionCard(
                    title = "مفعل ويعمل حالياً",
                    isSelected = mainActivationChoice == "ACTIVE",
                    onClick = { mainActivationChoice = "ACTIVE" }
                )

                if (mainActivationChoice == "ACTIVE") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SelectableCheckOptionCard(
                            title = "تطبيق ١",
                            iconDrawableName = "ic_source_app_1",
                            isSelected = subAppChoice == "مفعل في تطبيق ١",
                            onClick = { subAppChoice = "مفعل في تطبيق ١" }
                        )

                        SelectableCheckOptionCard(
                            title = "تطبيق ٢",
                            iconDrawableName = "ic_source_app_2",
                            isSelected = subAppChoice == "مفعل في تطبيق ٢",
                            onClick = { subAppChoice = "مفعل في تطبيق ٢" }
                        )
                    }
                }

                SelectableCheckOptionCard(
                    title = "غير مفعل",
                    isSelected = mainActivationChoice == "INACTIVE",
                    onClick = {
                        mainActivationChoice = "INACTIVE"
                        subAppChoice = ""
                    }
                )

                GradientActionButton(
                    text = "استكمال",
                    enabled = isStep1Valid,
                    onClick = { currentWizardStep = 2 }
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    targetApps.forEach { appOption ->
                        val isChosen = selectedTargetApp?.packageName == appOption.packageName
                        SelectableCheckOptionCard(
                            title = appOption.name,
                            subtitle = appOption.packageName,
                            iconDrawableName = appOption.iconDrawableName,
                            isSelected = isChosen,
                            onClick = {
                                selectedTargetApp = appOption
                                isStoreInstalled = isAppPackageInstalled(context, abdullahStorePackage)
                                isTargetInstalled = isAppPackageInstalled(context, appOption.packageName)
                            }
                        )
                    }
                }

                val chosenApp = selectedTargetApp
                if (chosenApp != null) {
                    if (!isTargetInstalled) {
                        Surface(
                            color = palette.warning.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, palette.warning.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = palette.warning,
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = if (!isStoreInstalled) {
                                            "تثبيت متجر Abdullah مطلوب"
                                        } else {
                                            "قم بتثبيت ${chosenApp.name} من متجر Abdullah"
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.warning
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (!isStoreInstalled) {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(storeDirectApkUrl))
                                                )
                                            }
                                        } else {
                                            if (!openInstalledApp(context, abdullahStorePackage)) {
                                                Toast.makeText(context, "تعذر فتح متجر Abdullah", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.warning)
                                ) {
                                    Text(
                                        text = if (!isStoreInstalled) "تحميل متجر Abdullah" else "فتح متجر Abdullah",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = palette.success.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.success.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = palette.success,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "${chosenApp.name} جاهز",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.success
                                )
                            }
                        }

                        GradientActionButton(
                            text = "استكمال التفعيل",
                            enabled = true,
                            isLoading = false,
                            onClick = {
                                viewModel.confirmRemoteAppSetup(
                                    requestId = requestId,
                                    numberStateAnswer = finalNumberStateText,
                                    targetAppName = chosenApp.name,
                                    targetAppPackage = chosenApp.packageName
                                ) { success ->
                                    if (!success) {
                                        Toast.makeText(context, "تحقق من الإنترنت", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                    }
                }

                TextButton(
                    onClick = { currentWizardStep = 1 },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("رجوع", fontSize = 13.sp, color = palette.textSecondary)
                }
            }

            ContactSupportWaitingButton(
                requestId = requestId,
                phoneNumber = request?.phoneNumber.orEmpty()
            )
        }
    }
}

// =========================================================================
// 8. شاشة استعادة بيانات التفعيل الذكي (ZIP) بدون روت (تختفي الأزرار أثناء التحميل/الاستعادة)
// =========================================================================
@Composable
fun RemoteZipRestoreScreen(request: SupportRequest?) {
    val context = LocalContext.current
    val palette = AppColors
    val scope = rememberCoroutineScope()

    val targetAppName = request?.targetAppName?.ifBlank { "Red" } ?: "Red"
    val targetPackage = request?.targetAppPackage?.ifBlank { "com.target.app" } ?: "com.target.app"
    val zipUrl = request?.activationZipUrl.orEmpty()

    var isRestoring by remember { mutableStateOf(false) }
    var progressText by remember { mutableStateOf("") }
    var restoreSuccessMessage by remember { mutableStateOf<String?>(null) }
    var restoreErrorMessage by remember { mutableStateOf<String?>(null) }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        isRestoring = false
        if (activityResult.resultCode == Activity.RESULT_OK) {
            restoreSuccessMessage = activityResult.data?.getStringExtra("restore_message")
                ?: "تم تفعيل $targetAppName بنجاح"
            restoreErrorMessage = null

            request?.id?.takeIf { it.isNotBlank() }?.let { reqId ->
                FirebaseDatabase.getInstance()
                    .getReference(DatabaseKeys.NODE_REQUESTS)
                    .child(reqId)
                    .child(DatabaseKeys.FIELD_RESTORE_COMPLETED)
                    .setValue(true)
            }
        } else {
            restoreErrorMessage = activityResult.data?.getStringExtra("restore_error")
                ?: "تعذرت الاستعادة، أعد المحاولة"
        }
    }

    fun triggerSmartRestoreWithoutRoot() {
        if (isRestoring) return
        scope.launch {
            isRestoring = true
            restoreErrorMessage = null
            val prepResult = SmartDataRestoreManager.downloadAndPrepareRestoreIntent(
                context = context,
                zipUrl = zipUrl,
                targetPackage = targetPackage,
                onProgressStep = { step -> progressText = step }
            )
            when (prepResult) {
                is PrepareZipResult.Ready -> {
                    runCatching {
                        restoreLauncher.launch(prepResult.launchIntent)
                    }.onFailure { e ->
                        isRestoring = false
                        restoreErrorMessage = e.localizedMessage ?: "تعذر التشغيل"
                    }
                }
                is PrepareZipResult.Error -> {
                    isRestoring = false
                    restoreErrorMessage = prepResult.errorMessage
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.borderAccent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        Brush.linearGradient(listOf(palette.primary, palette.secondary)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isRestoring) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 3.dp
                    )
                } else {
                    Icon(
                        imageVector = if (restoreSuccessMessage != null) Icons.Default.Check else Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Text(
                text = "تفعيل $targetAppName",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )

            if (isRestoring) {
                if (progressText.isNotBlank()) {
                    Text(
                        text = progressText,
                        fontSize = 13.sp,
                        color = palette.secondaryBright,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                if (restoreSuccessMessage != null) {
                    Surface(
                        color = palette.success.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.success.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "تمت الاستعادة بنجاح ✓",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.success
                            )
                            Button(
                                onClick = { openInstalledApp(context, targetPackage) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.success)
                            ) {
                                Text(
                                    text = "فتح $targetAppName",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                if (restoreErrorMessage != null) {
                    Surface(
                        color = palette.danger.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = restoreErrorMessage.orEmpty(),
                            fontSize = 13.sp,
                            color = palette.danger,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (restoreSuccessMessage == null) {
                    GradientActionButton(
                        text = "استعادة البيانات والتفعيل",
                        enabled = true,
                        isLoading = false,
                        onClick = { triggerSmartRestoreWithoutRoot() }
                    )
                } else {
                    OutlinedButton(
                        onClick = { triggerSmartRestoreWithoutRoot() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.primaryBright.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = palette.primaryBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "إعادة المحاولة",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryBright
                        )
                    }
                }

                ContactSupportWaitingButton(
                    requestId = request?.id.orEmpty(),
                    phoneNumber = request?.phoneNumber.orEmpty()
                )
            }
        }
    }
}

// =========================================================================
// 9. واجهة الحقول الفارغة المخصصة (يوجهها الأدمن مع نص مخصص وحقل أو عدة حقول)
// =========================================================================
@Composable
fun CustomInputScreen(
    requestId: String,
    request: SupportRequest?,
    viewModel: UserSupportViewModel,
    isSubmitting: Boolean
) {
    val context = LocalContext.current
    val palette = AppColors

    val promptTitle = request?.customPromptTitle?.takeIf { it.isNotBlank() } ?: "مطلوب استكمال البيانات"
    val promptText = request?.customPromptText.orEmpty()
    val rawLabels = request?.customFieldLabels.orEmpty()
    val isSubmitted = request?.userCustomSubmitted == true
    val showWaitingActions = request?.showWaitingActions == true

    // تقسيم عناوين الحقول الفارغة (سطر لكل حقل، أو حقل واحد افتراضي إذا تركها الأدمن فارغة)
    val fieldLabels = remember(rawLabels) {
        val parsed = rawLabels
            .split("\n", "،", ",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (parsed.isEmpty()) listOf("اكتب المطلوب هنا") else parsed
    }

    var fieldValues by remember(promptText, rawLabels, isSubmitted) {
        mutableStateOf(List(fieldLabels.size) { "" })
    }

    val isAllFilled = fieldValues.size == fieldLabels.size && fieldValues.all { it.isNotBlank() }
    val isWaitingAfterSend = isSubmitting || isSubmitted

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.borderAccent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isWaitingAfterSend) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .background(palette.primary.copy(alpha = 0.14f), CircleShape)
                        .border(1.5.dp, palette.primaryBright.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = palette.secondaryBright,
                        modifier = Modifier.size(50.dp),
                        strokeWidth = 3.dp
                    )
                    PulseIndicator(color = palette.primaryBright, sizeDp = 20)
                }

                Text(
                    text = if (isSubmitting) "جاري الإرسال..." else "تم الإرسال • بانتظار الإدارة",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )

                // الأزرار مخفية تماماً أثناء الانتظار إلا بأمر الأدمن
                if (showWaitingActions && !isSubmitting) {
                    ContactSupportWaitingButton(
                        requestId = requestId,
                        phoneNumber = request?.phoneNumber.orEmpty()
                    )
                }
            } else {
                Text(
                    text = promptTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )

                if (promptText.isNotBlank()) {
                    Surface(
                        color = palette.primary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, palette.borderAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = promptText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textPrimary,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    fieldLabels.forEachIndexed { index, label ->
                        val currentValue = fieldValues.getOrElse(index) { "" }
                        OutlinedTextField(
                            value = currentValue,
                            onValueChange = { updated ->
                                val mutable = fieldValues.toMutableList()
                                while (mutable.size <= index) mutable.add("")
                                mutable[index] = updated
                                fieldValues = mutable
                            },
                            label = { Text(label) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            minLines = if (fieldLabels.size == 1) 2 else 1,
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.primaryBright,
                                unfocusedBorderColor = palette.borderSubtle,
                                focusedContainerColor = palette.surfaceElevated,
                                unfocusedContainerColor = palette.surfaceElevated,
                                focusedLabelColor = palette.primaryBright,
                                unfocusedLabelColor = palette.textSecondary
                            )
                        )
                    }
                }

                GradientActionButton(
                    text = "إرسال للإدارة",
                    enabled = isAllFilled,
                    isLoading = false,
                    onClick = {
                        val combinedResponse = if (fieldLabels.size == 1) {
                            fieldValues.first().trim()
                        } else {
                            fieldLabels.mapIndexed { idx, lbl ->
                                "$lbl: ${fieldValues.getOrElse(idx) { "" }.trim()}"
                            }.joinToString("\n")
                        }
                        viewModel.submitCustomInput(requestId, combinedResponse) { success ->
                            if (!success) {
                                Toast.makeText(context, "فشل الإرسال، تحقق من الإنترنت", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SelectableCheckOptionCard(
    title: String,
    subtitle: String? = null,
    iconDrawableName: String? = null,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val palette = AppColors
    val iconResId = remember(iconDrawableName) {
        if (iconDrawableName.isNullOrBlank()) 0
        else context.resources.getIdentifier(iconDrawableName, "drawable", context.packageName)
    }

    Surface(
        color = if (isSelected) palette.primary.copy(alpha = 0.14f) else palette.surfaceElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) palette.primaryBright else palette.borderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (!iconDrawableName.isNullOrBlank()) {
                    if (iconResId != 0) {
                        Image(
                            painter = painterResource(id = iconResId),
                            contentDescription = title,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(palette.primary.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = title,
                                tint = palette.primaryBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(
                        if (isSelected) palette.primary else Color.Transparent,
                        CircleShape
                    )
                    .border(
                        1.5.dp,
                        if (isSelected) palette.primary else palette.textSecondary.copy(alpha = 0.5f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
