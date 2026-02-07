package com.proquiz.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.proquiz.databinding.ItemAnswerOptionBinding

class AnswerOptionsAdapter(
    private val onAnswerSelected: (String) -> Unit
) : RecyclerView.Adapter<AnswerOptionsAdapter.OptionViewHolder>() {

    private var options: List<String> = emptyList()
    private var selectedAnswer: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OptionViewHolder {
        val binding = ItemAnswerOptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OptionViewHolder(binding, onAnswerSelected) { selected ->
            selectedAnswer = selected
            notifyDataSetChanged()
        }
    }

    override fun onBindViewHolder(holder: OptionViewHolder, position: Int) {
        val option = options[position]
        val optionLabel = when (position) {
            0 -> "A"
            1 -> "B"
            2 -> "C"
            else -> "D"
        }
        holder.bind(optionLabel, option, option == selectedAnswer)
    }

    override fun getItemCount() = options.size

    fun submitList(newOptions: List<String>) {
        options = newOptions
        selectedAnswer = null
        notifyDataSetChanged()
    }

    fun setSelectedAnswer(answer: String?) {
        selectedAnswer = answer
        notifyDataSetChanged()
    }

    class OptionViewHolder(
        private val binding: ItemAnswerOptionBinding,
        private val onAnswerSelected: (String) -> Unit,
        private val onSelectionChanged: (String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(label: String, option: String, isSelected: Boolean) {
            binding.apply {
                optionLabel.text = label
                optionText.text = option
                optionCard.isChecked = isSelected

                root.setOnClickListener {
                    onAnswerSelected(option)
                    onSelectionChanged(option)
                }
            }
        }
    }
}
