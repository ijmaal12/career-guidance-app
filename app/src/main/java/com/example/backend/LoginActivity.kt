package com.example.backend

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        val login_name = findViewById<EditText>(R.id.etUsername)
        val login_password = findViewById<EditText>(R.id.etPassword)

        val signInBtn = findViewById<Button>(R.id.btnSignIn)

        // Extract data from SignupActivity
        val registeredName = intent.getStringExtra("Name")
        val registeredPassword = intent.getStringExtra("password")

        signInBtn.setOnClickListener {

           val fullName = "$registeredName"

            if (login_name.text.toString() == fullName &&
                login_password.text.toString() == registeredPassword) {

                Toast.makeText(this, "Login Successful!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Incorrect name or password", Toast.LENGTH_LONG).show()
            }
        }
    }
}
