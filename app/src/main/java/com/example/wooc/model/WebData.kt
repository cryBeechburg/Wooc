package com.example.wooc.model

import java.io.Serializable

data class WebData(
    val webData: String
): Serializable


data class CodeResp(
    val code: Int,
    val result: CodeInfo,
    val message: String,
    val traceId: String,
    val sampled: Boolean
): Serializable

data class CodeInfo(
    val codeUrl: String,
    val pollKey: String
): Serializable




data class ScanCodeResp(
    val status: StatusType,
    val results: String?,
    val extraInfo: String?
): Serializable

data class StatusType(
    val code: Int,
    val message: String
): Serializable


data class ResultType(
    val codeStatus: Int,
    val token: String?
)

data class CheckRes(
    val code: Int,
    val result: ResultType,
    val message: String,
    val traceId: String,
    val sampled: Boolean
)


