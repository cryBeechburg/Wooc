package com.example.wooc.adapter

import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wooc.R
import com.example.wooc.model.ObjectiveQListType

class AnswerAdapter(
    private val questionList: List<ObjectiveQListType>
) : RecyclerView.Adapter<AnswerAdapter.AnswerViewHolder>() {

    class AnswerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvQuestion: TextView = itemView.findViewById(R.id.tv_question)
        val tvAnswer: TextView = itemView.findViewById(R.id.tv_answer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnswerViewHolder {
        val binding = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_answer, parent, false)
        return AnswerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AnswerViewHolder, position: Int) {
        val question = questionList[position]
        holder.tvQuestion.text = stripHtml(question.plainTextTitle)

        val answerText = if (question.optionDtos.isNullOrEmpty()) {
            question.stdAnswer ?: "未获取到答案!"
        } else {
            question.optionDtos
                .filter { it.answer == true }
                .mapNotNull { it.content }
                .joinToString("; ")
                .ifEmpty { question.stdAnswer ?: "未获取到答案!" }
        }
        if (answerText.contains("http")){
            holder.tvAnswer.text = "答案: ${answerText}"
        }else{
            holder.tvAnswer.text = "答案: ${stripHtml(answerText)}"
        }
    }

    private fun stripHtml(html: String): String {
        return Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY).toString().trim()
    }

    override fun getItemCount(): Int = questionList.size
}