package com.dndcompanion.core.designsystem

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.dndcompanion.core.model.AvatarAppearance
import org.json.JSONObject

/**
 * Reusable Hybrid 2.5D Three.js Stage + Modular 2D Paper-Doll Sprite Viewer.
 * Loads offline assets/hero_stage/hero_stage.html (bundled Three.js) and updates
 * appearance layers instantaneously via JS bridge without reloading the WebView.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Hero25DStageView(
    species: String,
    className: String,
    appearance: AvatarAppearance,
    subspecies: String = "",
    zoomMode: String = "full", // "full" | "face"
    isDark: Boolean = DndThemeTokens.isDark,
    effectEvent: Pair<String, Int>? = null, // e.g. "hit" to seq, "heal" to seq
    modifier: Modifier = Modifier,
) {
    val resolvedGender = appearance.gender.ifBlank { "male" }
    val resolvedOutfit = appearance.outfitStyle.ifBlank { className.lowercase().ifBlank { "fighter" } }
    val resolvedWeapon = appearance.weaponId.ifBlank {
        appearance.equippedWeaponName.ifBlank { AvatarAppearance.defaultWeaponForClass(className) }
    }
    val resolvedHairStyle = appearance.hairStyle.ifBlank {
        if (resolvedGender.equals("female", ignoreCase = true)) "long" else "spiky"
    }
    val supportsV4Hybrid =
        V4HybridAvatarSupport.resolveBaseKey(species, resolvedGender) != null &&
            V4HybridAvatarSupport.resolveOutfitKey(resolvedOutfit) != null

    if (supportsV4Hybrid) {
        V4HybridAvatarView(
            species = species,
            gender = resolvedGender,
            outfit = resolvedOutfit,
            modifier = modifier,
            animate = true,
            active = true,
            weaponId = resolvedWeapon,
            hairStyle = resolvedHairStyle,
            skinTone = appearance.skinTone,
            hairColor = appearance.hairColor,
            eyeColor = appearance.eyeColor,
            cloakColor = appearance.cloakColor,
            cosmeticAccessory = appearance.cosmeticAccessory,
            zoomMode = zoomMode,
            fallback = {
                Hero25DWebStageView(
                    species = species,
                    className = className,
                    appearance = appearance,
                    subspecies = subspecies,
                    zoomMode = zoomMode,
                    isDark = isDark,
                    effectEvent = effectEvent,
                    modifier = Modifier.fillMaxSize(),
                )
            },
        )
    } else {
        Hero25DWebStageView(
            species = species,
            className = className,
            appearance = appearance,
            subspecies = subspecies,
            zoomMode = zoomMode,
            isDark = isDark,
            effectEvent = effectEvent,
            modifier = modifier,
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun Hero25DWebStageView(
    species: String,
    className: String,
    appearance: AvatarAppearance,
    subspecies: String = "",
    zoomMode: String = "full",
    isDark: Boolean = DndThemeTokens.isDark,
    effectEvent: Pair<String, Int>? = null,
    modifier: Modifier = Modifier,
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoaded by remember { mutableStateOf(false) }

    val payloadJson = remember(species, subspecies, className, appearance, zoomMode, isDark) {
        JSONObject().apply {
            put("gender", appearance.gender.ifBlank { "male" })
            put("species", species.ifBlank { "Human" })
            put("subspecies", subspecies)
            put("hairStyle", appearance.hairStyle.ifBlank { if (appearance.gender.equals("female", true)) "long" else "spiky" })
            put("hairColor", appearance.hairColor.ifBlank { "#3B2820" })
            put("eyeColor", appearance.eyeColor.ifBlank { "#2B7A5B" })
            put("skinTone", appearance.skinTone.ifBlank { "default" })
            put("expression", appearance.expression.ifBlank { "determined" })
            put("cloakColor", appearance.cloakColor.ifBlank { "none" })
            put("cosmeticAccessory", appearance.cosmeticAccessory.ifBlank { "none" })
            put("outfitStyle", appearance.outfitStyle.ifBlank { className.lowercase().ifBlank { "fighter" } })
            put("weaponId", appearance.weaponId.ifBlank { AvatarAppearance.defaultWeaponForClass(className) })
            put("offHandId", AvatarAppearance.offHandIdFromItemName(appearance.equippedUtilityName))
            put("equippedArmor", appearance.equippedArmorName)
            put("equippedAccessory", appearance.equippedAccessoryName)
            put("className", className.ifBlank { "Fighter" })
            put("zoomMode", zoomMode)
            put("isDark", isDark)
        }.toString()
    }

    LaunchedEffect(isLoaded, payloadJson) {
        if (isLoaded) {
            webViewRef?.evaluateJavascript(
                "if (window.updateHeroAppearance) { window.updateHeroAppearance(${JSONObject.quote(payloadJson)}); }",
                null,
            )
        }
    }

    LaunchedEffect(isLoaded, effectEvent) {
        if (isLoaded && effectEvent != null) {
            webViewRef?.evaluateJavascript(
                "if (window.triggerHeroEffect) { window.triggerHeroEffect(${JSONObject.quote(effectEvent.first)}); }",
                null,
            )
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        webViewRef?.evaluateJavascript("if (window.setPaused) { window.setPaused(true); }", null)
        webViewRef?.onPause()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        webViewRef?.onResume()
        webViewRef?.evaluateJavascript("if (window.setPaused) { window.setPaused(false); }", null)
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.let { wv ->
                wv.evaluateJavascript("if (window.setPaused) { window.setPaused(true); }", null)
                wv.onPause()
                wv.stopLoading()
                wv.destroy()
            }
            webViewRef = null
            isLoaded = false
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
                    domStorageEnabled = true
                    allowFileAccess = true
                    @Suppress("DEPRECATION")
                    allowFileAccessFromFileURLs = true
                    @Suppress("DEPRECATION")
                    allowUniversalAccessFromFileURLs = false
                    cacheMode = WebSettings.LOAD_DEFAULT
                    useWideViewPort = true
                    loadWithOverviewMode = true
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        isLoaded = true
                        view?.evaluateJavascript(
                            "if (window.updateHeroAppearance) { window.updateHeroAppearance(${JSONObject.quote(payloadJson)}); }",
                            null,
                        )
                    }
                }

                loadUrl("file:///android_asset/hero_stage/hero_stage.html")
                webViewRef = this
            }
        },
        update = { view ->
            webViewRef = view
        },
        onRelease = { view ->
            view.stopLoading()
            view.destroy()
            webViewRef = null
            isLoaded = false
        },
    )
}
