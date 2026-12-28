package ivankavaliou.github.io.note_trainer

import android.content.Context
import android.graphics.*
import android.view.View

enum class Clef(val base: Int, val notes: IntRange) {
    TREBLE(30, 28..40), BASS(18, 16..28)
}

class StaffView(context: Context) : View(context) {
    private var both = false
    private var clef = Clef.TREBLE
    private var note = 30
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val ink = Color.rgb(23, 34, 59)

    fun show(newClef: Clef, newNote: Int, showBoth: Boolean) {
        clef = newClef; note = newNote; both = showBoth
        requestLayout(); invalidate()
    }

    private val logicalHeight get() = if (both) 290f else 192f

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val w = MeasureSpec.getSize(widthSpec)
        val maxH = resources.displayMetrics.heightPixels * 0.5f
        setMeasuredDimension(w, minOf(w / 360f * logicalHeight, maxH).toInt())
    }

    override fun onDraw(c: Canvas) {
        val s = minOf(width / 360f, height / logicalHeight)
        c.translate((width - 360 * s) / 2, 0f)
        c.scale(s, s)
        val top = if (both) { if (clef == Clef.TREBLE) 56f else 176f } else 64f
        if (both) {
            stave(c, Clef.TREBLE, 56f); stave(c, Clef.BASS, 176f)
            line(c, 16f, 56f, 16f, 240f, 3f)
        } else stave(c, clef, 64f)

        val bottom = top + 64
        val x = 220f
        val y = bottom - (note - clef.base) * 8
        var l = bottom + 16
        while (l <= y) { line(c, x - 18, l, x + 18, l); l += 16 }
        l = top - 16
        while (l >= y) { line(c, x - 18, l, x + 18, l); l -= 16 }

        fill()
        c.save(); c.rotate(-20f, x, y)
        c.drawOval(x - 10.5f, y - 7.5f, x + 10.5f, y + 7.5f, paint)
        c.restore()
        if (y > top + 32) line(c, x + 9.5f, y - 2, x + 9.5f, y - 52, 2f)
        else line(c, x - 9.5f, y + 2, x - 9.5f, y + 52, 2f)
    }

    private fun fill() { paint.style = Paint.Style.FILL; paint.color = ink }

    private fun stroke(w: Float) {
        paint.style = Paint.Style.STROKE; paint.color = ink; paint.strokeWidth = w
    }

    private fun line(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float = 1.3f) {
        stroke(w); c.drawLine(x1, y1, x2, y2, paint)
    }

    private fun stave(c: Canvas, type: Clef, top: Float) {
        for (i in 0..4) line(c, 16f, top + i * 16, 344f, top + i * 16)
        c.save()
        val p = Path()
        if (type == Clef.TREBLE) {
            c.translate(52f, top + 48)
            p.moveTo(2f, 0f)
            p.rCubicTo(-6f, 0f, -8f, -10f, 0f, -13f)
            p.rCubicTo(9f, -3f, 16f, 5f, 13f, 13f)
            p.rCubicTo(-3f, 9f, -17f, 10f, -23f, 2f)
            p.rCubicTo(-8f, -11f, 0f, -22f, 10f, -32f)
            p.rCubicTo(10f, -10f, 13f, -18f, 9f, -28f)
            p.rCubicTo(-3f, -8f, -11f, 0f, -11f, 12f)
            p.lineTo(6f, 22f)
            p.rCubicTo(2f, 12f, -12f, 14f, -14f, 5f)
            stroke(3f); c.drawPath(p, paint)
            fill(); c.drawCircle(-4f, 27f, 4.5f, paint)
        } else {
            c.translate(50f, top + 16)
            p.moveTo(-14f, 0f)
            p.cubicTo(-14f, -21f, 17f, -21f, 17f, 1f)
            p.cubicTo(17f, 21f, 0f, 34f, -17f, 42f)
            stroke(3.6f); c.drawPath(p, paint)
            fill()
            c.drawCircle(-10f, 0f, 5.5f, paint)
            c.drawCircle(27f, -8f, 3f, paint)
            c.drawCircle(27f, 8f, 3f, paint)
        }
        c.restore()
    }
}
