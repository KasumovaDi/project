package com.example.trpokyrsach

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge

class AdminPanel : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.admin_panel)

        val shopButton = findViewById<Button>(R.id.shop)
        val cafeButton = findViewById<Button>(R.id.cafe)
        val stockButton = findViewById<Button>(R.id.stock)
        val eventButton = findViewById<Button>(R.id.event)
        val serviceButton = findViewById<Button>(R.id.service)
        val exitText = findViewById<TextView>(R.id.exitText)


        exitText.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        shopButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Действие с магазинами")
                .setItems(arrayOf("Добавить", "Изменить", "Удалить")) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(this, ShopsActivity::class.java)
                            intent.putExtra("showAddDialog", true)
                            startActivity(intent)
                        }
                        1 -> {
                            val intent = Intent(this, ShopsActivity::class.java)
                            intent.putExtra("editMode", true)
                            startActivity(intent)
                        }
                        2 -> {
                            val intent = Intent(this, ShopsActivity::class.java)
                            intent.putExtra("deleteMode", true)
                            startActivity(intent)
                        }
                    }
                }
                .show()
        }

        cafeButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Действие с кафе")
                .setItems(arrayOf("Добавить", "Изменить", "Удалить")) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(this, CafeActivity::class.java)
                            intent.putExtra("showAddDialog", true)
                            startActivity(intent)
                        }
                        1 -> {
                            val intent = Intent(this, CafeActivity::class.java)
                            intent.putExtra("editMode", true)
                            startActivity(intent)
                        }
                        2 -> {
                            val intent = Intent(this, CafeActivity::class.java)
                            intent.putExtra("deleteMode", true)
                            startActivity(intent)
                        }
                    }
                }
                .show()
        }
        stockButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Действие с акциями")
                .setItems(arrayOf("Добавить", "Изменить", "Удалить")) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(this, StockActivity::class.java)
                            intent.putExtra("showAddDialog", true)
                            startActivity(intent)
                        }
                        1 -> {
                            val intent = Intent(this, StockActivity::class.java)
                            intent.putExtra("editMode", true)
                            startActivity(intent)
                        }
                        2 -> {
                            val intent = Intent(this, StockActivity::class.java)
                            intent.putExtra("deleteMode", true)
                            startActivity(intent)
                        }
                    }
                }
                .show()
        }
        eventButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Действие с мероприятиями")
                .setItems(arrayOf("Добавить", "Изменить", "Удалить")) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(this, EventActivity::class.java)
                            intent.putExtra("showAddDialog", true)
                            startActivity(intent)
                        }
                        1 -> {
                            val intent = Intent(this, EventActivity::class.java)
                            intent.putExtra("editMode", true)
                            startActivity(intent)
                        }
                        2 -> {
                            val intent = Intent(this, EventActivity::class.java)
                            intent.putExtra("deleteMode", true)
                            startActivity(intent)
                        }
                    }
                }
                .show()
        }
        serviceButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Действие с услугами")
                .setItems(arrayOf("Добавить", "Изменить", "Удалить")) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(this, ServiceActivity::class.java)
                            intent.putExtra("showAddDialog", true)
                            startActivity(intent)
                        }
                        1 -> {
                            val intent = Intent(this, ServiceActivity::class.java)
                            intent.putExtra("editMode", true)
                            startActivity(intent)
                        }
                        2 -> {
                            val intent = Intent(this, ServiceActivity::class.java)
                            intent.putExtra("deleteMode", true)
                            startActivity(intent)
                        }
                    }
                }
                .show()
        }
    }
}
