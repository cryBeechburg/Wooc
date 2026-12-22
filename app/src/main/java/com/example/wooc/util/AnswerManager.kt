package com.example.wooc.util

import com.example.wooc.databinding.ItemQuizBinding
import com.example.wooc.model.AnswersType
import com.example.wooc.model.ContentType
import com.example.wooc.model.ObjectiveQList
import com.example.wooc.model.ObjectiveQListType
import com.example.wooc.model.OptionDtos
import com.example.wooc.model.OptionDtosType
import com.example.wooc.model.RawAnswerBody
import com.example.wooc.model.RespAnswerData


class AnswerManager(
    resp: RespAnswerData
) {
    private val optionWithAnswer: List<ObjectiveQListType> = resp.results.mocPaperDto.objectiveQList

    // 先传无答案的构造答案模板,同时还能获取aid
    var rawAnswer = RawAnswerBody(
        aid = resp.results.mocPaperDto.aid,
        answers = null,
        autoSubmit = resp.results.mocPaperDto.autoSubmit?:false,
        objectiveQList = emptyList(),
        showAnalysis = resp.results.mocPaperDto.showAnalysis?:false,
        subjectiveQList = emptyList(),
        submitStatus = resp.results.mocPaperDto.submitStatus,
        tname = resp.results.mocPaperDto.tname?:"AnswerManager:22",
        type = resp.results.mocPaperDto.type,
        tid = resp.results.mocPaperDto.tid
    )

    // 传有答案的进行过滤
    fun uploadAnswer(respWithAnswer: RespAnswerData): Boolean{
        if (respWithAnswer.results.mocPaperDto.objectiveQList.isEmpty()){
            return false
        }
        val answerList = respWithAnswer.results.mocPaperDto.objectiveQList.map { qust ->
            when (qust.type){
                1 -> {
                    // "单选题"
                    AnswersType(
                        qid = qust.id,
                        time = System.currentTimeMillis(),
                        type = qust.type,
                        optIds = qust.optionDtos!!.filter { it.answer==true }.map { it.id }
                    )
                }
                2 -> {
                    // 多选题
                    AnswersType(
                        qid = qust.id,
                        time = System.currentTimeMillis(),
                        type = qust.type,
                        optIds = qust.optionDtos!!.filter { it.answer==true }.map { it.id }
                    )
                }
                3 -> {
                    // 填空题
                    var realContent: ContentType? = null
                    if (!qust.stdAnswer.isNullOrEmpty()){
                        realContent = ContentType(content = qust.stdAnswer)
                    }
                    AnswersType(
                        qid = qust.id,
                        time = System.currentTimeMillis(),
                        type = qust.type,
                        content = realContent
                    )
                }
                4 -> {
                    // 判断题
                    AnswersType(
                        qid = qust.id,
                        time = System.currentTimeMillis(),
                        type = qust.type,
                        optIds = qust.optionDtos!!.filter { it.answer==true }.map { it.id }
                    )
                }
                else -> {
                    null
                }
            }
        }

        val questionList = respWithAnswer.results.mocPaperDto.objectiveQList.map { quiz ->
            ObjectiveQList(
                id = quiz.id,
                optionDtos = quiz.optionDtos?.map { item ->
                    OptionDtos(
                        answer = item.answer?:false,
                        content = item.content?:"请勿提交!!!!!!!!!!!!!请勿提交!!!!!!!",
                        id = item.id
                    )
                },
                plainTextTitle = quiz.plainTextTitle,
                position = quiz.position,
                score = quiz.score,
                title = quiz.title,
                type = quiz.type

            )
        }
        // 主观题直接传
        val subQuestionList = respWithAnswer.results.mocPaperDto.subjectiveQList

        if (answerList.isEmpty()){
            return false
        }
        if (answerList[0]?.optIds.isNullOrEmpty() && answerList[0]?.content?.content.isNullOrEmpty()){
            return false
        }
        rawAnswer.answers = answerList.filterNotNull()
        rawAnswer.objectiveQList = questionList
        rawAnswer.subjectiveQList = subQuestionList
        return true
    }

}