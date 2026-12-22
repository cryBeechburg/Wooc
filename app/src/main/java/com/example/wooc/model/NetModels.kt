package com.example.wooc.model

import com.fasterxml.jackson.annotation.JsonUnwrapped
import okhttp3.Request
import retrofit2.http.Url
import java.io.Serializable
import java.net.URL


// VDF请求

data class VdfParam(
    val appId: String,
    val product: String="edumooc_client",
    val platform: String="android",
    val version: String="1.6.3",
    val appVersion: String="5.5.4",
    val systemVersion: Int=33,
    val model: String,
    val resolution: String="1080*2205",
    val carrier: String="",
    val network: String="WIFI",
    val emulator: Int=0,
    val aId: String="b0207daa8501b14f",
    val uniqueId: String="90438549d6035ade0a8ea604201a504f3143fdf5",
    val packageSign: String="FC69CE2D086F7A65C64B3CCAA54F1C87",
    val ydUniqueId: String="d5429276a4c5e8f68e063a07cc5661f5014e7c3c7f414eb34a3a1e2e602cefa32f052c26c13de546cfbdafb30b3f6e985990e8ad0a6b1d68bd50ac11b48aa3ac",
    val ua: String="""Mozilla\/5.0 (Linux; Android 13; MEIZU 18X Build\/TKQ1.221114.001; wv) AppleWebKit\/537.36 (KHTML, like Gecko) Version\/4.0 Chrome\/120.0.6099.193 Mobile Safari\/537.36""",
    val time: Long,
    val reqId: String
)


data class RawLoginParam(
    val username: String,
    val isMd5: Int=0,
    val pwd: String,
    val appId: String,
    val product: String="edumooc_client",
    val platform: String="android",
    val version: String="1.6.3",
    val appVersion: String="5.5.4",
    val systemVersion: Int=33,
    val model: String,
    val resolution: String="1080*2205",
    val carrier: String="",
    val network: String="WIFI",
    val emulator: Int=0,
    val aId: String="b0207daa8501b14f",
    val uniqueId: String="90438549d6035ade0a8ea604201a504f3143fdf5",
    val packageSign: String="FC69CE2D086F7A65C64B3CCAA54F1C87",
    val ydUniqueId: String="d5429276a4c5e8f68e063a07cc5661f5014e7c3c7f414eb34a3a1e2e602cefa32f052c26c13de546cfbdafb30b3f6e985990e8ad0a6b1d68bd50ac11b48aa3ac",
    val ua: String="""Mozilla\/5.0 (Linux; Android 13; MEIZU 18X Build\/TKQ1.221114.001; wv) AppleWebKit\/537.36 (KHTML, like Gecko) Version\/4.0 Chrome\/120.0.6099.193 Mobile Safari\/537.36""",
    val time: Long,
    val reqId: String,

    val compId: String,
    val compQues: String,
    val compAns: String
)

data class VDFreq(
    val rtid: String,
    val utid: String
)

data class VDFresp(
    val success: Boolean,
    val data: VDFdata
)

data class VDFdata(
    val compQues: List<Compitem>
)

data class Compitem(
    val sid: String,
    val minTime: Int,
    val maxTime: Int,
    val args: Puzzle
)

data class Puzzle(
    val mod: String,
    val t: Int,
    val puzzle: String,
    val x: String
)

// 验证请求返回
data class CheckResp(
    val success: Boolean,
    val data: String,
    val key: String,
    val iv: String,
    val msg: String
)

// 解密验证返回数据
data class DecUserTokenData(
    val token: String,
    val username: String
)


// 登录接口返回
data class LoginResp(
    val message: String,
    val results: ResultData,
    val code: Int
)

data class ResultData(
    val mobToken: String,
    val memberVo: UserInfo
)


data class UserInfo(
    val nickName: String,
    val studentNumber: String?,
    val id: Int
)

data class LogOutResp(
    val status: LogOutResult
)

data class LogOutResult(
    val code: Int,
    val message: String
)



// ===============课程相关===========

// 所有课程
data class CourseList(
    val status: Status,
    val results: CourseResults
)

data class Status(
    val code: Int,
    val message: String
)

data class CourseResults(
    val result: List<CourseResult>
)
data class CourseResult(
    val shortName: String,
    val name: String,
    val imgUrl: String,
    val termPanel: TermCourseInfo,
    val schoolPanel: SchoolInfo,
): Serializable
data class TermCourseInfo(
    val id: Int,
    val courseId: Int,
    val endTime: Long
): Serializable

data class SchoolInfo(
    val id: Int,
    val name: String
): Serializable



// chapterData
data class ChapterResp(
    val status: Status,
    val results: resultsData
): Serializable

data class resultsData(
    val termDto: TermDtoData
): Serializable
data class TermDtoData(
    val chapters: List<OneChapterData>
): Serializable

data class OneChapterData(
    val quizs: List<QuizsData>,
    val exam: ExamData?
): Serializable
data class QuizsData(
    val test: TestData
): Serializable

data class TestData(
    val id: Int,
    val name: String,
    val trytime: Int,
    val usedTryCount: Int,
    val userScore: Double,
    val totalScore: Double
): Serializable

data class ExamData(
    val objectTestId: Int,
    val name: String,
    val totalScore: Double,
    val userScore: Double,
    val tryTime: Int,
    val usedTryCount: Int
): Serializable



// 提交后返回值
data class SubmitResp(
    val status: Status,
    val results: String?,
    val extraInfo: ExtraInfoType
): Serializable

data class Checking(
    val code: Int,
    val msg: String
): Serializable
