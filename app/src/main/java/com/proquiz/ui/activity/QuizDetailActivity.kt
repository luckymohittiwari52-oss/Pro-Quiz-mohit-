package com.proquiz.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.proquiz.R
import com.proquiz.databinding.ActivityQuizDetailBinding
import com.proquiz.ui.adapter.AttemptHistoryAdapter
import com.proquiz.ui.viewmodel.QuizDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class QuizDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizDetailBinding
    private val viewModel: QuizDetailViewModel by viewModels()
    private lateinit var attemptAdapter: AttemptHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val quizId = intent.getIntExtra("quizId", -1)
        if (quizId != -1) {
            viewModel.setQuizId(quizId)
        }

        setupUI()
        observeData()
    }

    private fun setupUI() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        attemptAdapter = AttemptHistoryAdapter()
        binding.attemptsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@QuizDetailActivity)
            adapter = attemptAdapter
        }

        binding.startQuizButton.setOnClickListener {
            val quizId = intent.getIntExtra("quizId", -1)
            if (quizId != -1) {
                val intent = Intent(this, QuizTakingActivity::class.java).apply {
                    putExtra("quizId", quizId)
                }
                startActivity(intent)
            }
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.quizWithQuestions.collectLatest { quizData ->
                if (quizData != null) {
                    val quiz = quizData.quiz
                    binding.apply {
                        quizTitle.text = quiz.title
                        quizDescription.text = quiz.description
                        categoryText.text = "Category: ${quiz.category}"
                        difficultyText.text = "Difficulty: ${quiz.difficulty}"
                        questionsCountText.text = "Questions: ${quiz.totalQuestions}"
                        durationText.text = "Duration: ${quiz.duration / 60} minutes"
                        passingScoreText.text = "Passing Score: ${quiz.passingScore}%"
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.statistics.collectLatest { stats ->
                if (stats != null) {
                    binding.apply {
                        totalAttemptsText.text = "Total Attempts: ${stats.totalAttempts}"
                        bestScoreText.text = "Best Score: ${stats.bestScore}%"
                        avgScoreText.text = String.format("Avg Score: %.1f%%", stats.averageScore)
                        passedText.text = "Passed: ${stats.passCount}"
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.attempts.collectLatest { attempts ->
                attemptAdapter.submitList(attempts)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
