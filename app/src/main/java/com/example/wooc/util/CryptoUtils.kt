package com.example.wooc.util

import android.util.Base64
import java.security.KeyFactory
import java.security.PrivateKey
import java.security.PublicKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import org.bouncycastle.crypto.CipherParameters
import org.bouncycastle.crypto.engines.SM4Engine
import org.bouncycastle.crypto.modes.CBCBlockCipher
import org.bouncycastle.crypto.paddings.PKCS7Padding
import org.bouncycastle.crypto.paddings.PaddedBufferedBlockCipher
import org.bouncycastle.crypto.params.KeyParameter
import org.bouncycastle.crypto.params.ParametersWithIV
import org.bouncycastle.jce.provider.BouncyCastleProvider
import java.nio.charset.StandardCharsets
import java.security.Security
import java.security.interfaces.RSAPrivateKey
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object CryptoUtils {

    // ==================== RSA 相关配置 ====================
    private const val RSA_TRANSFORMATION = "RSA/ECB/PKCS1Padding"
    private const val RSA_ALGORITHM = "RSA"

    private const val RSA_PrivateKey = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQC4Dr5bNABE2N8nZ2d9m0/FybtksyL4lP2xvOns63jf7wyKdCC+euoEv7q1vFWCBGa2/+wQiqwsZlSpAjdVhIGv2dzPAmH0oQXFM3N8ns44LcDhDyecJNbNvTU5R8rVWfXLf8iC254hbcVyUoajXe9x7rsipTcfVHul25K+nuTUzTE+Jjsmmup8w8h3t6hGterXEMxk9eUL/pK9GD/TUfp43Wt54Kn50WV8w4x8vH3nrkBe1tl7WdKEm32X6+I3JFt0+GquPBgl6G1o1qHLv+c83Xtvr/M/Q7yUaU9nY+DgUj5GA9iPX8ges0Bh/VIJqnQqGBBEQGsohPHkympKsz4VAgMBAAECggEAVIr5Jv1ozjbrsbbOk6R+bPRvrh6WhqYxLa3/qUKz3/B2yzXyQGxHB+1lfsrGYBVTdOVy8lowIajTZFpPPmnCBBtHUJLgmbRI6T7r4iczxBxIB1ilshQ90n0BcJEoev16aIIGgQ0Nwn8gfZWooGuqa6Pjs1M+UZbFwPZtnj9wDsp0a1ve429Xkfrj9oO0KQED1prqlGFRI0n7cdEfCTk/3ScbIb8FLDOJBh4VA6A9P2GTHe1jRLNeFwbaPDgcFmxloXxHqxWTkhkx6t5x7mquvH68zY61vBvzrouGkQMOPdMVweHtm2BrIHDat1hq7mK9r4rqFv2BRWsiV8X2gpQK4QKBgQD5SG/CUgkWZ32hdihiZFvR5Kk7q+/2OnBQT+hLnH+Sl67HHVWZzAE8ewQs8yiFSQMwz8G1v41Xa/pmUJdN+agSzLMfmNfPbhm3EbdhjuKv5E5Fzeyhru0w/KFmdc93Pw2XtrynoEHeI/Jk8Ij/zLUF0ajAp1gqJ5r1RJPf2OpP/QKBgQC9BGFEVxkAa8HWRdv1IaNjLscKKMbjJ30tS6I5rEl/OFU0tBVgChb44oco5G8dhcCqYYWJfkqbgrgGPFk+xw+vf7K9fr9VD211djOcjSNQghbu10icJYmL3orDpgG20IOtpwQL/U9eqE5QS/voqTO/rTUaciS1JSwVPv/qlEGF+QKBgBYXhVADVSrXIRseDZYqrrh7O0Q+iJWZuDpl2oBY7jVfm+2pe9yVZ8akYEpbgkvNnKrGvrQMtcn5l8dZfQ88ANkpqvYx5W5Mo5rFxyquLwjHguhMx5vMlNiyits5tZkrzViUqUNxwGSfauvnJT0GN0S8v+fS7M1PlTwHR9OetaVBAoGADsrt9dQ/L6o/RE65VSjpyZRanW/tiM+JW2ck7hCOu/cjq/lABwEjJR1NaKTgEVZraqoxMj6BBkSntE06ys/3aUu8KFpoDPclIOE8Ts846U8VDmIo25eQeTLUd1VhovYUqB1/EpUjhgvz/RLFR0MeuqyKkGRIfSjIl20TyD8MFbkCgYAPNua44LOFFRe9YXXPd9pqGS1RaDYpiITqA+T/3YCfrRnHjIfJrvmK70gECA+qdekEslqf6P/kN/qR7nulXlK3HNe62/kqvk80ZK5tCkgPcDHiqQ83/AJmdOd9aAeQLm0axeZTmWPUZM44+9eQJP8zv/nMj3hosH9LUg19n4/aFw=="


    private fun ByteArray.toHexUpperCase(): String {
        val sb = StringBuilder()
        for (b in this) {
            sb.append(String.format("%02X", b))
        }
        return sb.toString()
    }

    fun rsaEncrypt(content: String, base64PubKey: String): String {
        val keyBytes = Base64.decode(base64PubKey, Base64.NO_WRAP)
        print("rsa加密 -> 密钥十六进制(含结构体信息):")
        println(keyBytes.joinToString("") { "%02x".format(it) })
        val keySpec = X509EncodedKeySpec(keyBytes)
        val keyFactory = KeyFactory.getInstance(RSA_ALGORITHM)
        val pubKey = keyFactory.generatePublic(keySpec) as RSAPublicKey

        val cipher = Cipher.getInstance(RSA_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, pubKey)

        val plainBytes = content.toByteArray(Charsets.UTF_8)
        print("rsa加密 -> 明文十六进制:")
        println(plainBytes.joinToString("") { "%02x".format(it) })
        val blockSize = pubKey.modulus.bitLength() / 8 - 11
        var encryptedBytes = byteArrayOf()

        var offset = 0
        while (offset < plainBytes.size) {
            val len = minOf(blockSize, plainBytes.size - offset)
            val chunk = plainBytes.copyOfRange(offset, offset + len)

            encryptedBytes += cipher.doFinal(chunk)
            offset += len
        }
        val encryptedHex =  Base64.encode(encryptedBytes, Base64.NO_WRAP).toHexUpperCase()
        print("rsa加密 -> 加密结果:")
        println(encryptedHex)
        return encryptedHex
    }


    fun rsaDecrypt(base64Encrypted: String, base64PriKey: String=RSA_PrivateKey): String {
        // base64解码私钥并导入
        val keyBytes = Base64.decode(base64PriKey, Base64.NO_WRAP)
        val cipherBytes = Base64.decode(base64Encrypted, Base64.NO_WRAP)

        // 2. 加载私钥
        val keySpec = PKCS8EncodedKeySpec(keyBytes)
        val privateKey = KeyFactory.getInstance("RSA").generatePrivate(keySpec) as RSAPrivateKey

        // 3. 解密
        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.DECRYPT_MODE, privateKey)
        val result = cipher.doFinal(cipherBytes)

        // 4. 返回字符串
        return String(result, Charsets.UTF_8)
    }



    fun sm4CbcEncrypt(hexKey: String, hexIv: String, rawText: String): String {
        return try {
//            val rawText = rawText.replace("\\\\","\\")
//            val rawText = """{"username":"15538928551","isMd5":0,"pwd":"Ke13757649021","appId":"E3AD7122BD3C18780895CEA9B641B2EEF17632C1DCC32351D901E9825FF17623834E73F1D00296E3B9B5208608C212B724D3A590D0CC4411601431EE312F71F3C6D53861F0D051317ECA6A218F892B7B8A8DCE188AC007615CB2BC289CDC08FE5632959B6AB496BF555EF1D8F0DF67F5","product":"edumooc_client","platform":"android","version":"1.6.3","appVersion":"5.5.4","systemVersion":33,"model":"MEIZU 18X","resolution":"1080*2205","carrier":"","network":"WIFI","emulator":0,"aId":"b0207daa8501b14f","uniqueId":"90438549d6035ade0a8ea604201a504f3143fdf5","packageSign":"FC69CE2D086F7A65C64B3CCAA54F1C87","ydUniqueId":"d5429276a4c5e8f68e063a07cc5661f5014e7c3c7f414eb34a3a1e2e602cefa32f052c26c13de546cfbdafb30b3f6e985990e8ad0a6b1d68bd50ac11b48aa3ac","ua":"Mozilla\/5.0 (Linux; Android 13; MEIZU 18X Build\/TKQ1.221114.001; wv) AppleWebKit\/537.36 (KHTML, like Gecko) Version\/4.0 Chrome\/120.0.6099.193 Mobile Safari\/537.36","time":1775283782268,"reqId":"9e518aa407644fd4bde887a96a19cfa5","compId":"8b7dbce6-c4d2-4dfc-b23f-1eb236c52d45","compQues":"woVmIfMmB3qI6a7ywfvS+\/7oyCpQ0cGCf+o2wYqut+jZlRyySbUQV+kapsSCpH44g8pmH4O6hWmv\r\nyV4YvLlWXVxnQmFVeE7NA+GREOVIj+lCn\/H5MIttPmDn6gzhMkDxLd8XDDabToM9BqM9rjBhnDse\r\n2urXVCPh1Fga9DQSpSjjH0JihBRjxt1PEI0PshpkIAYo9B8jmcUrJsQ0+yUt6uvHSqvl1El8MYuv\r\n2ATcIzR43P12CIYiHluBxoqXRCmVDW4qB7+nteiAjJ8qBRrmvw==","compAns":"{\"t\":205053,\"x\":\"122c4c23bff8333e44e6dbf569d8a1663f\",\"runTimes\":205053,\"spendTime\":500}"}"""
            println("sm4加密 -> key_iv: $hexKey; $hexIv")
            println("sm4加密 -> 明文: $rawText")
            // 1. 十六进制密钥、IV 转字节数组
            val key = hexKey.hexToByteArray()
            val iv = hexIv.hexToByteArray()

            // 2. 明文 UTF-8 字节
            val plainBytes = rawText.toByteArray(StandardCharsets.UTF_8)

            val sm4Engine = SM4Engine()
            val cbcBlockCipher = CBCBlockCipher.newInstance(sm4Engine)
            // 3. SM4 CBC + PKCS7 填充
            val cipher = PaddedBufferedBlockCipher(
                cbcBlockCipher,
                PKCS7Padding()
            )
            val params: CipherParameters = ParametersWithIV(KeyParameter(key), iv)
            cipher.init(true, params)

            // 4. 加密
            val encryptedBytes = ByteArray(cipher.getOutputSize(plainBytes.size))
            val len1 = cipher.processBytes(plainBytes, 0, plainBytes.size, encryptedBytes, 0)
            val len2 = cipher.doFinal(encryptedBytes, len1)
            val result = encryptedBytes.copyOf(len1 + len2)

            // 5. 转十六进制
            val strResult = result.toHexString()
            println("sm4加密 -> 加密后p1值: $strResult")
            return strResult
        } catch (e: Exception) {
            println("sm4加密失败!!!")
            e.printStackTrace()
            rawText
        }
    }

    fun sm4CbcDecrypt(hexKey: String, hexIv: String, hexCiphertext: String): String {
        val key = hexStringToByteArray(hexKey)
        val iv = hexStringToByteArray(hexIv)
        val ciphertext = hexStringToByteArray(hexCiphertext)

        val engine = SM4Engine() // 解密引擎
        val cbcBlockCipher = CBCBlockCipher.newInstance(engine) // 解密模式
        val cipher = PaddedBufferedBlockCipher(cbcBlockCipher, PKCS7Padding()) // 创建缓冲加密器
        cipher.init(false, ParametersWithIV(KeyParameter(key), iv))
        val decrypted = ByteArray(cipher.getOutputSize(ciphertext.size)) // 输出缓冲(包含填充)
        val len = cipher.processBytes(ciphertext, 0, ciphertext.size, decrypted, 0)
        val finalLen = cipher.doFinal(decrypted, len)
        val result = decrypted.copyOf(len + finalLen)
        return String(result, Charsets.UTF_8)

    }

    fun hexStringToByteArray(hexstr: String): ByteArray{
        val tmp = hexstr.replace("\n","").replace("\r","").trim()
        if (tmp.length % 2 != 0) { throw IllegalArgumentException("字符串转字节数组出错: 十六进制字符串长度必须是偶数") }
        val res = ByteArray(tmp.length / 2)
        for (i in 0 until tmp.length/2){
            val hexPair = tmp.substring(i * 2, i * 2 + 2)
            val decNum = hexPair.toInt(16)
            res[i] = decNum.toByte()
        }

        return res
    }


    fun spareSm4Decrypt(hexKey: String, hexIv: String, hexCiphertext: String): String {
        Security.addProvider(BouncyCastleProvider())

        val key = hexStringToByteArray(hexKey)
        val iv = hexStringToByteArray(hexIv)
        val ciphertext = hexStringToByteArray(hexCiphertext)

        val cipher = Cipher.getInstance("SM4/CBC/PKCS7Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "SM4"), IvParameterSpec(iv))

        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }

}