package com.example.backend

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AssessmentActivity : AppCompatActivity() {

    private val answers = mutableMapOf<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assessment)

        // 🔹 Views
        val recyclerView = findViewById<RecyclerView>(R.id.rvQuestions)
        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // 🔹 Questions (UNCHANGED)
        val questions = listOf(

            // 🔹 WORK STYLE & ENVIRONMENT
            AssessmentQuestion(
                id = "team_work",
                question = "1) Do you prefer working alone or in a team?",
                options = listOf("Alone", "In a team")
            ),
            AssessmentQuestion(
                id = "work_environment",
                question = "2) What type of work environment do you prefer?",
                options = listOf("Structured", "Flexible", "No preference")
            ),
            AssessmentQuestion(
                id = "fast_paced",
                question = "3) Do you enjoy fast-paced work environments?",
                options = listOf("Yes", "No")
            ),

            // 🔹 COMMUNICATION & SOCIAL COMFORT
            AssessmentQuestion(
                id = "communication",
                question = "4) How comfortable are you with communication?",
                options = listOf("Very comfortable", "Somewhat comfortable", "Not comfortable")
            ),
            AssessmentQuestion(
                id = "leadership",
                question = "5) Do you like taking leadership roles?",
                options = listOf("Yes", "Sometimes", "No")
            ),

            // 🔹 THINKING & PROBLEM SOLVING
            AssessmentQuestion(
                id = "problem_solving_style",
                question = "6) How do you usually approach problems?",
                options = listOf("Analytical", "Creative", "Practical")
            ),
            AssessmentQuestion(
                id = "decision_making",
                question = "7) How do you make important decisions?",
                options = listOf("Data-driven", "Intuition-based", "Discussion with others")
            ),

            // 🔹 STRESS, ADAPTABILITY & RISK
            AssessmentQuestion(
                id = "stress_handling",
                question = "8) How do you handle pressure or stress?",
                options = listOf("Stay calm", "Get anxious", "Motivated by pressure")
            ),
            AssessmentQuestion(
                id = "adaptability",
                question = "9) How do you adapt to changes at work or studies?",
                options = listOf("Adapt quickly", "Take time", "Prefer minimal change")
            ),
            AssessmentQuestion(
                id = "risk_taking",
                question = "10) How do you feel about taking risks?",
                options = listOf("Comfortable with risks", "Calculated risks", "Avoid risks")
            ),

            // 🔹 LEARNING & PLANNING
            AssessmentQuestion(
                id = "learning_style",
                question = "11) How do you learn best?",
                options = listOf("Hands-on practice", "Reading & theory", "Watching videos")
            ),
            AssessmentQuestion(
                id = "planning",
                question = "12) Do you prefer planning ahead or working spontaneously?",
                options = listOf("Plan ahead", "Mix of both", "Spontaneous")
            ),

            // 🔹 MOTIVATION & LONG‑TERM VISION
            AssessmentQuestion(
                id = "feedback_handling",
                question = "13) How do you usually handle feedback?",
                options = listOf("Accept and improve", "Feel demotivated", "Depends on situation")
            ),
            AssessmentQuestion(
                id = "motivation",
                question = "14) What motivates you the most at work?",
                options = listOf("Learning new skills", "High salary", "Recognition", "Stability")
            ),
            AssessmentQuestion(
                id = "long_term_focus",
                question = "15) How do you view long-term goals?",
                options = listOf("Very important", "Somewhat important", "I focus on short-term goals")
            )
        )

        // 🔹 RecyclerView setup
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = AssessmentAdapter(questions, answers)

        // 🔙 Back → Home
        btnBack.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        // ➡️ Next → Save assessment → Subject Rating
        btnNext.setOnClickListener {
            if (answers.size < questions.size) {
                Toast.makeText(this, "Please answer all questions", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            saveAssessmentAndProceed()
        }
    }

    private fun saveAssessmentAndProceed() {
        val userId = FirebaseAuth.getInstance().currentUser!!.uid
        val db = FirebaseFirestore.getInstance()

        val finalData = mutableMapOf<String, Any>()
        finalData.putAll(answers)

        finalData["submittedAt"] = com.google.firebase.firestore.FieldValue.serverTimestamp()



        db.collection("assessments")
            .document(userId)
            .set(finalData)
            .addOnSuccessListener {
                Toast.makeText(this, "Assessment saved", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, SubjectRatingActivity::class.java))
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save assessment", Toast.LENGTH_SHORT).show()
            }
    }

}
