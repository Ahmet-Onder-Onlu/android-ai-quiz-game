package com.example.bilgiarenasi.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bilgiarenasi.data.model.QuestionModel
import com.example.bilgiarenasi.databinding.ItemAdminQuestionBinding

class AdminQuestionAdapter(
    private var questions: List<QuestionModel>,
    private val onEditClick: (QuestionModel) -> Unit,
    private val onDeleteClick: (QuestionModel) -> Unit
) : RecyclerView.Adapter<AdminQuestionAdapter.AdminQuestionViewHolder>() {

    fun updateList(newQuestions: List<QuestionModel>) {
        questions = newQuestions
        notifyDataSetChanged()
    }

    inner class AdminQuestionViewHolder(
        private val binding: ItemAdminQuestionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: QuestionModel) {
            binding.tvAdminQuestionText.text = item.questionText
            binding.tvAdminCategory.text = "Kategori: ${item.categoryId}"
            binding.tvAdminCorrect.text = "Doğru Cevap: ${item.correctOption}"

            binding.btnEditQuestion.setOnClickListener {
                onEditClick(item)
            }

            binding.btnDeleteQuestion.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminQuestionViewHolder {
        val binding = ItemAdminQuestionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AdminQuestionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminQuestionViewHolder, position: Int) {
        holder.bind(questions[position])
    }

    override fun getItemCount(): Int = questions.size
}