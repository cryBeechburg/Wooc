package com.example.wooc

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.view.ViewTreeObserver
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.wooc.R
import com.example.wooc.adapter.ExamAdapter
import com.example.wooc.adapter.QuizAdapter
import com.example.wooc.databinding.ActivityCourseDetailBinding
import com.example.wooc.model.CourseResult
import com.example.wooc.model.ExamData
import com.example.wooc.model.OneChapterData
import com.example.wooc.model.QuizsData
import com.example.wooc.network.RetrofitClient
import com.example.wooc.util.TokenManager
import kotlinx.coroutines.launch
import androidx.core.view.isNotEmpty
import com.example.wooc.dialog.TwoButtonDialog
import com.example.wooc.model.RawAnswerBody
import com.example.wooc.util.AnswerManager
import com.google.gson.Gson
import com.example.wooc.model.RespAnswerData
import com.example.wooc.model.TestData
import com.google.gson.JsonObject

class CourseDetailActivity: AppCompatActivity() {
    private lateinit var binding: ActivityCourseDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val course = intent.getSerializableExtra("course") as CourseResult

        supportActionBar?.title = course.name
        supportActionBar?.setDisplayHomeAsUpEnabled(true)


        Glide.with(this)
            .load(course.imgUrl.ifEmpty { R.drawable.error_img })
            .timeout(10000)
            .placeholder(R.drawable.ic_book_cover)
            .error(R.drawable.error_img)
            .into(binding.ivCover)

        binding.tvTitle.text = course.name
        binding.tvAuthor.text = "课程号：${course.shortName}"
        binding.tvCategory.text = "学校：${course.schoolPanel.name}"
        binding.tvDescription.text = "1.有些题目不显示说明有不支持的题型\n2.有两种获取答案的方式，推荐先尝试第一种\n3.答案获取成功检查后可以直接提交,不放心的点击查看保存答案后自己填\n4.如果题目仅有一次测试机会建议查看答案后自己对着做"

