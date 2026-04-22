package com.cdahmad.text_expansion

import android.annotation.SuppressLint
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.BlurMaskFilter.Blur
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Paint.FontMetricsInt
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.text.Html
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.AbsoluteSizeSpan
import android.text.style.AlignmentSpan
import android.text.style.BackgroundColorSpan
import android.text.style.CharacterStyle
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.LeadingMarginSpan
import android.text.style.LineHeightSpan
import android.text.style.MaskFilterSpan
import android.text.style.RelativeSizeSpan
import android.text.style.ReplacementSpan
import android.text.style.ScaleXSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.SubscriptSpan
import android.text.style.SuperscriptSpan
import android.text.style.TypefaceSpan
import android.text.style.URLSpan
import android.text.style.UnderlineSpan
import android.text.style.UpdateAppearance
import android.view.View
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.FloatRange
import androidx.annotation.IntDef
import androidx.annotation.IntRange
import androidx.core.content.ContextCompat
import java.io.Serializable
import java.lang.ref.WeakReference

class SpanHelper constructor(val mTextView: TextView) {
    @IntDef(ALIGN_BOTTOM, ALIGN_BASELINE, ALIGN_CENTER, ALIGN_TOP)
    @Retention(AnnotationRetention.SOURCE)
    annotation class Align

    private var mText: CharSequence?
    private var flag = 0
    private var foregroundColor = 0
    private var backgroundColor = 0
    private var lineHeight = 0
    private var alignLine = 0
    private var quoteColor = 0
    private var stripeWidth = 0
    private var quoteGapWidth = 0
    private var first = 0
    private var rest = 0
    private var bulletColor = 0
    private var bulletRadius = 0
    private var bulletGapWidth = 0
    private var fontSize = 0
    private var proportion = 0f
    private var xProportion = 0f
    private var isStrikethrough = false
    private var isUnderline = false
    private var isSuperscript = false
    private var isSubscript = false
    private var isBold = false
    private var isItalic = false
    private var isBoldItalic = false
    private var fontFamily: String? = null
    private var typeface: Typeface? = null
    private var alignment: Layout.Alignment? = null
    private var verticalAlign = 0
    private var clickSpan: ClickableSpan? = null
    private var url: String? = null
    private var blurRadius = 0f
    private var style: Blur? = null
    private var shader: Shader? = null
    private var shadowRadius = 0f
    private var shadowDx = 0f
    private var shadowDy = 0f
    private var shadowColor = 0
    private var spans: MutableList<Any?> = mutableListOf()

    private var imageBitmap: Bitmap? = null
    private var imageDrawable: Drawable? = null
    private var imageResourceId = 0
    private var alignImage = 0

    private var spaceSize = 0
    private var spaceColor = 0

    private val mBuilder: SerializableSpannableStringBuilder
    private var isCreated = false

    private var mType: Int
    private val mTypeCharSequence = 0
    private val mTypeImage = 1
    private val mTypeSpace = 2


    init {
        mBuilder = SerializableSpannableStringBuilder()
        mText = ""
        mType = -1
        setDefault()
    }

    private fun setDefault() {
        flag = Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        foregroundColor = COLOR_DEFAULT
        backgroundColor = COLOR_DEFAULT
        lineHeight = -1
        quoteColor = COLOR_DEFAULT
        first = -1
        bulletColor = COLOR_DEFAULT
        fontSize = -1
        proportion = -1f
        xProportion = -1f
        isStrikethrough = false
        isUnderline = false
        isSuperscript = false
        isSubscript = false
        isBold = false
        isItalic = false
        isBoldItalic = false
        fontFamily = null
        typeface = null
        alignment = null
        verticalAlign = -1
        clickSpan = null
        url = null
        blurRadius = -1f
        shader = null
        shadowRadius = -1f
        spans = mutableListOf()

        imageBitmap = null
        imageDrawable = null
        imageResourceId = -1

        spaceSize = -1
    }

    /**
     * Set the span of flag.
     * 
     * @param flag The flag.
     * 
     *  * [Spanned.SPAN_INCLUSIVE_EXCLUSIVE]
     *  * [Spanned.SPAN_INCLUSIVE_INCLUSIVE]
     *  * [Spanned.SPAN_EXCLUSIVE_EXCLUSIVE]
     *  * [Spanned.SPAN_EXCLUSIVE_INCLUSIVE]
     * 
     * @return the single [SpanHelper] instance
     */
    fun setFlag(flag: Int): SpanHelper {
        this.flag = flag
        return this
    }

    /**
     * Set the span of foreground's color.
     * 
     * @param color The color of foreground
     * @return the single [SpanHelper] instance
     */
    fun setForegroundColor(@ColorInt color: Int): SpanHelper {
        this.foregroundColor = color
        return this
    }

