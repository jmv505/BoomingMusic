package com.mardous.booming.ui.screen.settings

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.graphics.ColorUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.slider.LabelFormatter
import com.google.android.material.slider.Slider
import com.mardous.booming.R
import com.mardous.booming.util.parseAccentHex

object AccentColorDialog {

    private val presets = intArrayOf(
        0xFFF44336.toInt(), 0xFFE91E63.toInt(), 0xFFFF4081.toInt(), 0xFF9C27B0.toInt(), 0xFF673AB7.toInt(),
        0xFF3F51B5.toInt(), 0xFF2196F3.toInt(), 0xFF03A9F4.toInt(), 0xFF00BCD4.toInt(), 0xFF009688.toInt(),
        0xFF4CAF50.toInt(), 0xFF8BC34A.toInt(), 0xFFCDDC39.toInt(), 0xFFFFEB3B.toInt(), 0xFFFFC107.toInt(),
        0xFFFF9800.toInt(), 0xFFFF5722.toInt(), 0xFF795548.toInt(), 0xFF9E9E9E.toInt(), 0xFF607D8B.toInt()
    )

    private val fallbackColor = 0xFF6750A4.toInt()

    private enum class Source { PRESET, SLIDER, HEX }

    private fun toHex(color: Int) = "#%06X".format(color and 0xFFFFFF)

