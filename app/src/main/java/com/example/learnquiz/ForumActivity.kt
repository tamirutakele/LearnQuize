package com.example.learnquiz

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject

class ForumActivity : BaseActivity() {
    var cid: Int = 0
    private val handler = Handler(Looper.getMainLooper())

    // Runs every 5 seconds while the forum screen is open
    private val ticker: Runnable = object : Runnable {
        override fun run() {
            load()
            handler.postDelayed(this, 5000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cid = intent.getIntExtra("course_id", 0)
        page("Forum: " + (intent.getStringExtra("title") ?: ""))
        top.addView(btn("+ New post") {
            form("New post", listOf("Message")) { v ->
                api("forum_post", JSONObject().put("course_id", cid).put("body", v[0])) { load() }
            }
        })
        top.addView(tv("Messages update automatically every 5 seconds.", 12f))
    }

    override fun onResume() {
        super.onResume()
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    private fun load() {
        api("forum_list", JSONObject().put("course_id", cid)) { r ->
            list.removeAllViews()
            val a = r as JSONArray
            if (a.length() == 0) list.addView(tv("No posts yet. Start the discussion!"))
            for (i in 0 until a.length()) {
                val p: JSONObject = a.getJSONObject(i)
                val k = card()
                k.addView(tv(p.getString("name") + "  •  " + p.getString("created_at"), 12f))
                k.addView(tv(p.getString("body"), 16f))
                list.addView(k)
            }
        }
    }
}