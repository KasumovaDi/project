package com.example.trpokyrsach

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class EventDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.infa_event)  // замените на вашу разметку для мероприятия

        val imageView = findViewById<ImageView>(R.id.main_image)
        val titleTextView = findViewById<TextView>(R.id.Name)
        val descriptionTextView = findViewById<TextView>(R.id.Description)
        val dateTextView = findViewById<TextView>(R.id.WorkHours)  // поле для даты/времени
        val phoneButton = findViewById<TextView>(R.id.Phone)
        val socialLinkButton = findViewById<TextView>(R.id.Social)

        // Получаем данные из Intent
        val imageResName = intent.getStringExtra("detailImageResId") ?: ""
        val title = intent.getStringExtra("title") ?: ""
        val description = intent.getStringExtra("description") ?: ""
        val date = intent.getStringExtra("date") ?: ""
        val phone = intent.getStringExtra("phone") ?: ""
        val socialLink = intent.getStringExtra("socialLink") ?: ""

        // Поиск ресурса по имени
        val resId = resources.getIdentifier(imageResName, "drawable", packageName)
        if (resId != 0) {
            imageView.setImageResource(resId)
        } else {
            imageView.setImageResource(R.drawable.leto) // запасная картинка
        }

        // Установка текста
        titleTextView.text = title
        descriptionTextView.text = description
        dateTextView.text = "Дата и время:\n$date"

        // Обработка кнопки телефона
        phoneButton.text = if (phone.isNotEmpty()) "Позвонить: $phone" else "Телефон не указан"
        phoneButton.setOnClickListener {
            if (phone.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                startActivity(intent)
            } else {
                Toast.makeText(this, "Телефон не указан", Toast.LENGTH_SHORT).show()
            }
        }

        // Обработка кнопки соцсети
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
