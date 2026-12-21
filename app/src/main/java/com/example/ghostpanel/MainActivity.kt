package com.example.ghostpanel

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val bg = Color.rgb(16,19,29)
    private val panel = Color.rgb(32,40,58)
    private val cyan = Color.rgb(56,189,248)
    private val purple = Color.rgb(167,139,250)
    private val muted = Color.rgb(156,163,175)
    private val handler = Handler(Looper.getMainLooper())
    private var fakeLag = false
    private var ghost = false
    private var measuring = false
    private lateinit var ping: TextView
    private lateinit var status: TextView
    private lateinit var lagButton: Button
    private lateinit var ghostButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val root = LinearLayout(this).apply { orientation=1; setPadding(24,28,24,20); setBackgroundColor(bg) }
        root.addView(TextView(this).apply { text="GHOST PANEL"; textSize=27f; setTextColor(Color.WHITE); typeface=Typeface.DEFAULT_BOLD })
        root.addView(TextView(this).apply { text="FREE FIRE • CONNECTION MONITOR"; textSize=12f; setTextColor(muted); setPadding(0,4,0,22) })

        lagButton = button("FAKE LAG • OFF", cyan)
        root.addView(lagButton, LinearLayout.LayoutParams(-1,58))
        lagButton.setOnClickListener {
            fakeLag = !fakeLag
            lagButton.text = "FAKE LAG • " + if(fakeLag) "ON (SIMULACIÓN)" else "OFF"
            lagButton.setTextColor(if(fakeLag) Color.BLACK else cyan)
            lagButton.setBackgroundColor(if(fakeLag) cyan else panel)
            updateStatus()
        }
        ghostButton = button("GHOST • OFF", purple)
        root.addView(ghostButton, LinearLayout.LayoutParams(-1,58).apply { topMargin=12 })
        ghostButton.setOnClickListener {
            ghost = !ghost
            ghostButton.text = "GHOST • " + if(ghost) "ON (SIMULACIÓN)" else "OFF"
            ghostButton.setTextColor(if(ghost) Color.BLACK else purple)
            ghostButton.setBackgroundColor(if(ghost) purple else panel)
            updateStatus()
        }

        val box = LinearLayout(this).apply { orientation=1; setPadding(18,18,18,18); setBackgroundColor(panel) }
        root.addView(box, LinearLayout.LayoutParams(-1,-2).apply { topMargin=24 })
        box.addView(TextView(this).apply { text="CONEXIÓN A INTERNET"; textSize=13f; setTextColor(Color.WHITE); typeface=Typeface.DEFAULT_BOLD })
        ping = TextView(this).apply { text="-- ms"; textSize=34f; setTextColor(cyan); typeface=Typeface.DEFAULT_BOLD; setPadding(0,10,0,2) }
        box.addView(ping)
        status = TextView(this).apply { text="Listo para medir"; textSize=12f; setTextColor(muted) }
        box.addView(status)
        root.addView(button("MEDIR PING", Color.WHITE).apply { setOnClickListener { measurePing() } },
            LinearLayout.LayoutParams(-1,54).apply { topMargin=14 })
        root.addView(TextView(this).apply {
            text="Los interruptores son simulaciones visuales. Esta app mide la conexión, pero no altera Free Fire ni la posición de otros jugadores."
            textSize=12f; setTextColor(muted); setPadding(2,22,2,0)
        })
        root.addView(TextView(this).apply { text="GHOST PANEL • v1.0"; textSize=11f; setTextColor(muted); gravity=Gravity.CENTER; setPadding(0,26,0,0) })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun button(label:String, color:Int) = Button(this).apply {
        text=label; textSize=14f; isAllCaps=false; setTextColor(color); setBackgroundColor(panel); typeface=Typeface.DEFAULT_BOLD
    }
    private fun updateStatus() {
        val a=mutableListOf<String>()
        if(fakeLag) a.add("Fake Lag simulado")
        if(ghost) a.add("Ghost simulado")
        status.text=if(a.isEmpty()) "Sin simulaciones activas" else a.joinToString(" • ")
    }
    private fun measurePing() {
        if(measuring) return
        measuring=true; ping.text="..."; status.text="Midiendo conexión..."
        thread {
            val start=System.currentTimeMillis()
            val result=try {
                val c=URL("https://www.google.com/generate_204").openConnection() as HttpURLConnection
                c.connectTimeout=5000; c.readTimeout=5000; c.requestMethod="GET"; c.connect()
                val code=c.responseCode; c.disconnect()
                if(code in 200..499) "${System.currentTimeMillis()-start} ms" else "No disponible"
            } catch(e:Exception) { "Sin conexión" }
            handler.post { ping.text=result; status.text="Latencia HTTP aproximada; puede variar según la red."; measuring=false }
        }
    }
}
