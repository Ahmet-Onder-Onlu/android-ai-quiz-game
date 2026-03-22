package com.example.bilgiarenasi.ui.leaderboard

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bilgiarenasi.R
import com.example.bilgiarenasi.data.repository.GameRepository
import com.example.bilgiarenasi.databinding.FragmentLeaderboardBinding
import java.util.Calendar

class LeaderboardFragment : Fragment(R.layout.fragment_leaderboard) {

    private var _binding: FragmentLeaderboardBinding? = null
    private val binding get() = _binding!!

    private val repository = GameRepository()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLeaderboardBinding.bind(view)

        binding.recyclerViewLeaderboard.layoutManager = LinearLayoutManager(requireContext())

        binding.btnGeneralLeaderboard.setOnClickListener {
            loadGeneralLeaderboard()
        }

        binding.btnDailyLeaderboard.setOnClickListener {
            loadDailyLeaderboard()
        }

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        loadGeneralLeaderboard()
    }

    private fun loadGeneralLeaderboard() {
        binding.progressBarLeaderboard.visibility = View.VISIBLE

        repository.getTopResults(
            onSuccess = { results ->
                binding.progressBarLeaderboard.visibility = View.GONE
                binding.recyclerViewLeaderboard.adapter = LeaderboardAdapter(results)
            },
            onError = { error ->
                binding.progressBarLeaderboard.visibility = View.GONE
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun loadDailyLeaderboard() {
        binding.progressBarLeaderboard.visibility = View.VISIBLE

        val calendar = Calendar.getInstance()

        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfDay = calendar.timeInMillis

        repository.getTodayTopResults(
            startOfDay = startOfDay,
            endOfDay = endOfDay,
            onSuccess = { results ->
                binding.progressBarLeaderboard.visibility = View.GONE
                binding.recyclerViewLeaderboard.adapter = LeaderboardAdapter(results)
            },
            onError = { error ->
                binding.progressBarLeaderboard.visibility = View.GONE
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
