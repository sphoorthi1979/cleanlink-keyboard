package com.cleanlink.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.InputType
class CleanKeyboardService : InputMethodService() {

    private lateinit var root: LinearLayout
    private lateinit var suggestionBar: Button
    private var current: LinkSuggestion? = null
    private var absStart = 0
    private var absEnd = 0
    private val handler = Handler(Looper.getMainLooper())
    private val refresh = Runnable { updateSuggestion() }

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#161B22"))
            setPadding(
                8,
                12,
                8,
                (48 * resources.displayMetrics.density).toInt()
            )
        }

        suggestionBar = Button(this).apply {
            isAllCaps = false
            maxLines = 3
            textSize = 14f

            setTextColor(Color.parseColor("#86EFAC"))

            backgroundTintList = null

            background = GradientDrawable().apply {
                cornerRadius = 16f * resources.displayMetrics.density
                setColor(Color.parseColor("#1B4332"))
            }

            setPadding(16, 16, 16, 16)
            visibility = View.GONE

            setOnClickListener { replaceLink() }
        }
        root.addView(suggestionBar)
        buildKeys()
        return root
    }

    private fun buildKeys(
        symbols: Boolean = false,
        shift: Boolean = false
    ) {
        // Remove old keys but keep the suggestion bar
        if (root.childCount > 1) {
            root.removeViews(1, root.childCount - 1)
        }

        val rows = if (symbols) {
            listOf(
                listOf("1","2","3","4","5","6","7","8","9","0"),
                listOf("@","#","\$","%","&","-","+","(",")"),
                listOf("*","!","?","/",":",";","=","_","DEL"),
                listOf("ABC","Paste",",","SPACE",".","ENTER")
            )
        } else {
            listOf(
                listOf("q","w","e","r","t","y","u","i","o","p"),
                listOf("a","s","d","f","g","h","j","k","l"),
                listOf("SHIFT","z","x","c","v","b","n","m","DEL"),
                listOf("?123","Paste",",","SPACE",".","ENTER")
            )
        }

        for (row in rows) {

            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            for (key in row) {

                val b = Button(this).apply {

                    text = when (key) {
                        "SHIFT" -> "⇧"
                        "DEL" -> "⌫"
                        "ENTER" -> "↵"
                        "SPACE" -> "Space"
                        else -> if (shift && !symbols &&
                            key.length == 1
                        ) key.uppercase() else key
                    }

                    isAllCaps = false
                    setSingleLine(true)
                    setTextColor(Color.WHITE)
                    textSize = if (key.length > 1) 13f else 18f

                    backgroundTintList = null

                    background = GradientDrawable().apply {
                        cornerRadius =
                            12f * resources.displayMetrics.density

                        setColor(
                            Color.parseColor(
                                when {
                                    key == "ENTER" -> "#1B4332"
                                    key == "SHIFT" && shift -> "#1B4332"
                                    else -> "#303741"
                                }
                            )
                        )
                    }

                    minWidth = 0
                    minimumWidth = 0
                    setPadding(0, 0, 0, 0)

                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        (48 * resources.displayMetrics.density).toInt(),
                        if (key == "SPACE") 2.5f else 1f
                    ).apply {
                        setMargins(4, 4, 4, 4)
                    }

                    setOnClickListener {

                        when (key) {

                            "?123" -> buildKeys(symbols = true)

                            "ABC" -> buildKeys(symbols = false)

                            "SHIFT" -> buildKeys(
                                symbols = false,
                                shift = !shift
                            )

                            "DEL" -> delete()

                            "SPACE" -> type(" ")

                            "ENTER" -> type("\n")

                            "Paste" -> paste()

                            else -> {
                                type(
                                    if (shift && !symbols)
                                        key.uppercase()
                                    else key
                                )

                                if (shift && !symbols) {
                                    buildKeys(shift = false)
                                }
                            }
                        }

                        schedule()
                    }
                }

                layout.addView(b)
            }

            root.addView(layout)
        }
    }
    private fun type(t: String) { currentInputConnection?.commitText(t, 1) }
    private fun delete() { currentInputConnection?.deleteSurroundingText(1, 0) }

    private fun paste() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = cm.primaryClip?.getItemAt(0)?.text?.toString() ?: return
        currentInputConnection?.commitText(text, 1)
        schedule()
    }

    private fun schedule() {
        handler.removeCallbacks(refresh)
        handler.postDelayed(refresh, 120)
    }

    override fun onUpdateSelection(oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        schedule()
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        schedule()
    }

    private fun updateSuggestion() {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo ?: run {
            hide()
            return
        }

        val inputClass =
            info.inputType and InputType.TYPE_MASK_CLASS

        val variation =
            info.inputType and InputType.TYPE_MASK_VARIATION

        if (
            inputClass != InputType.TYPE_CLASS_TEXT ||
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
        ) {
            hide()
            return
        }
        val surr = ic.getSurroundingText(2048, 2048, 0) ?: return
        if (surr.selectionStart != surr.selectionEnd || surr.offset < 0) { hide(); return }
        val text = surr.text.toString()
        val link = LinkDetector.find(text, surr.selectionStart) ?: run { hide(); return }
        current = link
        absStart = surr.offset + link.start
        absEnd = surr.offset + link.end
        suggestionBar.text = "Replace with clean link:\n${link.cleaned}"
        suggestionBar.visibility = View.VISIBLE
    }

    private fun hide() {
        current = null
        absStart = 0
        absEnd = 0

        if (::suggestionBar.isInitialized) {
            suggestionBar.text = ""
            suggestionBar.visibility = View.GONE
        }
    }
    override fun onFinishInput() {
        handler.removeCallbacks(refresh)
        hide()
        super.onFinishInput()
    }
    private fun replaceLink() {
        val link = current ?: return
        val ic = currentInputConnection ?: return

        val oldStart = absStart
        val oldEnd = absEnd

        // Clear and check the suggestion again
        hide()
        updateSuggestion()

        if (
            current != link ||
            absStart != oldStart ||
            absEnd != oldEnd ||
            currentInputConnection !== ic
        ) {
            hide()
            schedule()
            return
        }

        ic.beginBatchEdit()

        try {
            if (
                ic.finishComposingText() &&
                ic.setSelection(oldStart, oldEnd)
            ) {
                ic.commitText(link.cleaned, 1)
            }
        } finally {
            ic.endBatchEdit()
        }

        hide()
        schedule()
    }
}