package dz.poste.formulaire

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.webkit.DownloadListener
import android.webkit.JavascriptInterface
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import org.json.JSONObject

class MainActivity : Activity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                setSupportZoom(false)
                builtInZoomControls = false
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                allowFileAccess = true
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: android.webkit.WebResourceRequest): Boolean {
                    val url = request.url.toString()
                    // Keep the app's own page inside the app; open other links in the browser
                    if (url.startsWith("file:///android_asset/")) return false
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    return true
                }
            }
            webChromeClient = WebChromeClient()
            addJavascriptInterface(Saver(this@MainActivity), "AndroidSaver")
            setDownloadListener(DownloadListener { url, _, contentDisposition, mimeType, _ ->
                val name = URLUtil.guessFileName(url, contentDisposition, mimeType)
                when {
                    // Data URLs: decode directly
                    url.startsWith("data:") -> saveDataUrl(url, name)
                    // Blob URLs only exist inside the page: read them with JS and send back to the app
                    url.startsWith("blob:") -> evaluateJavascript(
                        "fetch(${JSONObject.quote(url)}).then(r=>r.blob()).then(b=>{" +
                            "const fr=new FileReader();" +
                            "fr.onload=()=>AndroidSaver.save(fr.result, ${JSONObject.quote(name)});" +
                            "fr.readAsDataURL(b);});",
                        null
                    )
                    else -> startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            })
        }

        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
    }

    fun saveDataUrl(dataUrl: String, fileName: String) {
        val mime = dataUrl.substringAfter("data:").substringBefore(";")
        val bytes = Base64.decode(dataUrl.substringAfter("base64,"), Base64.DEFAULT)
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, mime)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val resolver = contentResolver
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return
        resolver.openOutputStream(uri)?.use { it.write(bytes) }
        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        runOnUiThread {
            Toast.makeText(this, "تم حفظ الملف في مجلد التنزيلات", Toast.LENGTH_LONG).show()
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    class Saver(private val activity: MainActivity) {
        @JavascriptInterface
        fun save(dataUrl: String, name: String) {
            activity.saveDataUrl(dataUrl, name)
        }
    }
}
