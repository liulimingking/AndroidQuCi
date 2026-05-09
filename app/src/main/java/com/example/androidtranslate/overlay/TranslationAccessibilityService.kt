package com.example.androidtranslate.overlay

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class TranslationAccessibilityService : AccessibilityService() {

    companion object {
        var instance: TranslationAccessibilityService? = null
            private set

        var translationCallback: ((String) -> Unit)? = null
    }

    private var isSelectionMode = false
    private var lastTriggerTime = 0L

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED or
                    AccessibilityEvent.TYPE_VIEW_CLICKED or
                    AccessibilityEvent.TYPE_VIEW_FOCUSED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 100
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return

        val currentTime = System.currentTimeMillis()
        if (currentTime - lastTriggerTime < 1000) return
        lastTriggerTime = currentTime

        if (isSelectionMode) {
            when (event.eventType) {
                AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED -> {
                    val selectedText = event.text?.joinToString("")
                    if (!selectedText.isNullOrEmpty()) {
                        handleSelectedText(selectedText)
                    }
                }
            }
        }
    }

    private fun handleSelectedText(text: String) {
        translationCallback?.invoke(text.trim())
    }

    override fun onInterrupt() {
        // Handle interruption
    }

    fun setSelectionMode(enabled: Boolean) {
        isSelectionMode = enabled
    }

    fun getCurrentScreenText(): String {
        val rootNode = rootInActiveWindow ?: return ""
        return extractTextRecursively(rootNode)
    }

    private fun extractTextRecursively(node: AccessibilityNodeInfo): String {
        val builder = StringBuilder()
        val text = node.text?.toString()
        if (!text.isNullOrEmpty()) {
            builder.append(text).append(" ")
        }

        @Suppress("DEPRECATION")
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            builder.append(extractTextRecursively(child))
            child.recycle()
        }
        return builder.toString()
    }
}