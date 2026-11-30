package com.aistudy.aistudy.ui

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.content.res.ColorStateList
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.aistudy.aistudy.R
import com.aistudy.aistudy.xp.UnlockCatalog
import com.google.android.material.bottomnavigation.BottomNavigationView

object UiEffects {

    fun animateProgress(bar: ProgressBar, targetProgress: Int) {
        val clamped = targetProgress.coerceIn(0, bar.max)
        if (bar.progress == clamped) return
        val anim = ObjectAnimator.ofInt(bar, "progress", bar.progress, clamped)
        anim.duration = 480L
        anim.interpolator = DecelerateInterpolator()
        anim.start()
    }

    @SuppressLint("ClickableViewAccessibility")
    fun attachPressScale(view: View) {
        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate().scaleX(0.975f).scaleY(0.975f).setDuration(90L).start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(130L).start()
                }
            }
            false
        }
    }

    fun applyDarkSystemBars(activity: Activity?, root: View?) {
        if (activity == null || root == null) return
        val controller = WindowInsetsControllerCompat(activity.window, root)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
    }

    fun applyThemeTags(root: View?, isNight: Boolean) {
        if (root == null) return
        val tag = root.tag?.toString()
        when (tag) {
            "theme_card" -> {
                root.setBackgroundColor(
                    ContextCompat.getColor(
                        root.context,
                        if (isNight) R.color.theme_night_card else R.color.surface_card
                    )
                )
            }
            "theme_text_primary" -> {
                if (root is TextView) {
                    root.setTextColor(
                        ContextCompat.getColor(
                            root.context,
                            if (isNight) R.color.theme_night_text else R.color.text_primary
                        )
                    )
                }
            }
            "theme_text_secondary" -> {
                if (root is TextView) {
                    root.setTextColor(
                        ContextCompat.getColor(
                            root.context,
                            if (isNight) R.color.theme_night_muted else R.color.text_secondary
                        )
                    )
                }
            }
        }

        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                applyThemeTags(root.getChildAt(i), isNight)
            }
        }
    }

    fun applyTheme(
        activity: Activity?,
        root: View?,
        themeId: String?,
        bottomNav: BottomNavigationView? = null
    ) {
        if (root == null) return
        val normalized = UnlockCatalog.normalizeThemeId(themeId)
        if (normalized == UnlockCatalog.THEME_DEFAULT) {
            root.setBackgroundResource(R.drawable.bg_midnight_canvas)
        } else {
            root.setBackgroundResource(UnlockCatalog.backgroundColorRes(normalized))
        }

        applyDarkSystemBars(activity, root)

        if (bottomNav != null) {
            val ctx = bottomNav.context
            bottomNav.setBackgroundColor(
                ContextCompat.getColor(
                    ctx,
                    if (normalized == UnlockCatalog.THEME_NIGHT) R.color.theme_night_card else R.color.surface_nav
                )
            )
            val csl = ContextCompat.getColorStateList(ctx, R.color.selector_bottom_nav_item)
            bottomNav.itemIconTintList = csl
            bottomNav.itemTextColor = csl
            bottomNav.itemActiveIndicatorColor =
                ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.brand_primary_soft))
        }
    }
}
