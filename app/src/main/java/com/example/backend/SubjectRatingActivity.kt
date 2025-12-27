package com.example.backend

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue

class SubjectRatingActivity : AppCompatActivity() {

    // Stores ratings for ALL subjects (0 = no interest)
    private val subjectRatings = mutableMapOf<String, Int>()

    // Category → Subjects mapping
    private val categoryMap = mapOf(

        "Technology & Engineering" to listOf(
            "Computer Science", "Artificial Intelligence", "Data Science",
            "Software Engineering", "Information Technology",
            "Cyber Security", "Robotics", "Electronics Engineering",
            "Civil Engineering", "Mechanical Engineering",
            "Electrical Engineering", "Biotechnology",
            "Biomedical Engineering", "Aerospace Engineering",
            "Nanotechnology", "Cloud Computing", "Blockchain",
            "Game Development", "Virtual Reality (VR)", "Augmented Reality (AR)"
        ),

        "Science & Environment" to listOf(
            "Mathematics", "Physics", "Chemistry", "Biology",
            "Environmental Science", "Environmental Studies",
            "Climate Science", "Geology", "Earth Sciences",
            "Renewable Energy", "Wildlife Conservation", "Forestry"
        ),

        "Business, Finance & Economics" to listOf(
            "Business Administration", "Economics", "Finance",
            "Accounting", "Marketing", "Human Resource Management",
            "Entrepreneurship", "Investments", "Banking"
        ),

        "Arts, Design & Media" to listOf(
            "Graphic Design", "UI/UX Design", "Fashion Design",
            "Interior Design", "Fine Arts", "Animation",
            "Film & Media Studies"
        ),

        "Law & Social Sciences" to listOf(
            "Law", "Political Science", "International Relations",
            "Public Administration", "Sociology", "Psychology"
        ),

        "Medical & Clinical Sciences" to listOf(
            "Medicine (MBBS)", "Clinical Medicine", "General Surgery",
            "Pediatrics", "Cardiology", "Neurology",
            "Orthopedics", "Dermatology", "Radiology",
            "Anesthesiology", "Pathology"
        ),

        "Health & Allied Sciences" to listOf(
            "Nursing", "Pharmacy", "Physiotherapy",
            "Medical Laboratory Sciences", "Radiology Technology",
            "Nutrition & Dietetics", "Speech & Language Therapy",
            "Occupational Therapy"
        ),

        "Psychology & Behavioral Sciences" to listOf(
            "Psychology", "Clinical Psychology",
            "Counseling Psychology", "Educational Psychology",
            "Organizational Psychology", "Behavioral Science",
            "Cognitive Science", "Neuroscience"
        ),

        "Space & Marine Studies" to listOf(
            "Astronomy", "Astrophysics", "Space Science",
            "Satellite Technology", "Marine Biology",
            "Oceanography", "Naval Architecture",
            "Maritime Studies", "Fisheries Science"
        ),

        "Languages & Humanities" to listOf(
            "English", "French", "German", "Spanish",
            "Italian", "Japanese", "Chinese", "Russian",
            "Arabic", "Portuguese",
            "History", "Cultural Studies", "Philosophy",
            "Linguistics"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subject_rating)

        // 🔹 Views
        val spinnerCategory = findViewById<Spinner>(R.id.spinnerCategory)
        val rvSubjects = findViewById<RecyclerView>(R.id.rvSubjects)
        val btnSubmit = findViewById<Button>(R.id.btnSubmitRatings)

        rvSubjects.layoutManager = LinearLayoutManager(this)

        // 🔹 Initialize ALL subjects with rating = 0
        categoryMap.values.flatten().forEach { subject ->
            subjectRatings[subject] = 0
        }

        // 🔹 Spinner setup
        val categories = categoryMap.keys.toList()
        spinnerCategory.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        // 🔹 Update subject list when category changes
        spinnerCategory.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val selectedCategory = categories[position]
                    val subjects = categoryMap[selectedCategory] ?: emptyList()

                    rvSubjects.adapter =
                        SubjectRatingAdapter(subjects, subjectRatings)
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

        // 🔹 Submit ratings
        btnSubmit.setOnClickListener {
            saveRatingsToFirestore()
        }
    }

    private fun saveRatingsToFirestore() {
        val userId = FirebaseAuth.getInstance().currentUser!!.uid
        val db = FirebaseFirestore.getInstance()

        // 🔥 Allow mixed types (Int + Timestamp)
        val data = mutableMapOf<String, Any>()
        data.putAll(subjectRatings)

        data["submittedAt"] = FieldValue.serverTimestamp()

        db.collection("subjectRatings")
            .document(userId)
            .set(data)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Subject ratings saved",
                    Toast.LENGTH_SHORT
                ).show()

                // 👉 Navigate to AI Result Screen
                startActivity(
                    Intent(this, AiResultActivity::class.java)
                )
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Failed to save ratings",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
