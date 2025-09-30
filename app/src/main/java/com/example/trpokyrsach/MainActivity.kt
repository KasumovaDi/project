package com.example.trpokyrsach

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.table_vxod)
        val gost: TextView = findViewById(R.id.text_register)
        val login: TextView = findViewById(R.id.admin_login)
        val password: TextView = findViewById(R.id.admin_password)

        gost.setOnClickListener {
            val intent = Intent(this, Glavnia::class.java)
            startActivity(intent)
        }
        val vxod: Button = findViewById(R.id.button_vxod)

        vxod.setOnClickListener {
            val loginText = login.text.toString().trim()
            val passText = password.text.toString().trim()

            if (loginText == "" || passText == "") {
                Toast.makeText(this, "Не все поля заполнены", Toast.LENGTH_LONG).show()
            } else {
                val db = DbHelper(this, null)
                val vxod = db.getUser(loginText, passText)

                if (vxod) {
                    Toast.makeText(this, "Пользователь $loginText вошел", Toast.LENGTH_LONG).show()
                    login.text = ""
                    password.text = ""

                    val intent = Intent(this, AdminPanel::class.java)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Пользователь $loginText не найден", Toast.LENGTH_LONG)
                        .show()
                }
            }
        }
    }
}