    fun show(context: Context, current: String, onSelected: (String) -> Unit) {
        val density = context.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val match = LinearLayout.LayoutParams.MATCH_PARENT
        val wrap = LinearLayout.LayoutParams.WRAP_CONTENT

        val initial = parseAccentHex(current)
        var color = initial ?: fallbackColor
        var chosen = initial != null
        var hexOk = true
        var updating = false
        var dialog: AlertDialog? = null

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), 0)
        }
        val ringColor = MaterialColors.getColor(
            root, com.google.android.material.R.attr.colorOnSurface, Color.WHITE
        )
        val neutralBg = MaterialColors.getColor(
            root, com.google.android.material.R.attr.colorSurfaceVariant, 0xFF444444.toInt()
        )
        val neutralFg = MaterialColors.getColor(
            root, com.google.android.material.R.attr.colorOnSurfaceVariant, Color.WHITE
        )

        // ---- Preview banner (always visible) ----
        val previewText = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val preview = FrameLayout(context).apply {
            addView(previewText, FrameLayout.LayoutParams(match, match, Gravity.CENTER))
        }
        root.addView(preview, LinearLayout.LayoutParams(match, dp(72)).apply { bottomMargin = dp(16) })

        // ---- Presets | Custom switch ----
        val toggle = MaterialButtonToggleGroup(context).apply {
            isSingleSelection = true
            isSelectionRequired = true
        }
        fun tab(label: Int) = MaterialButton(
            context, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            id = View.generateViewId()
            setText(label)
        }
        val presetsTab = tab(R.string.accent_color_presets_tab)
        val customTab = tab(R.string.accent_color_custom_tab)
        toggle.addView(presetsTab, LinearLayout.LayoutParams(0, wrap, 1f))
        toggle.addView(customTab, LinearLayout.LayoutParams(0, wrap, 1f))
        root.addView(toggle, LinearLayout.LayoutParams(match, wrap).apply { bottomMargin = dp(12) })

        // ---- Presets page ----
        val swatches = mutableListOf<Pair<View, Int>>()
        val presetsPage = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val grid = GridLayout(context).apply { columnCount = 5 }
        presetsPage.addView(grid, LinearLayout.LayoutParams(wrap, wrap).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        })

        // ---- Custom page ----
        val customPage = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
        val valueTexts = mutableListOf<TextView>()
        fun channelSlider(label: String, channelColor: Int): Slider {
            val labelView = TextView(context).apply {
                text = label
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            }
            val slider = Slider(context).apply {
                valueFrom = 0f
                valueTo = 255f
                stepSize = 1f
                labelBehavior = LabelFormatter.LABEL_GONE
                thumbTintList = ColorStateList.valueOf(channelColor)
                trackActiveTintList = ColorStateList.valueOf(channelColor)
                trackInactiveTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(channelColor, 70))
                haloTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(channelColor, 60))
            }
            val valueView = TextView(context).apply {
                gravity = Gravity.END
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            }
            valueTexts += valueView
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            row.addView(labelView, LinearLayout.LayoutParams(dp(20), wrap))
            row.addView(slider, LinearLayout.LayoutParams(0, wrap, 1f))
            row.addView(valueView, LinearLayout.LayoutParams(dp(36), wrap))
            customPage.addView(row)
            return slider
        }
        val redSlider = channelSlider("R", 0xFFEF5350.toInt())
        val greenSlider = channelSlider("G", 0xFF66BB6A.toInt())
        val blueSlider = channelSlider("B", 0xFF42A5F5.toInt())

        val hexField = EditText(context).apply {
            hint = context.getString(R.string.accent_color_custom_title)
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or
                    InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            filters = arrayOf(InputFilter.LengthFilter(7))
            maxLines = 1
        }
        customPage.addView(hexField, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(8) })

        root.addView(presetsPage)
        root.addView(customPage)

        // ---- Shared logic ----
        fun circle(c: Int, isSelected: Boolean) = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(c)
            setStroke(dp(3), if (isSelected) ringColor else Color.TRANSPARENT)
        }

        fun refresh() {
            val bg = if (chosen) color else neutralBg
            val fg = when {
                !chosen -> neutralFg
                ColorUtils.calculateLuminance(color) > 0.5 -> Color.BLACK
                else -> Color.WHITE
            }
            preview.background = GradientDrawable().apply {
                cornerRadius = dp(20).toFloat()
                setColor(bg)
            }
            previewText.setTextColor(fg)
            previewText.text = if (chosen) toHex(color) else context.getString(R.string.accent_color_default)
            swatches.forEach { (view, c) -> view.background = circle(c, chosen && c == color) }
            valueTexts[0].text = Color.red(color).toString()
            valueTexts[1].text = Color.green(color).toString()
            valueTexts[2].text = Color.blue(color).toString()
            dialog?.getButton(AlertDialog.BUTTON_POSITIVE)?.isEnabled = chosen && hexOk
        }

        fun setSliders() {
            redSlider.value = Color.red(color).toFloat()
            greenSlider.value = Color.green(color).toFloat()
            blueSlider.value = Color.blue(color).toFloat()
        }

        fun pick(newColor: Int, from: Source) {
            color = newColor
            chosen = true
            hexOk = true
            updating = true
            if (from != Source.SLIDER) setSliders()
            if (from != Source.HEX) hexField.setText(toHex(color))
            hexField.error = null
            updating = false
            refresh()
        }

        presets.forEach { presetColor ->
            val swatch = View(context)
            swatch.layoutParams = GridLayout.LayoutParams().apply {
                width = dp(40)
                height = dp(40)
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }
            swatch.setOnClickListener { pick(presetColor, Source.PRESET) }
            swatches += swatch to presetColor
            grid.addView(swatch)
        }

        val sliderListener = Slider.OnChangeListener { _, _, fromUser ->
            if (fromUser && !updating) {
                pick(
                    Color.rgb(redSlider.value.toInt(), greenSlider.value.toInt(), blueSlider.value.toInt()),
                    Source.SLIDER
                )
            }
        }
        redSlider.addOnChangeListener(sliderListener)
        greenSlider.addOnChangeListener(sliderListener)
        blueSlider.addOnChangeListener(sliderListener)

        hexField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (updating) return
                val parsed = parseAccentHex(s?.toString())
                if (parsed != null) {
                    pick(parsed, Source.HEX)
                } else {
                    val length = s?.length ?: 0
                    hexOk = length == 0
                    hexField.error = if (length >= 7) context.getString(R.string.accent_color_invalid_hex) else null
                    refresh()
                }
            }
        })

        fun showPage(custom: Boolean) {
            presetsPage.visibility = if (custom) View.GONE else View.VISIBLE
            customPage.visibility = if (custom) View.VISIBLE else View.GONE
        }
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) showPage(checkedId == customTab.id)
        }

        // ---- Initial state ----
        updating = true
        setSliders()
        hexField.setText(if (chosen) toHex(color) else "")
        updating = false
        val startOnCustom = chosen && color !in presets
        toggle.check(if (startOnCustom) customTab.id else presetsTab.id)
        showPage(startOnCustom)

        // ---- Dialog ----
        val scroll = ScrollView(context).apply { addView(root) }
        val built = MaterialAlertDialogBuilder(context)
            .setTitle(R.string.accent_color_title)
            .setView(scroll)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                if (chosen && hexOk) onSelected(toHex(color))
            }
            .setNegativeButton(android.R.string.cancel, null)
            .setNeutralButton(R.string.accent_color_default) { _, _ -> onSelected("default") }
            .create()
        dialog = built
        built.setOnShowListener { refresh() }
        built.show()
    }
}