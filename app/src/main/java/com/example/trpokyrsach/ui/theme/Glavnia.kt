package com.example.trpokyrsach

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge


class Glavnia : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.table_layout)

        val shop: Button = findViewById(R.id.shop)
        val cafe: Button = findViewById(R.id.cafe)
        val stock: Button = findViewById(R.id.stock)
        val event: Button = findViewById(R.id.event)
        val service: Button = findViewById(R.id.service)
        val map: Button = findViewById(R.id.map)

        shop.setOnClickListener {
            val intent = Intent(this, ShopsActivity::class.java)
            startActivity(intent)
        }

        cafe.setOnClickListener {
            val intent = Intent(this, CafeActivity::class.java)
            startActivity(intent)
        }

        stock.setOnClickListener {
            val intent = Intent(this, StockActivity::class.java)
            startActivity(intent)
        }

        event.setOnClickListener {
            val intent = Intent(this, EventActivity::class.java)
            startActivity(intent)
        }

        service.setOnClickListener {
            val intent = Intent(this, ServiceActivity::class.java)
            startActivity(intent)
        }
        map.setOnClickListener {
            val intent = Intent(this, Map::class.java)
            startActivity(intent)
        }
    }
}
