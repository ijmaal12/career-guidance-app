package com.example.backend

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val btnStartAssessment = findViewById<Button>(R.id.btnStartAssessment)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val user = auth.currentUser

        if (user != null) {
            val email = user.email!!

            // 🔥 Fetch name from Firestore
            db.collection("users")
                .document(email)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val name = document.getString("fullName")
                        tvWelcome.text = "Welcome, $name"
                    } else {
                        tvWelcome.text = "Welcome!"
                    }
                }
                .addOnFailureListener {
                    tvWelcome.text = "Welcome!"
                }
        }

        // 🧠 Start Assessment
        btnStartAssessment.setOnClickListener {
            startActivity(Intent(this, AssessmentActivity::class.java))
        }

        // 🔴 Logout
        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
