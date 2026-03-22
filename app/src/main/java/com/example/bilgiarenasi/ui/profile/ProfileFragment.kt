package com.example.bilgiarenasi.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.bilgiarenasi.R
import com.example.bilgiarenasi.data.remote.FirebaseSource
import com.example.bilgiarenasi.data.repository.AuthRepository
import com.example.bilgiarenasi.databinding.FragmentProfileBinding
import com.example.bilgiarenasi.ui.auth.AuthActivity

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val repository = AuthRepository()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        loadProfile()

        binding.btnLogout.setOnClickListener {
            repository.logout()
            startActivity(Intent(requireContext(), AuthActivity::class.java))
            requireActivity().finish()
        }

        binding.btnAdminPanel.setOnClickListener {
            // navigation to admin fragment will be added to nav_graph
            findNavController().navigate(R.id.adminQuestionsFragment)
        }
    }

    private fun loadProfile() {
        val currentUser = FirebaseSource.auth.currentUser ?: return

        FirebaseSource.firestore.collection("users")
            .document(currentUser.uid)
            .get()
            .addOnSuccessListener { doc ->
                val fullName = doc.getString("fullName") ?: "-"
                val email = doc.getString("email") ?: "-"
                val totalScore = doc.getLong("totalScore") ?: 0
                val solvedQuizCount = doc.getLong("solvedQuizCount") ?: 0
                val role = doc.getString("role") ?: "user"

                binding.tvProfileInfo.text =
                    "Ad: $fullName\nE-posta: $email\nToplam Puan: $totalScore\nÇözülen Quiz: $solvedQuizCount"

                if (role == "admin") {
                    binding.btnAdminPanel.visibility = View.VISIBLE
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}