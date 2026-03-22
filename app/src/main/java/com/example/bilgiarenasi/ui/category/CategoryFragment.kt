package com.example.bilgiarenasi.ui.category

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bilgiarenasi.R
import com.example.bilgiarenasi.data.repository.GameRepository
import com.example.bilgiarenasi.databinding.FragmentCategoryBinding

class CategoryFragment : Fragment(R.layout.fragment_category) {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!

    private val repository = GameRepository()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCategoryBinding.bind(view)

        binding.recyclerViewCategories.layoutManager = LinearLayoutManager(requireContext())
        loadCategories()
    }

    private fun loadCategories() {
        binding.progressBarCategories.visibility = View.VISIBLE

        repository.getCategories(
            onSuccess = { categoryList ->
                binding.progressBarCategories.visibility = View.GONE
                
                // Hata ayıklama için liste boyutunu gösteriyoruz
                Toast.makeText(requireContext(), "Kategori sayısı: ${categoryList.size}", Toast.LENGTH_LONG).show()

                val adapter = CategoryAdapter(categoryList) { category ->
                    val bundle = Bundle().apply {
                        putString("categoryId", category.id)
                        putString("categoryTitle", category.title)
                    }
                    findNavController().navigate(R.id.action_categoryFragment_to_quizFragment, bundle)
                }

                binding.recyclerViewCategories.adapter = adapter
            },
            onError = { error ->
                binding.progressBarCategories.visibility = View.GONE
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}