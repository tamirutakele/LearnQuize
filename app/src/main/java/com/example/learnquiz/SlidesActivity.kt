package com.example.learnquiz

import android.os.Bundle

class SlidesActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val file: String = intent.getStringExtra("file") ?: ""
        page("Slides: " + (intent.getStringExtra("title") ?: ""))
        list.addView(tv("Loading slides...", 14f))

        Thread {
            try {
                val slides: List<String> = Api.readSlides(file)
                runOnUiThread {
                    list.removeAllViews()
                    for (i in slides.indices) {
                        val k = card()
                        k.addView(tv("Slide ${i + 1}", 14f, true))
                        val text: String = if (slides[i].isBlank()) "(no text on this slide)" else slides[i]
                        k.addView(tv(text, 16f))
                        list.addView(k)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    list.removeAllViews()
                    list.addView(tv(e.message ?: "Cannot read this file", 14f))
                }
            }
        }.start()
    }
}