package com.example.learnquiz

import android.os.Bundle
import org.json.JSONArray
import org.json.JSONObject

class ResultsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val qid = intent.getIntExtra("quiz_id", 0)
        page(if (qid == 0) "My Results" else "Scores: " + (intent.getStringExtra("title") ?: ""))
        api(if (qid == 0) "my_results" else "quiz_results", JSONObject().put("quiz_id", qid)) { r ->
            val a = r as JSONArray
            if (a.length() == 0) list.addView(tv("No attempts yet"))
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i); val k = card()
                k.addView(tv(if (qid == 0) o.getString("quiz") else o.getString("name"), 18f, true))
                k.addView(tv("Score: ${o.getInt("score")}/${o.getInt("total")}   •   ${o.getString("created_at")}", 14f))
                list.addView(k)
            }
        }
    }
}