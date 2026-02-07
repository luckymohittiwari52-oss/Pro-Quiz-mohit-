package com.proquiz.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.proquiz.R
import com.proquiz.databinding.ActivityMainBinding
import com.proquiz.ui.adapter.QuizAdapter
import com.proquiz.ui.viewmodel.QuizListViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: QuizListViewModel by viewModels()
    private lateinit var quizAdapter: QuizAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeData()
    }

    private fun setupUI() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)

        quizAdapter = QuizAdapter { quiz ->
            val intent = Intent(this, QuizDetailActivity::class.java).apply {
                putExtra("quizId", quiz.id)
            }
            startActivity(intent)
        }

        binding.quizzesRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = quizAdapter
        }

        // Search
        binding.searchView.setOnQueryTextListener(
            object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean = false

                override fun onQueryTextChange(newText: String?): Boolean {
                    viewModel.updateSearchQuery(newText ?: "")
                    return true
                }
            }
        )

        // Category filter
        binding.categoryChip.setOnClickListener {
            showCategoryDialog()
        }
    }

    private fun showCategoryDialog() {
        lifecycleScope.launch {
            viewModel.categories.collectLatest { categories ->
                val items = listOf("All") + categories
                MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle("Select Category")
                    .setItems(items.toTypedArray()) { _, which ->
                        val selectedCategory = if (which == 0) null else items[which]
                        viewModel.selectCategory(selectedCategory)
                        binding.categoryChip.text = selectedCategory ?: "All Categories"
                    }
                    .show()
            }
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.quizzes.collectLatest { quizzes ->
                quizAdapter.submitList(quizzes)
                if (quizzes.isEmpty()) {
                    binding.emptyStateText.text = "No quizzes found"
                }
            }
        }
    }
}
