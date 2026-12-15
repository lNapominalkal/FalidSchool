package com.schoolfalid.app

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.schoolfalid.app.web.WebAppInterface
import com.schoolfalid.app.widget.WidgetUpdater

class MainActivity : AppCompatActivity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(WebAppInterface(this), "AndroidBridge")
        web.loadUrl("file:///android_asset/index.html")
        setContentView(web)
        // На случай, если расписание уже есть — обновляем виджеты и планируем будильник
        WidgetUpdater.updateAll(this)
    }
}
