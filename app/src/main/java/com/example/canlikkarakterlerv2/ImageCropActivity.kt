
package com.example.canlikkarakterlerv2

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import java.io.File

class ImageCropActivity : Activity() {

    private lateinit var imageView: ImageView
    private lateinit var sourceBitmap: Bitmap
    private lateinit var imageMatrix: Matrix

    private var zoom = 1f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sourceUri =
            intent.getParcelableExtra<Uri>("image_uri")

        if (sourceUri == null) {
            finish()
            return
        }

        sourceBitmap = contentResolver.openInputStream(sourceUri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: run {
            finish()
            return
        }

        imageMatrix = Matrix()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(0xFF100E24.toInt())
        }

        val title = TextView(this).apply {
            text = "KARAKTERİ DÜZENLE"
            textSize = 22f
            setTextColor(-1)
            gravity = Gravity.CENTER
        }
        root.addView(title)

        imageView = ImageView(this).apply {
            scaleType = ImageView.ScaleType.MATRIX
            setImageBitmap(sourceBitmap)
            setBackgroundColor(0xFF292442.toInt())
        }

        root.addView(
            imageView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                320
            ).apply {
                setMargins(0, 24, 0, 12)
            }
        )

        val zoomLabel = TextView(this).apply {
            text = "Yakınlaştırma"
            textSize = 15f
            setTextColor(-1)
        }
        root.addView(zoomLabel)

        val zoomSlider = SeekBar(this).apply {
            max = 200
            progress = 0
        }

        zoomSlider.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    bar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    zoom = 1f + progress / 100f
                    updateImage()
                }

                override fun onStartTrackingTouch(
                    bar: SeekBar?
                ) {}

                override fun onStopTrackingTouch(
                    bar: SeekBar?
                ) {}
            }
        )

        root.addView(zoomSlider)

        val saveButton = Button(this).apply {
            text = "Kırp ve kaydet"
            isAllCaps = false

            setOnClickListener {
                saveCroppedImage()
            }
        }
        root.addView(saveButton)

        val cancelButton = Button(this).apply {
            text = "Vazgeç"
            isAllCaps = false
            setOnClickListener {
                finish()
            }
        }
        root.addView(cancelButton)

        setContentView(root)

        imageView.post {
            updateImage()
        }
    }

    private fun updateImage() {
        if (imageView.width == 0 ||
            imageView.height == 0
        ) return

        val viewWidth = imageView.width.toFloat()
        val viewHeight = imageView.height.toFloat()

        val baseScale = maxOf(
            viewWidth / sourceBitmap.width,
            viewHeight / sourceBitmap.height
        )

        val scale = baseScale * zoom

        val x =
            (viewWidth - sourceBitmap.width * scale) / 2f

        val y =
            (viewHeight - sourceBitmap.height * scale) / 2f

        imageMatrix.reset()
        imageMatrix.setScale(scale, scale)
        imageMatrix.postTranslate(x, y)

        imageView.imageMatrix = imageMatrix
        imageView.invalidate()
    }

    private fun saveCroppedImage() {
        try {
            val output = Bitmap.createBitmap(
                imageView.width,
                imageView.height,
                Bitmap.Config.ARGB_8888
            )

            val canvas = android.graphics.Canvas(output)
            imageView.draw(canvas)

            val file = File(filesDir, "cropped_character.png")

            file.outputStream().use {
                output.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    it
                )
            }

            val result = Intent().apply {
                data = Uri.fromFile(file)
            }

            setResult(RESULT_OK, result)
            output.recycle()
            finish()

        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Görsel kaydedilemedi",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
