package com.bob.duas

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : Activity() {

    private val bg = Color.parseColor("#1C2630")
    private val card = Color.parseColor("#26323F")
    private val line = Color.parseColor("#3A4857")
    private val gold = Color.parseColor("#E3C27D")
    private val mute = Color.parseColor("#9AA8B6")
    private val ok = Color.parseColor("#6FCF97")
    private val okBg = Color.parseColor("#24402F")

    private var sel = 0
    private lateinit var col: LinearLayout

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifier.ensureChannel(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        sel = Store.today().coerceIn(0, Store.NIGHTS - 1)

        val sv = ScrollView(this)
        sv.setBackgroundColor(bg)
        col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(16), dp(40), dp(16), dp(24))
        sv.addView(col, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(sv)

        Scheduler.scheduleNext(this)
        render()
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 77 && resultCode == RESULT_OK && data != null) {
            val uri: Uri? = data.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            Store.setSound(this, uri?.toString())
            Notifier.ensureChannel(this)
            render()
        }
    }

    override fun onResume() {
        super.onResume()
        Notifier.stop(this)
    }

    private fun shape(fill: Int, stroke: Int, radius: Int = 12): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(fill)
        g.cornerRadius = dp(radius).toFloat()
        g.setStroke(dp(1), stroke)
        return g
    }

    private fun tv(text: String, sizeSp: Float, color: Int): TextView {
        val t = TextView(this)
        t.text = text
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
        t.setTextColor(color)
        return t
    }

    private fun button(text: String, filled: Boolean, onClick: () -> Unit): TextView {
        val t = tv(text, 14f, if (filled) bg else Color.WHITE)
        t.gravity = Gravity.CENTER
        t.setPadding(dp(14), dp(10), dp(14), dp(10))
        t.background = shape(if (filled) gold else bg, if (filled) gold else line, 10)
        t.setOnClickListener { onClick() }
        return t
    }

    private fun lp(top: Int = 0): LinearLayout.LayoutParams {
        val p = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        p.topMargin = dp(top)
        return p
    }

    private fun render() {
        col.removeAllViews()

        col.addView(tv("Nightly duas · 7 nights", 22f, Color.WHITE))
        col.addView(tv("29 Nov to 5 Dec 2026", 13f, mute))

        val h = Store.hour(this)
        val m = Store.minute(this)
        val timeText = String.format(Locale.US, "%02d:%02d", h, m)

        val panel = LinearLayout(this)
        panel.orientation = LinearLayout.VERTICAL
        panel.setPadding(dp(12), dp(12), dp(12), dp(12))
        panel.background = shape(card, line)
        col.addView(panel, lp(14))

        panel.addView(tv("Alarm rings every night at $timeText until all 6 duas are ticked.", 14f, Color.WHITE))
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        panel.addView(row, lp(10))
        val b1 = button("Change time ($timeText)", true) {
            TimePickerDialog(this, { _, hh, mm ->
                Store.setTime(this, hh, mm)
                Scheduler.scheduleNext(this)
                render()
            }, h, m, true).show()
        }
        val b2 = button("Test sound", false) { Notifier.ring(this, sel) }
        row.addView(b1)
        val p2 = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        p2.leftMargin = dp(8)
        row.addView(b2, p2)

        panel.addView(tv("Sound: " + Notifier.soundTitle(this), 13f, mute), lp(10))
        val b3 = button("Change sound", false) {
            val i = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
            i.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
            i.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Choose alarm sound")
            i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            i.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Notifier.soundUri(this))
            startActivityForResult(i, 77)
        }
        panel.addView(b3, lp(6))

        var nights = 0
        var total = 0
        for (n in 0 until Store.NIGHTS) {
            if (Store.complete(this, n)) nights++
            total += Store.count(this, n)
        }
        col.addView(tv("$nights of 7 nights complete · $total of 42 duas", 12f, mute), lp(14))

        val strip = LinearLayout(this)
        strip.orientation = LinearLayout.HORIZONTAL
        col.addView(strip, lp(10))
        val today = Store.today()
        for (n in 0 until Store.NIGHTS) {
            val d = LocalDate.ofEpochDay(Store.START + n)
            val name = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
            val done = Store.complete(this, n)
            val t = tv("$name\n${d.dayOfMonth}\n${Store.count(this, n)}/6", 12f, Color.WHITE)
            t.gravity = Gravity.CENTER
            t.setPadding(0, dp(8), 0, dp(8))
            val stroke = if (n == sel) gold else if (done) ok else line
            t.background = shape(if (done) okBg else card, stroke, 10)
            if (n == today) t.setTypeface(t.typeface, android.graphics.Typeface.BOLD)
            t.setOnClickListener { sel = n; render() }
            val p = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            p.leftMargin = dp(3)
            p.rightMargin = dp(3)
            strip.addView(t, p)
        }

        if (Store.complete(this, sel)) {
            val msg = tv("Night ${sel + 1} complete. Alhamdulillah.", 14f, ok)
            msg.gravity = Gravity.CENTER
            col.addView(msg, lp(12))
        }

        val mask = Store.mask(this, sel)
        DUAS.forEachIndexed { i, d ->
            val on = (mask shr i) and 1 == 1
            val item = LinearLayout(this)
            item.orientation = LinearLayout.VERTICAL
            item.setPadding(dp(14), dp(12), dp(14), dp(12))
            item.background = shape(if (on) okBg else card, if (on) ok else line)

            val ar = tv(d.arabic, 24f, gold)
            ar.textDirection = View.TEXT_DIRECTION_RTL
            ar.gravity = Gravity.END
            ar.setLineSpacing(0f, 1.4f)
            item.addView(ar)
            val tr = tv(d.translit, 12f, mute)
            tr.setTypeface(tr.typeface, android.graphics.Typeface.ITALIC)
            item.addView(tr, lp(4))
            item.addView(tv(d.meaning, 13f, Color.WHITE), lp(2))
            item.addView(
                tv(if (on) "Done ✓" else "Tap when recited", 12f, if (on) ok else mute).also {
                    it.gravity = Gravity.END
                }, lp(6)
            )

            item.setOnClickListener {
                Store.toggle(this, sel, i)
                Scheduler.scheduleNext(this)
                if (Store.complete(this, Store.today().coerceIn(0, Store.NIGHTS - 1))) Notifier.stop(this)
                render()
            }
            col.addView(item, lp(10))
        }

        col.addView(button("Reset all ticks", false) {
            Store.reset(this)
            Scheduler.scheduleNext(this)
            render()
        }, lp(16))
    }
}
