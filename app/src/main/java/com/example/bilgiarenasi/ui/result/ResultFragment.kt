package com.example.bilgiarenasi.ui.result

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.bilgiarenasi.R
import com.example.bilgiarenasi.data.repository.GameRepository
import com.example.bilgiarenasi.databinding.FragmentResultBinding

class ResultFragment : Fragment(R.layout.fragment_result) {

    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!

    private val args: ResultFragmentArgs by navArgs()
    private val repository = GameRepository()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentResultBinding.bind(view)

        showResult()
        saveResult()

        binding.btnGoLeaderboard.setOnClickListener {
            // Using SafeArgs for navigation is recommended
            val action = ResultFragmentDirections.actionResultFragmentToLeaderboardFragment()
            findNavController().navigate(action)
        }

        binding.btnGoCategories.setOnClickListener {
            val action = ResultFragmentDirections.actionResultFragmentToCategoryFragment()
            findNavController().navigate(action)
        }
    }

    private fun showResult() {
        binding.tvResultCategory.text = args.categoryTitle
        binding.tvScore.text = "Puan: ${args.score}"
        binding.tvCorrect.text = "Doğru: ${args.correctCount}"
        binding.tvWrong.text = "Yanlış: ${args.wrongCount}"
        binding.tvTotal.text = "Toplam Soru: ${args.totalQuestion}"
        binding.tvPercentage.text = "Başarı: %${args.successPercentage}"
        binding.tvPerformanceMessage.text = getPerformanceMessage(args.successPercentage)
    }

    private fun getPerformanceMessage(percentage: Int): String {
        return when {
            percentage >= 90 -> "Mükemmel performans!"
            percentage >= 70 -> "Çok iyi gidiyorsun!"
            percentage >= 50 -> "İyi iş, biraz daha gelişebilir."
            else -> "Devam et, pratikle daha iyi olacak."
        }
    }

    private fun saveResult() {
        binding.progressBarResult.visibility = View.VISIBLE

        repository.saveQuizResult(
            categoryId = args.categoryId,
            categoryTitle = args.categoryTitle,
            score = args.score,
            correctCount = args.correctCount,
            wrongCount = args.wrongCount,
            totalQuestion = args.totalQuestion,
            onSuccess = {
                binding.progressBarResult.visibility = View.GONE
                Toast.makeText(requireContext(), "Sonuç kaydedildi.", Toast.LENGTH_SHORT).show()
            },
            onError = { error ->
                binding.progressBarResult.visibility = View.GONE
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
