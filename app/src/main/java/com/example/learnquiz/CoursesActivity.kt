package com.example.learnquiz

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import org.json.JSONArray
import org.json.JSONObject

class CoursesActivity : BaseActivity() {
    lateinit var q: EditText
    var chosenUri: Uri? = null
    var chosenLabel: TextView? = null

    private val picker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            chosenUri = uri
            chosenLabel?.text = "File: " + nameOf(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page("Courses")
        q = input("Search by title or code"); top.addView(q)
        top.addView(btn("Search") { load() })
        if (Session.staff) top.addView(btn("+ Add course") { newCourseDialog() })
        load()
    }

    private fun nameOf(uri: Uri): String {
        var fileName = "file"
        contentResolver.query(uri, null, null, null, null)?.use { cur ->
            val idx: Int = cur.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cur.moveToFirst()) fileName = cur.getString(idx)
        }
        return fileName
    }

    // New course form WITH a "Choose file" button
    private fun newCourseDialog() {
        chosenUri = null
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(40, 20, 40, 0)

        val fCode = input("Course code")
        val fTitle = input("Title")
        val fDesc = input("Description")
        val fDept = input("Department")
        val label = tv("No file chosen (optional)", 14f)
        chosenLabel = label

        box.addView(fCode)
        box.addView(fTitle)
        box.addView(fDesc)
        box.addView(fDept)
        box.addView(btn("Choose PPT / document file") { picker.launch("*/*") })
        box.addView(label)

        val scroll = ScrollView(this)
        scroll.addView(box)

        AlertDialog.Builder(this)
            .setTitle("New course")
            .setView(scroll)
            .setPositiveButton("Save") { _, _ ->
                val code: String = fCode.text.toString().trim()
                val title: String = fTitle.text.toString().trim()
                if (code.isEmpty() || title.isEmpty()) {
                    toast("Code and title are required")
                } else {
                    val o = JSONObject().put("id", 0).put("code", code).put("title", title)
                        .put("description", fDesc.text.toString().trim())
                        .put("department", fDept.text.toString().trim())
                    api("course_save", o) {
                        toast("Course saved")
                        attachAfterSave(code)
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // After saving: find the new course id, then upload the chosen file
    private fun attachAfterSave(code: String) {
        val uri: Uri? = chosenUri
        if (uri == null) { load(); return }
        api("courses", JSONObject().put("q", code)) { r ->
            val a = r as JSONArray
            var best = 0
            for (i in 0 until a.length()) {
                val c: JSONObject = a.getJSONObject(i)
                if (c.getString("code") == code && c.getInt("id") > best) best = c.getInt("id")
            }
            load()
            if (best > 0) uploadFile(uri, best)
        }
    }

    private fun uploadFile(uri: Uri, courseId: Int) {
        toast("Uploading...")
        val fileName: String = nameOf(uri)
        Thread {
            try {
                val stream = contentResolver.openInputStream(uri) ?: throw Exception("Cannot read file")
                val url: String = stream.use { Api.upload(fileName, it) }
                runOnUiThread {
                    val o = JSONObject()
                        .put("course_id", courseId)
                        .put("title", fileName)
                        .put("type", "link")
                        .put("content", url)
                    api("material_save", o) {
                        toast("File attached to the course")
                        load()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { toast(e.message ?: "Upload failed") }
            }
        }.start()
    }

    private fun load() {
        api("courses", JSONObject().put("q", q.text.toString().trim())) { r ->
            list.removeAllViews()
            val a = r as JSONArray
            if (a.length() == 0) list.addView(tv("No courses found"))
            for (i in 0 until a.length()) {
                val c: JSONObject = a.getJSONObject(i)
                val id: Int = c.getInt("id")
                val name: String = c.getString("title")
                val enrolled: Boolean = c.getInt("enrolled") == 1
                val k = card()
                k.addView(tv("${c.getString("code")} - $name", 18f, true))
                k.addView(tv(c.optString("department") + "\n" + c.optString("description"), 14f))

                val show = Session.staff || enrolled
                if (show) {
                    val row = LinearLayout(this)
                    row.orientation = LinearLayout.HORIZONTAL

                    val b1 = btn("Materials") { go(MaterialsActivity::class.java, "course_id" to id, "title" to name) }
                    val b2 = btn("Quizzes") { go(QuizListActivity::class.java, "course_id" to id) }
                    val b3 = btn("Forum") { go(ForumActivity::class.java, "course_id" to id, "title" to name) }

                    row.addView(b1, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                    row.addView(b2, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                    row.addView(b3, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                    k.addView(row)
                }

                if (Session.staff) {
                    val row2 = LinearLayout(this)
                    row2.orientation = LinearLayout.HORIZONTAL

                    val bEdit = btn("Edit") { edit(c) }
                    val bDelete = btn("Delete") {
                        confirm("Delete $name?") {
                            api("course_delete", JSONObject().put("id", id)) { load() }
                        }
                    }

                    row2.addView(bEdit, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                    row2.addView(bDelete, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                    k.addView(row2)

                } else if (enrolled) {
                    val rowCert = LinearLayout(this)
                    rowCert.orientation = LinearLayout.HORIZONTAL
                    val bCert = btn("Certificate") { go(CertificateActivity::class.java, "course_id" to id) }
                    rowCert.addView(bCert, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                    k.addView(rowCert)
                } else {
                    val rowEnroll = LinearLayout(this)
                    rowEnroll.orientation = LinearLayout.HORIZONTAL
                    val bEnroll = btn("Enroll") {
                        api("enroll", JSONObject().put("course_id", id)) { toast("Enrolled"); load() }
                    }
                    rowEnroll.addView(bEnroll, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                    k.addView(rowEnroll)
                }
                list.addView(k)
            }
        }
    }

    private fun edit(c: JSONObject) {
        val initial: List<String> = listOf(c.getString("code"), c.getString("title"), c.optString("description"), c.optString("department"))
        form("Edit course", listOf("Course code", "Title", "Description", "Department"), initial) { v ->
            val o = JSONObject().put("id", c.getInt("id")).put("code", v[0]).put("title", v[1])
                .put("description", v[2]).put("department", v[3])
            api("course_save", o) { toast("Saved"); load() }
        }
    }
}