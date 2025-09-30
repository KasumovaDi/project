package com.example.trpokyrsach

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class CafeDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.infa_cafe)


        val cafeId = intent.getIntExtra("cafeId", -1)
        Log.d("CafeDetailActivity", "Полученный cafeId = $cafeId")
        if (cafeId == -1) {
            Toast.makeText(this, "Некорректный ID кафе", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val dbHelper = DbHelper(this, null)
        val cafe = dbHelper.getCafeById(cafeId)

        if (cafe == null) {
            Toast.makeText(this, "Кафе не найдено", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val resId = resources.getIdentifier(cafe.detailImageResId, "drawable", packageName)
        if (resId != 0) {
            findViewById<ImageView>(R.id.main_image).setImageResource(resId)
        } else {
            findViewById<ImageView>(R.id.main_image).setImageResource(R.drawable.leto) // запасная картинка
        }
        findViewById<TextView>(R.id.Name).text = cafe.title
        findViewById<TextView>(R.id.Description).text = cafe.description
        findViewById<TextView>(R.id.WorkHours).text = "Часы работы:\n${cafe.workSchedule}"
        findViewById<TextView>(R.id.Phone).text = "Телефон: ${cafe.phone}"

        val socialTextView = findViewById<TextView>(R.id.Social)
        if (!cafe.socialLink.isNullOrEmpty()) {
            socialTextView.text = cafe.socialLink
            socialTextView.setOnClickListener {
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(cafe.socialLink))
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