        lifecycleScope.launch {
            try {
                val mobToken = TokenManager.getToken(Wooc.context)?:""
                if (mobToken.isEmpty()){
                    TokenManager.clearToken(Wooc.context)
                    TokenManager.clearDeviceId(Wooc.context)
                    toLoginActivity()
                }
                val resp = RetrofitClient.apiService3.getChapterList(mobToken,course.termPanel.id,course.termPanel.courseId)
                if (resp.isSuccessful){
                    val response = resp.body()
                    if (response?.status?.code!=0){
                        this@CourseDetailActivity.let { Toast.makeText(it, response?.status?.message, Toast.LENGTH_LONG).show() }
                        RetrofitClient.apiService2.logout(TokenManager.getToken(Wooc.context)?:"")
                        TokenManager.clearToken(Wooc.context)
                        TokenManager.clearDeviceId(Wooc.context)
                        toLoginActivity()
                    }
                    println("章节: $response")
                    val chapters = response?.results?.termDto?.chapters ?: emptyList()
                    val hasQuizzes = chapters.flatMap { it.quizs?:emptyList() }.isNotEmpty()
                    val hasExams = chapters.mapNotNull { it.exam }.isNotEmpty()
                    setupQuizList(chapters)
                    setupExamList(chapters)
                    setupTabSwitch(hasQuizzes, hasExams)
                }else{
                    Log.e("服务器响应错误","${resp.code()}")
                }
            }catch (e: Exception){
                Log.e("获取课程章节失败!",e.toString())
                e.printStackTrace()
                Toast.makeText(this@CourseDetailActivity,"请检查网络连接!", Toast.LENGTH_LONG).show()
            }
        }

    }

    private fun toLoginActivity() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun setupQuizList(chapters: List<OneChapterData>) {
        val allQuizzes = chapters.flatMap { it.quizs?:emptyList() }
        if (allQuizzes.isEmpty()) {
            return
        }

        val adapter = QuizAdapter(
            allQuizzes,
            { quiz -> onStartQuizClicked(quiz) },
            { quiz -> onReviewQuizClicked(quiz) }
        )

        binding.rvQuizs.layoutManager = LinearLayoutManager(this)
        binding.rvQuizs.adapter = adapter
        updateRecyclerViewHeight(binding.rvQuizs)
    }

    private fun setupExamList(chapters: List<OneChapterData>) {
        val allExams = chapters.mapNotNull { it.exam }
        if (allExams.isEmpty()) {
            return
        }

        val adapter = ExamAdapter(
            allExams,
            { exam -> onStartExamClicked(exam) },
            { exam -> onReviewExamClicked(exam) }
        )

        binding.rvExams.layoutManager = LinearLayoutManager(this)
        binding.rvExams.adapter = adapter
        updateRecyclerViewHeight(binding.rvExams)
    }

    private fun updateRecyclerViewHeight(recyclerView: RecyclerView) {
        recyclerView.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                recyclerView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                if (recyclerView.visibility != View.VISIBLE) return
                var totalHeight = 0
                for (i in 0 until recyclerView.childCount) {
                    val child = recyclerView.getChildAt(i)
                    val params = child.layoutParams as RecyclerView.LayoutParams
                    totalHeight += child.height + params.topMargin + params.bottomMargin
                }
                val adapter = recyclerView.adapter
                if (adapter != null && adapter.itemCount > 0) {
                    val itemCount = adapter.itemCount
                    if (itemCount > recyclerView.childCount) {
                        val avgHeight = if (recyclerView.isNotEmpty()) totalHeight / recyclerView.childCount else 200
                        totalHeight = avgHeight * itemCount
                    }
                }
                if (totalHeight > 0) {
                    val params = recyclerView.layoutParams
                    params.height = totalHeight
                    recyclerView.layoutParams = params
                }
            }
        })
    }

    private fun setupTabSwitch(hasQuizzes: Boolean, hasExams: Boolean) {
        if (hasQuizzes) {
            binding.rvQuizs.visibility = View.VISIBLE
            binding.rvExams.visibility = View.GONE
            binding.tvQuizsEmpty.visibility = View.GONE
            binding.tvExamEmpty.visibility = View.GONE
        } else if (hasExams) {
            binding.rvQuizs.visibility = View.GONE
            binding.rvExams.visibility = View.VISIBLE
            binding.tvQuizsEmpty.visibility = View.GONE
            binding.tvExamEmpty.visibility = View.GONE
            binding.tabQuizs.isSelected = false
            binding.tabQuizs.setBackgroundResource(R.drawable.tab_unselected_bg)
            binding.tabExams.isSelected = true
            binding.tabExams.setBackgroundResource(R.drawable.tab_selected_bg)
        } else {
            binding.rvQuizs.visibility = View.GONE
            binding.rvExams.visibility = View.GONE
            binding.tvQuizsEmpty.visibility = View.VISIBLE
            binding.tvExamEmpty.visibility = View.GONE
        }

        binding.tabQuizs.setOnClickListener {
            if (!binding.tabQuizs.isSelected) {
                binding.tabQuizs.isSelected = true
                binding.tabQuizs.setBackgroundResource(R.drawable.tab_selected_bg)
                binding.tabExams.isSelected = false
                binding.tabExams.setBackgroundResource(R.drawable.tab_unselected_bg)

                if (hasQuizzes) {
                    binding.rvQuizs.visibility = View.VISIBLE
                    binding.rvExams.visibility = View.GONE
                    binding.tvQuizsEmpty.visibility = View.GONE
                } else {
                    binding.rvQuizs.visibility = View.GONE
                    binding.rvExams.visibility = View.GONE
                    binding.tvQuizsEmpty.visibility = View.VISIBLE
                }
                binding.tvExamEmpty.visibility = View.GONE
            }
        }

        binding.tabExams.setOnClickListener {
            if (!binding.tabExams.isSelected) {
                binding.tabExams.isSelected = true
                binding.tabExams.setBackgroundResource(R.drawable.tab_selected_bg)
                binding.tabQuizs.isSelected = false
                binding.tabQuizs.setBackgroundResource(R.drawable.tab_unselected_bg)

                if (hasExams) {
                    binding.rvQuizs.visibility = View.GONE
                    binding.rvExams.visibility = View.VISIBLE
                    binding.tvExamEmpty.visibility = View.GONE
                } else {
                    binding.rvQuizs.visibility = View.GONE
                    binding.rvExams.visibility = View.GONE
                    binding.tvExamEmpty.visibility = View.VISIBLE
                }
                binding.tvQuizsEmpty.visibility = View.GONE
            }
        }
    }

    private fun onStartQuizClicked(quiz: QuizsData) {
        Toast.makeText(this, "尝试提取测验答案: ${quiz.test.name}", Toast.LENGTH_SHORT).show()
        startTest(quiz)

    }

    private fun onReviewQuizClicked(quiz: QuizsData) {
        Toast.makeText(this, "尝试提取测验答案: ${quiz.test.name}", Toast.LENGTH_SHORT).show()
        startTest2(quiz)

    }

    private fun onStartExamClicked(exam: ExamData) {
        Toast.makeText(this, "尝试提取考试答案: ${exam.name}", Toast.LENGTH_SHORT).show()
        // 强转TestData
        val examQuizsData = TestData(
            id = exam.objectTestId,
            name = exam.name,
            trytime = exam.tryTime,
            usedTryCount = exam.usedTryCount,
            userScore = exam.userScore,
            totalScore = exam.totalScore
        )
        val examQuizs = QuizsData(
            test = examQuizsData
        )
        startTest(examQuizs)

    }

    private fun onReviewExamClicked(exam: ExamData) {
        Toast.makeText(this, "尝试提取考试答案: ${exam.name}", Toast.LENGTH_SHORT).show()
        // 强转TestData
        val examQuizsData = TestData(
            id = exam.objectTestId,
            name = exam.name,
            trytime = exam.tryTime,
            usedTryCount = exam.usedTryCount,
            userScore = exam.userScore,
            totalScore = exam.totalScore
        )
        val examQuizs = QuizsData(
            test = examQuizsData
        )
        startTest2(examQuizs)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish() // 关闭当前页面，返回上一页
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun subMitAnswer(jsonAnswer: String){
        lifecycleScope.launch {
            try {
                val mobToken = checkToken()
                val respSub = RetrofitClient.apiService3.submitAnswer(jsonAnswer, mobToken)
                if (respSub.isSuccessful){
                    val response = respSub.body()
                    Toast.makeText(this@CourseDetailActivity, "提交成功,msg:${response?.status?.message}",
                        Toast.LENGTH_SHORT).show()
                }else{
                    Toast.makeText(this@CourseDetailActivity,"提交失败,状态码:${respSub.code()}",
                        Toast.LENGTH_SHORT).show()
                }
            }catch (e: Exception){
                Log.e("提交失败",e.toString())
                e.printStackTrace()
            }
        }
    }

    fun checkToken(): String{
        val mobToken = TokenManager.getToken(Wooc.context) ?: ""
        if (mobToken.isEmpty()) {
            TokenManager.clearToken(Wooc.context)
            TokenManager.clearDeviceId(Wooc.context)
            toLoginActivity()
        }
        return mobToken
    }

    private fun startTest(quiz: QuizsData){
        lifecycleScope.launch {
            try {
                lateinit var answerFrame: AnswerManager
                val mobToken = TokenManager.getToken(Wooc.context) ?: ""
                if (mobToken.isEmpty()) {
                    TokenManager.clearToken(Wooc.context)
                    TokenManager.clearDeviceId(Wooc.context)
                    toLoginActivity()
                }
                // 请求答案框架
                val resp = RetrofitClient.apiService3.getAnswer(mobToken,quiz.test.id, exercise = false, withAnalyse = true)
                if (resp.isSuccessful){
                    val response = resp.body()
                    println("resp: $response")
                    if (response?.status?.code!=0){
                        Toast.makeText(this@CourseDetailActivity,"请求错误!:${response?.status?.message}", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    answerFrame = AnswerManager(response)
                }else{
                    Toast.makeText(this@CourseDetailActivity,"响应失败!: ${resp.code()}", Toast.LENGTH_SHORT).show()
                }

                // 请求正确答案
                val resp1 = RetrofitClient.apiService3.getAnswer(mobToken,quiz.test.id, exercise = true,withAnalyse = true)
                if (resp1.isSuccessful){
                    val response = resp1.body()
                    println("resp1: $response")
                    if (response?.status?.code!=0){
                        Toast.makeText(this@CourseDetailActivity,"请求错误!:${response?.status?.message}", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    // 更正测验名称
                    response.results.mocPaperDto.tname = answerFrame.rawAnswer.tname
                    if (answerFrame.uploadAnswer(response)){
                        val formatedAnswer = Gson().toJson(answerFrame.rawAnswer)
                        println(formatedAnswer)
                        TwoButtonDialog.create(
                            context = this@CourseDetailActivity,
                            title = "提交提示",
                            message = "$formatedAnswer",
                            leftText = "查看",
                            rightText = "提交",
                            onLeftClick = {
                                AnswerDisplayActivity.setAnswerData(response)
                                startActivity(Intent(this@CourseDetailActivity, AnswerDisplayActivity::class.java))
                            },
                            onRightClick = {
                                subMitAnswer(formatedAnswer)
                            }
                        ).show()
                    }else{
                        TwoButtonDialog.create(
                            context = this@CourseDetailActivity,
                            title = "请勿提交",
                            message = "可能的原因:\n1.有不支持的题型\n2.未正确获取答案，请尝试方案二",
                            leftText = "取消",
                            rightText = "确定",
                            onLeftClick = {
                                println("取消")
                            },
                            onRightClick = { println("确定") }
                        ).show()
                    }
                }


            }catch (e: Exception){
                Log.e("回调处理出错",e.toString())
                e.printStackTrace()
            }
        }
    }



    private fun startTest2(quiz: QuizsData){

        lifecycleScope.launch {
            var aid: Long
            try {
                lateinit var answerFrame: AnswerManager
                val mobToken = TokenManager.getToken(Wooc.context) ?: ""
                if (mobToken.isEmpty()) {
                    TokenManager.clearToken(Wooc.context)
                    TokenManager.clearDeviceId(Wooc.context)
                    toLoginActivity()
                }
                // 请求答案框架
                val resp = RetrofitClient.apiService3.getAnswer(mobToken,quiz.test.id, exercise = false, withAnalyse = true)
                if (resp.isSuccessful){
                    val response = resp.body()
                    println("resp: $response")
                    if (response?.status?.code!=0){
                        Toast.makeText(this@CourseDetailActivity,"请求错误!:${response?.status?.message}", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    aid = response.results.mocPaperDto.aid
                    answerFrame = AnswerManager(response)
                }else{
                    Toast.makeText(this@CourseDetailActivity,"响应失败!: ${resp.code()}", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // 请求正确答案
                val resp1 = RetrofitClient.apiService3.getAnswer(mobToken,quiz.test.id, exercise = false,withAnalyse = true,aid=aid.toString())
                if (resp1.isSuccessful){
                    val response = resp1.body()
                    println("resp1: $response")
                    if (response?.status?.code!=0){
                        Toast.makeText(this@CourseDetailActivity,"请求错误!:${response?.status?.message}", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    // 更正测验名称
                    response.results.mocPaperDto.tname = answerFrame.rawAnswer.tname
                    if (answerFrame.uploadAnswer(response)){
                        val formatedAnswer = Gson().toJson(answerFrame.rawAnswer)
                        println(formatedAnswer)
                        TwoButtonDialog.create(
                            context = this@CourseDetailActivity,
                            title = "提交提示",
                            message = "$formatedAnswer",
                            leftText = "查看",
                            rightText = "提交",
                            onLeftClick = {
                                AnswerDisplayActivity.setAnswerData(response)
                                startActivity(Intent(this@CourseDetailActivity, AnswerDisplayActivity::class.java))
                            },
                            onRightClick = {
                                subMitAnswer(formatedAnswer)
                            }
                        ).show()
                    }else{
                        TwoButtonDialog.create(
                            context = this@CourseDetailActivity,
                            title = "请勿提交",
                            message = "可能的原因:\n1.有不支持的题型\n2.未正确获取答案，请尝试其他方案或等待更新",
                            leftText = "取消",
                            rightText = "确定",
                            onLeftClick = {
                                println("取消")
                            },
                            onRightClick = { println("确定") }
                        ).show()
                    }
                }


            }catch (e: Exception){
                Log.e("回调处理出错",e.toString())
                e.printStackTrace()
            }
        }
    }




}