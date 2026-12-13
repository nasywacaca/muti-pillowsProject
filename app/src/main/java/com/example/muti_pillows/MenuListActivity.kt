package com.example.muti_pillows

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class MenuListActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_list)

        findViewById<ImageView>(R.id.btnBackMenuList)?.setOnClickListener {
            finish()
        }
    }
}