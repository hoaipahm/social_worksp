package app.hopnhat.m0lab

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.view.WindowManager
import android.widget.*
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

open class LabScreen : Activity() {
    protected lateinit var column: LinearLayout
    protected fun layout(title: Int, secure: Boolean = false) {
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = true
        if (secure) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(245, 241, 232)) }
        column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(24))
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        }
        scroll.addView(column)
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        setContentView(scroll)
        text(getString(title), 25f)
    }

    protected fun text(value: String, size: Float = 15f): TextView = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(Color.rgb(32, 43, 44))
        setPadding(0, dp(8), 0, dp(8))
        column.addView(this)
    }

    protected fun button(label: Int, action: () -> Unit): Button = Button(this).apply {
        setText(label)
        minHeight = dp(48)
        isAllCaps = false
        setOnClickListener { action() }
        column.addView(this, LinearLayout.LayoutParams(-1, -2))
    }

    protected fun field(label: Int, secret: Boolean = false): EditText {
        text(getString(label))
        return EditText(this).apply {
            hint = getString(label)
            contentDescription = getString(label)
            setSingleLine(true)
            inputType = if (secret) android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                else android.text.InputType.TYPE_CLASS_TEXT
            minHeight = dp(48)
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
            isSaveEnabled = false
            imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
            column.addView(this, LinearLayout.LayoutParams(-1, -2))
        }
    }

    protected fun message(resource: Int) { Toast.makeText(this, resource, Toast.LENGTH_LONG).show() }
    protected fun officialLink(label: Int, url: String) = button(label) {
        try { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))) }
        catch (_: RuntimeException) { message(R.string.browser_missing) }
    }
    protected fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