    /**
     * Set the span of background's color.
     * 
     * @param color The color of background
     * @return the single [SpanHelper] instance
     */
    fun setBackgroundColor(@ColorInt color: Int): SpanHelper {
        this.backgroundColor = color
        return this
    }

    /**
     * Set the span of line height.
     * 
     * @param lineHeight The line height, in pixel.
     * @return the single [SpanHelper] instance
     */
    fun setLineHeight(@IntRange(from = 0) lineHeight: Int): SpanHelper {
        return setLineHeight(lineHeight, ALIGN_CENTER)
    }

    /**
     * Set the span of line height.
     * 
     * @param lineHeight The line height, in pixel.
     * @param align      The alignment.
     * 
     *  * Align.ALIGN_TOP
     *  * Align.ALIGN_CENTER
     *  * Align.ALIGN_BOTTOM
     * 
     * @return the single [SpanHelper] instance
     */
    fun setLineHeight(
        @IntRange(from = 0) lineHeight: Int,
        @Align align: Int
    ): SpanHelper {
        this.lineHeight = lineHeight
        this.alignLine = align
        return this
    }

    /**
     * Set the span of quote's color.
     * 
     * @param color The color of quote
     * @return the single [SpanHelper] instance
     */
    fun setQuoteColor(@ColorInt color: Int): SpanHelper {
        return setQuoteColor(color, 2, 2)
    }

    /**
     * Set the span of quote's color.
     * 
     * @param color       The color of quote.
     * @param stripeWidth The width of stripe, in pixel.
     * @param gapWidth    The width of gap, in pixel.
     * @return the single [SpanHelper] instance
     */
    fun setQuoteColor(
        @ColorInt color: Int,
        @IntRange(from = 1) stripeWidth: Int,
        @IntRange(from = 0) gapWidth: Int
    ): SpanHelper {
        this.quoteColor = color
        this.stripeWidth = stripeWidth
        this.quoteGapWidth = gapWidth
        return this
    }

    /**
     * Set the span of leading margin.
     * 
     * @param first The indent for the first line of the paragraph.
     * @param rest  The indent for the remaining lines of the paragraph.
     * @return the single [SpanHelper] instance
     */
    fun setLeadingMargin(
        @IntRange(from = 0) first: Int,
        @IntRange(from = 0) rest: Int
    ): SpanHelper {
        this.first = first
        this.rest = rest
        return this
    }

    /**
     * Set the span of bullet.
     * 
     * @param gapWidth The width of gap, in pixel.
     * @return the single [SpanHelper] instance
     */
    fun setBullet(@IntRange(from = 0) gapWidth: Int): SpanHelper {
        return setBullet(0, 3, gapWidth)
    }

    /**
     * Set the span of bullet.
     * 
     * @param color    The color of bullet.
     * @param radius   The radius of bullet, in pixel.
     * @param gapWidth The width of gap, in pixel.
     * @return the single [SpanHelper] instance
     */
    fun setBullet(
        @ColorInt color: Int,
        @IntRange(from = 0) radius: Int,
        @IntRange(from = 0) gapWidth: Int
    ): SpanHelper {
        this.bulletColor = color
        this.bulletRadius = radius
        this.bulletGapWidth = gapWidth
        return this
    }

    /**
     * Set the span of font's size.
     * 
     * @param size The size of font.
     * @return the single [SpanHelper] instance
     */
    fun setFontSize(@IntRange(from = 0) size: Int): SpanHelper {
        return setFontSize(size, false)
    }

    /**
     * Set the span of size of font.
     * 
     * @param size The size of font.
     * @param isSp True to use sp, false to use pixel.
     * @return the single [SpanHelper] instance
     */
    fun setFontSize(@IntRange(from = 0) size: Int, isSp: Boolean): SpanHelper {
        if (isSp) {
            val fontScale = Resources.getSystem().displayMetrics.scaledDensity
            this.fontSize = (size * fontScale + 0.5f).toInt()
        } else {
            this.fontSize = size
        }
        return this
    }

    /**
     * Set the span of proportion of font.
     * 
     * @param proportion The proportion of font.
     * @return the single [SpanHelper] instance
     */
    fun setFontProportion(proportion: Float): SpanHelper {
        this.proportion = proportion
        return this
    }

    /**
     * Set the span of transverse proportion of font.
     * 
     * @param proportion The transverse proportion of font.
     * @return the single [SpanHelper] instance
     */
    fun setFontXProportion(proportion: Float): SpanHelper {
        this.xProportion = proportion
        return this
    }

    /**
     * Set the span of strikethrough.
     * 
     * @return the single [SpanHelper] instance
     */
    fun setStrikethrough(): SpanHelper {
        this.isStrikethrough = true
        return this
    }

