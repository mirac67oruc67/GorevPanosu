package com.example.gorevpanosu

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var rvGorevler: RecyclerView
    private lateinit var db: GorevDB
    private lateinit var tvKahramanAd: TextView

    // === GÖREV 3 DEĞİŞKENLERİ ===
    private lateinit var sensorManager: SensorManager
    private var ivmeOlcer: Sensor? = null
    // ============================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvGorevler = findViewById(R.id.rvGorevler)
        tvKahramanAd = findViewById(R.id.tvKahramanAd)

        rvGorevler.layoutManager = LinearLayoutManager(this)
        db = GorevDB(this)

        val btnYeniGorev: Button = findViewById(R.id.btnYeniGorev)
        btnYeniGorev.setOnClickListener {
            startActivity(Intent(this, EkleActivity::class.java))
        }

        // === GÖREV 1: SharedPreferences ===
        val sharedPref = getSharedPreferences("KahramanAyar", Context.MODE_PRIVATE)
        val kahramanIsmi = sharedPref.getString("isim", "Bilinmeyen Kahraman")
        tvKahramanAd.text = kahramanIsmi

        // === GÖREV 3 SENSÖR KURULUMU ===
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        ivmeOlcer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        // ===============================
    }

    override fun onResume() {
        super.onResume()
        // === GÖREV 2: SQLite Okuma ve Sıralama ===
        yenileListeyi()

        // === GÖREV 3 SENSÖR KAYDI ===
        ivmeOlcer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        // ============================
    }

    // Pil tasarrufu sağlamak ve arka planda gereksiz çalışmasını önlemek için onPause ekledik
    override fun onPause() {
        super.onPause()
        // === GÖREV 3 SENSÖR KAYDINI DURDURMA ===
        sensorManager.unregisterListener(this)
        // =======================================
    }

    // === GÖREV 3 SENSÖR METOTLARI ===
    override fun onSensorChanged(event: SensorEvent?) {
        if (event != null && event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Toplam ivmeyi hesaplama (Dünya yerçekimi ivmesini hesaba katarak veya genel şiddet formülüyle)
            val toplamIvme = sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH

            // Eğer sallama şiddeti (İvme) 15'ten büyükse Panik Modu çalışır
            if (toplamIvme > 15) {
                // 1. Veritabanındaki tüm görevleri sil
                db.tumunuSil()

                // 2. Ekranı yenile (Listeyi boşalt)
                yenileListeyi()

                // 3. Kullanıcıya Toast mesajı göster
                Toast.makeText(this, "Tüm Görevler İptal Edildi!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    // ===================================

    // Kod tekrarını önlemek ve hem onResume'da hem de sallama anında listeyi güncellemek için yardımcı fonksiyon
    private fun yenileListeyi() {
        val tumGorevler = db.tumGorevleriGetir()
        val siraliListe = tumGorevler.sortedByDescending { it.zorluk }
        val adapter = GorevAdapter(siraliListe)
        rvGorevler.adapter = adapter
    }
}