package com.example.trpokyrsach

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class ServiceDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.infa_service)

        val serviceId = intent.getIntExtra("serviceId", -1)
        if (serviceId == -1) {
            Toast.makeText(this, "Некорректный ID услуги", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val dbHelper = DbHelper(this, null)
        val service = dbHelper.getServiceById(serviceId)

        if (service == null) {
            Toast.makeText(this, "Услуга не найдена", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val resId = resources.getIdentifier(service.detailImageResId, "drawable", packageName)
        val imageView = findViewById<ImageView>(R.id.main_image)
        if (resId != 0) {
            imageView.setImageResource(resId)
        } else {
            imageView.setImageResource(R.drawable.leto) // запасная картинка
        }

        findViewById<TextView>(R.id.Name).text = service.title
        findViewById<TextView>(R.id.Description).text = service.description
        findViewById<TextView>(R.id.WorkHours).text = "Часы работы:\n${service.workSchedule}"
        findViewById<TextView>(R.id.Phone).text = "Телефон: ${service.phone}"

        val socialTextView = findViewById<TextView>(R.id.Social)
        if (!service.socialLink.isNullOrEmpty()) {
            socialTextView.text = service.socialLink
            socialTextView.setOnClickListener {
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(service.socialLink))
                    startActivity(browserIntent)
                } catch (e: Exception) {
                    Toast.makeText(this, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            socialTextView.text = "Сайт/соцсети: нет данных"
        }

        findViewById<Button>(R.id.mapButton).setOnClickListener {
            Toast.makeText(this, "Функция карты в разработке", Toast.LENGTH_SHORT).show()
        }
    }
}
