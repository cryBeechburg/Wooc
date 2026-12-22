package com.example.wooc.model

import java.io.Serializable

data class RespAnswerData(
    val status: Status,
    val results: ResultsType,
    val extraInfo: ExtraInfoType
): Serializable

data class ResultsType(
    val mocPaperDto: MocPaperDtoType
): Serializable

data class ExtraInfoType(
    val currentTime: Long
): Serializable


data class MocPaperDtoType(
    val tid: Int,
    var tname: String?,
    val aid: Long,
    val submitStatus: Int,
    val type: Int,
    val objectiveQList: List<ObjectiveQListType>,
    val subjectiveQList: List<SubQuestion>,
    val answers: String?,
    val showAnalysis: Boolean,
    val autoSubmit: Boolean,
    val submitType: String?,
): Serializable

data class ObjectiveQListType(
    val id: Long,
    val gmtCreate: Long?,
    val gmtModified: Long?,
    val stdAnswer: String?,
    val examId: String?,
    val testId: String?,
    val type: Int,
    val fillblankType: String?,
    val score: Int,
    val options: String?,
    val position: Int,
    val allowUpload: Long?,
    val title: String,
    val plainTextTitle: String,
    val titleAttachment: String?,
    val optionsDetail: String?,
    val judgerules: String?,
    val duration: Long?,
    val optionDtos: List<OptionDtosType>?,
    val ojTimeLimit: Long?,
    val ojMemLimit: Long?,
    val ojNeedInput: Boolean?,
): Serializable

data class OptionDtosType(
    val id: Long,
    val content: String?,
    val answer: Boolean?,
    val analyse: String?,
    val selectCount: Long?,
    val ocrContent: Long?
): Serializable


data class SubQuestion(
    val id: Long,
    val plainTextTitle: String
): Serializable