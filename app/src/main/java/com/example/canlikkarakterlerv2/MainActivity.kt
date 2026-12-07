
package com.example.canlikkarakterlerv2

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private var selectedImage: Uri? = null
    private lateinit var imagePreview: ImageView
    private lateinit var statusText: TextView

    private val imagePicker =
        registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                val savedUri = CharacterRepository.saveImage(this, uri)

                if (savedUri != null) {
                    selectedImage = savedUri
                    imagePreview.setImageURI(savedUri)
                    statusText.text = "Karakter görseli kaydedildi"
                } else {
                    statusText.text = "Görsel kaydedilemedi"
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(12, 12, 28)
        window.navigationBarColor = Color.rgb(12, 12, 28)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 22)
            setBackgroundColor(Color.rgb(12, 12, 28))
        }

        val title = TextView(this).apply {
            text = "CANLI KARAKTERLER"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "V2  •  Kişisel ekran karakteri"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 6, 0, 24)
        }
        root.addView(subtitle)

        val previewCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(16, 18, 16, 18)
            setBackgroundColor(Color.rgb(29, 27, 55))
        }

        imagePreview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Karakter önizlemesi"
        }

        previewCard.addView(
            imagePreview,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                170
            )
        )

        val previewLabel = TextView(this).apply {
            text = "KARAKTER ÖNİZLEMESİ"
            textSize = 12f
            setTextColor(Color.rgb(190, 180, 255))
            setPadding(0, 12, 0, 0)
        }

        previewCard.addView(previewLabel)
        root.addView(previewCard)

        selectedImage = CharacterRepository.getImage(this)
        selectedImage?.let {
            imagePreview.setImageURI(it)
        }

        val chooseButton = makeButton("Görsel / GIF seç")
        chooseButton.setOnClickListener {
            imagePicker.launch("*/*")
        }
        root.addView(chooseButton)

        statusText = TextView(this).apply {
            text = if (selectedImage != null) {
                "Kayıtlı karakter hazır"
            } else {
                "Henüz karakter seçilmedi"
            }
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(2, 12, 2, 12)
        }
        root.addView(statusText)

        val permissionButton =
            makeButton("Ekran üzerinde gösterim izni")

        permissionButton.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val permissionIntent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(permissionIntent)
            } else {
                Toast.makeText(
                    this,
                    "İzin zaten verilmiş",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        root.addView(permissionButton)

        val settingsButton = makeButton("Karakter ve pil ayarları")
        settingsButton.setOnClickListener {
            startActivity(
                Intent(this, CharacterSettingsActivity::class.java)
            )
        }
        root.addView(settingsButton)

        val startButton = makeButton("Karakteri ekranda göster")
        startButton.setOnClickListener {
            val image = selectedImage ?: CharacterRepository.getImage(this)

            if (image == null) {
                Toast.makeText(
                    this,
                    "Önce bir görsel seç",
                    Toast.LENGTH_SHORT
                ).show()
            } else if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(
                    this,
                    "Önce ekran üstü iznini ver",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val serviceIntent =
                    Intent(this, OverlayService::class.java).apply {
                        data = image
                    }

                startService(serviceIntent)

                Toast.makeText(
                    this,
                    "Karakter başlatıldı",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        root.addView(startButton)

        val stopButton = makeButton("Karakteri durdur")
        stopButton.setOnClickListener {
            val stopIntent =
                Intent(this, OverlayService::class.java).apply {
                    action = OverlayService.ACTION_STOP
                }

            startService(stopIntent)

            Toast.makeText(
                this,
                "Karakter durdurma komutu gönderildi",
                Toast.LENGTH_SHORT
            ).show()
        }
        root.addView(stopButton)

        val note = TextView(this).apply {
            text = "Karakter alanı: ekranın üst bölümünde, pil göstergesi yakını."
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(2, 20, 2, 0)
        }
        root.addView(note)

        setContentView(
            ScrollView(this).apply {
                addView(root)
            }
        )
    }

    private fun makeButton(label: String): Button {
        return Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(91, 65, 190))

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 12, 0, 0)
            }
        }
    }
}
