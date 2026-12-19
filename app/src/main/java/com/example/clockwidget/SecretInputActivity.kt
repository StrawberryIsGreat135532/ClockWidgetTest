package com.example.clockwidget

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.WindowInsets
import android.view.inputmethod.InputMethodManager
import android.widget.EditText

class SecretInputActivity : Activity() {

    private val secretCode = "2580" // Change to your PIN
    private val timeoutHandler = Handler(Looper.getMainLooper())
    private val timeoutRunnable = Runnable { finishSilently() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_secret_input)

        val input = findViewById<EditText>(R.id.hidden_input)
        input.isFocusable = true
        input.isFocusableInTouchMode = true
        input.requestFocus()
        input.setOnClickListener { showKeyboard(input) }

        timeoutHandler.postDelayed(timeoutRunnable, 7000L)

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                val current = s?.toString().orEmpty()
                timeoutHandler.removeCallbacks(timeoutRunnable)
                timeoutHandler.postDelayed(timeoutRunnable, 7000L)

                if (current == secretCode) {
                    input.text?.clear()
                    onCodeMatched(this@SecretInputActivity)
                    finishSilently()
                } else if (current.length >= secretCode.length) {
                    input.text?.clear()
                }
            }
        })
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) return

        val input = findViewById<EditText>(R.id.hidden_input)
        input.requestFocus()
        input.post {
            if (input.hasWindowFocus() && input.hasFocus()) showKeyboard(input)
        }
    }

    private fun showKeyboard(target: EditText) {
        target.requestFocus()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.show(WindowInsets.Type.ime())
        }
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        @Suppress("DEPRECATION")
        imm.showSoftInput(target, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun onCodeMatched(context: Context) {
        val intent = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private fun finishSilently() {
        timeoutHandler.removeCallbacks(timeoutRunnable)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }

    override fun onDestroy() {
        timeoutHandler.removeCallbacks(timeoutRunnable)
        super.onDestroy()
    }
}
