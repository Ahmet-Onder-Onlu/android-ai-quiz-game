package com.example.bilgiarenasi.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bilgiarenasi.data.model.AiGeneratedQuestionModel
import com.example.bilgiarenasi.databinding.ItemAiReviewBinding

class AiReviewAdapter(
    private var questions: List<AiGeneratedQuestionModel>,
    private val onApprove: (AiGeneratedQuestionModel) -> Unit,
    private val onReject: (AiGeneratedQuestionModel) -> Unit
) : RecyclerView.Adapter<AiReviewAdapter.AiReviewViewHolder>() {

    fun updateList(newList: List<AiGeneratedQuestionModel>) {
        questions = newList
        notifyDataSetChanged()
    }

    inner class AiReviewViewHolder(private val binding: ItemAiReviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AiGeneratedQuestionModel) {
            binding.tvAiQuestionText.text = item.questionText
            binding.tvAiOptions.text = """
                A) ${item.optionA}
                B) ${item.optionB}
                C) ${item.optionC}
                D) ${item.optionD}
            """.trimIndent()
            binding.tvAiCorrectAnswer.text = "Doğru Cevap: ${item.correctOption}"

            binding.btnLike.setOnClickListener { onApprove(item) }
            binding.btnDislike.setOnClickListener { onReject(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AiReviewViewHolder {
        val binding = ItemAiReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AiReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AiReviewViewHolder, position: Int) {
        holder.bind(questions[position])
    }

    override fun getItemCount(): Int = questions.size
}