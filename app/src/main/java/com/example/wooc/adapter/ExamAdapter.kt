package com.example.wooc.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wooc.R
import com.example.wooc.model.ExamData

class ExamAdapter(
    private val examList: List<ExamData>,
    private val onStartClicked: (ExamData) -> Unit,
    private val onReviewClicked: (ExamData) -> Unit
): RecyclerView.Adapter<ExamAdapter.ExamViewHolder>() {

    class ExamViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tv_exam_name)
        val tvTryTime: TextView = itemView.findViewById(R.id.tv_try_time)
        val tvUserTryCount: TextView = itemView.findViewById(R.id.tv_user_try_count)
        val tvScore: TextView = itemView.findViewById(R.id.tv_score)
        val btnStart: Button = itemView.findViewById(R.id.btn_start)
        val btnReview: Button = itemView.findViewById(R.id.btn_review)
    }

    override fun onCreateViewHolder(p0: ViewGroup, p1: Int): ExamViewHolder {
        val binding = LayoutInflater.from(p0.context)
                .inflate(R.layout.item_exam, p0, false)
        return ExamViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExamViewHolder, position: Int) {
        val exam = examList[position]
        holder.tvName.text = exam.name
        holder.tvTryTime.text = "尝试次数：${exam.tryTime}"
        holder.tvUserTryCount.text = "已使用次数：${exam.usedTryCount}"
        holder.tvScore.text = "得分：${exam.userScore}/${exam.totalScore}"

        holder.btnStart.setOnClickListener {
            onStartClicked(exam)
        }

        holder.btnReview.setOnClickListener {
            onReviewClicked(exam)
        }
    }

    override fun getItemCount(): Int = examList.size
}