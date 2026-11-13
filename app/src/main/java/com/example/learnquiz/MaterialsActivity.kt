package com.example.learnquiz

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.EditText
import androidx.activity.result.contract.ActivityResultContracts
import org.json.JSONArray
import org.json.JSONObject

class MaterialsActivity : BaseActivity() {
    lateinit var q: EditText
    var cid: Int = 0

    private val picker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) uploadFile(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cid = intent.getIntExtra("course_id", 0)
        page("Materials: " + (intent.getStringExtra("title") ?: ""))
        q = input("Search materials by title"); top.addView(q)
        top.addView(btn("Search") { load() })

        if (Session.staff) {
            top.addView(btn("Upload PPT / file") { picker.launch("*/*") })
            top.addView(btn("+ Add note or link") {
                form("New material", listOf("Title", "Type: note / link / video", "Text or URL"), listOf("", "note", "")) { v ->
                    val o = JSONObject()
                        .put("course_id", cid)
                        .put("title", v[0])
                        .put("type", v[1].lowercase())
                        .put("content", v[2])
                    api("material_save", o) {
                        toast("Added")
                        load()
                    }
                }
            })
        }
        load()
    }

    private fun uploadFile(uri: Uri) {
        toast("Uploading...")
        Thread {
            try {
                var fileName = "file"
                contentResolver.query(uri, null, null, null, null)?.use { c ->
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && c.moveToFirst()) fileName = c.getString(idx)
                }
                val stream = contentResolver.openInputStream(uri) ?: throw Exception("Cannot read file")
                val url: String = stream.use { Api.upload(fileName, it) }
                runOnUiThread {
                    val o = JSONObject()
                        .put("course_id", cid)
                        .put("title", fileName)
                        .put("type", "link")
                        .put("content", url)
                    api("material_save", o) {
                        toast("File uploaded")
                        load()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { toast(e.message ?: "Upload failed") }
            }
        }.start()
    }

    private fun load() {
        api("materials", JSONObject().put("course_id", cid).put("q", q.text.toString().trim())) { r ->
            list.removeAllViews()
            val a = r as JSONArray
            if (a.length() == 0) list.addView(tv("No materials yet"))
            for (i in 0 until a.length()) {
                val m = a.getJSONObject(i); val k = card()
                val type: String = m.getString("type")
                val content: String = m.optString("content")
                val title: String = m.getString("title")
                k.addView(tv("$title  [$type]", 18f, true))
                k.addView(tv(content, 14f))

                if (type != "note") {
                    if (content.lowercase().endsWith(".pptx")) {
                        k.addView(btn("Read slides in app") {
                            go(SlidesActivity::class.java,
                                "file" to content.substringAfterLast("/"),
                                "title" to title)
                        })
                    }
                    if (type == "video") {
                        k.addView(btn("Watch video in app") {
                            go(VideoActivity::class.java, "url" to content, "title" to title)
                        })
                    }
                    k.addView(btn(if (type == "video") "Open in other app" else "Open / Download") {
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(content)))
                        } catch (e: Exception) {
                            toast("Cannot open this link")
                        }
                    })
                }

                if (Session.staff) {
                    k.addView(btn("Delete") {
                        confirm("Delete this material?") {
                            api("material_delete", JSONObject().put("id", m.getInt("id"))) {
                                load()
                            }
                        }
                    })
                }
                list.addView(k)
            }
        }
    }
}