package com.example.backend

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class SignupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)

        val firstName = findViewById<EditText>(R.id.firstNameEt)
        val lastName = findViewById<EditText>(R.id.lastNameEt)
        val email = findViewById<EditText>(R.id.emailEt)
        val password = findViewById<EditText>(R.id.passwordEt)

        val signupBtn = findViewById<Button>(R.id.signupBtn)

        signupBtn.setOnClickListener {+

            // Validation
            if (firstName.text.isEmpty() || lastName.text.isEmpty() ||
                email.text.isEmpty() || password.text.isEmpty()) {

                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("firstName", firstName.text.toString())
            intent.putExtra("lastName", lastName.text.toString())
            intent.putExtra("email", email.text.toString())
            intent.putExtra("password", password.text.toString())
            startActivity(intent)
        }
    }
}
