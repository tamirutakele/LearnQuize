package com.example.learnquiz

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

object Offline {
    private fun sp(c: Context): SharedPreferences {
        return c.getSharedPreferences("offline", Context.MODE_PRIVATE)
    }

    // Save the questions of a quiz so it can be opened without internet
    fun saveQuestions(c: Context, quizId: Int, data: JSONArray) {
        sp(c).edit().putString("q_" + quizId, data.toString()).apply()
    }

    fun loadQuestions(c: Context, quizId: Int): JSONArray? {
        val s: String? = sp(c).getString("q_" + quizId, null)
        return if (s == null) null else JSONArray(s)
    }

    // Save the quiz list so it can be shown without internet
    fun saveList(c: Context, key: String, data: JSONArray) {
        sp(c).edit().putString("list_" + key, data.toString()).apply()
    }

    fun loadList(c: Context, key: String): JSONArray? {
        val s: String? = sp(c).getString("list_" + key, null)
        return if (s == null) null else JSONArray(s)
    }

    // Finished quizzes waiting to be sent to the server
    fun addPending(c: Context, quizId: Int, answers: JSONObject) {
        val arr: JSONArray = pending(c)
        arr.put(JSONObject().put("quiz_id", quizId).put("answers", answers))
        sp(c).edit().putString("pending", arr.toString()).apply()
    }

    fun pending(c: Context): JSONArray {
        val s: String = sp(c).getString("pending", "[]") ?: "[]"
        return JSONArray(s)
    }

    fun clearPending(c: Context) {
        sp(c).edit().remove("pending").apply()
    }
}