package com.example.learnquiz

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout

class VideoActivity : BaseActivity() {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val raw: String = intent.getStringExtra("url") ?: ""
        page(intent.getStringExtra("title") ?: "Video")

        // Find the YouTube video id, if this is a YouTube link
        var videoId: String? = null
        if (raw.contains("youtube.com/watch")) {
            videoId = Uri.parse(raw).getQueryParameter("v")
        } else if (raw.contains("youtu.be/")) {
            videoId = raw.substringAfter("youtu.be/").substringBefore("?")
        } else if (raw.contains("youtube.com/embed/")) {
            videoId = raw.substringAfter("youtube.com/embed/").substringBefore("?")
        }

        val web = WebView(this)
        web.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1200)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()

        if (videoId != null) {
            val html: String = "<html><body style='margin:0;background:#000'>" +
                    "<iframe width='100%' height='100%' " +
                    "src='https://www.youtube.com/embed/" + videoId + "?playsinline=1' " +
                    "frameborder='0' allow='autoplay; encrypted-media; fullscreen' allowfullscreen>" +
                    "</iframe></body></html>"
            web.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
        } else {
            web.loadUrl(raw)
        }
        list.addView(web)
    }
}