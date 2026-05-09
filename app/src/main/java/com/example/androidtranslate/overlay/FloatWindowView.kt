package com.example.androidtranslate.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.WindowManager
import android.view.GestureDetector
import android.view.View

@SuppressLint("ViewConstructor", "ClickableViewAccessibility")
class FloatWindowView(context: Context) : View(context) {

    companion object {
        var translationCallback: ((String) -> Unit)? = null
        private var instance: FloatWindowView? = null
        fun getInstance(): FloatWindowView? = instance
        fun clearInstance() { instance = null }
    }

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC1976D2")
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 40f
        textAlign = Paint.Align.CENTER
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1976D2")
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val circleRadius = 30f
    private val text = "译"

    private var floatX = 300f
    private var floatY = 500f
    private var lastX = 0f
    private var lastY = 0f
    private var isDragging = false
    private var hasMoved = false

    private var params: WindowManager.LayoutParams? = null
    private var gestureDetector: GestureDetector? = null

    fun setGestureDetector(detector: GestureDetector) {
        gestureDetector = detector
    }

    init {
        instance = this
        isClickable = true
        isFocusable = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = ((circleRadius + 16) * 2).toInt()
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        canvas.drawCircle(cx, cy, circleRadius, circlePaint)
        canvas.drawCircle(cx, cy, circleRadius, borderPaint)

        val fm = textPaint.fontMetrics
        val ty = cy - (fm.ascent + fm.descent) / 2
        canvas.drawText(text, cx, ty, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        gestureDetector?.onTouchEvent(event)
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.rawX
                lastY = event.rawY
                isDragging = false
                hasMoved = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - lastX
                val dy = event.rawY - lastY
                if (!hasMoved && (Math.abs(dx) > 10 || Math.abs(dy) > 10)) {
                    hasMoved = true
                }
                if (hasMoved) {
                    isDragging = true
                    floatX += dx
                    floatY += dy
                    lastX = event.rawX
                    lastY = event.rawY
                    updatePosition()
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!hasMoved) {
                    performClick()
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    fun setWindowParams(p: WindowManager.LayoutParams) {
        params = p
    }

    private fun updatePosition() {
        params?.let {
            it.x = floatX.toInt()
            it.y = floatY.toInt()
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm.updateViewLayout(this, it)
        }
    }

    fun triggerWordSelection() {
        val text = TranslationAccessibilityService.instance?.getCurrentScreenText() ?: "未获取到文本"
        translationCallback?.invoke(text)
    }
}