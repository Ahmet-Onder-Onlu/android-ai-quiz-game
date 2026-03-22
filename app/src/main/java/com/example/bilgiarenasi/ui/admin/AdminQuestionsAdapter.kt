package com.example.bilgiarenasi.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bilgiarenasi.data.model.QuestionModel
import com.example.bilgiarenasi.databinding.ItemAdminQuestionBinding

class AdminQuestionsAdapter(
    private var questionList: List<QuestionModel>,
    private val onEditClick: (QuestionModel) -> Unit,
    private val onDeleteClick: (QuestionModel) -> Unit
) : RecyclerView.Adapter<AdminQuestionsAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemAdminQuestionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminQuestionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val question = questionList[position]
        holder.binding.tvAdminQuestionText.text = question.questionText
        holder.binding.tvAdminCategory.text = "Kategori ID: ${question.categoryId}"
        holder.binding.tvAdminCorrect.text = "Doğru Cevap: ${question.correctOption}"

        holder.binding.btnEditQuestion.setOnClickListener { onEditClick(question) }
        holder.binding.btnDeleteQuestion.setOnClickListener { onDeleteClick(question) }
    }

    override fun getItemCount(): Int = questionList.size

    fun updateList(newList: List<QuestionModel>) {
        questionList = newList
        notifyDataSetChanged()
    }
}