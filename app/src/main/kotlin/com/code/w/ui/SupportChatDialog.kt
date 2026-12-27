package com.code.w.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.RingtoneManager
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.code.w.common.model.ChatMessage
import com.code.w.common.model.DatabaseKeys
import com.google.firebase.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*

private data class ChatThemePalette(
    val bg: Color,
    val surface: Color,
    val elevated: Color,
    val primary: Color,
    val primaryBright: Color,
    val secondary: Color,
    val myBubble: Color,
    val danger: Color,
    val warning: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color
)

@Composable
private fun rememberChatPalette(): ChatThemePalette {
    val dark = isSystemInDarkTheme()
    return remember(dark) {
        if (dark) {
            ChatThemePalette(
                bg = Color(0xFF090D16),
                surface = Color(0xFF111827),
                elevated = Color(0xFF1B2436),
                primary = Color(0xFF6366F1),
                primaryBright = Color(0xFF818CF8),
                secondary = Color(0xFF22D3EE),
                myBubble = Color(0xFF312E81),
                danger = Color(0xFFEF4444),
                warning = Color(0xFFF59E0B),
                textPrimary = Color(0xFFF8FAFC),
                textSecondary = Color(0xFF94A3B8),
                border = Color(0x18FFFFFF)
            )
        } else {
            ChatThemePalette(
                bg = Color(0xFFF4F7FB),
                surface = Color(0xFFFFFFFF),
                elevated = Color(0xFFEEF2F9),
                primary = Color(0xFF4F46E5),
                primaryBright = Color(0xFF6366F1),
                secondary = Color(0xFF0891B2),
                myBubble = Color(0xFFE0E7FF),
                danger = Color(0xFFDC2626),
                warning = Color(0xFFD97706),
                textPrimary = Color(0xFF0F172A),
                textSecondary = Color(0xFF64748B),
                border = Color(0xFFE2E8F0)
            )
        }
    }
}

