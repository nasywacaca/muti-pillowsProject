package com.example.muti_pillows

import android.content.Context
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class ReviewPelangganActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review_pelanggan)

        findViewById<ImageView>(R.id.btnBackReview)?.setOnClickListener { finish() }

        val etName = findViewById<EditText>(R.id.etReviewerName)
        val rbRating = findViewById<RatingBar>(R.id.rbMieAyam)
        val etComment = findViewById<EditText>(R.id.etReviewComment)
        val tvFeed = findViewById<TextView>(R.id.tvReviewFeed)

        // Muat ulasan tersimpan dari SharedPreferences agar tidak hilang saat keluar halaman
        val sharedPref = getSharedPreferences("ReviewPelangganPref", Context.MODE_PRIVATE)
        val defaultFeed = tvFeed.text.toString().ifEmpty {
            "★ 5.0 - Caca: Mie Ayam Komplitnya juara, pangsitnya renyah!\n\n★ 5.0 - Budi: Pesan lewat QR meja praktis banget nggak perlu antre."
        }
        val savedFeed = sharedPref.getString("saved_reviews", defaultFeed) ?: defaultFeed
        tvFeed.text = savedFeed

        findViewById<MaterialButton>(R.id.btnSubmitReview).setOnClickListener {
            val name = etName.text.toString().trim()
            val comment = etComment.text.toString().trim()
            val stars = rbRating.rating

            if (name.isEmpty() || comment.isEmpty()) {
                Toast.makeText(this, "Nama dan ulasan wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newEntry = "★ $stars - $name: $comment\n\n${tvFeed.text}"
            tvFeed.text = newEntry

            // Simpan permanen ke SharedPreferences
            sharedPref.edit().putString("saved_reviews", newEntry).apply()

            etName.text.clear()
            etComment.text.clear()
            rbRating.rating = 5f
            Toast.makeText(this, "Terima kasih atas ulasan Anda!", Toast.LENGTH_SHORT).show()
        }
    }
}