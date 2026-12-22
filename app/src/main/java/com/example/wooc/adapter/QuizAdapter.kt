package com.example.wooc.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wooc.R
import com.example.wooc.model.QuizsData

class QuizAdapter(
    private val quizList: List<QuizsData>,
    private val onStartClicked: (QuizsData) -> Unit,
    private val onReviewClicked: (QuizsData) -> Unit
): RecyclerView.Adapter<QuizAdapter.QuizViewHolder>() {

    class QuizViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tv_quiz_name)
        val tvTryTime: TextView = itemView.findViewById(R.id.tv_try_time)
        val tvUserTryCount: TextView = itemView.findViewById(R.id.tv_user_try_count)
        val tvScore: TextView = itemView.findViewById(R.id.tv_score)
        val btnStart: Button = itemView.findViewById(R.id.btn_start)
        val btnReview: Button = itemView.findViewById(R.id.btn_review)
    }

    override fun onCreateViewHolder(p0: ViewGroup, p1: Int): QuizViewHolder {
        val binding = LayoutInflater.from(p0.context)
                .inflate(R.layout.item_quiz, p0, false)
        return QuizViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        val quiz = quizList[position]
        val test = quiz.test
        holder.tvName.text = test.name
        holder.tvTryTime.text = "尝试次数：${test.trytime}"
        holder.tvUserTryCount.text = "已使用次数：${test.usedTryCount}"
        holder.tvScore.text = "得分：${test.userScore}/${test.totalScore}"

        holder.btnStart.setOnClickListener {
            onStartClicked(quiz)
        }

        holder.btnReview.setOnClickListener {
            onReviewClicked(quiz)
        }
    }

    override fun getItemCount(): Int = quizList.size
}