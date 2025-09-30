package com.example.trpokyrsach

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ShopsActivity : ComponentActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var adapter: ShopAdapter
    private lateinit var dbHelper: DbHelper
    private lateinit var shopList: MutableList<ShopDate>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.table_shop)

        recyclerView = findViewById(R.id.shopsRecyclerView)
        searchEditText = findViewById(R.id.searchEditText)
        recyclerView.layoutManager = GridLayoutManager(this, 3)

        dbHelper = DbHelper(this, null)
        dbHelper.insertInitialShopsIfNeeded()

        shopList = dbHelper.getAllShops().toMutableList()
        val isDeleteMode = intent.getBooleanExtra("deleteMode", false)
        val isEditMode = intent.getBooleanExtra("editMode", false)

        adapter = ShopAdapter(shopList) { shop ->
            when {
                isDeleteMode -> {
                    AlertDialog.Builder(this)
                        .setTitle("Удалить магазин?")
                        .setMessage("Вы уверены, что хотите удалить ${shop.title}?")
                        .setPositiveButton("Да") { _, _ ->
                            val deleted = dbHelper.deleteShopById(shop.id)
                            if (deleted) {
                                Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show()
                                shopList = dbHelper.getAllShops().toMutableList()
                                adapter.updateData(shopList)
                            } else {
                                Toast.makeText(this, "Ошибка удаления", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .setNegativeButton("Нет", null)
                        .show()
                }
                isEditMode -> {
                    showEditShopDialog(shop)
                }
                else -> {
                    val intent = Intent(this, DetailActivity::class.java)
                    intent.putExtra("shopId", shop.id)
                    startActivity(intent)
                }
            }
        }

        recyclerView.adapter = adapter

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                adapter.filter(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        val shouldShowAddDialog = intent.getBooleanExtra("showAddDialog", false)
        if (shouldShowAddDialog) {
            showAddShopDialog()
        }
    }

    private fun showAddShopDialog() {
        val dialogView = layoutInflater.inflate(R.layout.add_shop, null)

        val titleEditText = dialogView.findViewById<EditText>(R.id.editTitle)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.editDescription)
        val workHoursEditText = dialogView.findViewById<EditText>(R.id.editWorkHours)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editPhone)
        val linkEditText = dialogView.findViewById<EditText>(R.id.editLink)
        val imageEditText = dialogView.findViewById<EditText>(R.id.editImage)
        val detailImageEditText = dialogView.findViewById<EditText>(R.id.editDetailImage)

        AlertDialog.Builder(this)
            .setTitle("Добавить магазин")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val image = imageEditText.text.toString()
                val detailImage = detailImageEditText.text.toString()
                val title = titleEditText.text.toString()
                val description = descriptionEditText.text.toString()
                val workHours = workHoursEditText.text.toString()
                val phone = phoneEditText.text.toString()
                val link = linkEditText.text.toString()

                dbHelper.addShop(detailImage, title, description, workHours, image, phone, link)
                shopList = dbHelper.getAllShops().toMutableList()
                adapter.updateData(shopList)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
    private fun showEditShopDialog(shop: ShopDate) {
        val dialogView = layoutInflater.inflate(R.layout.add_shop, null)

        val titleEditText = dialogView.findViewById<EditText>(R.id.editTitle)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.editDescription)
        val workHoursEditText = dialogView.findViewById<EditText>(R.id.editWorkHours)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editPhone)
        val linkEditText = dialogView.findViewById<EditText>(R.id.editLink)
        val imageEditText = dialogView.findViewById<EditText>(R.id.editImage)
        val detailImageEditText = dialogView.findViewById<EditText>(R.id.editDetailImage)

        titleEditText.setText(shop.title)
        descriptionEditText.setText(shop.description)
        workHoursEditText.setText(shop.workSchedule)
        phoneEditText.setText(shop.phone)
        linkEditText.setText(shop.socialLink)
        imageEditText.setText(shop.imageResId.toString())
        detailImageEditText.setText(shop.detailImageResId.toString())

        AlertDialog.Builder(this)
            .setTitle("Изменить магазин")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val updatedShop = ShopDate(
                    id = shop.id,
                    imageResId = imageEditText.text.toString(),
                    detailImageResId = detailImageEditText.text.toString(),
                    title = titleEditText.text.toString(),
                    description = descriptionEditText.text.toString(),
                    workSchedule = workHoursEditText.text.toString(),
                    phone = phoneEditText.text.toString(),
                    socialLink = linkEditText.text.toString()
                )

                dbHelper.updateShop(updatedShop)
                shopList = dbHelper.getAllShops().toMutableList()
                adapter.updateData(shopList)
                Toast.makeText(this, "Магазин обновлён", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }


}
