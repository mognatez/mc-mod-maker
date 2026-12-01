package com.mognatez.mcmodmaker

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import com.mognatez.mcmodmaker.generator.AddonGenerator
import com.mognatez.mcmodmaker.model.ModSpec
import com.mognatez.mcmodmaker.model.ModType
import java.io.File

class MainActivity : android.app.Activity() {

    private val colors = intArrayOf(
        0xFFE53935.toInt(), 0xFFFB8C00.toInt(), 0xFFFDD835.toInt(), 0xFF43A047.toInt(),
        0xFF1E88E5.toInt(), 0xFF8E24AA.toInt(), 0xFF00ACC1.toInt(), 0xFF6D4C41.toInt()
    )
    private val defaultNames = mapOf(
        ModType.WEAPON to "Spada Leggendaria",
        ModType.BLOCK to "Blocco Magico",
        ModType.MOB to "Mob Fantasma",
        ModType.FOOD to "Mela Magica"
    )

    private lateinit var spType: Spinner
    private lateinit var etName: EditText
    private lateinit var etDescription: EditText
    private lateinit var lblPower: TextView
    private lateinit var etPower: EditText
    private lateinit var cbHostile: CheckBox
    private lateinit var rowColors: LinearLayout
    private lateinit var btnGenerate: Button
    private lateinit var btnShare: Button
    private lateinit var btnOpen: Button
    private lateinit var tvResult: TextView

    private var selectedColorIndex = 0
    private var lastAddon: File? = null
    private val swatches = mutableListOf<View>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        spType = findViewById(R.id.spType)
        etName = findViewById(R.id.etName)
        etDescription = findViewById(R.id.etDescription)
        lblPower = findViewById(R.id.lblPower)
        etPower = findViewById(R.id.etPower)
        cbHostile = findViewById(R.id.cbHostile)
        rowColors = findViewById(R.id.rowColors)
        btnGenerate = findViewById(R.id.btnGenerate)
        btnShare = findViewById(R.id.btnShare)
        btnOpen = findViewById(R.id.btnOpen)
        tvResult = findViewById(R.id.tvResult)

        setupSpinner()
        setupColorSwatches()

        btnGenerate.setOnClickListener { generate() }
        btnShare.setOnClickListener { shareLastAddon() }
        btnOpen.setOnClickListener { openLastAddon() }
        btnShare.isEnabled = false
        btnOpen.isEnabled = false
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ModType.values().map { it.displayName }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spType.adapter = adapter
        spType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                onTypeChanged(ModType.values()[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun onTypeChanged(type: ModType) {
        lblPower.text = when (type) {
            ModType.WEAPON -> "Danno (1-50)"
            ModType.BLOCK -> "Durezza in secondi (1-10)"
            ModType.MOB -> "Salute (1-100)"
            ModType.FOOD -> "Nutrimento (1-20)"
        }
        etPower.setText(type.defaultPower.toString())
        etName.hint = "Es. ${defaultNames[type]}"
        cbHostile.visibility = if (type == ModType.MOB) View.VISIBLE else View.GONE
    }

    private fun setupColorSwatches() {
        colors.forEachIndexed { index, color ->
            val view = View(this)
            view.background = swatchDrawable(color, index == selectedColorIndex)
            view.setOnClickListener {
                selectedColorIndex = index
                refreshSwatches()
            }
            val params = LinearLayout.LayoutParams(0, dp(34), 1f)
            params.setMargins(dp(3), 0, dp(3), 0)
            view.layoutParams = params
            rowColors.addView(view)
            swatches.add(view)
        }
    }

    private fun refreshSwatches() {
        colors.forEachIndexed { index, color ->
            swatches[index].background = swatchDrawable(color, index == selectedColorIndex)
        }
    }

    private fun swatchDrawable(color: Int, selected: Boolean): GradientDrawable {
        val drawable = GradientDrawable()
        drawable.shape = GradientDrawable.RECTANGLE
        drawable.cornerRadius = dp(17).toFloat()
        drawable.setColor(color)
        if (selected) {
            drawable.setStroke(dp(3), Color.WHITE)
        } else {
            drawable.setStroke(dp(1), 0x33000000)
        }
        return drawable
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun currentSpec(): ModSpec? {
        val type = ModType.values()[spType.selectedItemPosition]
        val rawName = etName.text.toString().trim()
        val name = rawName.ifBlank { defaultNames[type] ?: "Mod Personale" }
        val power = etPower.text.toString().toIntOrNull()?.coerceIn(1, 100)
            ?: type.defaultPower
        return ModSpec(
            type = type,
            name = name,
            description = etDescription.text.toString().trim(),
            power = power,
            hostile = cbHostile.isChecked,
            colorRgb = colors[selectedColorIndex] and 0xFFFFFF
        )
    }

    private fun generate() {
        val spec = currentSpec() ?: return
        btnGenerate.isEnabled = false
        tvResult.setTextColor(0xFF555555.toInt())
        tvResult.text = "Generazione in corso…"
        Thread {
            try {
                val addon = AddonGenerator.generate(this, spec)
                lastAddon = addon.file
                runOnUiThread {
                    btnGenerate.isEnabled = true
                    btnShare.isEnabled = true
                    btnOpen.isEnabled = true
                    tvResult.setTextColor(0xFF2E7D32.toInt())
                    val kb = addon.file.length() / 1024
                    tvResult.text = "✅ ${addon.file.name} creato ($kb KB)\n" +
                        addon.summary.joinToString("\n") { "• $it" } +
                        "\n\nPremi \"Apri in Minecraft\" per importarlo."
                }
            } catch (e: Exception) {
                runOnUiThread {
                    btnGenerate.isEnabled = true
                    tvResult.setTextColor(0xFFC62828.toInt())
                    tvResult.text = "Errore: ${e.message}"
                }
            }
        }.start()
    }

    private fun contentUri(file: File) = FileProvider.getUriForFile(
        this,
        "com.mognatez.mcmodmaker.fileprovider",
        file
    )

    private fun shareLastAddon() {
        val file = lastAddon ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, contentUri(file))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Condividi add-on"))
    }

    private fun openLastAddon() {
        val file = lastAddon ?: return
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri(file), "application/octet-stream")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Nessuna app (Minecraft) può aprire questo file", Toast.LENGTH_LONG).show()
        }
    }
}
