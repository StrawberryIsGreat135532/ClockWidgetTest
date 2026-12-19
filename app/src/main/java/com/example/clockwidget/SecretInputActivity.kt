package com.example.clockwidget

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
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
        input.requestFocus()

        timeoutHandler.postDelayed(timeoutRunnable, 5000L)

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                val current = s?.toString().orEmpty()
                timeoutHandler.removeCallbacks(timeoutRunnable)
                timeoutHandler.postDelayed(timeoutRunnable, 5000L)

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
            if (input.hasWindowFocus()) showKeyboard(input)
        }
    }

    private fun showKeyboard(target: EditText) {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(target, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun onCodeMatched(context: Context) {
        // Safe test target inside this user; swap to a specific package launch intent if desired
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
