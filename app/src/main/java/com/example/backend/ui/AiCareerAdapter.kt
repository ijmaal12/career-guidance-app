package com.example.backend.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.backend.R

class AiCareerAdapter(
    private val careers: List<AiCareerItem>
) : RecyclerView.Adapter<AiCareerAdapter.CareerViewHolder>() {

    class CareerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDegree: TextView = itemView.findViewById(R.id.tvDegree)
        val tvReason: TextView = itemView.findViewById(R.id.tvReason)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CareerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ai_career, parent, false)
        return CareerViewHolder(view)
    }

    override fun onBindViewHolder(holder: CareerViewHolder, position: Int) {
        val career = careers[position]

        holder.tvTitle.text = "💼 ${career.title}"
        holder.tvDegree.text = "🎓 Degree: ${career.degree}"
        holder.tvReason.text = "🧠 ${career.reason}"
    }

    override fun getItemCount(): Int = careers.size
}
