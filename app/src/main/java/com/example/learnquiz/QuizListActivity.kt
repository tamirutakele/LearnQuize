package com.example.learnquiz

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import org.json.JSONArray
import org.json.JSONObject

class QuizListActivity : BaseActivity() {
    val ids = ArrayList<Int>()
    lateinit var sp: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Quizzes")
        sp = Spinner(this)
        top.addView(tv("Filter by course:", 14f))
        top.addView(sp)
        if (Session.staff) top.addView(btn("+ Create quiz") { go(QuizCreateActivity::class.java) })

        api("courses") { r ->
            val a = r as JSONArray
            ids.clear()
            ids.add(0)
            val names = arrayListOf("All courses")
            for (i in 0 until a.length()) {
                val c = a.getJSONObject(i)
                if (Session.staff || c.getInt("enrolled") == 1) {
                    ids.add(c.getInt("id"))
                    names.add(c.getString("title"))
                }
            }
            sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
            sp.setSelection(ids.indexOf(intent.getIntExtra("course_id", 0)).coerceAtLeast(0))
            sp.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                    load(ids[pos])
                }
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
        }
    }

    // FIX: block body + explicit Unit (was `= api(...)` which called itself -> recursive type)
    fun load(cid: Int) {
        api("quizzes", JSONObject().put("course_id", cid)) { r ->
            list.removeAllViews()
            val a = r as JSONArray
            if (a.length() == 0) list.addView(tv("No quizzes"))
            for (i in 0 until a.length()) {
                val z: JSONObject = a.getJSONObject(i)
                val id: Int = z.getInt("id")
                val name: String = z.getString("title")
                val k = card()
                k.addView(tv(name, 18f, true))
                k.addView(tv("${z.getString("course")}  •  ${z.getInt("n")} questions", 14f))

                if (Session.staff) {
                    val row = LinearLayout(this)
                    row.orientation = LinearLayout.HORIZONTAL

                    row.addView(
                        btn("Scores") { go(ResultsActivity::class.java, "quiz_id" to id, "title" to name) },
                        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    )

                    row.addView(
                        btn("Delete") {
                            confirm("Delete quiz?") {
                                api("quiz_delete", JSONObject().put("id", id)) { load(cid) }
                            }
                        },
                        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    )

                    k.addView(row)
                } else {
                    k.addView(btn("Take quiz") { go(QuizTakeActivity::class.java, "quiz_id" to id, "title" to name) })
                }
                list.addView(k)
            }
        }
    }
}