@Composable
fun LiveChatSupportButton(
    requestId: String,
    phoneNumber: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val c = rememberChatPalette()
    var showChatDialog by remember { mutableStateOf(false) }
    var unreadAdminCount by remember { mutableIntStateOf(0) }
    var lastAdminMessage by remember { mutableStateOf<String?>(null) }
    var previousUnreadCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(requestId) {
        if (requestId.isBlank()) return@LaunchedEffect
        val chatRef = FirebaseDatabase.getInstance()
            .getReference(DatabaseKeys.NODE_REQUESTS)
            .child(requestId)
            .child(DatabaseKeys.FIELD_CHAT_MESSAGES)

        chatRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var unread = 0
                var latestMsgText: String? = null
                snapshot.children.forEach { child ->
                    val sender = child.child("sender").getValue(String::class.java) ?: ""
                    val isRead = child.child("isRead").getValue(Boolean::class.java) ?: false
                    val text = child.child("text").getValue(String::class.java).orEmpty()
                    val hasImage = !child.child("imageData").getValue(String::class.java).isNullOrBlank()
                    if (sender == ChatMessage.SENDER_ADMIN) {
                        latestMsgText = if (text.isNotBlank()) text else if (hasImage) "صورة مرفقة" else null
                        if (!isRead) unread++
                    }
                }
                if (unread > previousUnreadCount && !showChatDialog) {
                    runCatching {
                        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                        RingtoneManager.getRingtone(context, uri)?.play()
                    }
                }
                previousUnreadCount = unread
                unreadAdminCount = unread
                lastAdminMessage = latestMsgText
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (unreadAdminCount > 0 && !lastAdminMessage.isNullOrBlank()) {
            Surface(
                color = c.primary.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, c.primaryBright),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showChatDialog = true }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = lastAdminMessage.orEmpty(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(color = c.danger, shape = CircleShape) {
                        Text(
                            text = "$unreadAdminCount",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { showChatDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (unreadAdminCount > 0) c.primaryBright else c.border
            ),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = c.elevated)
        ) {
            Icon(
                imageVector = Icons.Default.Email,
                contentDescription = null,
                tint = c.secondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "المحادثة",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = c.textPrimary
            )
            if (unreadAdminCount > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(color = c.danger, shape = RoundedCornerShape(50)) {
                    Text(
                        text = "$unreadAdminCount",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }

    if (showChatDialog) {
        SupportChatDialog(
            requestId = requestId,
            phoneNumber = phoneNumber,
            currentRole = ChatMessage.SENDER_USER,
            onDismiss = { showChatDialog = false }
        )
    }
}

@Composable
fun SupportChatDialog(
    requestId: String,
    phoneNumber: String,
    currentRole: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val c = rememberChatPalette()
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }
    var selectedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedImageBase64 by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var zoomBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val chatRef = remember(requestId) {
        FirebaseDatabase.getInstance()
            .getReference(DatabaseKeys.NODE_REQUESTS)
            .child(requestId)
            .child(DatabaseKeys.FIELD_CHAT_MESSAGES)
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            coroutineScope.launch {
                val pair = withContext(Dispatchers.IO) {
                    compressUriToBitmapAndBase64(context, it)
                }
                if (pair != null) {
                    selectedImageBitmap = pair.first
                    selectedImageBase64 = pair.second
                } else {
                    Toast.makeText(context, "تعذر قراءة الصورة", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(requestId) {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val loaded = mutableListOf<ChatMessage>()
                snapshot.children.forEach { child ->
                    val id = child.child("id").getValue(String::class.java) ?: child.key.orEmpty()
                    val sender = child.child("sender").getValue(String::class.java) ?: ChatMessage.SENDER_USER
                    val text = child.child("text").getValue(String::class.java).orEmpty()
                    val imageData = child.child("imageData").getValue(String::class.java).orEmpty()
                    val timestamp = child.child("timestamp").getValue(Long::class.java) ?: 0L
                    val isRead = child.child("isRead").getValue(Boolean::class.java) ?: false

                    loaded.add(ChatMessage(id, sender, text, imageData, timestamp, isRead))

                    if (sender != currentRole && !isRead && child.key != null) {
                        chatRef.child(child.key!!).child("isRead").setValue(true)
                    }
                }
                messages = loaded.sortedBy { it.timestamp }
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        chatRef.addValueEventListener(listener)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun sendMessage(customText: String? = null) {
        val textToSend = (customText ?: inputText).trim()
        val imageToSend = selectedImageBase64
        if (textToSend.isEmpty() && imageToSend.isEmpty()) return

        isSending = true
        val msgId = chatRef.push().key ?: "msg_${System.currentTimeMillis()}"
        val payload = mapOf(
            "id" to msgId,
            "sender" to currentRole,
            "text" to textToSend,
            "imageData" to imageToSend,
            "timestamp" to ServerValue.TIMESTAMP,
            "isRead" to false
        )

        chatRef.child(msgId).setValue(payload).addOnCompleteListener { task ->
            isSending = false
            if (task.isSuccessful) {
                if (customText == null) inputText = ""
                selectedImageBitmap = null
                selectedImageBase64 = ""
            } else {
                Toast.makeText(context, "فشل الإرسال", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.84f),
            shape = RoundedCornerShape(24.dp),
            color = c.bg,
            border = BorderStroke(1.dp, c.border)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = c.surface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(c.primary, c.secondary))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = if (currentRole == ChatMessage.SENDER_ADMIN) phoneNumber else "الدعم الفني",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.textPrimary
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = c.textSecondary
                            )
                        }
                    }
                }

                HorizontalDivider(color = c.border)

                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ابدأ المحادثة",
                            fontSize = 13.sp,
                            color = c.textSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            ChatBubbleItem(
                                message = msg,
                                isMine = msg.sender == currentRole,
                                c = c,
                                onImageClick = { bmp -> zoomBitmap = bmp }
                            )
                        }
                    }
                }

                if (selectedImageBitmap != null) {
                    Surface(
                        color = c.elevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Image(
                                bitmap = selectedImageBitmap!!.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = {
                                    selectedImageBitmap = null
                                    selectedImageBase64 = ""
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = c.danger
                                )
                            }
                        }
                    }
                }

                Surface(color = c.surface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            modifier = Modifier
                                .size(44.dp)
                                .background(c.elevated, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = c.secondary
                            )
                        }

                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text("رسالة...", fontSize = 13.sp, color = c.textSecondary)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(22.dp),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = c.primaryBright,
                                unfocusedBorderColor = c.border,
                                focusedContainerColor = c.elevated,
                                unfocusedContainerColor = c.elevated
                            )
                        )

                        val canSend = !isSending && (inputText.isNotBlank() || selectedImageBase64.isNotBlank())
                        IconButton(
                            onClick = { sendMessage() },
                            enabled = canSend,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (canSend) Brush.linearGradient(listOf(c.primary, c.secondary))
                                    else Brush.linearGradient(listOf(c.elevated, c.elevated))
                                )
                        ) {
                            if (isSending) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = null,
                                    tint = if (canSend) Color.White else c.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (zoomBitmap != null) {
        ZoomableChatImageDialog(
            bitmap = zoomBitmap!!,
            onDismiss = { zoomBitmap = null }
        )
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    isMine: Boolean,
    c: ChatThemePalette,
    onImageClick: (Bitmap) -> Unit
) {
    val sdf = remember { SimpleDateFormat("hh:mm a", Locale.US) }
    val decodedImg = remember(message.imageData) { decodeBase64Image(message.imageData) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            color = if (isMine) c.myBubble else c.elevated,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 4.dp else 18.dp,
                bottomEnd = if (isMine) 18.dp else 4.dp
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (decodedImg != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 110.dp, max = 200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onImageClick(decodedImg) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Image(
                            bitmap = decodedImg.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.fillMaxWidth(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                if (message.text.isNotBlank()) {
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = c.textPrimary,
                        lineHeight = 20.sp
                    )
                }

                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (message.timestamp > 0L) {
                        Text(
                            text = sdf.format(Date(message.timestamp)),
                            fontSize = 10.sp,
                            color = c.textSecondary
                        )
                    }
                    if (isMine) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = if (message.isRead) c.secondary else c.textSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomableChatImageDialog(
    bitmap: Bitmap,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(18.dp),
            color = Color.Black
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 5f)
                                if (scale > 1f) {
                                    offsetX += pan.x
                                    offsetY += pan.y
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        }
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        ),
                    contentScale = ContentScale.Fit
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }
    }
}

private fun compressUriToBitmapAndBase64(context: Context, uri: Uri): Pair<Bitmap, String>? {
    return try {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val maxDim = 1024
        val scale = if (original.width > maxDim || original.height > maxDim) {
            maxDim.toFloat() / maxOf(original.width, original.height).toFloat()
        } else 1f

        val targetW = (original.width * scale).toInt().coerceAtLeast(1)
        val targetH = (original.height * scale).toInt().coerceAtLeast(1)
        val resized = if (scale < 1f) Bitmap.createScaledBitmap(original, targetW, targetH, true) else original

        val out = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 75, out)
        val base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        resized to base64
    } catch (_: Exception) {
        null
    }
}

private fun decodeBase64Image(base64Str: String): Bitmap? {
    if (base64Str.isBlank()) return null
    return try {
        val clean = base64Str.substringAfter(",")
        val bytes = Base64.decode(clean, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}
