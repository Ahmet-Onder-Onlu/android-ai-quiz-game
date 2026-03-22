package com.example.bilgiarenasi.ui.quiz

import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.bilgiarenasi.R
import com.example.bilgiarenasi.data.model.QuestionModel
import com.example.bilgiarenasi.data.repository.GameRepository
import com.example.bilgiarenasi.databinding.FragmentQuizBinding

class QuizFragment : Fragment(R.layout.fragment_quiz) {

    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!

    private val args: QuizFragmentArgs by navArgs()
    private val repository = GameRepository()

    private var questionList: List<QuestionModel> = emptyList()
    private var currentQuestionIndex = 0

    private var score = 0
    private var correctCount = 0
    private var wrongCount = 0

    private var countDownTimer: CountDownTimer? = null
    private val questionDurationMillis = 15000L
    private var isAnswered = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentQuizBinding.bind(view)

        loadQuestions()
    }

    private fun loadQuestions() {
        binding.progressBarQuiz.visibility = View.VISIBLE

        repository.getQuestionsByCategory(
            categoryId = args.categoryId,
            onSuccess = { questions ->
                binding.progressBarQuiz.visibility = View.GONE
                questionList = questions

                if (questionList.isEmpty()) {
                    Toast.makeText(requireContext(), "Bu kategoride soru yok.", Toast.LENGTH_SHORT).show()
                    return@getQuestionsByCategory
                }

                showQuestion()
            },
            onError = { error ->
                binding.progressBarQuiz.visibility = View.GONE
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun showQuestion() {
        resetOptionButtons()

        isAnswered = false

        val question = questionList[currentQuestionIndex]

        binding.tvQuizCategory.text = args.categoryTitle
        binding.tvQuestionCounter.text = "Soru ${currentQuestionIndex + 1}/${questionList.size}"
        binding.tvQuestionText.text = question.questionText
        binding.tvCurrentScore.text = "Puan: $score"

        binding.btnOptionA.text = "A) ${question.optionA}"
        binding.btnOptionB.text = "B) ${question.optionB}"
        binding.btnOptionC.text = "C) ${question.optionC}"
        binding.btnOptionD.text = "D) ${question.optionD}"

        binding.btnOptionA.setOnClickListener { handleAnswer("A") }
        binding.btnOptionB.setOnClickListener { handleAnswer("B") }
        binding.btnOptionC.setOnClickListener { handleAnswer("C") }
        binding.btnOptionD.setOnClickListener { handleAnswer("D") }

        startTimer()
    }

    private fun startTimer() {
        countDownTimer?.cancel()

        countDownTimer = object : CountDownTimer(questionDurationMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                binding.tvTimer.text = "Kalan Süre: $seconds"
            }

            override fun onFinish() {
                if (!isAnswered) {
                    wrongCount++
                    binding.tvTimer.text = "Süre doldu!"
                    disableOptions()
                    showCorrectAnswer(questionList[currentQuestionIndex].correctOption)

                    Handler(Looper.getMainLooper()).postDelayed({
                        goNextQuestionOrResult()
                    }, 1200)
                }
            }
        }.start()
    }

    private fun handleAnswer(selectedOption: String) {
        if (isAnswered) return

        isAnswered = true
        countDownTimer?.cancel()
        disableOptions()

        val currentQuestion = questionList[currentQuestionIndex]
        val isCorrect = selectedOption == currentQuestion.correctOption

        if (isCorrect) {
            correctCount++
            score += 10
            highlightSelectedButton(selectedOption, R.color.correct_green)
            Toast.makeText(requireContext(), "Doğru! +10 puan", Toast.LENGTH_SHORT).show()
        } else {
            wrongCount++
            highlightSelectedButton(selectedOption, R.color.wrong_red)
            showCorrectAnswer(currentQuestion.correctOption)
            Toast.makeText(requireContext(), "Yanlış!", Toast.LENGTH_SHORT).show()
        }

        binding.tvCurrentScore.text = "Puan: $score"

        Handler(Looper.getMainLooper()).postDelayed({
            goNextQuestionOrResult()
        }, 1200)
    }

    private fun goNextQuestionOrResult() {
        currentQuestionIndex++

        if (currentQuestionIndex < questionList.size) {
            showQuestion()
        } else {
            goToResult()
        }
    }

    private fun goToResult() {
        val successPercentage =
            if (questionList.isNotEmpty()) (correctCount * 100) / questionList.size else 0

        val action = QuizFragmentDirections.actionQuizFragmentToResultFragment(
            categoryId = args.categoryId,
            categoryTitle = args.categoryTitle,
            score = score,
            correctCount = correctCount,
            wrongCount = wrongCount,
            totalQuestion = questionList.size,
            successPercentage = successPercentage
        )
        findNavController().navigate(action)
    }

    private fun disableOptions() {
        binding.btnOptionA.isEnabled = false
        binding.btnOptionB.isEnabled = false
        binding.btnOptionC.isEnabled = false
        binding.btnOptionD.isEnabled = false
    }

    private fun enableOptions() {
        binding.btnOptionA.isEnabled = true
        binding.btnOptionB.isEnabled = true
        binding.btnOptionC.isEnabled = true
        binding.btnOptionD.isEnabled = true
    }

    private fun resetOptionButtons() {
        enableOptions()

        val defaultColor = ContextCompat.getColor(requireContext(), R.color.purple_500)

        binding.btnOptionA.setBackgroundColor(defaultColor)
        binding.btnOptionB.setBackgroundColor(defaultColor)
        binding.btnOptionC.setBackgroundColor(defaultColor)
        binding.btnOptionD.setBackgroundColor(defaultColor)
    }

    private fun highlightSelectedButton(option: String, colorRes: Int) {
        val color = ContextCompat.getColor(requireContext(), colorRes)

        when (option) {
            "A" -> binding.btnOptionA.setBackgroundColor(color)
            "B" -> binding.btnOptionB.setBackgroundColor(color)
            "C" -> binding.btnOptionC.setBackgroundColor(color)
            "D" -> binding.btnOptionD.setBackgroundColor(color)
        }
    }

    private fun showCorrectAnswer(correctOption: String) {
        highlightSelectedButton(correctOption, R.color.correct_green)
    }

    override fun onDestroyView() {
        countDownTimer?.cancel()
        super.onDestroyView()
        _binding = null
    }
}
