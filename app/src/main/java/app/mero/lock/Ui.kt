package app.mero.lock

import android.content.Context
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/** Small builders so every screen keeps the same heavy type and the same spacing. */
object Ui {
    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()

    fun title(context: Context, text: String): TextView = TextView(context).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f)
        setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD))
        setTextColor(attrColor(context, android.R.attr.textColorPrimary))
        setPadding(0, dp(context, 8), 0, dp(context, 4))
    }

    fun heading(context: Context, text: String): TextView = TextView(context).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD))
        setTextColor(attrColor(context, androidx.appcompat.R.attr.colorPrimary))
        setPadding(0, dp(context, 20), 0, dp(context, 6))
    }

    fun body(context: Context, text: String): TextView = TextView(context).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        setTypeface(Typeface.create("sans-serif", Typeface.BOLD))
        setTextColor(attrColor(context, android.R.attr.textColorPrimary))
        setPadding(0, dp(context, 4), 0, dp(context, 4))
    }

    fun column(context: Context): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.START
    }

    fun attrColor(context: Context, attr: Int): Int {
        val value = TypedValue()
        return if (context.theme.resolveAttribute(attr, value, true)) {
            if (value.resourceId != 0) context.resources.getColor(value.resourceId, context.theme)
            else value.data
        } else {
            0xFF000000.toInt()
        }
    }

    fun card(context: Context, child: View): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 16), dp(context, 12), dp(context, 16), dp(context, 12))
        background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = dp(context, 20).toFloat()
            setColor(attrColor(context, com.google.android.material.R.attr.colorSurfaceContainer))
        }
        addView(child)
    }
}
