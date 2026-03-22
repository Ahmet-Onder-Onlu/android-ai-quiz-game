package com.example.bilgiarenasi.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.bilgiarenasi.R
import com.example.bilgiarenasi.data.model.QuestionModel
import com.example.bilgiarenasi.data.repository.GameRepository
import com.example.bilgiarenasi.databinding.DialogAddEditQuestionBinding
import com.example.bilgiarenasi.databinding.FragmentAdminQuestionBinding

class AdminQuestionsFragment : Fragment(R.layout.fragment_admin_question) {

    private var _binding: FragmentAdminQuestionBinding? = null
    private val binding get() = _binding!!

    private val repository = GameRepository()
    private lateinit var adapter: AdminQuestionAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAdminQuestionBinding.bind(view)

        setupRecyclerView()
        loadQuestions()

        binding.btnAddQuestion.setOnClickListener {
            showAddEditDialog(null)
        }
    }

    private fun setupRecyclerView() {
        adapter = AdminQuestionAdapter(
            questions = emptyList(),
            onEditClick = { question -> showAddEditDialog(question) },
            onDeleteClick = { question -> showDeleteConfirmDialog(question) }
        )
        binding.recyclerViewAdminQuestions.adapter = adapter
    }

    private fun loadQuestions() {
        binding.progressBarAdminQuestions.visibility = View.VISIBLE
        repository.getAllQuestions(
            onSuccess = { questions ->
                binding.progressBarAdminQuestions.visibility = View.GONE
                adapter.updateList(questions)
            },
            onError = { error ->
                binding.progressBarAdminQuestions.visibility = View.GONE
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun showAddEditDialog(question: QuestionModel?) {
        val dialogBinding = DialogAddEditQuestionBinding.inflate(LayoutInflater.from(requireContext()))
        val isEdit = question != null

        if (isEdit) {
            dialogBinding.etQuestionId.setText(question?.id)
            dialogBinding.etQuestionId.isEnabled = false // ID update is usually not allowed
            dialogBinding.etCategoryId.setText(question?.categoryId)
            dialogBinding.etQuestionText.setText(question?.questionText)
            dialogBinding.etOptionA.setText(question?.optionA)
            dialogBinding.etOptionB.setText(question?.optionB)
            dialogBinding.etOptionC.setText(question?.optionC)
            dialogBinding.etOptionD.setText(question?.optionD)
            dialogBinding.etCorrectOption.setText(question?.correctOption)
            dialogBinding.etDifficulty.setText(question?.difficulty)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (isEdit) "Soruyu Düzenle" else "Yeni Soru Ekle")
            .setView(dialogBinding.root)
            .setPositiveButton(if (isEdit) "Güncelle" else "Ekle") { _, _ ->
                val id = dialogBinding.etQuestionId.text.toString()
                val categoryId = dialogBinding.etCategoryId.text.toString()
                val questionText = dialogBinding.etQuestionText.text.toString()
                val optionA = dialogBinding.etOptionA.text.toString()
                val optionB = dialogBinding.etOptionB.text.toString()
                val optionC = dialogBinding.etOptionC.text.toString()
                val optionD = dialogBinding.etOptionD.text.toString()
                val correctOption = dialogBinding.etCorrectOption.text.toString()
                val difficulty = dialogBinding.etDifficulty.text.toString()

                if (id.isEmpty() || categoryId.isEmpty() || questionText.isEmpty() ||
                    optionA.isEmpty() || optionB.isEmpty() || optionC.isEmpty() ||
                    optionD.isEmpty() || correctOption.isEmpty() || difficulty.isEmpty()
                ) {
                    Toast.makeText(requireContext(), "Lütfen tüm alanları doldurun", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val newQuestion = QuestionModel(
                    id = id,
                    categoryId = categoryId,
                    questionText = questionText,
                    optionA = optionA,
                    optionB = optionB,
                    optionC = optionC,
                    optionD = optionD,
                    correctOption = correctOption,
                    difficulty = difficulty
                )

                if (isEdit) {
                    updateQuestion(newQuestion)
                } else {
                    addQuestion(newQuestion)
                }
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun addQuestion(question: QuestionModel) {
        repository.addQuestion(question,
            onSuccess = {
                Toast.makeText(requireContext(), "Soru başarıyla eklendi.", Toast.LENGTH_SHORT).show()
                loadQuestions()
            },
            onError = { error ->
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun updateQuestion(question: QuestionModel) {
        repository.updateQuestion(question,
            onSuccess = {
                Toast.makeText(requireContext(), "Soru başarıyla güncellendi.", Toast.LENGTH_SHORT).show()
                loadQuestions()
            },
            onError = { error ->
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun showDeleteConfirmDialog(question: QuestionModel) {
        AlertDialog.Builder(requireContext())
            .setTitle("Soruyu Sil")
            .setMessage("Bu soruyu silmek istediğinize emin misiniz?")
            .setPositiveButton("Sil") { _, _ ->
                deleteQuestion(question.id)
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun deleteQuestion(questionId: String) {
        repository.deleteQuestion(questionId,
            onSuccess = {
                Toast.makeText(requireContext(), "Soru silindi.", Toast.LENGTH_SHORT).show()
                loadQuestions()
            },
            onError = { error ->
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}