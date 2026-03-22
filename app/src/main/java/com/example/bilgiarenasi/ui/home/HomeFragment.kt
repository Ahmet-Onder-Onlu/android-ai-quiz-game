package com.example.bilgiarenasi.ui.home

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.bilgiarenasi.R
import com.example.bilgiarenasi.data.model.CategoryModel
import com.example.bilgiarenasi.data.remote.FirebaseSource
import com.example.bilgiarenasi.data.remote.GeminiService
import com.example.bilgiarenasi.data.repository.GameRepository
import com.example.bilgiarenasi.databinding.FragmentHomeBinding
import com.example.bilgiarenasi.utils.FirestoreSeeder
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val repository = GameRepository()
    private val geminiService = GeminiService()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        binding.btnSeedCategories.setOnClickListener {
            FirestoreSeeder.seedCategories { message ->
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnSeedQuestions.setOnClickListener {
            FirestoreSeeder.seedQuestions { message ->
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnGenerateAiQuestions.setOnClickListener {
            showCategorySelectionDialog()
        }
    }

    private fun showCategorySelectionDialog() {
        repository.getCategories(
            onSuccess = { categories ->
                if (categories.isEmpty()) {
                    Toast.makeText(requireContext(), "Lütfen önce kategorileri ekleyin.", Toast.LENGTH_SHORT).show()
                } else {
                    val categoryTitles = categories.map { it.title }.toTypedArray()
                    AlertDialog.Builder(requireContext())
                        .setTitle("Hangi kategori için soru üretilsin?")
                        .setItems(categoryTitles) { _, which ->
                            val selectedCategory = categories[which]
                            generateQuestions(selectedCategory)
                        }
                        .show()
                }
            },
            onError = { error ->
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun generateQuestions(category: CategoryModel) {
        val userId = FirebaseSource.auth.currentUser?.uid ?: return
        
        Toast.makeText(requireContext(), "${category.title} için sorular üretiliyor...", Toast.LENGTH_LONG).show()
        
        lifecycleScope.launch {
            val result = geminiService.generateQuestions(
                categoryId = category.id,
                categoryTitle = category.title,
                userId = userId,
                count = 10
            )

            result.onSuccess { questions ->
                if (questions.isNotEmpty()) {
                    repository.saveAiGeneratedQuestions(
                        userId = userId,
                        questions = questions,
                        onSuccess = {
                            Toast.makeText(requireContext(), "10 soru üretildi. İnceleme ekranına gidiliyor.", Toast.LENGTH_SHORT).show()
                            findNavController().navigate(R.id.action_homeFragment_to_aiReviewFragment)
                        },
                        onError = { error ->
                            Toast.makeText(requireContext(), "Kayıt Hatası: $error", Toast.LENGTH_SHORT).show()
                        }
                    )
                } else {
                    Toast.makeText(requireContext(), "AI soru üretemedi (Liste boş).", Toast.LENGTH_SHORT).show()
                }
            }.onFailure { error ->
                Log.e("HomeFragment", "Soru üretme hatası", error)
                Toast.makeText(requireContext(), "Hata: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}