package com.example.smartagri2

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import java.util.Locale

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var languageSpinner: Spinner
    private lateinit var languageLabel: TextView
    private var isInitialSelection = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginButton = findViewById(R.id.loginButton)
        languageSpinner = findViewById(R.id.languageSpinner)
        languageLabel = findViewById(R.id.languageLabel)

        val slideInAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_in_right)
        emailEditText.startAnimation(slideInAnimation)
        passwordEditText.startAnimation(slideInAnimation)
        loginButton.startAnimation(slideInAnimation)

        val fadeInAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        languageLabel.startAnimation(fadeInAnimation)
        languageSpinner.startAnimation(fadeInAnimation)

        val languages = resources.getStringArray(R.array.languages)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        languageSpinner.adapter = adapter

        languageSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (isInitialSelection) {
                    isInitialSelection = false
                    return
                }
                val selectedLanguage = parent.getItemAtPosition(position).toString()
                if (selectedLanguage == "English") {
                    setLocale("en")
                } else if (selectedLanguage == "Hindi") {
                    setLocale("hi")
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Do nothing
            }
        }

        loginButton.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun setLocale(languageCode: String) {
        val currentLocale = resources.configuration.locales[0]
        if (currentLocale.language == languageCode) {
            return
        }
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
        recreate()
    }
}