package com.example.backend

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AssessmentAdapter(
    private val questions: List<AssessmentQuestion>,
    private val answers: MutableMap<String, String>
) : RecyclerView.Adapter<AssessmentAdapter.QuestionViewHolder>() {

    class QuestionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvQuestion: TextView = view.findViewById(R.id.tvQuestion)
        val rgOptions: RadioGroup = view.findViewById(R.id.rgOptions)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_assessment_question, parent, false)
        return QuestionViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuestionViewHolder, position: Int) {
        val question = questions[position]

        holder.tvQuestion.text = question.question
        holder.rgOptions.removeAllViews()

        question.options.forEach { option ->
            val radioButton = RadioButton(holder.itemView.context)
            radioButton.text = option
            holder.rgOptions.addView(radioButton)

            radioButton.setOnClickListener {
                answers[question.id] = option
            }
        }
    }

    override fun getItemCount(): Int = questions.size
}