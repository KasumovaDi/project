package com.example.trpokyrsach

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class DetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.infa)

        val shopId = intent.getIntExtra("shopId", -1)
        if (shopId == -1) {
            Toast.makeText(this, "Некорректный ID магазина", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val dbHelper = DbHelper(this, null)
        val shop = dbHelper.getShopById(shopId)

        if (shop == null) {
            Toast.makeText(this, "Магазин не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val resId = resources.getIdentifier(shop.detailImageResId, "drawable", packageName)
        if (resId != 0) {
            findViewById<ImageView>(R.id.main_image).setImageResource(resId)
        } else {
            findViewById<ImageView>(R.id.main_image).setImageResource(R.drawable.leto) // запасная картинка
        }
        findViewById<TextView>(R.id.Name).text = shop.title
        findViewById<TextView>(R.id.Description).text = shop.description
        findViewById<TextView>(R.id.WorkHours).text = "Часы работы:\n${shop.workSchedule}"
        findViewById<TextView>(R.id.Phone).text = "Телефон: ${shop.phone}"

        val socialTextView = findViewById<TextView>(R.id.Social)
        if (!shop.socialLink.isNullOrEmpty()) {
            socialTextView.text = shop.socialLink
            socialTextView.setOnClickListener {
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(shop.socialLink))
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
