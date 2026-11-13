package com.example.learnquiz

import android.os.Bundle
import org.json.JSONArray

class StudentsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Students")
        api("users") { r ->
            list.removeAllViews()
            val a = r as JSONArray
            var count = 0
            for (i in 0 until a.length()) {
                val u = a.getJSONObject(i)
                if (u.getString("role") != "student") continue
                count++
                val k = card()
                val active: Boolean = u.getInt("active") == 1
                k.addView(tv(u.getString("name"), 18f, true))
                k.addView(tv(u.getString("email") + "  •  " + (if (active) "Active" else "DEACTIVATED"), 14f))
                list.addView(k)
            }
            if (count == 0) list.addView(tv("No students registered yet"))
        }
    }
}