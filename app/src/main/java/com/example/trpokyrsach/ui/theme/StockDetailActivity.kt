package com.example.trpokyrsach

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class StockDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.infa_stock)

        val imageView = findViewById<ImageView>(R.id.main_image)
        val titleTextView = findViewById<TextView>(R.id.Name)
        val descriptionTextView = findViewById<TextView>(R.id.Description)
        val workScheduleTextView = findViewById<TextView>(R.id.WorkHours)
        val phoneButton = findViewById<TextView>(R.id.Phone)
        val socialLinkButton = findViewById<TextView>(R.id.Social)

        val imageResName = intent.getStringExtra("detailImageResId") ?: ""
        val title = intent.getStringExtra("title") ?: ""
        val description = intent.getStringExtra("description") ?: ""
        val workSchedule = intent.getStringExtra("workSchedule") ?: ""
        val phone = intent.getStringExtra("phone") ?: ""
        val socialLink = intent.getStringExtra("socialLink") ?: ""
        val resId = resources.getIdentifier(imageResName, "drawable", packageName)
        if (resId != 0) {
            imageView.setImageResource(resId)
        } else {
            imageView.setImageResource(R.drawable.leto)
        }

        titleTextView.text = title
        descriptionTextView.text = description
        workScheduleTextView.text = "Режим работы:\n$workSchedule"

        phoneButton.text = if (phone.isNotEmpty()) "Позвонить: $phone" else "Телефон не указан"
        phoneButton.setOnClickListener {
            if (phone.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                startActivity(intent)
            } else {
                Toast.makeText(this, "Телефон не указан", Toast.LENGTH_SHORT).show()
            }
        }

        if (socialLink.isNotEmpty()) {
            socialLinkButton.text = "Перейти в соцсеть"
            socialLinkButton.setOnClickListener {
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(socialLink))
                    startActivity(browserIntent)
                } catch (e: Exception) {
                    Toast.makeText(this, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            socialLinkButton.text = "Сайт/соцсети: нет данных"
        }
    }
}
