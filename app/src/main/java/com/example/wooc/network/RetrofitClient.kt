package com.example.wooc.network

import android.app.Application
import com.example.wooc.Wooc
import com.example.wooc.util.GenerateP
import com.example.wooc.util.TokenManager
import okhttp3.Address
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import kotlin.io.encoding.Base64

object RetrofitClient {

    private const val BASE_URL = "https://sdk.reg.163.com/"

    private const val REAL_LOGIN = "https://www.icourse163.org/"
    private const val COURSE_URL = "https://www.icourse163.org/"

    private val appId = "b86b0dde87b086504ddbdf31cef6c461"


    private val okHttpClientForLogin: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .addInterceptor { chain ->
                val origin = chain.request()
                val url = origin.url.toString()
                println(url)
                val requestBuilder = origin.newBuilder()
                requestBuilder.addHeader("p3",appId)
                // p1、p2生成,此处更新一次key_iv
                GenerateP.updateKey()

                when{
                    url.contains("/comp/v1/qy") -> {
                        requestBuilder.addHeader("p1", GenerateP.GenVdfP1())
                        requestBuilder.addHeader("p2", GenerateP.GenP2())

                    }
                    url.contains("mob/pwd/v1/login") -> {
                        requestBuilder.addHeader("p1", GenerateP.GenCheckP1())
                        requestBuilder.addHeader("p2", GenerateP.GenP2())

                    }

                    else -> {
                        println("未通过拦截器添加请求头")
                    }
                }

                requestBuilder.header("Content-Type", "application/json")
                requestBuilder.header("Connection", "close")
                requestBuilder.addHeader("User-Agent","Dalvik/2.1.0 (Linux; U; Android 13; MEIZU 18X Build/TKQ1.221114.001)")
                chain.proceed(requestBuilder.build())
            }
            .build()
    }


    private val okHttpClientForRealLogin: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .addInterceptor { chain ->
                val originreq = chain.request()
                val url = originreq.url.toString()
                val requestBuilder = originreq.newBuilder()

                when {
                    url.contains("passport/ursCellphoneLogin/v1") -> {
                        requestBuilder.addHeader("edu-product-type","mooc")
                        requestBuilder.addHeader("edu-app-type","android")
                        requestBuilder.addHeader("eds-scope", android.util.Base64.encodeToString("""{"scope":{"applicationId":"ucmooc","sceneId":0,"sceneType":0}}""".toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP))
                        requestBuilder.addHeader("edu-app-version","5.5.4")
                        requestBuilder.addHeader("event-distinct-id","")
                        requestBuilder.addHeader("edu-app-channel","ucmooc_store_huawei")
                        requestBuilder.addHeader("imei", TokenManager.getIMEI(Wooc.context)?:"")
                        requestBuilder.addHeader("device-id", TokenManager.getDeviceId(Wooc.context)?:"")
                        requestBuilder.header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                        requestBuilder.header("Connection", "Keep-Alive")
                        requestBuilder.addHeader("Host", "www.icourse163.org")
                    }
                    url.contains("logout") -> {
                        requestBuilder.addHeader("edu-product-type","mooc")
                        requestBuilder.addHeader("edu-app-type","android")
                        requestBuilder.addHeader("eds-scope", android.util.Base64.encodeToString("""{"scope":{"applicationId":"ucmooc","sceneId":0,"sceneType":0}}""".toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP))
                        requestBuilder.addHeader("edu-app-version","5.5.4")
                        requestBuilder.addHeader("event-distinct-id","")
                        requestBuilder.addHeader("edu-app-channel","ucmooc_store_huawei")
                        requestBuilder.addHeader("oaid", "00000000000000000000000000000000")
                        requestBuilder.addHeader("imei", TokenManager.getIMEI(Wooc.context)?:"")
                        requestBuilder.addHeader("device-id", TokenManager.getDeviceId(Wooc.context)?:"")
                        requestBuilder.addHeader("mob-token", TokenManager.getToken(Wooc.context)?:"")
                    }
                }

                chain.proceed(requestBuilder.build())
            }
            .build()
    }


    private val okHttpClientForCourse: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .addInterceptor { chain ->
                val original = chain.request()
                val requestNewBuilder = original.newBuilder()
                requestNewBuilder.header("User-Agent","edumooc/5.5.4(Android;13)")
                requestNewBuilder.addHeader("refer","https://android.icourse163.org/")
                requestNewBuilder.addHeader("edu-app-type","android")
                requestNewBuilder.addHeader("edu-os-version","13")
                requestNewBuilder.addHeader("mob-token", TokenManager.getToken(Wooc.context)?:"")
                requestNewBuilder.addHeader("edu-app-version","5.5.4")
                requestNewBuilder.addHeader("edu-app-channel","ucmooc_store_huawei")
                requestNewBuilder.addHeader("imei", TokenManager.getIMEI(Wooc.context)?:"")
                requestNewBuilder.addHeader("device-id", TokenManager.getDeviceId(Wooc.context)?:"")
                chain.proceed(requestNewBuilder.build())
            }
            .build()
    }

    private val okHttpClientForWeb: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor (HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .addInterceptor { chain ->
                val origin = chain.request()
                val itUrl = origin.url.toString()
                val rebuildRequest = origin.newBuilder()
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36")
                    .header("Accept-Encoding", "gzip, deflate, br, zstd")
                    .header("sec-ch-ua-platform", "\"Windows\"")
                    .header("sec-ch-ua", "\"Not:A-Brand\";v=\"99\", \"Google Chrome\";v=\"145\", \"Chromium\";v=\"145\"")
                    .header("content-type", "application/x-www-form-urlencoded")
                    .header("sec-ch-ua-mobile", "?0")
                    .header("sec-fetch-site", "same-origin")
                    .header("sec-fetch-mode", "cors")
                    .header("sec-fetch-dest", "empty")
                    .header("referer", "https://www.icourse163.org/")
                    .header("accept-language", "zh-CN,zh;q=0.9")
                    .header("mob-token", TokenManager.getToken(Wooc.context)?:"")
                when {
                    itUrl.contains("mocMobChangeCookie") -> {
                        rebuildRequest
                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36")
                        .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7")
                        .header("Accept-Encoding", "gzip, deflate, br, zstd")
                        .header("sec-ch-ua", "\"Not:A-Brand\";v=\"99\", \"Google Chrome\";v=\"145\", \"Chromium\";v=\"145\"")
                        .header("sec-ch-ua-mobile", "?0")
                        .header("sec-ch-ua-platform", "\"Windows\"")
                        .header("upgrade-insecure-requests", "1")
                        .header("sec-fetch-site", "same-origin")
                        .header("sec-fetch-mode", "navigate")
                        .header("sec-fetch-dest", "document")
                        .header("referer", "https://www.icourse163.org/")
                        .header("accept-language", "zh-CN,zh;q=0.9")
                        .header("mob-token", TokenManager.getToken(Wooc.context)?:"")
                    }
                }

                if (TokenManager.getStudySess(Wooc.context)!=null && TokenManager.getStudySi(Wooc.context)!=null){
                    rebuildRequest.header("Cookie", "NTESSTUDYSI=${TokenManager.getStudySi(Wooc.context)}; STUDY_SESS=${TokenManager.getStudySess(Wooc.context)}")
                }

                val response = chain.proceed(rebuildRequest.build())

                when{
//                    itUrl.contains("poll") -> {
//                        if (response.isSuccessful) {
//                            val setCookies = response.headers("Set-Cookie")
//                            var targetStudyWtr: String? = null
//                            for (setCookieStr in setCookies) {
//                                if (setCookieStr.startsWith("STUDY_WTR=")) {
//                                    targetStudyWtr = setCookieStr.split(";")[0].trim()
//                                    break
//                                }
//                            }
//                            targetStudyWtr?.let {
//                                TokenManager.saveStudyWtr(Wooc.context,it)
//                            }
//                        }
//                    }
                    itUrl.contains("mocMobChangeCookie") -> {
                        if (response.isSuccessful) {
                            val setCookies = response.headers("Set-Cookie")
                            var targetStudySess: String? = null
                            var csrfKey: String? = null
                            for (setCookieStr in setCookies) {
                                if (setCookieStr.startsWith("STUDY_SESS=")) {
                                    targetStudySess = setCookieStr.split(";")[0].trim()
                                }
                                if (setCookieStr.startsWith("NTESSTUDYSI=")) {
                                    csrfKey = setCookieStr.split(";")[0].trim()
                                }
                            }
                            targetStudySess?.let {
                                TokenManager.saveStudySess(Wooc.context,it)
                            }
                            csrfKey?.let {
                                TokenManager.saveStudySi(Wooc.context, it)
                            }
                        }
                    }
                }


                response
            }
            .build()
    }



    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClientForLogin)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val retrofit2: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(REAL_LOGIN)
            .client(okHttpClientForRealLogin)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val retrofit3: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(COURSE_URL)
            .client(okHttpClientForCourse)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val retrofit4: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(COURSE_URL)
            .client(okHttpClientForWeb)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }


    // 对外暴露接口
    // val apiService = retrofit.create(ApiService::class.java)
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
    val apiService2: ApiService by lazy {
        retrofit2.create(ApiService::class.java)
    }

    val apiService3: ApiService by lazy {
        retrofit3.create(ApiService::class.java)
    }

    val apiService4: ApiService by lazy {
        retrofit4.create(ApiService::class.java)
    }


}