    /**
     * Set the span of underline.
     * 
     * @return the single [SpanHelper] instance
     */
    fun setUnderline(): SpanHelper {
        this.isUnderline = true
        return this
    }

    /**
     * Set the span of superscript.
     * 
     * @return the single [SpanHelper] instance
     */
    fun setSuperscript(): SpanHelper {
        this.isSuperscript = true
        return this
    }

    /**
     * Set the span of subscript.
     * 
     * @return the single [SpanHelper] instance
     */
    fun setSubscript(): SpanHelper {
        this.isSubscript = true
        return this
    }

    /**
     * Set the span of bold.
     * 
     * @return the single [SpanHelper] instance
     */
    fun setBold(): SpanHelper {
        isBold = true
        return this
    }

    /**
     * Set the span of italic.
     * 
     * @return the single [SpanHelper] instance
     */
    fun setItalic(): SpanHelper {
        isItalic = true
        return this
    }

    /**
     * Set the span of bold italic.
     * 
     * @return the single [SpanHelper] instance
     */
    fun setBoldItalic(): SpanHelper {
        isBoldItalic = true
        return this
    }

    /**
     * Set the span of font family.
     * 
     * @param fontFamily The font family.
     * 
     *  * monospace
     *  * serif
     *  * sans-serif
     * 
     * @return the single [SpanHelper] instance
     */
    fun setFontFamily(fontFamily: String): SpanHelper {
        this.fontFamily = fontFamily
        return this
    }

    /**
     * Set the span of typeface.
     * 
     * @param typeface The typeface.
     * @return the single [SpanHelper] instance
     */
    fun setTypeface(typeface: Typeface): SpanHelper {
        this.typeface = typeface
        return this
    }

    /**
     * Set the span of horizontal alignment.
     * 
     * @param alignment The alignment.
     * 
     *  * Alignment.ALIGN_NORMAL
     *  * Alignment.ALIGN_OPPOSITE
     *  * Alignment.ALIGN_CENTER
     * 
     * @return the single [SpanHelper] instance
     */
    fun setHorizontalAlign(alignment: Layout.Alignment): SpanHelper {
        this.alignment = alignment
        return this
    }

    /**
     * Set the span of vertical alignment.
     * 
     * @param align The alignment.
     * 
     *  * Align.ALIGN_TOP
     *  * Align.ALIGN_CENTER
     *  * Align.ALIGN_BASELINE
     *  * Align.ALIGN_BOTTOM
     * 
     * @return the single [SpanHelper] instance
     */
    fun setVerticalAlign(@Align align: Int): SpanHelper {
        this.verticalAlign = align
        return this
    }

    /**
     * Set the span of click.
     * 
     * Must set `view.setMovementMethod(LinkMovementMethod.getInstance())`
     * 
     * @param clickSpan The span of click.
     * @return the single [SpanHelper] instance
     */
    fun setClickSpan(clickSpan: ClickableSpan): SpanHelper {
        setMovementMethodIfNeed()
        this.clickSpan = clickSpan
        return this
    }

    /**
     * Set the span of click.
     * 
     * Must set `view.setMovementMethod(LinkMovementMethod.getInstance())`
     * 
     * @param color         The color of click span.
     * @param underlineText True to support underline, false otherwise.
     * @param listener      The listener of click span.
     * @return the single [SpanHelper] instance
     */
    fun setClickSpan(
        @ColorInt color: Int,
        underlineText: Boolean,
        listener: View.OnClickListener?
    ): SpanHelper {
        setMovementMethodIfNeed()
        this.clickSpan = object : ClickableSpan() {
            override fun updateDrawState(paint: TextPaint) {
                paint.setColor(color)
                paint.setUnderlineText(underlineText)
            }

            override fun onClick(widget: View) {
                if (listener != null) {
                    listener.onClick(widget)
                }
            }
        }
        return this
    }

    /**
     * Set the span of url.
     * 
     * Must set `view.setMovementMethod(LinkMovementMethod.getInstance())`
     * 
     * @param url The url.
     * @return the single [SpanHelper] instance
     */
    fun setUrl(url: String): SpanHelper {
        setMovementMethodIfNeed()
        this.url = url
        return this
    }

    private fun setMovementMethodIfNeed() {
        if (mTextView.movementMethod == null) {
            mTextView.movementMethod = LinkMovementMethod.getInstance()
        }
    }

    /**
     * Set the span of blur.
     * 
     * @param radius The radius of blur.
     * @param style  The style.
     * 
     *  * [Blur.NORMAL]
     *  * [Blur.SOLID]
     *  * [Blur.OUTER]
     *  * [Blur.INNER]
     * 
     * @return the single [SpanHelper] instance
     */
    fun setBlur(
        @FloatRange(from = 0.0, fromInclusive = false) radius: Float,
        style: Blur?
    ): SpanHelper {
        this.blurRadius = radius
        this.style = style
        return this
    }

