package com.example.learnquiz

import org.json.JSONObject
import org.json.JSONTokener
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

object Session {
    var token: String = ""
    var id: Int = 0
    var name: String = ""
    var role: String = ""

    val staff: Boolean
        get() = role == "teacher" || role == "instructor" || role == "admin" || role == "staff"
}

object Api {
    // USB phone: localhost (needs: adb reverse tcp:80 tcp:80)
    // Emulator: http://10.0.2.2/learnquiz/api.php?action=
    var baseUrl: String = "http://192.168.137.1/learnquiz/api.php?action="

    fun post(action: String, body: JSONObject): Any {
        val url = URL(baseUrl + action)
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            if (Session.token.isNotEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer ${Session.token}")
            }
            conn.doOutput = true
            conn.connectTimeout = 10000
            conn.readTimeout = 10000

            conn.outputStream.use { os ->
                os.write(body.toString().toByteArray(Charsets.UTF_8))
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text: String = stream?.bufferedReader()?.use { it.readText() } ?: ""

            if (code !in 200..299) {
                val errorMsg: String = try {
                    JSONObject(text).optString("error", "HTTP $code")
                } catch (_: Exception) {
                    "HTTP $code"
                }
                throw Exception(errorMsg)
            }

            return JSONTokener(text).nextValue()
        } finally {
            conn.disconnect()
        }
    }

    // Sends a file to upload.php and returns the file URL
    fun upload(fileName: String, input: InputStream): String {
        val uploadUrl: String = baseUrl.substringBefore("api.php") + "upload.php"
        val boundary: String = "----LQ" + System.currentTimeMillis()
        val conn = URL(uploadUrl).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            if (Session.token.isNotEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer ${Session.token}")
            }
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 60000
            conn.setChunkedStreamingMode(0)

            conn.outputStream.use { os ->
                val head = "--$boundary\r\n" +
                        "Content-Disposition: form-data; name=\"file\"; filename=\"$fileName\"\r\n" +
                        "Content-Type: application/octet-stream\r\n\r\n"
                os.write(head.toByteArray(Charsets.UTF_8))
                input.copyTo(os)
                os.write("\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8))
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text: String = stream?.bufferedReader()?.use { it.readText() } ?: ""

            if (code !in 200..299) {
                val errorMsg: String = try {
                    JSONObject(text).optString("error", "HTTP $code")
                } catch (_: Exception) {
                    "HTTP $code"
                }
                throw Exception(errorMsg)
            }
            return JSONObject(text).getString("url")
        } finally {
            conn.disconnect()
        }
    }

    // Asks read.php for the text of each slide in an uploaded .pptx file
    fun readSlides(fileName: String): List<String> {
        val readUrl: String = baseUrl.substringBefore("api.php") + "read.php"
        val conn = URL(readUrl).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            if (Session.token.isNotEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer ${Session.token}")
            }
            conn.doOutput = true
            conn.connectTimeout = 10000
            conn.readTimeout = 30000
            conn.outputStream.use { os ->
                os.write(JSONObject().put("file", fileName).toString().toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text: String = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                val msg: String = try {
                    JSONObject(text).optString("error", "HTTP $code")
                } catch (_: Exception) {
                    "HTTP $code"
                }
                throw Exception(msg)
            }
            val arr = JSONObject(text).getJSONArray("slides")
            val result = ArrayList<String>()
            for (i in 0 until arr.length()) result.add(arr.getString(i))
            return result
        } finally {
            conn.disconnect()
        }
    }
}