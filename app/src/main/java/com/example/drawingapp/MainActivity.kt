package com.example.drawingapp

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var drawingView: DrawingView

    // Gallery Picker Launcher
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val imageUri: Uri? = result.data!!.data
                val inputStream = contentResolver.openInputStream(imageUri!!)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                drawingView.setBackgroundBitmap(bitmap)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fullscreen immersive
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)

        setContentView(R.layout.activity_main)

        // Find views
        drawingView = findViewById(R.id.drawing_view)
        val btnClear = findViewById<ImageButton>(R.id.btn_clear)
        val btnBrush = findViewById<ImageButton>(R.id.btn_brush)
        val btnColor = findViewById<ImageButton>(R.id.btn_color)
        val btnGallery = findViewById<ImageButton>(R.id.btn_gallery)
        val btnSticker = findViewById<ImageButton>(R.id.btn_sticker)

        // ======== Eraser / Clear ========
        btnClear.setOnClickListener {
            drawingView.clearCanvas()
        }

        // ======== Brush Selection ========
        btnBrush.setOnClickListener {
            val brushDialog = AlertDialog.Builder(this).create()
            val layout = LinearLayout(this)
            layout.orientation = LinearLayout.HORIZONTAL
            layout.setPadding(30, 30, 30, 30)

            val sizes = arrayOf(5f, 15f, 30f)
            val names = arrayOf("Small", "Medium", "Bold")

            for (i in sizes.indices) {
                val btn = Button(this)
                btn.text = names[i]
                btn.setOnClickListener {
                    drawingView.changeBrushSize(sizes[i])
                    brushDialog.dismiss()
                }
                layout.addView(btn)
            }

            brushDialog.setView(layout)
            brushDialog.show()
        }

        // ======== Color Picker ========
        btnColor.setOnClickListener {
            val colorDialog = AlertDialog.Builder(this).create()
            val layout = LinearLayout(this)
            layout.orientation = LinearLayout.HORIZONTAL
            layout.setPadding(30, 30, 30, 30)

            val colors = arrayOf(
                Color.BLACK, Color.RED, Color.BLUE, Color.GREEN,
                Color.YELLOW, Color.MAGENTA, Color.parseColor("#FFA500")
            )

            for (color in colors) {
                val colorView = View(this)
                val params = LinearLayout.LayoutParams(100, 100)
                params.setMargins(10, 0, 10, 0)
                colorView.layoutParams = params
                colorView.setBackgroundColor(color)
                colorView.setOnClickListener {
                    drawingView.changeColor(color)
                    colorDialog.dismiss()
                }
                layout.addView(colorView)
            }

            colorDialog.setView(layout)
            colorDialog.show()
        }

        // ======== Gallery ========
        btnGallery.setOnClickListener {
            val options = arrayOf("Pick Image", "Remove Image")
            AlertDialog.Builder(this)
                .setTitle("Background Image")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                            pickImageLauncher.launch(intent)
                        }
                        1 -> drawingView.removeBackgroundImage()
                    }
                }.show()
        }

        // ======== Sticker / Emoji ========
        btnSticker.setOnClickListener {
            val stickers = arrayOf("😀", "❤️", "🔥", "👍")
            AlertDialog.Builder(this)
                .setTitle("Choose Sticker")
                .setItems(stickers) { _, which ->
                    drawingView.addSticker(stickers[which])
                }.show()
        }
    }
}
