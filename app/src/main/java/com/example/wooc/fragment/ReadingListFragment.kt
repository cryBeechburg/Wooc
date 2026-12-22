package com.example.wooc.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wooc.CourseDetailActivity
import com.example.wooc.LoginActivity
import com.example.wooc.Wooc
import com.example.wooc.adapter.CourseAdapter
import com.example.wooc.databinding.FragmentReadingListBinding
import com.example.wooc.model.CourseList
import com.example.wooc.model.CourseResult
import com.example.wooc.network.RetrofitClient
import com.example.wooc.util.TokenManager
import kotlinx.coroutines.launch

class ReadingListFragment : Fragment() {

    private var _binding: FragmentReadingListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReadingListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadCourseList()
    }

    private fun loadCourseList() {
        lifecycleScope.launch {
            try {
                val mobToken = TokenManager.getToken(Wooc.context) ?: ""
                val response = RetrofitClient.apiService3.courseList(mobToken = mobToken)
                if (response.isSuccessful) {
                    val courseList = response.body()
                    if (courseList?.status?.code!=0){
                        context?.let { Toast.makeText(it, courseList?.status?.message, Toast.LENGTH_LONG).show() }
                        RetrofitClient.apiService2.logout(TokenManager.getToken(Wooc.context)?:"")
                        TokenManager.clearToken(Wooc.context)
                        TokenManager.clearDeviceId(Wooc.context)
                        toLoginActivity()
                    }
                    println(response.body())
                    val courses = courseList?.results?.result ?: emptyList()
//                    updateAdapter(courses.filter { it.termPanel.endTime > System.currentTimeMillis() })
                    updateAdapter(courses)
                } else {
                    Log.e("获取课程列表失败", "API error: ${response.code()}")
                    context?.let { Toast.makeText(it, "服务器响应失败: ${response.code()}", Toast.LENGTH_SHORT).show() }
                }



            } catch (e: Exception) {
                Log.e("加载课程列表失败", "Exception: ${e.message}")
                context?.let { Toast.makeText(it, "请检查网络连接!", Toast.LENGTH_SHORT).show() }
            }
        }
    }


    private fun updateAdapter(courseList: List<CourseResult>){
        if (courseList.isEmpty()) {
            binding.rvBooks.visibility = View.GONE
            binding.tvEmpty.visibility = View.VISIBLE
            return
        }
        binding.rvBooks.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE
        val adapter = CourseAdapter(courseList){ course ->
            val intent = Intent(requireContext(), CourseDetailActivity::class.java).apply {
                putExtra("course", course)
            }
            startActivity(intent)
        }
        binding.rvBooks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBooks.adapter = adapter
    }

    private fun toLoginActivity() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
