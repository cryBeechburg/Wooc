package com.example.wooc.network

import com.example.wooc.model.ChapterResp
import com.example.wooc.model.CheckRes
import com.example.wooc.model.CheckResp
import com.example.wooc.model.Checking
import com.example.wooc.model.CodeInfo
import com.example.wooc.model.CodeResp
import com.example.wooc.model.CourseList
import com.example.wooc.model.LogOutResp
import com.example.wooc.model.LoginResp
import com.example.wooc.model.RespAnswerData
import com.example.wooc.model.ScanCodeResp
import com.example.wooc.model.SubmitResp
import com.example.wooc.model.VDFreq
import com.example.wooc.model.VDFresp
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    // VDF算力验证
    @POST("uns/sdk/comp/v1/qy")
    suspend fun VDF(
        @Body request: VDFreq
    ): Response<VDFresp>

    // 验证账号密码
    @POST("uns/sdk/login/mob/pwd/v1/login")
    suspend fun checkParam(
        @Body packedJson: VDFreq
    ): Response<CheckResp>

    // 1. 登录接口 POST
    @FormUrlEncoded
    @POST("mob/ucmooc/0/0/passport/ursCellphoneLogin/v1")
    suspend fun login(
        @Field("ursToken") userToken: String,
        @Field("mob-token") password: String="",
        @Field("appId") appid: String="E3AD7122BD3C18780895CEA9B641B2EEF17632C1DCC32351D901E9825FF17623834E73F1D00296E3B9B5208608C212B724D3A590D0CC4411601431EE312F71F3C6D53861F0D051317ECA6A218F892B7B8A8DCE188AC007615CB2BC289CDC08FE5632959B6AB496BF555EF1D8F0DF67F5"
    ): Response<LoginResp>

    @FormUrlEncoded
    @POST("mob/logout")
    suspend fun logout(
        @Field("mob-token") mobToken: String,
        @Field("") unknown: String=""
    ): Response<LogOutResp>

    @FormUrlEncoded
    @POST("mob/course/getAllMyCourseList/v2")
    suspend fun courseList(
        @Field("p") page: String="1",
        @Field("psize") pagesize: String="32",
        @Field("mob-token") mobToken: String,
        @Field("needCertified") needCer: String="0",
        @Field("type") type: String="30"
    ): Response<CourseList>


    @FormUrlEncoded
    @POST("mob/course/courseLearn/v1")
    suspend fun getChapterList(
        @Field("mob-token") mobToken: String,
        @Field("tid") tid: Int,
        @Field("cid") courseId: Int
    ): Response<ChapterResp>


    @FormUrlEncoded
    @POST("mob/course/paperDetail/v1")
    suspend fun getAnswer(
        @Field("mob-token") mobToken: String,
        @Field("testId") testId: Int,
        @Field("isExercise") exercise: Boolean=false,
        @Field("withStdAnswerAndAnalyse") withAnalyse: Boolean=false,
        @Field("aId") aid: String=""
    ): Response<RespAnswerData>

    @FormUrlEncoded
    @POST("mob/course/submitPaper/v1")
    suspend fun submitAnswer(
        @Field("paper") paper: String,
        @Field("mob-token") token: String
    ): Response<SubmitResp>


    // 网页端
    @GET("logonByQRCode/code.do")
    suspend fun reqCode(
        @Query("width") width: String="182",
        @Query("height") height: String="182",
    ): Response<CodeResp>

    @GET("mob/logonByQRCode")
    suspend fun scanCode(
        @Query("token")token: String
    ): Response<ScanCodeResp>

    @GET("mob/logonByQRCode/confirm")
    suspend fun confirmLog(
        @Query("token")token: String
    ): Response<ScanCodeResp>

    @GET("logonByQRCode/poll.do")
    suspend fun checkCode(
        @Query("pollKey") pollKey: String
    ): Response<CheckRes>

    @GET("passport/logingate/mocMobChangeCookie.htm")
    suspend fun exchangePassport(
        @Query("token")token: String,
        @Header("Cookie") studyWtr: String,
        @Query("returnUrl")returl: String="https%3A%2F%2Fwww.icourse163.org%2F"
    ): Response<ResponseBody>


    @GET("html.php")
    suspend fun checkAvailable(
    ): Response<Checking>

}