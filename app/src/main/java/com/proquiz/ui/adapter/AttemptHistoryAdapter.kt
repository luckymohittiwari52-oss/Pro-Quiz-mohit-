package com.proquiz.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.proquiz.data.model.QuizAttempt
import com.proquiz.databinding.ItemAttemptHistoryBinding
import java.text.SimpleDateFormat
import java.util.*

class AttemptHistoryAdapter :
    ListAdapter<QuizAttempt, AttemptHistoryAdapter.AttemptViewHolder>(AttemptDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttemptViewHolder {
        val binding = ItemAttemptHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AttemptViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AttemptViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class AttemptViewHolder(
        private val binding: ItemAttemptHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(attempt: QuizAttempt) {
            binding.apply {
                scoreText.text = "${attempt.score}%"
                statusText.text = attempt.status
                statusText.setTextColor(
                    if (attempt.status == "PASSED")
                        itemView.context.getColor(android.R.color.holo_green_dark)
                    else
                        itemView.context.getColor(android.R.color.holo_red_dark)
                )

                correctAnswersText.text = "${attempt.correctAnswers}/${attempt.totalQuestions}"

                val minutes = attempt.timeTaken / 60
                timeTakenText.text = "${minutes}m"

                val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                val date = Date(attempt.attemptDate)
                dateText.text = dateFormat.format(date)
            }
        }
    }

    class AttemptDiffCallback : DiffUtil.ItemCallback<QuizAttempt>() {
        override fun areItemsTheSame(oldItem: QuizAttempt, newItem: QuizAttempt) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: QuizAttempt, newItem: QuizAttempt) =
            oldItem == newItem
    }
}
