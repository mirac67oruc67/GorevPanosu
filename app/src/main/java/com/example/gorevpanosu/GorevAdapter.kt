package com.example.gorevpanosu

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GorevAdapter(private val liste: List<Gorev>) : RecyclerView.Adapter<GorevAdapter.GorevVH>() {

    class GorevVH(v: View) : RecyclerView.ViewHolder(v) {
        val tvBaslik: TextView = v.findViewById(R.id.tvSatirBaslik)
        val rbZorluk: RatingBar = v.findViewById(R.id.rbSatirZorluk)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GorevVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_gorev, parent, false)
        return GorevVH(v)
    }

    override fun getItemCount(): Int = liste.size

    override fun onBindViewHolder(holder: GorevVH, position: Int) {
        val gorev = liste[position]
        holder.tvBaslik.text = gorev.baslik
        holder.rbZorluk.rating = gorev.zorluk

        // === GÖREV 4: Örtük Niyet (Implicit Intent) Paylaşım ===
        holder.itemView.setOnClickListener { contextView ->
            // 1. Paylaşılacak metni formata uygun hazırlıyoruz
            // zorluk Float olduğu için .toInt() diyerek 3.0 yerine doğrudan 3 Yıldız görünmesini sağlayabilirsin (isteğe bağlı)
            val paylasimMetni = "Görev: ${gorev.baslik} - Zorluk: ${gorev.zorluk.toInt()} Yıldız"

            // 2. Eylemi ACTION_SEND olan bir Örtük Intent oluşturuyoruz
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, paylasimMetni)
                type = "text/plain"
            }

            // 3. Kullanıcıya uygulamaları seçebileceği bir Paylaşım Penceresi (Chooser) açıyoruz
            val shareIntent = Intent.createChooser(sendIntent, "Görevi Şununla Paylaş:")

            // Tıklanan görünümün (view) context'i üzerinden aktiviteyi başlatıyoruz
            contextView.context.startActivity(shareIntent)
        }
        // =======================================================
    }
}