package ivankavaliou.github.io.note_trainer

import android.app.Activity
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import ivankavaliou.github.io.note_trainer.R
import java.util.Locale

class MainActivity : Activity() {
    private val langs = listOf("ru", "en", "pl")
    private val layouts = listOf(
        listOf("До", "Ре", "Ми", "Фа", "Соль", "Ля", "Си"),
        listOf("C", "D", "E", "F", "G", "A", "B"),
        listOf("C", "D", "E", "F", "G", "A", "H")
    )
    private val latin = listOf("Do", "Re", "Mi", "Fa", "Sol", "La", "Si")
    private fun names(i: Int) = if (i == 0 && lang != "ru") latin else layouts[i]
    private val prefs by lazy { getPreferences(MODE_PRIVATE) }
    private var lang = "ru"
    private var layout = 0
    private var mode = 0 // 0 treble, 1 bass, 2 both
    private var clef = Clef.TREBLE
    private var note = -1
    private var picked: Int? = null
    private var ok = 0
    private var total = 0
    private val advance = Runnable { nextNote() }

    private lateinit var title: TextView
    private lateinit var message: TextView
    private lateinit var score: TextView
    private lateinit var next: Button
    private lateinit var staff: StaffView
    private lateinit var langButtons: List<Button>
    private lateinit var modeButtons: List<Button>
    private lateinit var layoutButtons: List<Button>
    private lateinit var answers: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val system = Locale.getDefault().language
        lang = prefs.getString("lang", null) ?: if (system in langs) system else "en"
        layout = prefs.getInt("layout", if (lang == "ru") 0 else 2)
        mode = prefs.getInt("mode", 0)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val d = (12 * resources.displayMetrics.density).toInt()
            setPadding(d, d, d, d)
        }
        fun text(size: Float) = TextView(this).apply {
            textSize = size; gravity = Gravity.CENTER; setPadding(0, 12, 0, 12)
            root.addView(this)
        }
        fun row(count: Int, onClick: (Int) -> Unit): List<Button> {
            val line = LinearLayout(this)
            root.addView(line)
            return List(count) { i ->
                Button(this).apply {
                    isAllCaps = false; textSize = 14f
                    minWidth = 0; minimumWidth = 0; setPadding(0, 0, 0, 0)
                    setOnClickListener { onClick(i) }
                    line.addView(this, LinearLayout.LayoutParams(0, -2, 1f))
                }
            }
        }

        langButtons = row(3) { lang = langs[it]; prefs.edit().putString("lang", lang).apply(); render() }
        title = text(24f)
        modeButtons = row(3) { mode = it; prefs.edit().putInt("mode", it).apply(); nextNote() }
        layoutButtons = row(3) { layout = it; prefs.edit().putInt("layout", it).apply(); render() }
        staff = StaffView(this).also { root.addView(it) }
        answers = row(7) { answer(it) }
        message = text(18f)
        next = Button(this).apply { setOnClickListener { nextNote() }; root.addView(this) }
        score = text(16f)

        listOf("Русский", "English", "Polski").forEachIndexed { i, s -> langButtons[i].text = s }
        listOf("", "C D E … B", "C D E … H").forEachIndexed { i, s -> layoutButtons[i].text = s }

        setContentView(ScrollView(this).apply {
            fitsSystemWindows = true
            setBackgroundColor(Color.WHITE)
            addView(root)
        })
        nextNote()
    }

    override fun onDestroy() {
        staff.removeCallbacks(advance)
        super.onDestroy()
    }

    private fun nextNote() {
        staff.removeCallbacks(advance)
        val old = clef to note
        do {
            clef = when (mode) { 0 -> Clef.TREBLE; 1 -> Clef.BASS; else -> Clef.values().random() }
            note = clef.notes.random()
        } while (clef to note == old)
        picked = null
        staff.show(clef, note, mode == 2)
        render()
    }

    private fun answer(i: Int) {
        if (picked != null) return
        picked = i
        total++
        if (i == note % 7) { ok++; staff.postDelayed(advance, 1200) }
        render()
    }

    private fun tint(b: Button, color: Int?) {
        b.backgroundTintList = ColorStateList.valueOf(color ?: Color.rgb(224, 228, 236))
        b.setTextColor(if (color == null) Color.BLACK else Color.WHITE)
    }

    private fun render() {
        val config = Configuration(resources.configuration).apply { setLocale(Locale(lang)) }
        val res = createConfigurationContext(config).resources
        val blue = Color.rgb(47, 75, 192)
        val green = Color.rgb(25, 122, 75)
        val red = Color.rgb(179, 38, 74)
        val right = note % 7

        title.text = res.getString(R.string.title)
        layoutButtons[0].text = names(0).take(3).joinToString(" ")
        listOf(R.string.treble, R.string.bass, R.string.both).forEachIndexed { i, id ->
            modeButtons[i].text = res.getString(id)
            tint(modeButtons[i], if (i == mode) blue else null)
        }
        langButtons.forEachIndexed { i, b -> tint(b, if (langs[i] == lang) blue else null) }
        layoutButtons.forEachIndexed { i, b -> tint(b, if (i == layout) blue else null) }
        answers.forEachIndexed { i, b ->
            b.text = names(layout)[i]
            tint(b, when {
                picked == null -> null
                i == right -> green
                i == picked -> red
                else -> null
            })
        }

        val correct = picked == right
        message.text = if (picked == null) "" else res.getString(
            if (correct) R.string.right else R.string.wrong,
            names(layout)[right],
            res.getStringArray(R.array.octaves)[note / 7 - 2]
        )
        message.setTextColor(if (correct) green else red)
        next.text = res.getString(R.string.next)
        next.visibility = if (picked != null && !correct) View.VISIBLE else View.INVISIBLE
        score.text = res.getString(R.string.score, ok, total)
    }
}
