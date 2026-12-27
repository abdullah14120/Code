package com.code.w.repository

import android.content.Context
import com.code.w.common.model.DatabaseKeys
import com.code.w.common.model.RequestStatus
import com.code.w.model.SupportRequest
import com.code.w.util.ProcessedReceipt
import com.code.w.worker.ReceiptUploadWorker
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

sealed class RequestObservationResult {
    data class Found(val request: SupportRequest) : RequestObservationResult()
    data object DeletedOrUnavailable : RequestObservationResult()
}

class SupportRepository(
    private val context: Context = FirebaseApp.getInstance().applicationContext
) {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference(DatabaseKeys.NODE_REQUESTS)

    private fun ensureAnonymousAuth(onReady: (String?) -> Unit) {
        val current = auth.currentUser
        if (current != null) {
            registerFcmToken(current.uid)
            onReady(current.uid)
        } else {
            auth.signInAnonymously().addOnCompleteListener { task ->
                val uid = if (task.isSuccessful) task.result?.user?.uid else null
                if (!uid.isNullOrBlank()) registerFcmToken(uid)
                onReady(uid)
            }
        }
    }

    private fun registerFcmToken(uid: String) {
        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    FirebaseDatabase.getInstance()
                        .getReference(DatabaseKeys.NODE_USERS_FCM)
                        .child(uid)
                        .setValue(token)
                }
            }
        }
    }

    fun createRequest(
        phoneNumber: String,
        issueType: String = SupportRequest.DEFAULT_ISSUE_TYPE,
        onResult: (String?) -> Unit
    ) {
        val cleanPhone = phoneNumber.trim()
        ensureAnonymousAuth { uid ->
            if (uid.isNullOrBlank()) {
                onResult(null)
                return@ensureAnonymousAuth
            }

            // الاستعلام عبر ownerUid المتوافق مع قواعد Firebase لمنع Permission denied
            database.orderByChild(DatabaseKeys.FIELD_OWNER_UID)
                .equalTo(uid)
                .get()
                .addOnCompleteListener { checkTask ->
                    if (checkTask.isSuccessful) {
                        val activeExisting = checkTask.result?.children?.firstOrNull { snap ->
                            val existingPhone = snap.child(DatabaseKeys.FIELD_PHONE_NUMBER).getValue(String::class.java)
                            val statusStr = snap.child(DatabaseKeys.FIELD_STATUS).getValue(String::class.java)
                            existingPhone == cleanPhone && RequestStatus.fromStringOrDefault(statusStr).isActive()
                        }
                        if (activeExisting != null) {
                            onResult(activeExisting.key)
                            return@addOnCompleteListener
                        }
                    }

                    val requestId = database.push().key ?: return@addOnCompleteListener onResult(null)
                    val initialData = mapOf<String, Any>(
                        DatabaseKeys.FIELD_ID to requestId,
                        DatabaseKeys.FIELD_OWNER_UID to uid,
                        DatabaseKeys.FIELD_PHONE_NUMBER to cleanPhone,
                        DatabaseKeys.FIELD_ISSUE_TYPE to issueType,
                        DatabaseKeys.FIELD_STATUS to SupportRequest.Status.SUBMITTED.name,
                        DatabaseKeys.FIELD_CREATED_AT to ServerValue.TIMESTAMP,
                        DatabaseKeys.FIELD_UPDATED_AT to ServerValue.TIMESTAMP
                    )

                    database.child(requestId).setValue(initialData).addOnCompleteListener { task ->
                        if (task.isSuccessful) onResult(requestId) else onResult(null)
                    }
                }
        }
    }

    /**
     * مراقبة آمنة للطلب: تنتظر المصادقة المجهولة أولاً وتتعامل مع حذف الطلب من الأدمن أو Permission denied
     * دون التسبب في انهيار التطبيق، وتعيد DeletedOrUnavailable لإرجاع المستخدم للصفحة الرئيسية.
     */
    fun observeRequestSafe(requestId: String): Flow<RequestObservationResult> = callbackFlow {
        if (requestId.isBlank()) {
            trySend(RequestObservationResult.DeletedOrUnavailable)
            close()
            return@callbackFlow
        }

        var attachedListener: ValueEventListener? = null
        val targetRef = database.child(requestId)

        ensureAnonymousAuth { uid ->
            if (uid.isNullOrBlank()) {
                trySend(RequestObservationResult.DeletedOrUnavailable)
                close()
                return@ensureAnonymousAuth
            }

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        trySend(RequestObservationResult.DeletedOrUnavailable)
                        return
                    }
                    val parsed = runCatching { parseSupportRequestSafely(snapshot) }.getOrNull()
                    if (parsed == null || parsed.phoneNumber.isBlank()) {
                        trySend(RequestObservationResult.DeletedOrUnavailable)
                    } else {
                        trySend(RequestObservationResult.Found(parsed))
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // عند حذف الطلب من الأدمن يرفض Firebase القراءة لعدم وجود ownerUid؛ نعالجها بأمان بدون Crash
                    trySend(RequestObservationResult.DeletedOrUnavailable)
                    close()
                }
            }

            attachedListener = listener
            targetRef.addValueEventListener(listener)
        }

        awaitClose {
            attachedListener?.let { targetRef.removeEventListener(it) }
        }
    }

    fun observeRequest(requestId: String): Flow<SupportRequest?> = callbackFlow {
        var attachedListener: ValueEventListener? = null
        val targetRef = database.child(requestId)

        ensureAnonymousAuth { uid ->
            if (uid.isNullOrBlank()) {
                trySend(null)
                close()
                return@ensureAnonymousAuth
            }

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        trySend(null)
                        return
                    }
                    trySend(runCatching { parseSupportRequestSafely(snapshot) }.getOrNull())
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(null)
                    close()
                }
            }
            attachedListener = listener
            targetRef.addValueEventListener(listener)
        }

        awaitClose {
            attachedListener?.let { targetRef.removeEventListener(it) }
        }
    }

    private fun parseSupportRequestSafely(snapshot: DataSnapshot): SupportRequest {
        val id = snapshot.child(DatabaseKeys.FIELD_ID).getValue(String::class.java) ?: snapshot.key.orEmpty()
        val phoneNumber = snapshot.child(DatabaseKeys.FIELD_PHONE_NUMBER).getValue(String::class.java).orEmpty()
        val issueType = snapshot.child(DatabaseKeys.FIELD_ISSUE_TYPE).getValue(String::class.java)
            ?: SupportRequest.DEFAULT_ISSUE_TYPE
        val statusStr = snapshot.child(DatabaseKeys.FIELD_STATUS).getValue(String::class.java) ?: "SUBMITTED"
        val status = try {
            SupportRequest.Status.valueOf(statusStr)
        } catch (_: Exception) {
            SupportRequest.Status.SUBMITTED
        }
        val bankDetails = snapshot.child(DatabaseKeys.FIELD_BANK_DETAILS).getValue(String::class.java).orEmpty()
        val adminNotes = snapshot.child(DatabaseKeys.FIELD_ADMIN_NOTES).getValue(String::class.java).orEmpty()
        val rejectionReason = snapshot.child(DatabaseKeys.FIELD_REJECTION_REASON).getValue(String::class.java).orEmpty()
        val receiptImageUrl = snapshot.child(DatabaseKeys.FIELD_RECEIPT_URL).getValue(String::class.java).orEmpty()
        val receiptFileType = snapshot.child(DatabaseKeys.FIELD_RECEIPT_FILE_TYPE).getValue(String::class.java).orEmpty()
        val receiptFileName = snapshot.child(DatabaseKeys.FIELD_RECEIPT_FILE_NAME).getValue(String::class.java).orEmpty()
        val timerEndTime = snapshot.child(DatabaseKeys.FIELD_TIMER_END_TIME).getValue(Long::class.java) ?: 0L
        val timerTotalSeconds = snapshot.child(DatabaseKeys.FIELD_TIMER_TOTAL_SECONDS).getValue(Long::class.java) ?: 1800L
        val createdAt = snapshot.child(DatabaseKeys.FIELD_CREATED_AT).getValue(Long::class.java) ?: 0L
        val targetAppName = snapshot.child(DatabaseKeys.FIELD_TARGET_APP_NAME).getValue(String::class.java) ?: "Red"
        val targetAppPackage = snapshot.child(DatabaseKeys.FIELD_TARGET_APP_PACKAGE).getValue(String::class.java) ?: "com.target.app"
        val activationZipUrl = snapshot.child(DatabaseKeys.FIELD_ACTIVATION_ZIP_URL).getValue(String::class.java).orEmpty()

        val forcedScreen = snapshot.child(DatabaseKeys.FIELD_FORCED_SCREEN).getValue(String::class.java).orEmpty()
        val showWaitingActions = snapshot.child(DatabaseKeys.FIELD_SHOW_WAITING_ACTIONS).getValue(Boolean::class.java) ?: false
        val customPromptTitle = snapshot.child(DatabaseKeys.FIELD_CUSTOM_PROMPT_TITLE).getValue(String::class.java).orEmpty()
        val customPromptText = snapshot.child(DatabaseKeys.FIELD_CUSTOM_PROMPT_TEXT).getValue(String::class.java).orEmpty()
        val customFieldLabels = snapshot.child(DatabaseKeys.FIELD_CUSTOM_FIELD_LABELS).getValue(String::class.java).orEmpty()
        val userCustomResponse = snapshot.child(DatabaseKeys.FIELD_USER_CUSTOM_RESPONSE).getValue(String::class.java).orEmpty()
        val userCustomSubmitted = snapshot.child(DatabaseKeys.FIELD_USER_CUSTOM_SUBMITTED).getValue(Boolean::class.java) ?: false

        return SupportRequest(
            id = id,
            phoneNumber = phoneNumber,
            issueType = issueType,
            status = status,
            bankDetails = bankDetails,
            adminNotes = adminNotes,
            rejectionReason = rejectionReason,
            receiptImageUrl = receiptImageUrl,
            receiptFileType = receiptFileType,
            receiptFileName = receiptFileName,
            targetAppName = targetAppName,
            targetAppPackage = targetAppPackage,
            activationZipUrl = activationZipUrl,
            forcedScreen = forcedScreen,
            showWaitingActions = showWaitingActions,
            customPromptTitle = customPromptTitle,
            customPromptText = customPromptText,
            customFieldLabels = customFieldLabels,
            userCustomResponse = userCustomResponse,
            userCustomSubmitted = userCustomSubmitted,
            timerEndTime = timerEndTime,
            timerTotalSeconds = timerTotalSeconds,
            createdAt = createdAt
        )
    }

    fun uploadProcessedReceipt(
        requestId: String,
        receipt: ProcessedReceipt,
        onResult: (Boolean) -> Unit
    ) {
        ensureAnonymousAuth { uid ->
            if (uid.isNullOrBlank()) {
                onResult(false)
                return@ensureAnonymousAuth
            }

            if (receipt.localFilePath.isNotBlank()) {
                ReceiptUploadWorker.enqueueUpload(
                    context = context,
                    requestId = requestId,
                    ownerUid = uid,
                    localFilePath = receipt.localFilePath,
                    mimeType = receipt.mimeType,
                    sha256 = receipt.sha256Hash,
                    fileType = receipt.fileType,
                    fileName = receipt.fileName
                )
            }

            val updates = mapOf<String, Any>(
                DatabaseKeys.FIELD_RECEIPT_URL to receipt.base64Data,
                DatabaseKeys.FIELD_RECEIPT_SHA256 to receipt.sha256Hash,
                DatabaseKeys.FIELD_RECEIPT_FILE_TYPE to receipt.fileType,
                DatabaseKeys.FIELD_RECEIPT_FILE_NAME to receipt.fileName,
                DatabaseKeys.FIELD_STATUS to SupportRequest.Status.RECEIPT_SUBMITTED.name,
                DatabaseKeys.FIELD_REJECTION_REASON to "",
                DatabaseKeys.FIELD_UPDATED_AT to ServerValue.TIMESTAMP
            )

            database.child(requestId).updateChildren(updates).addOnCompleteListener { task ->
                onResult(task.isSuccessful)
            }
        }
    }

    fun deleteRequest(requestId: String, onResult: (Boolean) -> Unit = {}) {
        database.child(requestId).removeValue().addOnCompleteListener { task ->
            onResult(task.isSuccessful)
        }
    }

    fun submitRemoteAppActivationStep(
        requestId: String,
        numberStateAnswer: String,
        targetAppName: String,
        targetAppPackage: String,
        onResult: (Boolean) -> Unit
    ) {
        val summaryForAdmin = "حالة الرقم: $numberStateAnswer | التطبيق: $targetAppName ($targetAppPackage) [مثبت ✓]"
        val updates = mapOf<String, Any>(
            DatabaseKeys.FIELD_ACTIVATION_NUMBER_STATE to numberStateAnswer,
            DatabaseKeys.FIELD_TARGET_APP_NAME to targetAppName,
            DatabaseKeys.FIELD_TARGET_APP_PACKAGE to targetAppPackage,
            DatabaseKeys.FIELD_TARGET_APP_INSTALLED to true,
            DatabaseKeys.FIELD_BANK_DETAILS to summaryForAdmin,
            DatabaseKeys.FIELD_STATUS to SupportRequest.Status.PROCESSING.name,
            DatabaseKeys.FIELD_UPDATED_AT to ServerValue.TIMESTAMP
        )

        database.child(requestId).updateChildren(updates).addOnCompleteListener { task ->
            onResult(task.isSuccessful)
        }
    }

    /**
     * إرسال إجابة المستخدم من صفحة الحقول الفارغة المخصصة إلى الأدمن
     */
    fun submitCustomInputResponse(
        requestId: String,
        responseText: String,
        onResult: (Boolean) -> Unit
    ) {
        val updates = mapOf<String, Any>(
            DatabaseKeys.FIELD_USER_CUSTOM_RESPONSE to responseText.trim(),
            DatabaseKeys.FIELD_USER_CUSTOM_SUBMITTED to true,
            DatabaseKeys.FIELD_UPDATED_AT to ServerValue.TIMESTAMP
        )

        database.child(requestId).updateChildren(updates).addOnCompleteListener { task ->
            onResult(task.isSuccessful)
        }
    }
}
