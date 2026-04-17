package com.hh.app.libbase.common.extension

import android.animation.Animator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.SystemClock
import android.util.DisplayMetrics
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import android.view.ViewPropertyAnimator
import android.view.ViewTreeObserver
import android.view.WindowInsets
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.LayoutRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.Group
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.isGone
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.hh.app.libbase.utils.OnDebounceClickListener
import timber.log.Timber


fun View.show() {
    visibility = View.VISIBLE
}

fun View.hide() {
    visibility = View.GONE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun View.isShowing(): Boolean = isVisible

fun View.isHiding(): Boolean = isGone || isInvisible

fun View.toggleVisibility(useInvisible: Boolean = false) {
    if (isVisible) {
        if (useInvisible) invisible() else hide()
    } else {
        show()
    }
}

fun View.showIf(condition: Boolean) {
    if (condition) show() else hide()
}

fun View.showOrInvisible(condition: Boolean) {
    if (condition) show() else invisible()
}


private var lastClickTime: Long = 0
private const val DEFAULT_CLICK_DELAY = 300L

private fun throttleClick(timeDelay: Long, view: View, action: (View) -> Unit) {
    if (SystemClock.elapsedRealtime() - lastClickTime < timeDelay) return
    lastClickTime = SystemClock.elapsedRealtime()
    action(view)
}

fun View.click(timeDelay: Long = DEFAULT_CLICK_DELAY, action: (View?) -> Unit) {
    setOnClickListener { view ->
        throttleClick(timeDelay, view) { action(view) }
    }
}

fun View.clickZoom(timeDelay: Long = DEFAULT_CLICK_DELAY, action: (View?) -> Unit) {
    setOnCustomTouchViewScale(object : OnCustomClickListener {
        override fun onCustomClick(view: View, event: MotionEvent) {
            throttleClick(timeDelay, view) { action(view) }
        }
    })
}

fun View.clickOpacity(timeDelay: Long = DEFAULT_CLICK_DELAY, action: (View?) -> Unit) {
    setOnCustomTouchViewAlpha(object : OnCustomClickListener {
        override fun onCustomClick(view: View, event: MotionEvent) {
            throttleClick(timeDelay, view) { action(view) }
        }
    })
}

fun View.setOnDebounceClick(onClick: (v: View) -> Unit) {
    setOnClickListener(OnDebounceClickListener.wrap(false, onClick))
}

fun View.setOnDebounceClick(disableAfterClick: Boolean, onClick: (v: View) -> Unit) {
    setOnClickListener(OnDebounceClickListener.wrap(disableAfterClick, onClick))
}

fun setOnDebounceClickJava(view: View, onClick: View.OnClickListener) {
    view.setOnDebounceClick { onClick.onClick(it) }
}

fun View.showKeyboard() {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
}

fun View.hideKeyboard() {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(windowToken, 0)
}

fun Fragment.hideKeyboard() {
    view?.hideKeyboard()
}

fun View.isKeyboardVisible(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        rootWindowInsets?.isVisible(WindowInsets.Type.ime()) ?: false
    } else {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.isActive(this) ?: false
    }
}


fun ViewGroup.inflate(@LayoutRes id: Int, attachToRoot: Boolean = false): View {
    return LayoutInflater.from(context).inflate(id, this, attachToRoot)
}

fun View.setPaddingTop(padding: Int) {
    setPaddingRelative(paddingLeft, padding, paddingRight, paddingBottom)
}

fun View.setPaddingBottom(padding: Int) {
    setPaddingRelative(paddingLeft, paddingTop, paddingRight, padding)
}

internal const val DESIGN_WIDTH_PX = 1080

fun View.resizeView(width: Int, height: Int = 0) {
    val pW = context.getWidthScreenPx() * width / DESIGN_WIDTH_PX
    val pH = if (height == 0) pW else pW * height / width
    layoutParams?.let {
        it.width = pW
        it.height = pH
    }
}

fun View.setTopMarginEqualToStatusBar() {
    val statusBarHeight = context.getStatusBarHeight()
    (layoutParams as? MarginLayoutParams)?.let {
        it.topMargin = statusBarHeight
        layoutParams = it
    }
}

fun View.setTopPaddingEqualToStatusBar() {
    setPadding(paddingLeft, context.getStatusBarHeight(), paddingRight, paddingBottom)
}

@SuppressLint("InternalInsetResource")
fun Context.getStatusBarHeight(): Int {
    val resourceId = resources.getIdentifier("status_bar_height", "dimen", "android")
    return if (resourceId > 0) resources.getDimensionPixelSize(resourceId) else 0
}


fun View.setBackgroundColorRes(@ColorRes color: Int) {
    setBackgroundColor(ContextCompat.getColor(context, color))
}

fun View.setBackgroundAttribute(attr: Int) {
    val outValue = TypedValue()
    context.theme.resolveAttribute(attr, outValue, true)
    background = AppCompatResources.getDrawable(context, outValue.resourceId)
}


fun View.toBitmap(): Bitmap? {
    if (width <= 0 || height <= 0) return null
    val bitmap = createBitmap(width, height)
    draw(Canvas(bitmap))
    return bitmap
}

fun Drawable.toBitmap(): Bitmap {
    if (this is BitmapDrawable) return bitmap
    val w = if (!bounds.isEmpty) bounds.width() else intrinsicWidth
    val h = if (!bounds.isEmpty) bounds.height() else intrinsicHeight
    val bitmap = createBitmap(if (w <= 0) 1 else w, if (h <= 0) 1 else h)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap
}

