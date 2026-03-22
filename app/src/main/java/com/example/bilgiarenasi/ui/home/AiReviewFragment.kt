package com.example.bilgiarenasi.ui.home

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bilgiarenasi.R
import com.example.bilgiarenasi.data.model.AiGeneratedQuestionModel
import com.example.bilgiarenasi.data.remote.FirebaseSource
import com.example.bilgiarenasi.data.repository.GameRepository
import com.example.bilgiarenasi.databinding.FragmentAiReviewBinding

class AiReviewFragment : Fragment(R.layout.fragment_ai_review) {

    private var _binding: FragmentAiReviewBinding? = null
    private val binding get() = _binding!!

    private val repository = GameRepository()
    private lateinit var adapter: AiReviewAdapter
    private val userId = FirebaseSource.auth.currentUser?.uid ?: ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAiReviewBinding.bind(view)

        setupRecyclerView()
        loadPendingQuestions()
    }

    private fun setupRecyclerView() {
        adapter = AiReviewAdapter(
            questions = emptyList(),
            onApprove = { question -> approveQuestion(question) },
            onReject = { question -> rejectQuestion(question) }
        )
        binding.recyclerViewAiReview.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewAiReview.adapter = adapter
    }

    private fun loadPendingQuestions() {
        if (userId.isEmpty()) return

        binding.progressBarAiReview.visibility = View.VISIBLE
        repository.getAiGeneratedQuestions(
            userId = userId,
            onSuccess = { questions ->
                binding.progressBarAiReview.visibility = View.GONE
                adapter.updateList(questions)
                if (questions.isEmpty()) {
                    Toast.makeText(requireContext(), "İncelenecek yeni soru kalmadı.", Toast.LENGTH_SHORT).show()
                }
            },
            onError = { error ->
                binding.progressBarAiReview.visibility = View.GONE
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun approveQuestion(question: AiGeneratedQuestionModel) {
        repository.approveAiQuestion(
            userId = userId,
            aiQuestion = question,
            onSuccess = {
                Toast.makeText(requireContext(), "Soru onaylandı ve ana havuza eklendi.", Toast.LENGTH_SHORT).show()
                loadPendingQuestions()
            },
            onError = { error ->
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun rejectQuestion(question: AiGeneratedQuestionModel) {
        repository.rejectAiQuestion(
            userId = userId,
            tempId = question.tempId,
            onSuccess = {
                Toast.makeText(requireContext(), "Soru reddedildi.", Toast.LENGTH_SHORT).show()
                loadPendingQuestions()
            },
            onError = { error ->
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}