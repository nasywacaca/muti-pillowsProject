package com.example.muti_pillows

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton

class PromoVoucherActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promo_voucher)

        findViewById<ImageView>(R.id.btnBackPromo).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnClaimPromo1).setOnClickListener {
            showVoucherBottomSheet(
                title = "Diskon Mahasiswa 20%",
                code = "KODE: MAHASISWA20"
            )
        }

        findViewById<MaterialButton>(R.id.btnClaimPromo2).setOnClickListener {
            showVoucherBottomSheet(
                title = "Gratis Es Teh Manis QR Meja",
                code = "KODE: ESTEH602"
            )
        }
    }

    private fun showVoucherBottomSheet(title: String, code: String) {
        val bottomSheet = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_voucher, null)

        view.findViewById<TextView>(R.id.tvSheetTitle).text = title
        view.findViewById<TextView>(R.id.tvSheetCode).text = code
        view.findViewById<MaterialButton>(R.id.btnUseVoucher).setOnClickListener {
            Toast.makeText(this, "Voucher berhasil diklaim ($code)!", Toast.LENGTH_SHORT).show()
            bottomSheet.dismiss()
        }

        bottomSheet.setContentView(view)
        bottomSheet.show()
    }
}