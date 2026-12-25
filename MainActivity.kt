package com.vortex.browser

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import android.net.Uri

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var address: EditText
    private lateinit var progress: ProgressBar
    private lateinit var status: TextView

    private val adBlocker = AdBlocker()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(5, 25, 39)
        window.navigationBarColor = Color.rgb(5, 25, 39)
        window.decorView.systemUiVisibility = 0
        buildInterface()
        configureBrowser()
        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState)
        } else {
            web.loadUrl("https://example.com")
        }
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(10))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(4, 24, 39), Color.rgb(8, 57, 72), Color.rgb(5, 28, 46))
            )
        }

        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "VORTEX"
            textSize = 22f
            letterSpacing = 0.18f
            setTextColor(Color.rgb(226, 250, 249))
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        val subtitle = TextView(this).apply {
            text = "  B R O W S E R"
            textSize = 10f
            setTextColor(Color.rgb(104, 226, 214))
        }
        brandRow.addView(brand)
        brandRow.addView(subtitle)
        root.addView(brandRow, LinearLayout.LayoutParams(-1, dp(38)))

        status = TextView(this).apply {
            text = "PRIVATE • AD FILTER ACTIVE"
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(107, 225, 207))
            setPadding(0, dp(2), 0, dp(12))
        }
        root.addView(status)

        val addressPanel = glassPanel()
        address = EditText(this).apply {
            hint = "Search or enter an HTTPS address"
            setHintTextColor(Color.rgb(161, 190, 198))
            setTextColor(Color.WHITE)
            textSize = 14f
            singleLine = true
            setPadding(dp(14), 0, dp(12), 0)
            background = transparentRounded()
            imeOptions = EditorInfo.IME_ACTION_GO
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_URI
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                    navigateFromBar()
                    true
                } else false
            }
        }
        val go = actionButton("GO") { navigateFromBar() }
        addressPanel.addView(address, LinearLayout.LayoutParams(0, dp(48), 1f))
        addressPanel.addView(go, LinearLayout.LayoutParams(dp(58), dp(44)))
        root.addView(addressPanel, LinearLayout.LayoutParams(-1, dp(62)))

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(Color.rgb(77, 224, 210))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.TRANSPARENT)
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, dp(3)))

        val browserCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.rgb(245, 252, 252), 22)
            clipToOutline = true
        }
        web = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
        }
        browserCard.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        val webParams = LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(14)
            bottomMargin = dp(12)
        }
        root.addView(browserCard, webParams)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        controls.addView(actionButton("‹") { if (web.canGoBack()) web.goBack() }, equalButton())
        controls.addView(actionButton("›") { if (web.canGoForward()) web.goForward() }, equalButton())
        controls.addView(actionButton("↻") { web.reload() }, equalButton())
        controls.addView(actionButton("⌂") { web.loadUrl("https://example.com") }, equalButton())
        controls.addView(actionButton("⋮") { showMenu() }, equalButton())
        root.addView(controls, LinearLayout.LayoutParams(-1, dp(54)))

        setContentView(root)
    }

    private fun configureBrowser() {
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            cacheMode = WebSettings.LOAD_DEFAULT
            userAgentString = userAgentString
        }
        android.webkit.CookieManager.getInstance().setAcceptCookie(true)
        android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(web, false)

        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) status.text = "VORTEX • AD FILTER ACTIVE"
            }
        }

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                if (uri.scheme == "http" || uri.scheme == "https") return false
                return true
            }

            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                return if (adBlocker.isBlocked(request.url.host.orEmpty())) {
                    WebResourceResponse("text/plain", "UTF-8", 204, "Blocked", emptyMap(), java.io.ByteArrayInputStream(ByteArray(0)))
                } else null
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                if (!url.isNullOrBlank()) address.setText(url)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (!url.isNullOrBlank()) address.setText(url)
                status.text = "SECURE CONNECTION • FILTER ACTIVE"
            }
        }
    }

    private fun navigateFromBar() {
        var value = address.text.toString().trim()
        if (value.isBlank()) return
        val url = when {
            value.startsWith("https://", true) || value.startsWith("http://", true) -> value
            value.contains(" ") || !value.contains(".") -> "https://www.google.com/search?q=" + Uri.encode(value)
            else -> "https://$value"
        }
        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            Toast.makeText(this, "Only web addresses are supported", Toast.LENGTH_SHORT).show()
            return
        }
        web.loadUrl(url)
    }

    private fun showMenu() {
        val choices = arrayOf("Share current page", "Open in external browser", "About Vortex")
        android.app.AlertDialog.Builder(this)
            .setTitle("VORTEX")
            .setItems(choices) { _, which ->
                when (which) {
                    0 -> {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, web.url ?: "")
                        }
                        startActivity(Intent.createChooser(send, "Share page"))
                    }
                    1 -> {
                        web.url?.let { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) }
                    }
                    2 -> Toast.makeText(this, "Vortex Browser • Glass Lagoon Edition", Toast.LENGTH_LONG).show()
                }
            }.show()
    }

    private fun glassPanel(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(7), dp(7), dp(7), dp(7))
        background = rounded(Color.argb(65, 168, 239, 235), 18)
    }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = if (label.length > 2) 11f else 20f
            isAllCaps = false
            setTextColor(Color.rgb(220, 252, 249))
            background = rounded(Color.argb(55, 112, 218, 211), 16)
            setPadding(dp(4), 0, dp(4), 0)
            setOnClickListener { action() }
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), Color.argb(55, 184, 255, 245))
    }

    private fun transparentRounded() = GradientDrawable().apply {
        setColor(Color.argb(35, 2, 26, 42))
        cornerRadius = dp(13).toFloat()
        setStroke(dp(1), Color.argb(45, 189, 255, 247))
    }

    private fun equalButton() = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
        marginStart = dp(4)
        marginEnd = dp(4)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onSaveInstanceState(outState: Bundle) {
        web.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
