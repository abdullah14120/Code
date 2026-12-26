package com.code.w.common.model

object DatabaseKeys {
    const val NODE_REQUESTS = "support_requests"
    const val NODE_USERS_FCM = "users_fcm"
    const val SERVER_TIME_OFFSET = ".info/serverTimeOffset"

    // حقول الطلب الأساسية
    const val FIELD_ID = "id"
    const val FIELD_OWNER_UID = "ownerUid"
    const val FIELD_PHONE_NUMBER = "phoneNumber"
    const val FIELD_ISSUE_TYPE = "issueType"
    const val FIELD_STATUS = "status"
    const val FIELD_BANK_DETAILS = "bankDetails"
    const val FIELD_ADMIN_NOTES = "adminNotes"
    const val FIELD_REJECTION_REASON = "rejectionReason"
    const val FIELD_RECEIPT_URL = "receiptImageUrl"
    const val FIELD_RECEIPT_STORAGE_PATH = "receiptStoragePath"
    const val FIELD_RECEIPT_SHA256 = "receiptSha256"
    const val FIELD_RECEIPT_FILE_TYPE = "receiptFileType"
    const val FIELD_RECEIPT_FILE_NAME = "receiptFileName"
    const val FIELD_TIMER_START_TIME = "timerStartTime"
    const val FIELD_TIMER_DURATION_MS = "timerDurationMs"
    const val FIELD_TIMER_END_TIME = "timerEndTime"
    const val FIELD_TIMER_TOTAL_SECONDS = "timerTotalSeconds"
    const val FIELD_CREATED_AT = "createdAt"
    const val FIELD_UPDATED_AT = "updatedAt"
    const val FIELD_COMPLETED_AT = "completedAt"
    const val FIELD_AUDIT_LOGS = "auditLogs"
    const val FIELD_OCR_AMOUNT = "ocrSuggestedAmount"
    const val FIELD_OCR_REF = "ocrSuggestedRefNumber"
    const val FIELD_IS_DUPLICATE_RECEIPT = "isDuplicateReceipt"
    const val FIELD_CHAT_MESSAGES = "chatMessages"

    // حقول خدمة تفعيل التطبيق عن بُعد وملف التفعيل الذكي ZIP
    const val FIELD_ACTIVATION_NUMBER_STATE = "activationNumberState"
    const val FIELD_TARGET_APP_NAME = "targetAppName"
    const val FIELD_TARGET_APP_PACKAGE = "targetAppPackage"
    const val FIELD_TARGET_APP_INSTALLED = "targetAppInstalled"
    const val FIELD_ACTIVATION_ZIP_URL = "activationZipUrl"
    const val FIELD_RESTORE_COMPLETED = "restoreCompleted"

    // حزمة متجر Abdullah الرسمية
    const val ABDULLAH_STORE_PACKAGE = "com.fix.engine.abdullah"

    // مفاتيح Remote Config
    const val RC_ABDULLAH_STORE_APK_URL = "abdullah_store_apk_url"
    const val RC_BANK_NAME = "deposit_bank_name"
    const val RC_ACCOUNT_NAME = "deposit_account_name"
    const val RC_ACCOUNT_NUMBER = "deposit_account_number"
    const val RC_DEFAULT_TIMER_MINUTES = "default_timer_minutes"
    const val RC_SUPPORT_WHATSAPP = "support_whatsapp_number"
}
