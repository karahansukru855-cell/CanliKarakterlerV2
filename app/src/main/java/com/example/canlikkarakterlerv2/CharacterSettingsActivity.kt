
package com.example.canlikkarakterlerv2

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.*

class CharacterSettingsActivity : Activity() {

    private lateinit var sizeValue: TextView
    private lateinit var xValue: TextView
    private lateinit var yValue: TextView
    private lateinit var batteryValue: TextView
    private lateinit var customValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(15, 13, 32))
        }

        fun addTitle(text: String) {
            root.addView(TextView(this).apply {
                this.text = text
                textSize = 18f
                setTextColor(Color.WHITE)
                setPadding(0, 18, 0, 8)
            })
        }

        fun addSlider(
            title: String,
            min: Int,
            max: Int,
            initial: Int,
            onChanged: (Int) -> Unit
        ): TextView {
            addTitle(title)

            val value = TextView(this).apply {
                setTextColor(Color.LTGRAY)
                textSize = 14f
            }
            root.addView(value)

            val slider = SeekBar(this).apply {
                this.max = max - min
                progress = (initial - min).coerceIn(0, max - min)
            }

            slider.setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        val current = progress + min
                        value.text = "$current"
                        onChanged(current)
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                }
            )

            root.addView(slider)
            value.text = "$initial"
            return value
        }

        addTitle("KARAKTER AYARLARI")

        sizeValue = addSlider(
            "Karakter boyutu (dp)",
            40, 220,
            OverlaySettings.getSize(this)
        ) {
            OverlaySettings.saveSize(this, it)
        }

        xValue = addSlider(
            "Yatay konum",
            0, 300,
            OverlaySettings.getX(this)
        ) {
            OverlaySettings.saveX(this, it)
        }

        yValue = addSlider(
            "Dikey konum",
            0, 300,
            OverlaySettings.getY(this)
        ) {
            OverlaySettings.saveY(this, it)
        }

        addTitle("PİL GÖSTERİMİ")

        val batteryModes = arrayOf(
            "Gerçek pil yüzdesi",
            "Özel pil yüzdesi",
            "Gerçek + özel pil"
        )

        val batterySpinner = Spinner(this)
        batterySpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            batteryModes
        )

        batterySpinner.setSelection(
            OverlaySettings.getBatteryMode(this)
        )

        batterySpinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    OverlaySettings.saveBatteryMode(this@CharacterSettingsActivity, position)
                }

                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {}
            }

        root.addView(batterySpinner)

        customValue = addSlider(
            "Özel pil yüzdesi",
            0, 100,
            OverlaySettings.getCustomBattery(this)
        ) {
            OverlaySettings.saveCustomBattery(this, it)
        }

        val info = TextView(this).apply {
            text = "Değişiklikler kaydedilir. Ekrandaki karakteri yeniden başlatarak yeni ayarları uygulayabilirsin."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 24, 0, 0)
        }
        root.addView(info)

        val backButton = Button(this).apply {
            text = "Geri dön"
            isAllCaps = false
            setOnClickListener { finish() }
        }
        root.addView(backButton)

        setContentView(
            ScrollView(this).apply {
                addView(root)
            }
        )
    }
}
