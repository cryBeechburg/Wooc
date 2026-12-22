package com.example.wooc.model

import java.io.Serializable

data class RawAnswerBody(
    val aid: Long,
    var answers: List<AnswersType>?,
    val autoSubmit: Boolean,
    var objectiveQList: List<ObjectiveQList>,
    val showAnalysis: Boolean,
    var subjectiveQList: List<SubQuestion>,
    val submitStatus: Int,
    val tid: Int,
    val tname: String,
    val type: Int
): Serializable

data class ObjectiveQList(
    val allowUpload: Boolean?=false,
    val fillblankType: Int=0,
    val gmtCreate: Int=0,
    val gmtModified: Int=0,
    val id: Long,
    val judgerules: String="null",
    val ojMemLimit: Int=0,
    val ojNeedInput: Boolean=false,
    val ojSupportedLanguage: Int=0,
    val ojTimeLimit: Int=0,
    val ojTryTime: Int=0,
    val optionDtos: List<OptionDtos>?,
    val plainTextTitle: String,
    val position: Int,
    val score: Int,
    val testId: Int=0,
    val title: String,
    val type: Int
): Serializable


data class OptionDtos(
    val answer: Boolean,
    val content: String,
    val id: Long
): Serializable

data class AnswersType(
    val answerTimes: Int=0,
    val correct: Int=0,
    val correctCount: Int=0,
    val lastAnswerId: Int=0,
    val maxScoreAnswerId: Int=0,
    val modifyPlatForm: Int=0,
    val ojLanguage: Int=0,
    val ojStatus: Int=0,
    val qCorrectCount: Int=0,
    val qid: Long,
    val time: Long,
    val type: Int,
    val optIds: List<Long>?=null,
    val content: ContentType?=null
): Serializable

data class ContentType(
    val content: String?
): Serializable


