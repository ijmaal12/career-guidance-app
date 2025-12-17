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

        val loginName = findViewById<EditText>(R.id.loginNameEt)
        val loginPassword = findViewById<EditText>(R.id.loginPasswordEt)

        val loginBtn = findViewById<Button>(R.id.loginBtn)

        // Extract data from SignupActivity
        val registeredFirstName = intent.getStringExtra("firstName")
        val registeredLastName = intent.getStringExtra("lastName")
        val registeredPassword = intent.getStringExtra("password")

        loginBtn.setOnClickListener {

            val fullName = "$registeredFirstName $registeredLastName"

            if (loginName.text.toString() == fullName &&
                loginPassword.text.toString() == registeredPassword) {

                Toast.makeText(this, "Login Successful!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Incorrect name or password", Toast.LENGTH_LONG).show()
            }
        }
    }
}
