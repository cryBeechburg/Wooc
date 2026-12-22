package com.example.wooc

import android.annotation.SuppressLint
import android.content.Intent
import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.example.wooc.dialog.TwoButtonDialog
import com.example.wooc.network.RetrofitClient
import kotlinx.coroutines.*

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    private val prefs by lazy {
        getSharedPreferences("wooc_prefs", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkServerAndProceed()
    }

    private fun checkServerAndProceed() {
        lifecycleScope.launch {
            // 此处可添加进入校验
            proceedToNext()
        }
    }

    private fun showDialog1() {
        TwoButtonDialog.create(
            context = this@SplashActivity,
            title = "服务器出问题了",
            message = "当你看到这句话,说明我服务器崩了或者没钱续费服务器了",
            leftText = "古月",
            rightText = "方源",
            onLeftClick = {
                finish()
            },
            onRightClick = {
                finish()
            }
        ).show()
    }

    private fun showDialog2(msg: String) {
        TwoButtonDialog.create(
            context = this@SplashActivity,
            title = "公告",
            message = msg,
            leftText = "好的",
            rightText = "好的",
            onLeftClick = {
                finish()
            },
            onRightClick = {
                proceedToNext()
            }
        ).show()
    }

    private fun proceedToNext() {
        if (prefs.getBoolean("disclaimer_accepted", false)) {
            navigateToMain()
        } else {
            showDisclaimerDialog()
        }
    }

    private fun showDisclaimerDialog() {
        TwoButtonDialog.create(
            context = this,
            title = "使用声明",
            message = "1.本应用仅供学习交流使用,请勿用于商业或非法用途\n2.使用本应用导致的任何后果本人概不负责!!!\n3.本应用仅供个人学习和研究使用,请勿传播,并在下载后24h内删除",
            leftText = "取消",
            rightText = "同意",
            onLeftClick = {
                finish()
            },
            onRightClick = {
                prefs.edit().putBoolean("disclaimer_accepted", true).apply()
                navigateToMain()
            },
            cancelable = false,
            cancelOnTouchOutside = false
        ).show()
    }

    private fun navigateToMain() {
        CoroutineScope(Dispatchers.Main).launch {
            delay(1500)
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            finish()
        }
    }
}