package com.proquiz.ui.activity

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.proquiz.R
import com.proquiz.databinding.ActivityQuizTakingBinding
import com.proquiz.ui.adapter.AnswerOptionsAdapter
import com.proquiz.ui.viewmodel.QuizTakingViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class QuizTakingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizTakingBinding
    private val viewModel: QuizTakingViewModel by viewModels()
    private lateinit var optionsAdapter: AnswerOptionsAdapter
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizTakingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val quizId = intent.getIntExtra("quizId", -1)
        if (quizId != -1) {
            viewModel.initializeQuiz(quizId)
        }

        setupUI()
        observeData()
    }

    private fun setupUI() {
        setSupportActionBar(binding.toolbar)

        optionsAdapter = AnswerOptionsAdapter { selectedAnswer ->
            viewModel.getCurrentQuestion()?.let { question ->
                viewModel.selectAnswer(question.id, selectedAnswer)
            }
        }

        binding.optionsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@QuizTakingActivity)
            adapter = optionsAdapter
        }

        binding.previousButton.setOnClickListener {
            viewModel.previousQuestion()
        }

        binding.nextButton.setOnClickListener {
            viewModel.nextQuestion()
        }

        binding.submitButton.setOnClickListener {
            showSubmitConfirmation()
        }

        binding.toolbar.setNavigationOnClickListener {
            showExitConfirmation()
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.currentQuestionIndex.collectLatest { index ->
                val question = viewModel.getCurrentQuestion()
                if (question != null) {
                    binding.questionText.text = question.questionText
                    binding.questionNumberText.text = "Question ${index + 1}"

                    val options = listOf(
                        question.optionA,
                        question.optionB,
                        question.optionC,
                        question.optionD
                    )
                    optionsAdapter.submitList(options)

                    val selectedAnswer = viewModel.selectedAnswers.value[question.id]
                    optionsAdapter.setSelectedAnswer(selectedAnswer)

                    binding.progressBar.progress = viewModel.getProgressPercentage()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.timeRemaining.collectLatest { seconds ->
                val minutes = seconds / 60
                val secs = seconds % 60
                binding.timerText.text = String.format("%02d:%02d", minutes, secs)

                if (seconds <= 60) {
                    binding.timerText.setTextColor(getColor(android.R.color.holo_red_dark))
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isQuizCompleted.collectLatest { isCompleted ->
                if (isCompleted) {
                    showResultsDialog()
                }
            }
        }
    }

    private fun startTimer(durationSeconds: Int) {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer((durationSeconds * 1000).toLong(), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = (millisUntilFinished / 1000).toInt()
                viewModel.updateTimeRemaining(seconds)
            }

            override fun onFinish() {
                viewModel.updateTimeRemaining(0)
            }
        }.start()
    }

    private fun showSubmitConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Submit Quiz")
            .setMessage("Are you sure you want to submit? You cannot change answers after submission.")
            .setPositiveButton("Submit") { _, _ ->
                lifecycleScope.launch {
                    val result = viewModel.submitQuiz()
                    if (result != null) {
                        navigateToResult(result)
                    } else {
                        Toast.makeText(
                            this@QuizTakingActivity,
                            "Error submitting quiz",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showExitConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Exit Quiz")
            .setMessage("Your progress will be lost. Are you sure?")
            .setPositiveButton("Exit") { _, _ ->
                finish()
            }
            .setNegativeButton("Continue", null)
            .show()
    }

    private fun showResultsDialog() {
        // Results will be shown in ResultActivity
    }

    private fun navigateToResult(result: Map<String, Any>) {
        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra("score", result["score"] as Int)
            putExtra("correctAnswers", result["correctAnswers"] as Int)
            putExtra("totalQuestions", result["totalQuestions"] as Int)
            putExtra("percentage", result["percentage"] as Float)
            putExtra("timeTaken", result["timeTaken"] as Int)
            putExtra("status", result["status"] as String)
        }
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
