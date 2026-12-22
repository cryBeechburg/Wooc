package com.example.wooc.util

import com.example.wooc.model.DataSolution
import com.example.wooc.model.RawLoginParam
import com.example.wooc.model.VdfParam
import com.google.gson.Gson
import com.google.gson.JsonObject
import java.util.UUID
import kotlin.random.Random

object GenerateP {

    val appId: String = "E3AD7122BD3C18780895CEA9B641B2EEF17632C1DCC32351D901E9825FF17623834E73F1D00296E3B9B5208608C212B724D3A590D0CC4411601431EE312F71F3C6D53861F0D051317ECA6A218F892B7B8A8DCE188AC007615CB2BC289CDC08FE5632959B6AB496BF555EF1D8F0DF67F5"
    val mobBrand = listOf("MEIZU", "HUAWEI", "VIVO", "OPPO").random()
    val server_public_key: String = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAv/prXj2ZXCywbiOnE5NT9vTdDPFmjoWLFvcRNcWoXvPMsuivYXAlKrIRXIs0XoT7CsLN313xl7qks765akw3aUXliItmGCouS6ctCF7QdrsJNv+iflUFMQjjCuBKJE7Qks0nnPPEuNGeYiSq5p0LWxW29aAJJs/gouqwq5sHxScb8CPpc+/75BTON3qKgvU2469IrS2P4MIHloNawiOABhwQ1oeVY+OTALRR8Ma4q/2TpX99QUivRLxJzbpy7blBiwX1tldyKLK7XFzqDFWHMCEC1zJujFgdeZFu27EPsb9RpNYvWeEzfQvbW7ujSldGkzgjKgSkTomQExPi/vdUrwIDAQAB"

    var keyJson = JsonObject().apply {
        addProperty("smkey","")
        addProperty("smIv","")
    }
    var username = ""
    var pwd = ""

    fun updateKey(){
        this.keyJson.addProperty("smkey",genUuid(true))
        this.keyJson.addProperty("smIv", genUuid(true))
    }

    fun genUuid(rmrail: Boolean): String{
        return if (rmrail){
            UUID.randomUUID().toString().replace("-","")
        }else {
            UUID.randomUUID().toString()
        }
    }

    // 伪造imei
    fun genImei(): String {
        val uuid = UUID.randomUUID().toString().replace("-", "")
        return uuid.substring(0, 16).lowercase()
    }

    fun GenP2(): String{
        val jstr = Gson().toJson(this.keyJson)
        println(jstr)
        val p2 = CryptoUtils.rsaEncrypt(Gson().toJson(this.keyJson), server_public_key)
        return p2
    }

    fun GenVdfP1(): String{
        val timsp = System.currentTimeMillis()
        val p1param = VdfParam(
            appId = appId,
            model = mobBrand,
            time = timsp,
            reqId = genUuid(true)
        )
//        val sb = StringBuilder()
//            .append("""{"appId":""")
//            .append("\"")
//            .append(appId)
//            .append("\"")
//            .append(""","product":"edumooc_client","platform":"android","version":"1.6.3","appVersion":"5.5.4","systemVersion":33,"model":""")
//            .append("\"")
//            .append(brand)
//            .append("\"")
//            .append(""","resolution":"1080*2205","carrier":"","network":"WIFI","emulator":0,"aId":"b0207daa8501b14f","uniqueId":"90438549d6035ade0a8ea604201a504f3143fdf5","packageSign":"FC69CE2D086F7A65C64B3CCAA54F1C87","ydUniqueId":"d5429276a4c5e8f68e063a07cc5661f5014e7c3c7f414eb34a3a1e2e602cefa32f052c26c13de546cfbdafb30b3f6e985990e8ad0a6b1d68bd50ac11b48aa3ac","ua":"Mozilla\/5.0 (Linux; Android 13; MEIZU 18X Build\/TKQ1.221114.001; wv) AppleWebKit\/537.36 (KHTML, like Gecko) Version\/4.0 Chrome\/120.0.6099.193 Mobile Safari\/537.36","time":""")
//            .append(timsp)
//            .append(""","reqId":""")
//            .append("\"")
//            .append(genUuid(true))
//            .append("\"")
//            .append("}")
//            .toString()

        val pistr = Gson().toJson(p1param).replace("\\\\","\\")
        val encryptedP1 = CryptoUtils.sm4CbcEncrypt(this.keyJson.get("smkey").asString,this.keyJson.get("smIv").asString, pistr)
        return encryptedP1

    }


    fun setUnamePwd(uname: String,pass: String){
        this.username = uname
        this.pwd = pass
    }

    fun GenCheckP1(user: String=this.username, pass: String=this.pwd, sid: String= DataSolution.PuzzleManager.sid, quzId: String= DataSolution.PuzzleManager.puzzlebase, answer: String= DataSolution.PuzzleManager.answer): String{

        val timsp = System.currentTimeMillis()
        val p1Param = RawLoginParam(
            username = user,
            pwd = pass,
            appId = appId,
            model = mobBrand,
            time = timsp,
            reqId = genUuid(true),
            compId = sid,
            compQues = quzId,
            compAns = answer
        )

        val rawP1Param = Gson().toJson(p1Param)
        val encP1 = CryptoUtils.sm4CbcEncrypt(keyJson.get("smkey").asString,keyJson.get("smIv").asString,rawP1Param)
        println("加密后的参数: $encP1")
        return encP1

    }


}