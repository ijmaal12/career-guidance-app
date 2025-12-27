package com.example.backend

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.backend.ai.Content
import com.example.backend.ai.GeminiClient
import com.example.backend.ai.GeminiRequest
import com.example.backend.ai.GeminiResponse
import com.example.backend.ai.Part
import com.example.backend.ui.AiCareerAdapter
import com.example.backend.ui.AiCareerItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AiResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_result)

        // 🔹 RecyclerView setup (UNCHANGED)
        val recyclerView = findViewById<RecyclerView>(R.id.rvCareers)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 🔹 Chatbot Button (SAFE & FIXED)
        val btnChatbot = findViewById<Button>(R.id.btnAskAi)
        btnChatbot.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    com.example.backend.chatbot.ChatbotActivity::class.java
                )
            )
        }

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        val db = FirebaseFirestore.getInstance()

        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_LONG).show()
            return
        }

        // 1️⃣ Fetch assessment data
        db.collection("assessments").document(userId).get()
            .addOnSuccessListener { assessmentDoc ->

                val assessmentData = assessmentDoc.data ?: emptyMap()

                // 2️⃣ Fetch subject ratings
                db.collection("subjectRatings").document(userId).get()
                    .addOnSuccessListener { ratingDoc ->

                        val subjectRatings = ratingDoc.data ?: emptyMap()

                        // 3️⃣ Strict prompt (UNCHANGED)
                        val prompt = """
                            You are a professional AI career counselor.

                            Respond STRICTLY in this format ONLY:

                            CAREER:
                            Title: <career name>
                            Degree: <recommended degree>
                            Reason: <short justification>

                            Rules:
                            - Use this format exactly
                            - Do NOT number careers
                            - Do NOT add extra text
                            - Keep reasons concise

                            User Assessment:
                            $assessmentData

                            User Subject Interests:
                            $subjectRatings
                        """.trimIndent()

                        val request = GeminiRequest(
                            contents = listOf(
                                Content(
                                    parts = listOf(
                                        Part(text = prompt)
                                    )
                                )
                            )
                        )

                        // 4️⃣ Gemini API call (UNCHANGED)
                        GeminiClient.api
                            .generateContent(BuildConfig.GEMINI_API_KEY, request)
                            .enqueue(object : Callback<GeminiResponse> {

                                override fun onResponse(
                                    call: Call<GeminiResponse>,
                                    response: Response<GeminiResponse>
                                ) {
                                    if (!response.isSuccessful) {
                                        Toast.makeText(
                                            this@AiResultActivity,
                                            "AI Error: ${response.code()}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        return
                                    }

                                    val aiText =
                                        response.body()?.candidates
                                            ?.firstOrNull()
                                            ?.content
                                            ?.parts
                                            ?.firstOrNull()
                                            ?.text

                                    if (aiText.isNullOrBlank()) {
                                        Toast.makeText(
                                            this@AiResultActivity,
                                            "No AI response received",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        return
                                    }

                                    // 5️⃣ Parse AI response (UNCHANGED)
                                    val careers = parseCareerSuggestions(aiText)

                                    if (careers.isEmpty()) {
                                        Toast.makeText(
                                            this@AiResultActivity,
                                            "Could not parse AI response",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        return
                                    }

                                    // 6️⃣ Show results (UNCHANGED)
                                    recyclerView.adapter = AiCareerAdapter(careers)

                                    // 7️⃣ Save to Firestore (UNCHANGED)
                                    val resultData = hashMapOf(
                                        "careers" to careers,
                                        "rawText" to aiText,
                                        "timestamp" to System.currentTimeMillis()
                                    )

                                    db.collection("aiResults")
                                        .document(userId)
                                        .set(resultData)
                                }

                                override fun onFailure(
                                    call: Call<GeminiResponse>,
                                    t: Throwable
                                ) {
                                    Toast.makeText(
                                        this@AiResultActivity,
                                        "Network error: ${t.localizedMessage}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            })
                    }
            }
    }

    // 🔹 SAFE PARSER (UNCHANGED)
    private fun parseCareerSuggestions(aiText: String): List<AiCareerItem> {
        val careers = mutableListOf<AiCareerItem>()

        val blocks = aiText
            .split("CAREER:")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        for (block in blocks) {
            val lines = block.lines()

            val title = lines.find { it.startsWith("Title:") }
                ?.removePrefix("Title:")
                ?.trim()
                ?: continue

            val degree = lines.find { it.startsWith("Degree:") }
                ?.removePrefix("Degree:")
                ?.trim()
                ?: ""

            val reason = lines.find { it.startsWith("Reason:") }
                ?.removePrefix("Reason:")
                ?.trim()
                ?: ""

            careers.add(
                AiCareerItem(
                    title = title,
                    degree = degree,
                    reason = reason
                )
            )
        }

        return careers
    }
}
