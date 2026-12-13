package com.canliskor.app

import android.Manifest
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader
import java.io.ByteArrayInputStream
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {

    private lateinit var web: WebView
    private lateinit var loader: WebViewAssetLoader

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createChannel()

        // Uygulama dosyaları https://appassets.androidplatform.net/assets/ altından sunulur
        loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.addJavascriptInterface(Bridge(), "Native")

        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                val url = request.url
                // Skor isteklerini uygulama kendisi çeker: tarayıcı kısıtlamalarına (CORS) takılmaz
                if (url.host == "site.api.espn.com") return proxy(url.toString())
                return loader.shouldInterceptRequest(url)
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (request.url.host == "appassets.androidplatform.net") return false
                startActivity(Intent(Intent.ACTION_VIEW, request.url))
                return true
            }
        }

        if (savedInstanceState != null) web.restoreState(savedInstanceState)
        else web.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }

    private fun proxy(url: String): WebResourceResponse {
        val headers = mapOf("Access-Control-Allow-Origin" to "*", "Cache-Control" to "no-store")
        return try {
            val c = URL(url).openConnection() as HttpURLConnection
            c.connectTimeout = 10_000
            c.readTimeout = 15_000
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (Android) CanliSkor/1.0")
            val code = c.responseCode
            val body = if (code in 200..299) c.inputStream
            else c.errorStream ?: ByteArrayInputStream(ByteArray(0))
            val reason = c.responseMessage?.takeIf { it.isNotBlank() } ?: "OK"
            WebResourceResponse("application/json", "utf-8", code, reason, headers, body)
        } catch (e: Exception) {
            WebResourceResponse("application/json", "utf-8", 502, "Bad Gateway", headers, ByteArrayInputStream(ByteArray(0)))
        }
    }

    private fun createChannel() {
        val ch = NotificationChannel(CHANNEL, "Goller", NotificationManager.IMPORTANCE_HIGH)
        ch.description = "Favori takımların golleri"
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
    }

    private fun canNotify(): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    inner class Bridge {
        @JavascriptInterface
        fun notify(title: String, body: String) {
            if (!canNotify()) return
            val open = PendingIntent.getActivity(
                this@MainActivity, 0,
                Intent(this@MainActivity, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val n = Notification.Builder(this@MainActivity, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(title)
                .setContentText(body)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            getSystemService(NotificationManager::class.java).notify((title + body).hashCode(), n)
        }

        @JavascriptInterface
        fun askPermission() {
            runOnUiThread {
                if (!canNotify()) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            }
        }
    }

    @Deprecated("Geri tuşu: önce açık maç detayını kapat")
    override fun onBackPressed() {
        web.evaluateJavascript("window.appBack ? window.appBack() : false") { res ->
            if (res != "true") finish()
        }
    }

    override fun onResume() { super.onResume(); web.onResume() }
    override fun onPause() { web.onPause(); super.onPause() }
    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); web.saveState(outState) }

    companion object { private const val CHANNEL = "goller" }
}
