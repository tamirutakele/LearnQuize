package com.example.learnquiz

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import org.json.JSONArray
import org.json.JSONObject

class QuizCreateActivity : BaseActivity() {
    class QB(val q: EditText, val o: List<EditText>, val c: Spinner)

    val ids = ArrayList<Int>()
    val blocks = ArrayList<QB>()
    lateinit var sp: Spinner
    lateinit var quizTitle: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Create quiz")
        sp = Spinner(this); quizTitle = input("Quiz title")
        top.addView(tv("Course:", 14f)); top.addView(sp); top.addView(quizTitle)
        top.addView(btn("+ Add question") { addQ() })
        top.addView(btn("Save quiz") { save() })
        api("courses") { r ->
            val a = r as JSONArray; val n = ArrayList<String>()
            for (i in 0 until a.length()) { val c = a.getJSONObject(i); ids.add(c.getInt("id")); n.add(c.getString("title")) }
            sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, n)
        }
        addQ()
    }

    private fun addQ() {
        val k = card(); val q = input("Question")
        val o = listOf("A", "B", "C", "D").map { input("Option $it") }
        val c = Spinner(this)
        c.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("a", "b", "c", "d"))
        k.addView(tv("Question ${blocks.size + 1}", 14f, true)); k.addView(q)
        o.forEach { k.addView(it) }
        k.addView(tv("Correct option:", 14f)); k.addView(c)
        blocks.add(QB(q, o, c)); list.addView(k)
    }

    private fun save() {
        if (ids.isEmpty() || quizTitle.text.isBlank()) { toast("Choose a course and enter a title"); return }
        val arr = JSONArray()
        for (b in blocks) {
            if (b.q.text.isBlank() || b.o.any { it.text.isBlank() }) { toast("Fill every question and option"); return }
            arr.put(JSONObject().put("question", b.q.text.toString())
                .put("a", b.o[0].text.toString()).put("b", b.o[1].text.toString())
                .put("c", b.o[2].text.toString()).put("d", b.o[3].text.toString())
                .put("correct", b.c.selectedItem.toString()))
        }
        val o = JSONObject().put("course_id", ids[sp.selectedItemPosition]).put("title", quizTitle.text.toString()).put("questions", arr)
        api("quiz_save", o) { toast("Quiz saved"); finish() }
    }
}