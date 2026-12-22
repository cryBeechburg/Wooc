package com.example.wooc.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.wooc.R
import com.example.wooc.model.CourseList
import com.example.wooc.model.CourseResult
import okio.Inflater

class CourseAdapter(
    private val courseList: List<CourseResult>,
    private val onItemClicked: (CourseResult) -> Unit
): RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {

    class CourseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.tv_title)
        val school: TextView = itemView.findViewById(R.id.tv_author)
        val ivCover: ImageView = itemView.findViewById(R.id.iv_cover)
    }

    override fun onCreateViewHolder(p0: ViewGroup, p1: Int): CourseViewHolder {
        val binding = LayoutInflater.from(p0.context)
                .inflate(R.layout.item_course,p0,false)
        return CourseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        val course = courseList[position]
        holder.name.text = course.name
        holder.school.text = course.schoolPanel.name
        Glide.with(holder.itemView.context)
            .load(course.imgUrl.ifEmpty { R.drawable.ic_book_cover })
            .timeout(10000)
            .placeholder(R.drawable.ic_book_cover)
            .error(R.drawable.error_img)
            .into(holder.ivCover)

        holder.itemView.setOnClickListener {
            onItemClicked(course)
        }
    }

    override fun getItemCount(): Int = courseList.size
}