package com.example.backend.chatbot

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.backend.BuildConfig
import com.example.backend.R
import com.example.backend.ai.Content
import com.example.backend.ai.GeminiClient
import com.example.backend.ai.GeminiRequest
import com.example.backend.ai.GeminiResponse
import com.example.backend.ai.Part
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChatbotActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ChatAdapter
    private lateinit var etMessage: EditText
    private lateinit var btnSend: Button

    private val messages = mutableListOf<ChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chatbot)

        recyclerView = findViewById(R.id.rvChat)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)

        adapter = ChatAdapter(messages)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnSend.setOnClickListener {
            val userText = etMessage.text.toString().trim()
            if (userText.isEmpty()) return@setOnClickListener

            // 1️⃣ Add user message
            messages.add(ChatMessage(userText, true))
            adapter.notifyItemInserted(messages.size - 1)
            recyclerView.scrollToPosition(messages.size - 1)
            etMessage.text.clear()

            // 2️⃣ Call Gemini
            askGemini(userText)
        }
    }

    private fun askGemini(userText: String) {

        val prompt = """
            You are CareerBot AI, a career guidance chatbot.

            Rules:
            - Reply in 2–4 short sentences ONLY
            - Be direct and practical
            - Focus on career advice
            - No introductions
            - No extra explanations
            - No emojis

            User question:
            $userText
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            )
        )

        GeminiClient.api
            .generateContent(BuildConfig.GEMINI_API_KEY, request)
            .enqueue(object : Callback<GeminiResponse> {

                override fun onResponse(
                    call: Call<GeminiResponse>,
                    response: Response<GeminiResponse>
                ) {
                    if (!response.isSuccessful) {
                        Toast.makeText(
                            this@ChatbotActivity,
                            "AI error: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }

                    val aiReply =
                        response.body()?.candidates
                            ?.firstOrNull()
                            ?.content
                            ?.parts
                            ?.firstOrNull()
                            ?.text
                            ?: "Sorry, I couldn't respond."

                    // 3️⃣ Add AI message
                    messages.add(ChatMessage(aiReply, false))
                    adapter.notifyItemInserted(messages.size - 1)
                    recyclerView.scrollToPosition(messages.size - 1)
                }

                override fun onFailure(call: Call<GeminiResponse>, t: Throwable) {
                    Toast.makeText(
                        this@ChatbotActivity,
                        "Network error: ${t.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
