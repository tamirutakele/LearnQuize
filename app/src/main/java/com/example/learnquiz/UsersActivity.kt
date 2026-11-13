package com.example.learnquiz

import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import org.json.JSONArray
import org.json.JSONObject

class UsersActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Manage Users")
        top.addView(btn("+ Add user") { edit(null) })
        load()
    }

    // FIX: block bodies + explicit Unit (load() and save() were calling each other -> recursive type)
    private fun load() {
        api("users") { r ->
            list.removeAllViews()
            val a = r as JSONArray
            for (i in 0 until a.length()) {
                val u: JSONObject = a.getJSONObject(i)
                val k = card()
                val active: Boolean = u.getInt("active") == 1
                k.addView(tv(u.getString("name"), 18f, true))
                val status: String = if (active) "Active" else "DEACTIVATED"
                k.addView(tv("${u.getString("email")}  •  ${u.getString("role")}  •  $status"))

                val row = LinearLayout(this)
                row.orientation = LinearLayout.HORIZONTAL

                val bEdit = btn("Edit") { edit(u) }
                val bToggle = btn(if (active) "Deactivate" else "Activate") {
                    val update = JSONObject()
                        .put("id", u.getInt("id"))
                        .put("name", u.getString("name"))
                        .put("email", u.getString("email"))
                        .put("role", u.getString("role"))
                        .put("active", if (active) 0 else 1)
                    save(update)
                }

                row.addView(bEdit, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                row.addView(bToggle, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                k.addView(row)
                list.addView(k)
            }
        }
    }

    private fun edit(u: JSONObject?) {
        val initial: List<String> = if (u == null) listOf("", "", "", "student")
        else listOf(u.getString("name"), u.getString("email"), "", u.getString("role"))
        form(if (u == null) "New user" else "Edit user",
            listOf("Name", "Email", "Password (blank = keep)", "Role: student / instructor / admin"),
            initial) { v ->
            val obj = JSONObject()
                .put("id", u?.getInt("id") ?: 0)
                .put("name", v[0])
                .put("email", v[1])
                .put("password", v[2])
                .put("role", v[3].lowercase())
                .put("active", u?.getInt("active") ?: 1)
            save(obj)
        }
    }

    private fun save(o: JSONObject) {
        api("user_save", o) { toast("Saved"); load() }
    }
}