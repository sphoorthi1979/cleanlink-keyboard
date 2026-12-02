package com.cleanlink.keyboard

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private val bgColor = Color.parseColor("#161B22")
    private val cardColor = Color.parseColor("#212832")
    private val greenColor = Color.parseColor("#86EFAC")
    private val greyColor = Color.parseColor("#9CA3AF")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supportActionBar?.hide()

        WindowCompat.setDecorFitsSystemWindows(window, false)

        WindowCompat.getInsetsController(
            window, window.decorView
        ).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        val scroll = ScrollView(this).apply {
            setBackgroundColor(bgColor)
            isFillViewport = true
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
            isFocusableInTouchMode = true
        }

        scroll.addView(layout)

        ViewCompat.setOnApplyWindowInsetsListener(scroll) { v, insets ->
            val space = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.ime()
            )

            v.setPadding(
                space.left,
                space.top,
                space.right,
                space.bottom
            )

            insets
        }

        // App logo
        val logo = label("✓", 36f, greenColor).apply {
            gravity = Gravity.CENTER
            background = rounded("#1B4332", 20)
        }

        layout.addView(
            logo,
            LinearLayout.LayoutParams(dp(72), dp(72)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
        )

        // App title
        layout.addView(
            label("CleanLink", 32f, Color.WHITE).apply {
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
            }
        )

        layout.addView(
            label("Clean links. Share privately.", 15f, greyColor).apply {
                gravity = Gravity.CENTER
            }
        )

        space(layout, 28)

        // Keyboard setup section
        val setupCard = createCard()

        setupCard.addView(
            label("Keyboard setup", 20f, Color.WHITE)
        )

        space(setupCard, 8)

        setupCard.addView(
            label(
                "Enable and select CleanLink Keyboard to get started.",
                14f,
                greyColor
            )
        )

        space(setupCard, 16)

        setupCard.addView(
            createButton("1. Enable keyboard", true) {
                startActivity(
                    Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                )
            }
        )

        space(setupCard, 10)

        setupCard.addView(
            createButton("2. Select keyboard", false) {

                val manager = getSystemService(
                    INPUT_METHOD_SERVICE
                ) as InputMethodManager

                manager.showInputMethodPicker()
            }
        )

        layout.addView(setupCard)

        space(layout, 16)

        // Keyboard testing section
        val testCard = createCard()

        testCard.addView(
            label("Test your keyboard", 20f, Color.WHITE)
        )

        space(testCard, 12)

        val testInput = EditText(this).apply {

            hint = "Type or paste a link here..."

            setHintTextColor(greyColor)
            setTextColor(Color.WHITE)

            textSize = 16f

            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE

            minLines = 3

            isSaveEnabled = false

            background = rounded("#161B22", 12)

            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        testCard.addView(testInput)

        space(testCard, 12)

        testCard.addView(
            createButton("Insert sample tracking link", false) {

                testInput.setText(
                    "https://example.com/product?id=42&utm_source=facebook&fbclid=abc123"
                )

                testInput.requestFocus()
                testInput.setSelection(testInput.text.length)
            }
        )

        layout.addView(testCard)

        space(layout, 16)

        // Privacy section
        val privacyCard = createCard()

        privacyCard.addView(
            label("Privacy first", 20f, greenColor)
        )

        space(privacyCard, 12)

        privacyCard.addView(
            label("✓  Offline URL processing", 16f, Color.WHITE)
        )

        space(privacyCard, 10)

        privacyCard.addView(
            label("✓  No analytics", 16f, Color.WHITE)
        )

        space(privacyCard, 10)

        privacyCard.addView(
            label("✓  No text history", 16f, Color.WHITE)
        )

        space(privacyCard, 10)

        privacyCard.addView(
            label("✓  Open-source project", 16f, Color.WHITE)
        )

        layout.addView(privacyCard)

        space(layout, 24)

        // Footer
        layout.addView(
            label(
                "CleanLink Keyboard · v0.2.0",
                13f,
                greyColor
            ).apply {
                gravity = Gravity.CENTER
            }
        )

        setContentView(scroll)
        layout.requestFocus()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun rounded(
        color: String,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            cornerRadius = dp(radius).toFloat()
            setColor(Color.parseColor(color))
        }
    }

    private fun label(
        value: String,
        size: Float,
        color: Int
    ): TextView {

        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
        }
    }

    private fun createCard(): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded("#212832", 18)
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
    }

    private fun createButton(
        title: String,
        primary: Boolean,
        action: () -> Unit
    ): Button {

        return Button(this).apply {

            text = title
            textSize = 14f
            isAllCaps = false

            setTextColor(
                if (primary) bgColor else greenColor
            )

            backgroundTintList = null

            background = rounded(
                if (primary) "#86EFAC" else "#1B4332",
                12
            )

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            )

            setOnClickListener {
                action()
            }
        }
    }

    private fun space(
        layout: LinearLayout,
        height: Int
    ) {
        layout.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }
}