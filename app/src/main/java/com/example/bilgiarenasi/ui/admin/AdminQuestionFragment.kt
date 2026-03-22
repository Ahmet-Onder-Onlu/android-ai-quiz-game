package com.example.bilgiarenasi.ui.admin

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bilgiarenasi.R
import com.example.bilgiarenasi.data.model.QuestionModel
import com.example.bilgiarenasi.data.repository.GameRepository
import com.example.bilgiarenasi.databinding.FragmentAdminQuestionBinding

class AdminQuestionFragment : Fragment(R.layout.fragment_admin_question) {

    private var _binding: FragmentAdminQuestionBinding? = null
    private val binding get() = _binding!!

    private val repository = GameRepository()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAdminQuestionBinding.bind(view)

        binding.recyclerViewAdminQuestions.layoutManager = LinearLayoutManager(requireContext())

        binding.btnAddQuestion.setOnClickListener {
            showAddEditDialog(null)
        }

        loadQuestions()
    }

    private fun loadQuestions() {
        binding.progressBarAdminQuestions.visibility = View.VISIBLE

        repository.getAllQuestions(
            onSuccess = { questions ->
                binding.progressBarAdminQuestions.visibility = View.GONE
                binding.recyclerViewAdminQuestions.adapter = AdminQuestionAdapter(
                    questions = questions,
                    onEditClick = { question ->
                        showAddEditDialog(question)
                    },
                    onDeleteClick = { question ->
                        deleteQuestion(question)
                    }
                )
            },
            onError = { error ->
                binding.progressBarAdminQuestions.visibility = View.GONE
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun showAddEditDialog(existingQuestion: QuestionModel?) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_edit_question, null)

        val etQuestionId = dialogView.findViewById<EditText>(R.id.etQuestionId)
        val etCategoryId = dialogView.findViewById<EditText>(R.id.etCategoryId)
        val etQuestionText = dialogView.findViewById<EditText>(R.id.etQuestionText)
        val etOptionA = dialogView.findViewById<EditText>(R.id.etOptionA)
        val etOptionB = dialogView.findViewById<EditText>(R.id.etOptionB)
        val etOptionC = dialogView.findViewById<EditText>(R.id.etOptionC)
        val etOptionD = dialogView.findViewById<EditText>(R.id.etOptionD)
        val etCorrectOption = dialogView.findViewById<EditText>(R.id.etCorrectOption)
        val etDifficulty = dialogView.findViewById<EditText>(R.id.etDifficulty)

        if (existingQuestion != null) {
            etQuestionId.setText(existingQuestion.id)
            etQuestionId.isEnabled = false
            etCategoryId.setText(existingQuestion.categoryId)
            etQuestionText.setText(existingQuestion.questionText)
            etOptionA.setText(existingQuestion.optionA)
            etOptionB.setText(existingQuestion.optionB)
            etOptionC.setText(existingQuestion.optionC)
            etOptionD.setText(existingQuestion.optionD)
            etCorrectOption.setText(existingQuestion.correctOption)
            etDifficulty.setText(existingQuestion.difficulty)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (existingQuestion == null) "Yeni Soru Ekle" else "Soruyu Güncelle")
            .setView(dialogView)
            .setPositiveButton("Kaydet") { _, _ ->
                val question = QuestionModel(
                    id = etQuestionId.text.toString().trim(),
                    categoryId = etCategoryId.text.toString().trim(),
                    questionText = etQuestionText.text.toString().trim(),
                    optionA = etOptionA.text.toString().trim(),
                    optionB = etOptionB.text.toString().trim(),
                    optionC = etOptionC.text.toString().trim(),
                    optionD = etOptionD.text.toString().trim(),
                    correctOption = etCorrectOption.text.toString().trim().uppercase(),
                    difficulty = etDifficulty.text.toString().trim()
                )

                if (question.id.isEmpty() ||
                    question.categoryId.isEmpty() ||
                    question.questionText.isEmpty() ||
                    question.optionA.isEmpty() ||
                    question.optionB.isEmpty() ||
                    question.optionC.isEmpty() ||
                    question.optionD.isEmpty() ||
                    question.correctOption.isEmpty()
                ) {
                    Toast.makeText(requireContext(), "Tüm alanları doldur.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (existingQuestion == null) {
                    addQuestion(question)
                } else {
                    updateQuestion(question)
                }
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun addQuestion(question: QuestionModel) {
        repository.addQuestion(
            question = question,
            onSuccess = {
                Toast.makeText(requireContext(), "Soru eklendi.", Toast.LENGTH_SHORT).show()
                loadQuestions()
            },
            onError = { error ->
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun updateQuestion(question: QuestionModel) {
        repository.updateQuestion(
            question = question,
            onSuccess = {
                Toast.makeText(requireContext(), "Soru güncellendi.", Toast.LENGTH_SHORT).show()
                loadQuestions()
            },
            onError = { error ->
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun deleteQuestion(question: QuestionModel) {
        AlertDialog.Builder(requireContext())
            .setTitle("Soruyu Sil")
            .setMessage("Bu soruyu silmek istediğine emin misin?")
            .setPositiveButton("Evet") { _, _ ->
                repository.deleteQuestion(
                    questionId = question.id,
                    onSuccess = {
                        Toast.makeText(requireContext(), "Soru silindi.", Toast.LENGTH_SHORT).show()
                        loadQuestions()
                    },
                    onError = { error ->
                        Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
                    }
                )
            }
            .setNegativeButton("Hayır", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}