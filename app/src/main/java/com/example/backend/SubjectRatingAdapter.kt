package com.example.backend

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SubjectRatingAdapter(
    private val subjects: List<String>,
    private val ratings: MutableMap<String, Int>
) : RecyclerView.Adapter<SubjectRatingAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSubject: TextView = view.findViewById(R.id.tvSubjectName)
        val seekBar: SeekBar = view.findViewById(R.id.seekBarRating)
        val tvValue: TextView = view.findViewById(R.id.tvRatingValue)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_subject_rating, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val subject = subjects[position]

        holder.tvSubject.text = subject

        // ✅ RESTORE SAVED RATING (KEY FIX)
        val savedRating = ratings[subject] ?: 0
        holder.seekBar.progress = savedRating
        holder.tvValue.text = "Rating: $savedRating"

        holder.seekBar.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {

            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                if (fromUser) {
                    ratings[subject] = progress
                    holder.tvValue.text = "Rating: $progress"
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    override fun getItemCount(): Int = subjects.size
}
