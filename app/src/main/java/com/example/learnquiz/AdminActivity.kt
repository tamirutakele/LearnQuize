package com.example.learnquiz

import android.os.Bundle
import org.json.JSONObject

class AdminActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Admin Page")

        top.addView(tv("Welcome, ${Session.name}", 20f, true))
        top.addView(tv("Role: ${Session.role}"))

        top.addView(btn("Students") { go(StudentsActivity::class.java) })
        top.addView(btn("Add New Quiz") { go(QuizCreateActivity::class.java) })
        top.addView(btn("Courses & PPT") { go(CoursesActivity::class.java) })
        top.addView(btn("Manage Users") { go(UsersActivity::class.java) })
        top.addView(btn("Dashboard & Reports") { go(DashboardActivity::class.java) })

        top.addView(btn("Logout") {
            Thread { try { Api.post("logout", JSONObject()) } catch (e: Exception) { } }.start()
            logout()
        })
    }
}