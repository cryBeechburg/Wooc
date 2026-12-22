package com.example.wooc

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.wooc.databinding.ActivityMainBinding
import com.example.wooc.dialog.TwoButtonDialog
import com.example.wooc.fragment.ProfileFragment
import com.example.wooc.fragment.ReadingListFragment
import com.example.wooc.network.RetrofitClient
import com.example.wooc.util.TokenManager
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.http.POST

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val readingListFragment = ReadingListFragment()
    private val profileFragment = ProfileFragment()
    private var currentFragment: Fragment = readingListFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (!TokenManager.isTokenValid(this)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setupBottomNavigation()
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, readingListFragment)
                .add(R.id.fragment_container, profileFragment)
                .hide(profileFragment)
                .commit()
        }
//        setStudyParam()

    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_reading -> {
                    switchFragment(readingListFragment)
                    true
                }
                R.id.nav_profile -> {
                    switchFragment(profileFragment)
                    true
                }
                else -> false
            }
        }
    }

    private fun switchFragment(fragment: Fragment) {
        if (currentFragment === fragment) return
        supportFragmentManager.beginTransaction()
            .hide(currentFragment)
            .show(fragment)
            .commit()
        currentFragment = fragment
    }

    override fun onResume() {
        super.onResume()
        if (!TokenManager.isTokenValid(this)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }


    // 网页扫码登录协助获取课程信息，交叉验证
    private fun setStudyParam(){
        lifecycleScope.launch {

            // 获取二维码
            val response = RetrofitClient.apiService4.reqCode()
            if (!response.isSuccessful || response.body()?.code != 0) {
                TwoButtonDialog.create(
                    context = this@MainActivity,
                    title = "提示",
                    message = "数据获取失败，方式二不可用",
                    leftText = "大爱",
                    rightText = "仙尊",
                    onLeftClick = {
                        return@create
                    },
                    onRightClick = {
                        return@create
                    }
                ).show()
                return@launch
            }
            val pollKey = response.body()!!.result.pollKey
            println("pollKey: $pollKey")
            // 扫码
            val responseScan = RetrofitClient.apiService3.scanCode(pollKey)
            if (!responseScan.isSuccessful || responseScan.body()?.status?.code != 0) {
                TwoButtonDialog.create(
                    context = this@MainActivity,
                    title = "提示",
                    message = "数据获取失败，方式二不可用",
                    leftText = "大爱",
                    rightText = "仙尊",
                    onLeftClick = {
                        return@create
                    },
                    onRightClick = {
                        return@create
                    }
                ).show()
                return@launch
            }
            println("responseScan: ${responseScan.body()}")
            // 确认
            val responseConfirm = RetrofitClient.apiService3.confirmLog(pollKey)
            if (!responseScan.isSuccessful || responseScan.body()?.status?.code != 0) {
                TwoButtonDialog.create(
                    context = this@MainActivity,
                    title = "提示",
                    message = "数据获取失败，方式二不可用",
                    leftText = "大爱",
                    rightText = "仙尊",
                    onLeftClick = {
                        return@create
                    },
                    onRightClick = {
                        return@create
                    }
                ).show()
                return@launch
            }
            println("responseConfirm: ${responseConfirm.body()}")

            // 监听扫码情况
            var exchangeToken: String?=null
            var studyWtr: String?=null
            val maxTime = 5
            var currentTime = 0

            while (exchangeToken == null && currentTime < maxTime) {
                currentTime++
                try {
                    val responseCheck = RetrofitClient.apiService4.checkCode(pollKey)
                    println("listening: ${responseCheck.body()}")
                    if (responseCheck.isSuccessful || responseCheck.body()?.code==0) {
                        exchangeToken = responseCheck.body()?.result?.token
                        println("exchangeToken: $exchangeToken")
                        val setCookies = responseCheck.headers().values("Set-Cookie")
                        for (setCookieStr in setCookies) {
                            if (setCookieStr.startsWith("STUDY_WTR=")) {
                                studyWtr = setCookieStr.split(";")[0].trim()
                                break
                            }
                        }
                        if (studyWtr==null){
                            TwoButtonDialog.create(
                                context = this@MainActivity,
                                title = "提示",
                                message = "数据获取失败，方式二不可用",
                                leftText = "大爱",
                                rightText = "仙尊",
                                onLeftClick = {
                                    return@create
                                },
                                onRightClick = {
                                    return@create
                                }
                            ).show()
                            return@launch
                        }

                    }else{
                        return@launch
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    return@launch
                }
                if (exchangeToken == null && currentTime < maxTime) {
                    delay(1000)
                }
            }
            println("studyWtr: $studyWtr")

            // 换取令牌
            val responseExchange = RetrofitClient.apiService4.exchangePassport(exchangeToken?:"",studyWtr?:"")
            println("responseExchange: ${responseExchange.body()}")
            if (!responseExchange.isSuccessful){
                TwoButtonDialog.create(
                    context = this@MainActivity,
                    title = "提示",
                    message = "数据获取失败，方式二不可用",
                    leftText = "大爱",
                    rightText = "仙尊",
                    onLeftClick = {
                        return@create
                    },
                    onRightClick = {
                        return@create
                    }
                ).show()
                return@launch
            }
            println("sess: ${TokenManager.getStudySess(Wooc.context)}")
        }
    }

}
