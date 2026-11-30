package com.dndcompanion.core.designsystem

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Interactive Three.js 3D D20 Relic & Dice Roller WebView (100% offline).
 * Used both as an ambient floating 3D D20 emblem (Auth Welcome) and as an interactive
 * animated 3D D20 roll stage inside Combat Initiative (MOD-04).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThreeD20RollerView(
    rolledResult: Int? = null,
    rollTriggerSeq: Int = 0,
    modifier: Modifier = Modifier,
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(isLoaded, rollTriggerSeq, rolledResult) {
        if (!isLoaded) return@LaunchedEffect
        if (rollTriggerSeq > 0 && rolledResult != null) {
            webViewRef?.evaluateJavascript("if (window.rollD20To) { window.rollD20To($rolledResult); }", null)
        } else if (rolledResult != null) {
            webViewRef?.evaluateJavascript("if (window.setStaticNumber) { window.setStaticNumber($rolledResult); }", null)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                setBackgroundColor(Color.TRANSPARENT)
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                overScrollMode = View.OVER_SCROLL_NEVER
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false

                settings.apply {
                    javaScriptEnabled = true
                    allowFileAccess = true
                    @Suppress("DEPRECATION")
                    allowFileAccessFromFileURLs = true
                    cacheMode = WebSettings.LOAD_NO_CACHE
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        isLoaded = true
                        if (rolledResult != null) {
                            view?.evaluateJavascript("if (window.setStaticNumber) { window.setStaticNumber($rolledResult); }", null)
                        }
                    }
                }

                loadUrl("file:///android_asset/hero_stage/d20_roller.html")
                webViewRef = this
            }
        },
        update = { view -> webViewRef = view },
        onRelease = { view ->
            view.stopLoading()
            view.destroy()
            webViewRef = null
            isLoaded = false
        },
    )
}
