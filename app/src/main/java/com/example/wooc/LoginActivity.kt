package com.example.wooc

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.wooc.databinding.ActivityLoginBinding
import com.example.wooc.dialog.TwoButtonDialog
import com.example.wooc.model.DataSolution
import com.example.wooc.model.DecUserTokenData
import com.example.wooc.model.RawLoginParam
import com.example.wooc.model.VDFreq
import com.example.wooc.model.VdfParam
import com.example.wooc.network.RetrofitClient
import com.example.wooc.util.CryptoUtils
import com.example.wooc.util.GenerateP
import com.example.wooc.util.GenerateP.appId
import com.example.wooc.util.GenerateP.genUuid
import com.example.wooc.util.TokenManager
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (TokenManager.isTokenValid(this)) {
            startMainActivity()
            finish()
            return
        }

        // VDF风控校验
        lifecycleScope.launch(Dispatchers.Default) {
            val vdfbody = VDFreq(
                genUuid(true),
                appId
            )
            try {
                val response = RetrofitClient.apiService.VDF(vdfbody)

                if (response.isSuccessful) {
                    val resp = response.body()
                    print("返回body: ")
                    println(resp)
                    if (resp != null && resp.success) {
                        // 处理算力验证,信息都已存储在DataSolution
                        DataSolution.setPuzzleParam(resp)
                        DataSolution.PuzzleManager.answer = DataSolution.SolvePuzzle()
                    }
                }
            } catch (e: Exception){
                Log.e("算力验证请求失败", e.toString())
                e.printStackTrace()
            }
        }


        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()


            if (username.isEmpty()) {
                binding.etUsername.error = "请输入用户名"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.etPassword.error = "请输入密码"
                return@setOnClickListener
            }

            performLogin(username, password)
        }

        binding.btnHelp.setOnClickListener {
            TwoButtonDialog.create(
                context = this@LoginActivity,
                title = "登录说明",
                message = "1.目前只支持账号密码登录,如果忘记了自己去官网找回\n2.本应用完全免费!!!\n3.如遇bug请联系TG:@WireCoCo",
                leftText = "确定",
                rightText = "取消",
                onLeftClick = {},
                onRightClick = {}
            ).show()
        }
    }

    private fun performLogin(username: String, password: String) {

        GenerateP.setUnamePwd(username,password)

        lifecycleScope.launch {
            val checkBody = VDFreq(
                genUuid(true),
                appId
            )
            GenerateP.updateKey()
            try {
                val response = RetrofitClient.apiService.checkParam(checkBody)
                if (!response.isSuccessful || response.body()==null){
                    Toast.makeText(this@LoginActivity, "网络请求失败!!!", Toast.LENGTH_LONG).show()
                    return@launch
                }
                val checkResp = response.body()!!
                if (!response.body()!!.success){
                    Toast.makeText(this@LoginActivity, checkResp.msg, Toast.LENGTH_SHORT).show()
                    return@launch
                }
                // 身份验证成功凭证
                val userToken = DataSolution.DecForUserToken(checkResp)
                println(userToken)

                // 提交预token,并提供设备信息
                // 伪造设备信息
                TokenManager.updateDeviceId(this@LoginActivity,genUuid(false), GenerateP.genImei())
                val response2 = RetrofitClient.apiService2.login(userToken)
                if (!response2.isSuccessful || response2.body()==null){
                    Toast.makeText(this@LoginActivity,"网络请求失败!!", Toast.LENGTH_LONG).show()
                    return@launch
                }
                val resp2 = response2.body()!!
                if (resp2.code!=0){
                    Toast.makeText(this@LoginActivity,resp2.message, Toast.LENGTH_SHORT).show()
                    return@launch
                }
                println(resp2.results)
                // 保存token
                TokenManager.saveToken(this@LoginActivity,resp2.results.mobToken,resp2.results.memberVo.nickName,resp2.results.memberVo.studentNumber,resp2.results.memberVo.id)
                Toast.makeText(this@LoginActivity, "登录成功", Toast.LENGTH_SHORT).show()
//                setStudyParam()
                startMainActivity()
                finish()
            }catch (e: Exception){
                Log.e("登录流程异常", e.toString())
                Toast.makeText(this@LoginActivity, "请检查网络连接", Toast.LENGTH_SHORT).show()
            }
        }

    }

    private fun startMainActivity() {
        Intent(this, MainActivity::class.java).also {
            startActivity(it)
        }
    }


    private fun setStudyParam(){
        lifecycleScope.launch {

            // 获取二维码
            val response = RetrofitClient.apiService4.reqCode()
            if (!response.isSuccessful || response.body()?.code != 0) {
                TwoButtonDialog.create(
                    context = this@LoginActivity,
                    title = "提示",
                    message = "某些数据获取失败，方式二不可用",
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
                    context = this@LoginActivity,
                    title = "提示",
                    message = "某些数据获取失败，方式二不可用",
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
                    context = this@LoginActivity,
                    title = "提示",
                    message = "某些数据获取失败，方式二不可用",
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
                                context = this@LoginActivity,
                                title = "提示",
                                message = "某些数据获取失败，方式二不可用",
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
                    context = this@LoginActivity,
                    title = "提示",
                    message = "某些数据获取失败，方式二不可用",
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
