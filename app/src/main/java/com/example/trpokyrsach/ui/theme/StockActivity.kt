package com.example.trpokyrsach

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class StockActivity : ComponentActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: StockAdapter
    private lateinit var dbHelper: DbHelper
    private lateinit var stockList: MutableList<StockData>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.stock)


        recyclerView = findViewById(R.id.stockRecyclerView)
        recyclerView.layoutManager = GridLayoutManager(this, 3)

        dbHelper = DbHelper(this, null)
        dbHelper.insertInitialStocksIfNeeded()

        stockList = dbHelper.getAllStocks().toMutableList()
        val isDeleteMode = intent.getBooleanExtra("deleteMode", false)
        val isEditMode = intent.getBooleanExtra("editMode", false)

        findViewById<Button>(R.id.categoryAll).setOnClickListener {
            adapter.filter("Все")
        }
        findViewById<Button>(R.id.categorySpecial).setOnClickListener {
            adapter.filter("Спец.предложения")
        }
        findViewById<Button>(R.id.categoryNewCollection).setOnClickListener {
            adapter.filter("Новая коллекция")
        }
        findViewById<Button>(R.id.categorySale).setOnClickListener {
            adapter.filter("Распродажа")
        }
        findViewById<Button>(R.id.categoryNews).setOnClickListener {
            adapter.filter("Новости")
        }
        adapter = StockAdapter(stockList) { stock ->
            when {
                isDeleteMode -> {
                    AlertDialog.Builder(this)
                        .setTitle("Удалить акцию?")
                        .setMessage("Вы уверены, что хотите удалить '${stock.title}'?")
                        .setPositiveButton("Да") { _, _ ->
                            val deleted = dbHelper.deleteStockById(stock.id)
                            if (deleted) {
                                Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show()
                                stockList = dbHelper.getAllStocks().toMutableList()
                                adapter.updateData(stockList)
                            } else {
                                Toast.makeText(this, "Ошибка удаления", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .setNegativeButton("Нет", null)
                        .show()
                }
                isEditMode -> {
                    showEditStockDialog(stock)
                }
                else -> {
                    val intent = Intent(this, StockDetailActivity::class.java).apply {
                        putExtra("detailImageResId", stock.detailImageResId)
                        putExtra("title", stock.title)
                        putExtra("description", stock.description)
                        putExtra("workSchedule", stock.workSchedule)
                        putExtra("phone", stock.phone)
                        putExtra("socialLink", stock.socialLink)
                    }
                    startActivity(intent)
                }
            }
        }

        recyclerView.adapter = adapter

        val shouldShowAddDialog = intent.getBooleanExtra("showAddDialog", false)
        if (shouldShowAddDialog) {
            showAddStockDialog()
        }
    }

    private fun showAddStockDialog() {
        val dialogView = layoutInflater.inflate(R.layout.add_stock, null)

        val titleEditText = dialogView.findViewById<EditText>(R.id.editTitle)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.editDescription)
        val workHoursEditText = dialogView.findViewById<EditText>(R.id.editWorkHours)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editPhone)
        val linkEditText = dialogView.findViewById<EditText>(R.id.editLink)
        val imageEditText = dialogView.findViewById<EditText>(R.id.editImage)
        val detailImageEditText = dialogView.findViewById<EditText>(R.id.editDetailImage)
        val categoryEditText = dialogView.findViewById<EditText>(R.id.editCategory)

        AlertDialog.Builder(this)
            .setTitle("Добавить акцию")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                dbHelper.addStock(
                    imageEditText.text.toString(),
                    detailImageEditText.text.toString(),
                    titleEditText.text.toString(),
                    descriptionEditText.text.toString(),
                    workHoursEditText.text.toString(),
                    phoneEditText.text.toString(),
                    linkEditText.text.toString(),
                    categoryEditText.text.toString()
                )
                stockList = dbHelper.getAllStocks().toMutableList()
                adapter.updateData(stockList)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditStockDialog(stock: StockData) {
        val dialogView = layoutInflater.inflate(R.layout.add_stock, null)

        val titleEditText = dialogView.findViewById<EditText>(R.id.editTitle)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.editDescription)
        val workHoursEditText = dialogView.findViewById<EditText>(R.id.editWorkHours)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editPhone)
        val linkEditText = dialogView.findViewById<EditText>(R.id.editLink)
        val imageEditText = dialogView.findViewById<EditText>(R.id.editImage)
        val detailImageEditText = dialogView.findViewById<EditText>(R.id.editDetailImage)
        val categoryEditText = dialogView.findViewById<EditText>(R.id.editCategory)

        titleEditText.setText(stock.title)
        descriptionEditText.setText(stock.description)
        workHoursEditText.setText(stock.workSchedule)
        phoneEditText.setText(stock.phone)
        linkEditText.setText(stock.socialLink)
        imageEditText.setText(stock.imageResId)
        detailImageEditText.setText(stock.detailImageResId)
        categoryEditText.setText(stock.category)

        AlertDialog.Builder(this)
            .setTitle("Редактировать акцию")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val updatedStock = StockData(
                    id = stock.id,
                    imageResId = imageEditText.text.toString(),
                    detailImageResId = detailImageEditText.text.toString(),
                    title = titleEditText.text.toString(),
                    description = descriptionEditText.text.toString(),
                    workSchedule = workHoursEditText.text.toString(),
                    phone = phoneEditText.text.toString(),
                    socialLink = linkEditText.text.toString(),
                    category = categoryEditText.text.toString()
                )

                dbHelper.updateStock(updatedStock)
                stockList = dbHelper.getAllStocks().toMutableList()
                adapter.updateData(stockList)
                Toast.makeText(this, "Акция обновлена", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
