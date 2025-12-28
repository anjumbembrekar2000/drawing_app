package com.example.drawingapp



import android.content.Context

import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

// Sticker data class for draggable stickers
data class Sticker(
    val text: String,
    var x: Float,
    var y: Float
)

class DrawingView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    // Brush drawing
    private var path = Path()
    private var paintBrush = Paint().apply {
        color = Color.BLACK
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 8f
    }

    // Paths drawn
    private val paths = mutableListOf<Pair<Path, Paint>>()

    // Stickers
    private val stickers = mutableListOf<Sticker>()
    private val stickerPaint = Paint().apply {
        color = Color.BLACK
        textSize = 100f
        isAntiAlias = true
    }

    // Sticker dragging
    private var selectedSticker: Sticker? = null
    private var offsetX = 0f
    private var offsetY = 0f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw all paths
        for ((p, paint) in paths) {
            canvas.drawPath(p, paint)
        }

        // Draw current path
        canvas.drawPath(path, paintBrush)

        // Draw stickers
        for (sticker in stickers) {
            canvas.drawText(sticker.text, sticker.x, sticker.y, stickerPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                // Check if a sticker is touched
                selectedSticker = stickers.findLast { sticker ->
                    val bounds = Rect()
                    stickerPaint.getTextBounds(sticker.text, 0, sticker.text.length, bounds)
                    x >= sticker.x && x <= sticker.x + bounds.width() &&
                            y <= sticker.y && y >= sticker.y - bounds.height()
                }

                selectedSticker?.let {
                    offsetX = x - it.x
                    offsetY = y - it.y
                } ?: path.moveTo(x, y)
            }

            MotionEvent.ACTION_MOVE -> {
                selectedSticker?.let {
                    it.x = x - offsetX
                    it.y = y - offsetY
                } ?: path.lineTo(x, y)
            }

            MotionEvent.ACTION_UP -> {
                selectedSticker = null
                if (!path.isEmpty) {
                    val newPaint = Paint(paintBrush)
                    paths.add(Pair(Path(path), newPaint))
                    path.reset()
                }
            }
        }

        invalidate()
        return true
    }

    // ================== Public Functions ==================

    fun changeColor(color: Int) {
        paintBrush.color = color
    }

    fun changeBrushSize(size: Float) {
        paintBrush.strokeWidth = size
    }

    fun clearCanvas() {
        paths.clear()
        path.reset()
        stickers.clear()
        background = null
        invalidate()
    }

    fun setBackgroundBitmap(bitmap: Bitmap) {
        background = BitmapDrawable(resources, bitmap)
    }

    fun removeBackgroundImage() {
        background = null
        invalidate()
    }

    fun addSticker(sticker: String) {
        val x = width / 2f
        val y = height / 2f
        stickers.add(Sticker(sticker, x, y))
        invalidate()
    }
}

