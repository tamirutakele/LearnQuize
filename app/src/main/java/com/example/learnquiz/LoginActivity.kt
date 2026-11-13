package com.example.learnquiz

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import org.json.JSONObject

class LoginActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val want: String = intent.getStringExtra("role") ?: "student"
        val isAdmin: Boolean = want == "admin"
        page(if (isAdmin) "Admin" else "Student")

        val nameBox = input("Full name")
        val e = input("Email")
        val p = input("Password", true)
        val codeBox = input("Admin code")
        nameBox.visibility = View.GONE
        codeBox.visibility = View.GONE

        top.addView(nameBox)
        top.addView(e)
        top.addView(p)
        if (isAdmin) top.addView(codeBox)

        var registering = false
        var mainBtn: Button? = null
        var switchBtn: Button? = null

        fun setMode(reg: Boolean) {
            registering = reg
            val vis = if (reg) View.VISIBLE else View.GONE
            nameBox.visibility = vis
            if (isAdmin) codeBox.visibility = vis
            mainBtn?.text = if (reg) "Register" else "Login"
            switchBtn?.text = if (reg) "Back to Login" else "Create Account"
        }

        mainBtn = btn("Login") {
            if (registering) {
                val body = JSONObject()
                    .put("name", nameBox.text.toString().trim())
                    .put("email", e.text.toString().trim())
                    .put("password", p.text.toString())
                    .put("role", want)
                if (isAdmin) body.put("admin_code", codeBox.text.toString().trim())
                api("register", body) {
                    toast("Account created. Now login.")
                    setMode(false)
                }
            } else {
                val body = JSONObject()
                    .put("email", e.text.toString().trim())
                    .put("password", p.text.toString())
                api("login", body) { r ->
                    val o = r as JSONObject
                    val role = o.getString("role")
                    val ok = role == want || (isAdmin && role == "instructor")
                    if (!ok) {
                        toast("This account is not a $want account")
                        return@api
                    }
                    Session.token = o.getString("token")
                    Session.id = o.getInt("id")
                    Session.name = o.getString("name")
                    Session.role = role
                    if (role == "admin") startActivity(Intent(this, AdminActivity::class.java))
                    else startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            }
        }
        top.addView(mainBtn)

        switchBtn = btn("Create Account") { setMode(!registering) }
        top.addView(switchBtn)


    }
}