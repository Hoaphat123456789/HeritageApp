package com.hh.app.libbase.common.extension

import android.annotation.SuppressLint
import android.graphics.Rect
import android.view.MotionEvent
import android.view.View

interface OnCustomTouchListener {
    fun onCustomTouchDown(view: View, event: MotionEvent)
    fun onCustomTouchMoveOut(view: View, event: MotionEvent)
    fun onCustomTouchUp(view: View, event: MotionEvent)
    fun onCustomTouchOther(view: View, event: MotionEvent)
}

interface OnCustomClickListener {
    fun onCustomClick(view: View, event: MotionEvent)
}

@SuppressLint("ClickableViewAccessibility")
fun View.setOnCustomTouchView(listener: OnCustomTouchListener?) {
    setOnTouchListener(object : View.OnTouchListener {
        private var rect: Rect? = null

        override fun onTouch(v: View, event: MotionEvent): Boolean {
            if (listener == null) return false
            when {
                event.action == MotionEvent.ACTION_DOWN -> {
                    rect = Rect(v.left, v.top, v.right, v.bottom)
                    listener.onCustomTouchDown(v, event)
                }
                rect != null && !rect!!.contains(
                    v.left + event.x.toInt(),
                    v.top + event.y.toInt()
                ) -> {
                    listener.onCustomTouchMoveOut(v, event)
                    return false
                }
                event.action == MotionEvent.ACTION_UP -> {
                    listener.onCustomTouchUp(v, event)
                }
                else -> {
                    listener.onCustomTouchOther(v, event)
                }
            }
            return true
        }
    })
}

/**
 * Scales view to [pressedScale] on touch down and back to 1f on release.
 * @param pressedScale scale factor when pressed (default 0.9f)
 * @param handleOtherEvents whether to reset scale on other touch events
 */
fun View.setOnCustomTouchViewScale(
    clickListener: OnCustomClickListener?,
    pressedScale: Float = 0.9f,
    handleOtherEvents: Boolean = true
) {
    setOnCustomTouchView(object : OnCustomTouchListener {
        private fun setScale(scale: Float) {
            scaleX = scale
            scaleY = scale
        }

        override fun onCustomTouchDown(view: View, event: MotionEvent) = setScale(pressedScale)
        override fun onCustomTouchMoveOut(view: View, event: MotionEvent) = setScale(1f)
        override fun onCustomTouchUp(view: View, event: MotionEvent) {
            setScale(1f)
            clickListener?.onCustomClick(view, event)
        }
        override fun onCustomTouchOther(view: View, event: MotionEvent) {
            if (handleOtherEvents) setScale(1f)
        }
    })
}

/**
 * Changes view alpha to [pressedAlpha] on touch down and back to 1f on release.
 * @param pressedAlpha alpha value when pressed (default 0.7f)
 */
fun View.setOnCustomTouchViewAlpha(
    clickListener: OnCustomClickListener?,
    pressedAlpha: Float = 0.7f
) {
    setOnCustomTouchView(object : OnCustomTouchListener {
        private var isTouchDown = false
        private var isTouchMoveOutAndUp = false

        override fun onCustomTouchDown(view: View, event: MotionEvent) {
            isTouchDown = true
            alpha = pressedAlpha
        }

        override fun onCustomTouchMoveOut(view: View, event: MotionEvent) {
            isTouchMoveOutAndUp = true
            alpha = 1f
        }

        override fun onCustomTouchUp(view: View, event: MotionEvent) {
            isTouchMoveOutAndUp = true
            alpha = 1f
            clickListener?.onCustomClick(view, event)
        }

        override fun onCustomTouchOther(view: View, event: MotionEvent) {
            if (!isTouchMoveOutAndUp && isTouchDown) alpha = 1f
            isTouchDown = false
            isTouchMoveOutAndUp = false
        }
    })
}
