package com.example.wooc.util

import android.content.Context
import com.example.wooc.LoginActivity
import com.example.wooc.Wooc

object TokenManager {
    private const val PREFS_NAME = "wooc_prefs"
    private const val KEY_TOKEN = "mobtoken"
    private const val KEY_USERNAME = "username"
    private const val STUDENT_NUM = "student_num"

    private const val DEVICE_INFO = "device_info"
    private const val ID = "id"
    private const val DEVICE_ID = "device_id"
    private const val IMEI = "imei"

    private const val WEB_COOKIES = "web_cookies"
    private const val STUDY_SESS = "study_sess"
    private const val STUDY_WTR = "study_wtr"
    private const val STUDY_SI = "study_si"



    fun saveToken(context: Context, mobtoken: String, username: String,studentNum: String?, id: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TOKEN, mobtoken)
            .putString(KEY_USERNAME, username)
            .putString(STUDENT_NUM, studentNum)
            .putInt(ID,id)
            .apply()
    }

    fun saveStudySess(context: Context, studySess: String){
        context.getSharedPreferences(WEB_COOKIES, Context.MODE_PRIVATE)
            .edit()
            .putString(STUDY_SESS, studySess)
            .apply()
    }

    fun getStudySess(context: Context): String?{
        return context.getSharedPreferences(WEB_COOKIES, Context.MODE_PRIVATE)
            .getString(STUDY_SESS,null)
    }

    fun saveStudyWtr(context: Context, studyWtr: String){
        context.getSharedPreferences(WEB_COOKIES, Context.MODE_PRIVATE)
            .edit()
            .putString(STUDY_WTR, studyWtr)
            .apply()
    }

    fun saveStudySi(context: Context, studySi: String){
        context.getSharedPreferences(WEB_COOKIES, Context.MODE_PRIVATE)
            .edit()
            .putString(STUDY_SI, studySi)
            .apply()
    }

    fun getStudySi(context: Context): String?{
        return context.getSharedPreferences(WEB_COOKIES, Context.MODE_PRIVATE)
            .getString(STUDY_SI,null)
    }

    fun updateDeviceId(context: Context, deviceId: String,imei: String){
        context.getSharedPreferences(DEVICE_INFO, Context.MODE_PRIVATE)
            .edit()
            .putString(DEVICE_ID,deviceId)
            .putString(IMEI,imei)
            .apply()

    }

    fun getDeviceId(context: Context): String?{
        return context.getSharedPreferences(DEVICE_INFO, Context.MODE_PRIVATE)
            .getString(DEVICE_ID,null)
    }

    fun getIMEI(context: Context): String?{
        return context.getSharedPreferences(DEVICE_INFO, Context.MODE_PRIVATE)
            .getString(IMEI,null)
    }

    fun getToken(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TOKEN, null)
    }

    fun getId(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(ID, null)
    }
    fun getStudentNum(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(STUDENT_NUM, null)
    }

    fun getUsername(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USERNAME, null)
    }

    fun isTokenValid(context: Context): Boolean {
        val token = getToken(context) ?: return false
        return token.isNotEmpty()
    }

    fun clearToken(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
        context.getSharedPreferences(STUDY_SESS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    fun clearDeviceId(context: Context){
        context.getSharedPreferences(DEVICE_INFO, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