    /**
     * Set the span of shader.
     * 
     * @param shader The shader.
     * @return the single [SpanHelper] instance
     */
    fun setShader(shader: Shader): SpanHelper {
        this.shader = shader
        return this
    }

    /**
     * Set the span of shadow.
     * 
     * @param radius      The radius of shadow.
     * @param dx          X-axis offset, in pixel.
     * @param dy          Y-axis offset, in pixel.
     * @param shadowColor The color of shadow.
     * @return the single [SpanHelper] instance
     */
    fun setShadow(
        @FloatRange(from = 0.0, fromInclusive = false) radius: Float,
        dx: Float,
        dy: Float,
        shadowColor: Int
    ): SpanHelper {
        this.shadowRadius = radius
        this.shadowDx = dx
        this.shadowDy = dy
        this.shadowColor = shadowColor
        return this
    }


    /**
     * Set the spans.
     * 
     * @param spans The spans.
     * @return the single [SpanHelper] instance
     */
    fun setSpans(vararg spans: Any): SpanHelper {
        if (spans.size > 0) {
            this.spans.addAll(spans)
        }
        return this
    }

    /**
     * Append the text text.
     * 
     * @param text The text.
     * @return the single [SpanHelper] instance
     */
    fun append(text: CharSequence): SpanHelper {
        apply(mTypeCharSequence)
        mText = text
        return this
    }

    /**
     * Append one line.
     * 
     * @return the single [SpanHelper] instance
     */
    fun appendLine(): SpanHelper {
        apply(mTypeCharSequence)
        mText = LINE_SEPARATOR
        return this
    }

    /**
     * Append text and one line.
     * 
     * @return the single [SpanHelper] instance
     */
    fun appendLine(text: CharSequence): SpanHelper {
        apply(mTypeCharSequence)
        mText = text.toString() + LINE_SEPARATOR
        return this
    }

    /**
     * Append one image.
     * 
     * @param bitmap The bitmap.
     * @param align  The alignment.
     * 
     *  * Align.ALIGN_TOP
     *  * Align.ALIGN_CENTER
     *  * Align.ALIGN_BASELINE
     *  * Align.ALIGN_BOTTOM
     * 
     * @return the single [SpanHelper] instance
     */
    /**
     * Append one image.
     * 
     * @param bitmap The bitmap of image.
     * @return the single [SpanHelper] instance
     */
    @JvmOverloads
    fun appendImage(bitmap: Bitmap, @Align align: Int = ALIGN_BOTTOM): SpanHelper {
        apply(mTypeImage)
        this.imageBitmap = bitmap
        this.alignImage = align
        return this
    }

    /**
     * Append one image.
     * 
     * @param drawable The drawable of image.
     * @param align    The alignment.
     * 
     *  * Align.ALIGN_TOP
     *  * Align.ALIGN_CENTER
     *  * Align.ALIGN_BASELINE
     *  * Align.ALIGN_BOTTOM
     * 
     * @return the single [SpanHelper] instance
     */
    /**
     * Append one image.
     * 
     * @param drawable The drawable of image.
     * @return the single [SpanHelper] instance
     */
    @JvmOverloads
    fun appendImage(drawable: Drawable, @Align align: Int = ALIGN_BOTTOM): SpanHelper {
        apply(mTypeImage)
        this.imageDrawable = drawable
        this.alignImage = align
        return this
    }


    /**
     * Append one image.
     * 
     * @param resourceId The resource id of image.
     * @return the single [SpanHelper] instance
     */
    @JvmOverloads
    fun appendImage(@DrawableRes resourceId: Int, @Align align: Int = ALIGN_BOTTOM): SpanHelper {
        apply(mTypeImage)
        this.imageResourceId = resourceId
        this.alignImage = align
        return this
    }

    /**
     * Append space.
     * 
     * @param size  The size of space.
     * @param color The color of space.
     * @return the single [SpanHelper] instance
     */
    /**
     * Append space.
     * 
     * @param size The size of space.
     * @return the single [SpanHelper] instance
     */
    @JvmOverloads
    fun appendSpace(
        @IntRange(from = 0) size: Int,
        @ColorInt color: Int = Color.TRANSPARENT
    ): SpanHelper {
        apply(mTypeSpace)
        spaceSize = size
        spaceColor = color
        return this
    }

    private fun apply(type: Int) {
        applyLast()
        mType = type
    }

    fun get(): SpannableStringBuilder {
        return mBuilder
    }

    /**
     * Create the span string.
     * 
     * @return the span string
     */
    fun create(): SpannableStringBuilder {
        applyLast()
        isCreated = true
        return mBuilder
    }

