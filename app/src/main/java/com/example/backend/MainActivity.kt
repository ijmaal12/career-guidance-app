package com.example.backend

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val user = FirebaseAuth.getInstance().currentUser

        if (user != null) {
            // ✅ User already logged in → Home
            startActivity(Intent(this, HomeActivity::class.java))
        } else {
            // ✅ Not logged in → Login (NOT signup)
            startActivity(Intent(this, LoginActivity::class.java))
        }


        finish()
    }
}
