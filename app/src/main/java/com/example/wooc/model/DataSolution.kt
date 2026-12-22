package com.example.wooc.model

import com.example.wooc.util.CryptoUtils
import com.google.gson.Gson
import org.bouncycastle.util.test.FixedSecureRandom
import java.math.BigInteger
import kotlin.random.Random

object DataSolution {

    object PuzzleManager{
        var sid: String = ""
        var minTime: Int = 500
        var maxTime: Int = 1050
        var runTime: Int = 200000
        var mode_: String = ""
        var xpuzzle: String = ""
        var puzzlebase: String=""
        var answer: String=""

    }

    fun setPuzzleParam(resp: VDFresp){
        // 先取0吧
        val tmpQue = resp.data.compQues[0]
        PuzzleManager.sid = tmpQue.sid
        PuzzleManager.minTime = tmpQue.minTime
        PuzzleManager.maxTime = tmpQue.maxTime
        PuzzleManager.mode_ = tmpQue.args.mod
        PuzzleManager.runTime = tmpQue.args.t
        PuzzleManager.xpuzzle  = tmpQue.args.x
        PuzzleManager.puzzlebase = tmpQue.args.puzzle
//        println(PuzzleManager.sid)
//        println(PuzzleManager.xpuzzle)
//        println(PuzzleManager.runTime)
//        println(PuzzleManager.minTime)
//        println(PuzzleManager.maxTime)
//        println(PuzzleManager.puzzlebase)
//        println(PuzzleManager.mode_)
    }


    fun SolvePuzzle(): String{
//        print("puzzle初始值: ")
//        println(PuzzleManager.xpuzzle)
//        print("取模值: ")
//        println(PuzzleManager.mode_)
        var bigInt = BigInteger(PuzzleManager.xpuzzle, 16)
//        print("bigInt: ")
//        print(bigInt)
        val mod = BigInteger(PuzzleManager.mode_,16)
//        print("mod: ")
//        print(mod)
        val runTime = Random.nextInt(200000, 210001)
//        println("run_time:")
//        println(runTime.toString())
        val spendTime = Random.nextInt(500, 1051)
        repeat(runTime) {
            bigInt = bigInt.modPow(BigInteger("2"), mod)
        }
        val xHex = bigInt.toString(16)
        return """{"t":$runTime,"x":"$xHex","runTimes":$runTime,"spendTime":$spendTime}"""
    }



    fun DecForUserToken(resp: CheckResp): String{
        val encdata = resp.data
        // sm4密钥和向量解密
        val key = CryptoUtils.rsaDecrypt(resp.key)
        val iv = CryptoUtils.rsaDecrypt(resp.iv)

        val originTokenData = CryptoUtils.sm4CbcDecrypt(key,iv,encdata)
        val objTokenData = Gson().fromJson(originTokenData,DecUserTokenData::class.java)
        return objTokenData.token
    }


}