    private fun applyLast() {
        if (isCreated) {
            return
        }
        if (mType == mTypeCharSequence) {
            updateCharCharSequence()
        } else if (mType == mTypeImage) {
            updateImage()
        } else if (mType == mTypeSpace) {
            updateSpace()
        }
        setDefault()
    }

    private fun updateCharCharSequence() {
        if ((mText?.length ?: 0) == 0) return
        var start = mBuilder.length
        if (start == 0 && lineHeight != -1) { // bug of LineHeightSpan when first line
            mBuilder.append(2.toChar().toString())
                .append("\n")
                .setSpan(AbsoluteSizeSpan(0), 0, 2, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            start = 2
        }
        mBuilder.append(mText)
        val end = mBuilder.length
        if (verticalAlign != -1) {
            mBuilder.setSpan(VerticalAlignSpan(verticalAlign), start, end, flag)
        }
        if (foregroundColor != COLOR_DEFAULT) {
            mBuilder.setSpan(ForegroundColorSpan(foregroundColor), start, end, flag)
        }
        if (backgroundColor != COLOR_DEFAULT) {
            mBuilder.setSpan(BackgroundColorSpan(backgroundColor), start, end, flag)
        }
        if (first != -1) {
            mBuilder.setSpan(LeadingMarginSpan.Standard(first, rest), start, end, flag)
        }
        if (quoteColor != COLOR_DEFAULT) {
            mBuilder.setSpan(
                CustomQuoteSpan(quoteColor, stripeWidth, quoteGapWidth),
                start,
                end,
                flag
            )
        }
        if (bulletColor != COLOR_DEFAULT) {
            mBuilder.setSpan(
                CustomBulletSpan(bulletColor, bulletRadius, bulletGapWidth),
                start,
                end,
                flag
            )
        }
        if (fontSize != -1) {
            mBuilder.setSpan(AbsoluteSizeSpan(fontSize, false), start, end, flag)
        }
        if (proportion != -1f) {
            mBuilder.setSpan(RelativeSizeSpan(proportion), start, end, flag)
        }
        if (xProportion != -1f) {
            mBuilder.setSpan(ScaleXSpan(xProportion), start, end, flag)
        }
        if (lineHeight != -1) {
            mBuilder.setSpan(CustomLineHeightSpan(lineHeight, alignLine), start, end, flag)
        }
        if (isStrikethrough) {
            mBuilder.setSpan(StrikethroughSpan(), start, end, flag)
        }
        if (isUnderline) {
            mBuilder.setSpan(UnderlineSpan(), start, end, flag)
        }
        if (isSuperscript) {
            mBuilder.setSpan(SuperscriptSpan(), start, end, flag)
        }
        if (isSubscript) {
            mBuilder.setSpan(SubscriptSpan(), start, end, flag)
        }
        if (isBold) {
            mBuilder.setSpan(StyleSpan(Typeface.BOLD), start, end, flag)
        }
        if (isItalic) {
            mBuilder.setSpan(StyleSpan(Typeface.ITALIC), start, end, flag)
        }
        if (isBoldItalic) {
            mBuilder.setSpan(StyleSpan(Typeface.BOLD_ITALIC), start, end, flag)
        }
        if (fontFamily != null) {
            mBuilder.setSpan(TypefaceSpan(fontFamily), start, end, flag)
        }
        typeface?.let {
            mBuilder.setSpan(CustomTypefaceSpan(it), start, end, flag)
        }
        alignment?.let {
            mBuilder.setSpan(AlignmentSpan.Standard(it), start, end, flag)
        }
        if (clickSpan != null) {
            mBuilder.setSpan(clickSpan, start, end, flag)
        }
        if (url != null) {
            mBuilder.setSpan(URLSpan(url), start, end, flag)
        }
        if (blurRadius != -1f && style != null) {
            mBuilder.setSpan(
                MaskFilterSpan(BlurMaskFilter(blurRadius, style)),
                start,
                end,
                flag
            )
        }
        if (shader != null) {
            mBuilder.setSpan(ShaderSpan(shader), start, end, flag)
        }
        if (shadowRadius != -1f) {
            mBuilder.setSpan(
                ShadowSpan(shadowRadius, shadowDx, shadowDy, shadowColor),
                start,
                end,
                flag
            )
        }
        for (span in spans) {
            mBuilder.setSpan(span, start, end, flag)
        }
    }

    private fun updateImage() {
        val start = mBuilder.length
        mText = "<img>"
        updateCharCharSequence()
        val end = mBuilder.length
        imageBitmap?.let {
            mBuilder.setSpan(CustomImageSpan(mTextView, it, alignImage), start, end, flag)
            return
        }
        imageDrawable?.let {
            mBuilder.setSpan(
                CustomImageSpan(mTextView, it, alignImage),
                start,
                end,
                flag
            )
            return
        }
        if (imageResourceId != -1) {
            mBuilder.setSpan(
                CustomImageSpan(mTextView, imageResourceId, alignImage),
                start,
                end,
                flag
            )
        }
    }

    private fun updateSpace() {
        val start = mBuilder.length
        mText = "< >"
        updateCharCharSequence()
        val end = mBuilder.length
        mBuilder.setSpan(SpaceSpan(spaceSize, spaceColor), start, end, flag)
    }

    class VerticalAlignSpan(val mVerticalAlignment: Int) : ReplacementSpan() {
        override fun getSize(
            paint: Paint,
            text: CharSequence,
            start: Int,
            end: Int,
            fm: FontMetricsInt?
        ): Int {
            var text = text
            text = text.subSequence(start, end)
            return paint.measureText(text.toString()).toInt()
        }

        override fun draw(
            canvas: Canvas,
            text: CharSequence,
            start: Int,
            end: Int,
            x: Float,
            top: Int,
            y: Int,
            bottom: Int,
            paint: Paint
        ) {
            var text = text
            text = text.subSequence(start, end)
            val fm = paint.getFontMetricsInt()

            //            int need = height - (v + fm.descent - fm.ascent - spanstartv);
//            if (need > 0) {
//                if (mVerticalAlignment == ALIGN_TOP) {
//                    fm.descent += need;
//                } else if (mVerticalAlignment == ALIGN_CENTER) {
//                    fm.descent += need / 2;
//                    fm.ascent -= need / 2;
//                } else {
//                    fm.ascent -= need;
//                }
//            }
//            need = height - (v + fm.bottom - fm.top - spanstartv);
//            if (need > 0) {
//                if (mVerticalAlignment == ALIGN_TOP) {
//                    fm.bottom += need;
//                } else if (mVerticalAlignment == ALIGN_CENTER) {
//                    fm.bottom += need / 2;
//                    fm.top -= need / 2;
//                } else {
//                    fm.top -= need;
//                }
//            }
            canvas.drawText(
                text.toString(),
                x,
                (y - ((y + fm.descent + y + fm.ascent) / 2 - (bottom + top) / 2)).toFloat(),
                paint
            )
        }

        companion object {
            const val ALIGN_CENTER: Int = 2
            const val ALIGN_TOP: Int = 3
        }
    }

    class CustomLineHeightSpan(private val height: Int, val mVerticalAlignment: Int) :
        LineHeightSpan {
        var sfm: FontMetricsInt? = null
        override fun chooseHeight(
            text: CharSequence, start: Int, end: Int,
            spanstartv: Int, v: Int, fm: FontMetricsInt
        ) {
//            LogUtils.e(fm, sfm);
            if (sfm == null) {
                sfm = FontMetricsInt().apply {
                    top = fm.top
                    ascent = fm.ascent
                    descent = fm.descent
                    bottom = fm.bottom
                    leading = fm.leading
                }

            } else {
                sfm?.let { sfm ->
                    fm.top = sfm.top
                    fm.ascent = sfm.ascent
                    fm.descent = sfm.descent
                    fm.bottom = sfm.bottom
                    fm.leading = sfm.leading
                }

            }
            var need = height - (v + fm.descent - fm.ascent - spanstartv)
            if (need > 0) {
                if (mVerticalAlignment == ALIGN_TOP) {
                    fm.descent += need
                } else if (mVerticalAlignment == ALIGN_CENTER) {
                    fm.descent += need / 2
                    fm.ascent -= need / 2
                } else {
                    fm.ascent -= need
                }
            }
            need = height - (v + fm.bottom - fm.top - spanstartv)
            if (need > 0) {
                if (mVerticalAlignment == ALIGN_TOP) {
                    fm.bottom += need
                } else if (mVerticalAlignment == ALIGN_CENTER) {
                    fm.bottom += need / 2
                    fm.top -= need / 2
                } else {
                    fm.top -= need
                }
            }
            if (end == (text as Spanned).getSpanEnd(this)) {
                sfm = null
            }
            //            LogUtils.e(fm, sfm);
        }


        companion object {
            const val ALIGN_CENTER: Int = 2
            const val ALIGN_TOP: Int = 3


        }
    }

    class SpaceSpan constructor(
        private val width: Int,
        color: Int = Color.TRANSPARENT
    ) : ReplacementSpan() {
        private val paint = Paint()

        init {
            paint.setColor(color)
            paint.setStyle(Paint.Style.FILL)
        }

        override fun getSize(
            paint: Paint, text: CharSequence?,
            @IntRange(from = 0) start: Int,
            @IntRange(from = 0) end: Int,
            fm: FontMetricsInt?
        ): Int {
            return width
        }

        override fun draw(
            canvas: Canvas, text: CharSequence?,
            @IntRange(from = 0) start: Int,
            @IntRange(from = 0) end: Int,
            x: Float, top: Int, y: Int, bottom: Int,
            paint: Paint
        ) {
            canvas.drawRect(x, top.toFloat(), x + width, bottom.toFloat(), this.paint)
        }
    }

    class CustomQuoteSpan constructor(
        private val color: Int,
        private val stripeWidth: Int,
        private val gapWidth: Int
    ) : LeadingMarginSpan {
        override fun getLeadingMargin(first: Boolean): Int {
            return stripeWidth + gapWidth
        }

        override fun drawLeadingMargin(
            c: Canvas, p: Paint, x: Int, dir: Int,
            top: Int, baseline: Int, bottom: Int,
            text: CharSequence?, start: Int, end: Int,
            first: Boolean, layout: Layout?
        ) {
            val style = p.getStyle()
            val color = p.getColor()

            p.setStyle(Paint.Style.FILL)
            p.setColor(this.color)

            c.drawRect(
                x.toFloat(),
                top.toFloat(),
                (x + dir * stripeWidth).toFloat(),
                bottom.toFloat(),
                p
            )

            p.setStyle(style)
            p.setColor(color)
        }
    }

    internal class CustomBulletSpan constructor(
        private val color: Int,
        private val radius: Int,
        private val gapWidth: Int
    ) : LeadingMarginSpan {
        private var sBulletPath: Path? = null

        override fun getLeadingMargin(first: Boolean): Int {
            return 2 * radius + gapWidth
        }

        override fun drawLeadingMargin(
            c: Canvas, p: Paint, x: Int, dir: Int,
            top: Int, baseline: Int, bottom: Int,
            text: CharSequence, start: Int, end: Int,
            first: Boolean, l: Layout?
        ) {
            if ((text as Spanned).getSpanStart(this) == start) {
                val style = p.getStyle()
                var oldColor = p.getColor()
                p.setColor(color)
                p.setStyle(Paint.Style.FILL)
                if (c.isHardwareAccelerated()) {
                    if (sBulletPath == null) {
                        sBulletPath = Path().apply {
                            addCircle(0.0f, 0.0f, radius.toFloat(), Path.Direction.CW)
                        }
                        // Bullet is slightly better to avoid aliasing artifacts on mdpi devices.
                    }
                    c.save()
                    c.translate((x + dir * radius).toFloat(), (top + bottom) / 2.0f)
                    sBulletPath?.let {
                        c.drawPath(it, p)
                    }
                    c.restore()
                } else {
                    c.drawCircle(
                        (x + dir * radius).toFloat(),
                        (top + bottom) / 2.0f,
                        radius.toFloat(),
                        p
                    )
                }
                p.setColor(oldColor)
                p.setStyle(style)
            }
        }
    }

    @SuppressLint("ParcelCreator")
    class CustomTypefaceSpan constructor(private val newType: Typeface) :
        TypefaceSpan(newType) {
        override fun updateDrawState(textPaint: TextPaint) {
            apply(textPaint, newType)
        }

        override fun updateMeasureState(paint: TextPaint) {
            apply(paint, newType)
        }

        private fun apply(paint: Paint, tf: Typeface) {
            val oldStyle: Int
            val old = paint.getTypeface()
            if (old == null) {
                oldStyle = 0
            } else {
                oldStyle = old.getStyle()
            }

            val fake = oldStyle and tf.style.inv()
            if ((fake and Typeface.BOLD) != 0) {
                paint.setFakeBoldText(true)
            }

            if ((fake and Typeface.ITALIC) != 0) {
                paint.setTextSkewX(-0.25f)
            }

            paint.shader

            paint.typeface = tf
        }
    }

    open class CustomImageSpan : CustomDynamicDrawableSpan {
        private var mDrawable: Drawable? = null
        private var mResourceId = 0

        constructor(
            textView: TextView,
            b: Bitmap,
            verticalAlignment: Int
        ) : super(textView, verticalAlignment) {
            mDrawable = BitmapDrawable(textView.resources, b).apply {
                setBounds(
                    0, 0, intrinsicWidth, intrinsicHeight
                )
            }
        }

        constructor(textView: TextView, d: Drawable, verticalAlignment: Int) : super(
            textView,
            verticalAlignment
        ) {
            mDrawable = d.apply {
                setBounds(
                    0, 0, intrinsicWidth, getIntrinsicHeight()
                )
            }
        }


        constructor(
            textView: TextView,
            @DrawableRes resourceId: Int,
            verticalAlignment: Int
        ) : super(textView, verticalAlignment) {
            mResourceId = resourceId
        }

        override val drawable: Drawable?
            get() {
                return mDrawable ?: ContextCompat.getDrawable(textView.context, mResourceId)
                    ?.apply {
                        setBounds(
                            0, 0, getIntrinsicWidth(), getIntrinsicHeight()
                        )
                        mDrawable = this
                    }
            }
    }

    abstract class CustomDynamicDrawableSpan : ReplacementSpan {
        val mVerticalAlignment: Int
        var textView: TextView

        private constructor(textView: TextView) {
            this.textView = textView
            mVerticalAlignment = ALIGN_BOTTOM
        }

        constructor(textView: TextView, verticalAlignment: Int) {
            this.textView = textView
            mVerticalAlignment = verticalAlignment
        }

        abstract val drawable: Drawable?

        override fun getSize(
            paint: Paint, text: CharSequence?,
            start: Int, end: Int, fm: FontMetricsInt?
        ): Int {
            val d = this.cachedDrawable ?: return 0
            val rect = d.bounds
            if (fm != null) {
//                LogUtils.d("fm.top: " + fm.top,
//                        "fm.ascent: " + fm.ascent,
//                        "fm.descent: " + fm.descent,
//                        "fm.bottom: " + fm.bottom,
//                        "lineHeight: " + (fm.bottom - fm.top));
                val lineHeight = fm.bottom - fm.top
                if (lineHeight < rect.height()) {
                    if (mVerticalAlignment == ALIGN_TOP) {
                        fm.top = fm.top
                        fm.bottom = rect.height() + fm.top
                    } else if (mVerticalAlignment == ALIGN_CENTER) {
                        fm.top = -rect.height() / 2 - lineHeight / 4
                        fm.bottom = rect.height() / 2 - lineHeight / 4
                    } else {
                        fm.top = -rect.height() + fm.bottom
                        fm.bottom = fm.bottom
                    }
                    fm.ascent = fm.top
                    fm.descent = fm.bottom
                }
            }
            return rect.right
        }

        override fun draw(
            canvas: Canvas, text: CharSequence?,
            start: Int, end: Int, x: Float,
            top: Int, y: Int, bottom: Int, paint: Paint
        ) {
            val d = this.cachedDrawable ?: return
            val rect = d.getBounds()
            canvas.save()
            val transY: Float
            val lineHeight = bottom - top
            //            LogUtils.d("rectHeight: " + rect.height(),
//                    "lineHeight: " + (bottom - top));
            if (rect.height() < lineHeight) {
                if (mVerticalAlignment == ALIGN_TOP) {
                    transY = top.toFloat()
                } else if (mVerticalAlignment == ALIGN_CENTER) {
                    transY = ((bottom + top - rect.height()) / 2).toFloat()
                } else if (mVerticalAlignment == ALIGN_BASELINE) {
                    transY = (y - rect.height()).toFloat()
                } else {
                    transY = (bottom - rect.height()).toFloat()
                }
                canvas.translate(x, transY)
            } else {
                canvas.translate(x, top.toFloat())
            }
            d.draw(canvas)
            canvas.restore()
        }

        private val cachedDrawable: Drawable?
            get() {
                val wr =
                    mDrawableRef
                var d: Drawable? = null
                if (wr != null) {
                    d = wr.get()
                }
                if (d == null) {
                    d = this.drawable?.apply {
                        mDrawableRef =
                            WeakReference<Drawable>(this)
                    }

                }
                return d
            }

        private var mDrawableRef: WeakReference<Drawable>? = null

        companion object {
            const val ALIGN_BOTTOM: Int = 0

            const val ALIGN_BASELINE: Int = 1

            const val ALIGN_CENTER: Int = 2

            const val ALIGN_TOP: Int = 3
        }
    }

    class ShaderSpan constructor(private val mShader: Shader?) :
        CharacterStyle(),
        UpdateAppearance {
        override fun updateDrawState(tp: TextPaint) {
            tp.setShader(mShader)
        }
    }

    internal class ShadowSpan constructor(
        private val radius: Float,
        private val dx: Float,
        private val dy: Float,
        private val shadowColor: Int
    ) : CharacterStyle(), UpdateAppearance {
        override fun updateDrawState(tp: TextPaint) {
            tp.setShadowLayer(radius, dx, dy, shadowColor)
        }
    }

    private class SerializableSpannableStringBuilder : SpannableStringBuilder(), Serializable
    companion object {
        private const val COLOR_DEFAULT =  0xFEFFFF

        const val ALIGN_BOTTOM: Int = 0
        const val ALIGN_BASELINE: Int = 1
        const val ALIGN_CENTER: Int = 2
        const val ALIGN_TOP: Int = 3

        private val LINE_SEPARATOR: String = System.lineSeparator() ?: "\n"

        fun with(textView: TextView): SpanHelper {
            return SpanHelper(textView)
        }
    }
}
fun TextView.span(): SpanHelper {
    return SpanHelper(this)
}

fun TextView.html(html: String){
    text = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
        Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY)
    } else {
        @Suppress("DEPRECATION")
        Html.fromHtml(html)
    }
}