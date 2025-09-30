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

class CafeActivity : ComponentActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var adapter: CafeAdapter
    private lateinit var dbHelper: DbHelper
    private lateinit var cafeList: MutableList<CafeData>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.cafe)

        recyclerView = findViewById(R.id.cafeRecyclerView)
        searchEditText = findViewById(R.id.searchEditText)
        recyclerView.layoutManager = GridLayoutManager(this, 3)

        dbHelper = DbHelper(this, null)
        dbHelper.insertInitialCafesIfNeeded()

        cafeList = dbHelper.getAllCafes().toMutableList()

        val isDeleteMode = intent.getBooleanExtra("deleteMode", false)
        val isEditMode = intent.getBooleanExtra("editMode", false)

        adapter = CafeAdapter(cafeList) { cafe ->
            when {
                isDeleteMode -> {
                    AlertDialog.Builder(this)
                        .setTitle("Удалить кафе?")
                        .setMessage("Вы уверены, что хотите удалить ${cafe.title}?")
                        .setPositiveButton("Да") { _, _ ->
                            val deleted = dbHelper.deleteCafeById(cafe.id)
                            if (deleted) {
                                Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show()
                                cafeList = dbHelper.getAllCafes().toMutableList()
                                adapter.updateData(cafeList)
                            } else {
                                Toast.makeText(this, "Ошибка удаления", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .setNegativeButton("Нет", null)
                        .show()
                }
                isEditMode -> {
                    showEditCafeDialog(cafe)
                }
                else -> {
                    val intent = Intent(this, CafeDetailActivity::class.java).apply {
                        putExtra("cafeId", cafe.id)
                        putExtra("detailImageResId", cafe.detailImageResId)
                        putExtra("title", cafe.title)
                        putExtra("description", cafe.description)
                        putExtra("workSchedule", cafe.workSchedule)
                        putExtra("phone", cafe.phone)
                        putExtra("socialLink", cafe.socialLink)
                    }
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
            showAddCafeDialog()
        }
    }

    private fun showAddCafeDialog() {
        val dialogView = layoutInflater.inflate(R.layout.add_shop, null)

        val titleEditText = dialogView.findViewById<EditText>(R.id.editTitle)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.editDescription)
        val workHoursEditText = dialogView.findViewById<EditText>(R.id.editWorkHours)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editPhone)
        val linkEditText = dialogView.findViewById<EditText>(R.id.editLink)
        val imageEditText = dialogView.findViewById<EditText>(R.id.editImage)
        val detailImageEditText = dialogView.findViewById<EditText>(R.id.editDetailImage)

        AlertDialog.Builder(this)
            .setTitle("Добавить кафе")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val image = imageEditText.text.toString()
                val detailImage = detailImageEditText.text.toString()
                val title = titleEditText.text.toString()
                val description = descriptionEditText.text.toString()
                val workHours = workHoursEditText.text.toString()
                val phone = phoneEditText.text.toString()
                val link = linkEditText.text.toString()

                dbHelper.addCafe(detailImage, title, description, workHours, image, phone, link)
                cafeList = dbHelper.getAllCafes().toMutableList()
                adapter.updateData(cafeList)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditCafeDialog(cafe: CafeData) {
        val dialogView = layoutInflater.inflate(R.layout.add_shop, null)

        val titleEditText = dialogView.findViewById<EditText>(R.id.editTitle)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.editDescription)
        val workHoursEditText = dialogView.findViewById<EditText>(R.id.editWorkHours)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editPhone)
        val linkEditText = dialogView.findViewById<EditText>(R.id.editLink)
        val imageEditText = dialogView.findViewById<EditText>(R.id.editImage)
        val detailImageEditText = dialogView.findViewById<EditText>(R.id.editDetailImage)


        titleEditText.setText(cafe.title)
        descriptionEditText.setText(cafe.description)
        workHoursEditText.setText(cafe.workSchedule)
        phoneEditText.setText(cafe.phone)
        linkEditText.setText(cafe.socialLink)
        imageEditText.setText(cafe.imageResId)
        detailImageEditText.setText(cafe.detailImageResId)

        AlertDialog.Builder(this)
            .setTitle("Изменить кафе")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val updatedCafe = CafeData(
                    id = cafe.id,
                    imageResId = imageEditText.text.toString(),
                    detailImageResId = detailImageEditText.text.toString(),
                    title = titleEditText.text.toString(),
                    description = descriptionEditText.text.toString(),
                    workSchedule = workHoursEditText.text.toString(),
                    phone = phoneEditText.text.toString(),
                    socialLink = linkEditText.text.toString()
                )

                dbHelper.updateCafe(updatedCafe)
                cafeList = dbHelper.getAllCafes().toMutableList()
                adapter.updateData(cafeList)
                Toast.makeText(this, "Кафе обновлено", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