/**
 * Scale image to fit within the given boundary [bxInPx] x [byInPx].
 * @param keepRatio whether to preserve aspect ratio (default true)
 */
@Throws(NoSuchElementException::class)
fun ImageView.scaleImage(bxInPx: Int, byInPx: Int, keepRatio: Boolean = true) {
    val result = drawable.scaleDrawable(bxInPx, byInPx, context, keepRatio)
    setImageDrawable(result)
    val params = layoutParams
    if (result is BitmapDrawable) {
        params.width = result.bitmap.width
        params.height = result.bitmap.height
        layoutParams = params
    }
}

/**
 * Scale drawable to fit within [bxInPx] x [byInPx].
 * @param keepRatio preserve aspect ratio (default true)
 */
@Throws(NoSuchElementException::class)
fun Drawable.scaleDrawable(
    bxInPx: Int,
    byInPx: Int,
    context: Context,
    keepRatio: Boolean = true
): Drawable {
    val bitmap = (this as? BitmapDrawable)?.bitmap
        ?: throw NoSuchElementException("No bitmap drawable on given view")
    val xScale = bxInPx.toFloat() / bitmap.width
    val yScale = byInPx.toFloat() / bitmap.height
    val scale = if (xScale <= yScale) xScale else yScale
    val matrix = Matrix().apply {
        if (keepRatio) postScale(scale, scale) else postScale(xScale, yScale)
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        .toDrawable(context.resources)
}

fun ImageView.setImageWithTint(imgRes: Int, tintColorRes: Int?) {
    var drawable: Drawable? = VectorDrawableCompat.create(resources, imgRes, null) ?: return
    drawable = DrawableCompat.wrap(drawable!!.mutate())
    if (tintColorRes != null) {
        DrawableCompat.setTint(drawable, ContextCompat.getColor(context, tintColorRes))
    }
    setImageDrawable(drawable)
}


inline fun ViewPropertyAnimator.addListener(
    crossinline onEnd: (Animator) -> Unit = {},
    crossinline onStart: (Animator) -> Unit = {},
    crossinline onCancel: (Animator) -> Unit = {},
    crossinline onRepeat: (Animator) -> Unit = {},
): ViewPropertyAnimator {
    val listener = object : Animator.AnimatorListener {
        override fun onAnimationRepeat(animator: Animator) = onRepeat(animator)
        override fun onAnimationEnd(animator: Animator) = onEnd(animator)
        override fun onAnimationCancel(animator: Animator) = onCancel(animator)
        override fun onAnimationStart(animator: Animator) = onStart(animator)
    }
    setListener(listener)
    return this
}


fun DialogFragment.showIfNotExists(fm: FragmentManager) {
    val tag = this::class.java.simpleName
    val existing = fm.findFragmentByTag(tag)
    if (existing != null && existing.isAdded) return
    if (fm.isStateSaved) {
        Timber.w("Cannot show dialog: FragmentManager state already saved")
        return
    }
    try {
        show(fm, tag)
    } catch (e: IllegalStateException) {
        try {
            fm.beginTransaction().add(this, tag).commitAllowingStateLoss()
        } catch (e2: Exception) {
            Timber.e(e2, "Cannot show dialog")
        }
    }
}

fun FragmentManager.dismissIfExist(tag: String) {
    val fragment = findFragmentByTag(tag)
    if (fragment is DialogFragment && fragment.dialog?.isShowing == true) {
        fragment.dismissAllowingStateLoss()
    }
}


fun LinearLayoutManager.smoothScrollTo(context: Context, index: Int, speedPixel: Float) {
    if (index < 0) return
    startSmoothScroll(object : LinearSmoothScroller(context) {
        override fun getVerticalSnapPreference(): Int = SNAP_TO_START
        override fun calculateSpeedPerPixel(displayMetrics: DisplayMetrics?): Float = speedPixel
    }.apply { targetPosition = index })
}


fun View.setOnGlobalLayoutListener(onGlobalLayout: () -> Unit) {
    viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
        override fun onGlobalLayout() {
            onGlobalLayout()
            viewTreeObserver.removeOnGlobalLayoutListener(this)
        }
    })
}

/**
 * Set click listener for all views referenced inside a ConstraintLayout [Group].
 */
fun Group.setAllOnClickListener(listener: View.OnClickListener?) {
    referencedIds.forEach { id ->
        rootView.findViewById<View>(id).setOnClickListener(listener)
    }
}

enum class DrawablePosition { LEFT, TOP, RIGHT, BOTTOM }

@SuppressLint("ClickableViewAccessibility")
fun TextView.setOnDrawableClickListener(position: DrawablePosition, callback: () -> Unit) {
    setOnTouchListener { _, event ->
        try {
            if (event.action == MotionEvent.ACTION_DOWN) {
                val drawable = compoundDrawables[position.ordinal]
                if (event.rawX >= right - drawable.bounds.width()) {
                    callback()
                    return@setOnTouchListener true
                }
            }
            false
        } catch (ex: Exception) {
            false
        }
    }
}

fun View.setMargin(
    left: Int? = null,
    top: Int? = null,
    right: Int? = null,
    bottom: Int? = null
) {
    val params = layoutParams as? ViewGroup.MarginLayoutParams ?: return
    params.setMargins(
        left ?: params.leftMargin,
        top ?: params.topMargin,
        right ?: params.rightMargin,
        bottom ?: params.bottomMargin
    )
    layoutParams = params
}


