package com.example.start.home.meetings.chat

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import com.example.start.R

class TypingIndicatorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val dot1: View
    private val dot2: View
    private val dot3: View

    private var anim: AnimatorSet? = null

    init {
        orientation = HORIZONTAL
        LayoutInflater.from(context).inflate(R.layout.view_typing_indicator, this, true)
        dot1 = findViewById(R.id.dot1)
        dot2 = findViewById(R.id.dot2)
        dot3 = findViewById(R.id.dot3)

        visibility = GONE
        resetDots()
    }

    fun setTyping(active: Boolean) {
        if (active) {
            if (visibility != VISIBLE) visibility = VISIBLE
            startAnimIfNeeded()
        } else {
            stopAnim()
            visibility = GONE
        }
    }

    private fun startAnimIfNeeded() {
        if (anim?.isRunning == true) return

        val a1 = pulse(dot1, 0L)
        val a2 = pulse(dot2, 150L)
        val a3 = pulse(dot3, 300L)

        anim = AnimatorSet().apply {
            playTogether(a1, a2, a3)
            start()
        }
    }

    private fun pulse(v: View, delay: Long): ObjectAnimator {
        val alpha = PropertyValuesHolder.ofFloat(View.ALPHA, 0.25f, 1f, 0.25f)
        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.85f, 1.15f, 0.85f)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.85f, 1.15f, 0.85f)

        return ObjectAnimator.ofPropertyValuesHolder(v, alpha, scaleX, scaleY).apply {
            duration = 900L
            startDelay = delay
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.RESTART
        }
    }

    private fun stopAnim() {
        anim?.cancel()
        anim = null
        resetDots()
    }

    private fun resetDots() {
        listOf(dot1, dot2, dot3).forEach {
            it.alpha = 0.25f
            it.scaleX = 1f
            it.scaleY = 1f
        }
    }

    override fun onDetachedFromWindow() {
        stopAnim()
        super.onDetachedFromWindow()
    }
}