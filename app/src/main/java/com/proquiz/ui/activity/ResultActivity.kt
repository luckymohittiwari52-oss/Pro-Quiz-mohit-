package com.proquiz.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.proquiz.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val score = intent.getIntExtra("score", 0)
        val correctAnswers = intent.getIntExtra("correctAnswers", 0)
        val totalQuestions = intent.getIntExtra("totalQuestions", 0)
        val percentage = intent.getFloatExtra("percentage", 0f)
        val timeTaken = intent.getIntExtra("timeTaken", 0)
        val status = intent.getStringExtra("status") ?: "FAILED"

        displayResults(score, correctAnswers, totalQuestions, percentage, timeTaken, status)
    }

    private fun displayResults(
        score: Int,
        correctAnswers: Int,
        totalQuestions: Int,
        percentage: Float,
        timeTaken: Int,
        status: String
    ) {
        binding.apply {
            resultStatusText.text = status
            if (status == "PASSED") {
                resultStatusText.setTextColor(getColor(android.R.color.holo_green_dark))
            } else {
                resultStatusText.setTextColor(getColor(android.R.color.holo_red_dark))
            }

            scoreText.text = "$score%"
            correctAnswersText.text = "Correct Answers: $correctAnswers / $totalQuestions"
            percentageText.text = "Percentage: ${"%.2f".format(percentage)}%"

            val minutes = timeTaken / 60
            val seconds = timeTaken % 60
            timeTakenText.text = "Time Taken: ${minutes}m ${seconds}s"

            retakeButton.setOnClickListener {
                finish()
            }

            homeButton.setOnClickListener {
                val intent = Intent(this@ResultActivity, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}
