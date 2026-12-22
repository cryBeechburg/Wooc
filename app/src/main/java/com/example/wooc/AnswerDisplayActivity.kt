package com.example.wooc

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wooc.adapter.AnswerAdapter
import com.example.wooc.databinding.ActivityAnswerDisplayBinding
import com.example.wooc.model.RespAnswerData
import com.google.gson.Gson

class AnswerDisplayActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAnswerDisplayBinding

    companion object {
        private var pendingAnswerData: RespAnswerData? = null

        fun setAnswerData(data: RespAnswerData) {
            pendingAnswerData = data
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnswerDisplayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val answerData = pendingAnswerData
        pendingAnswerData = null

        if (answerData == null) {
            finish()
            return
        }

        setupToolbar(answerData)
        setupRecyclerView(answerData)
    }

    private fun setupToolbar(answerData: RespAnswerData) {
        binding.toolbar.title = answerData.results.mocPaperDto.tname ?: "无测验名称"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView(answerData: RespAnswerData) {
        val questionList = answerData.results.mocPaperDto.objectiveQList

        binding.tvTitle.text = answerData.results.mocPaperDto.tname ?: "无测验名称"

        val adapter = AnswerAdapter(questionList)
        binding.rvAnswers.layoutManager = LinearLayoutManager(this)
        binding.rvAnswers.adapter = adapter
    }
}