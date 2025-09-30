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

class ServiceActivity : ComponentActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var adapter: ServiceAdapter
    private lateinit var dbHelper: DbHelper
    private lateinit var serviceList: MutableList<ServiceData>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.service)

        recyclerView = findViewById(R.id.serviceRecyclerView)
        searchEditText = findViewById(R.id.searchEditText)
        recyclerView.layoutManager = GridLayoutManager(this, 3)

        dbHelper = DbHelper(this, null)
        dbHelper.insertInitialServicesIfNeeded()

        serviceList = dbHelper.getAllServices().toMutableList()
        val isDeleteMode = intent.getBooleanExtra("deleteMode", false)
        val isEditMode = intent.getBooleanExtra("editMode", false)

        adapter = ServiceAdapter(serviceList) { service ->
            when {
                isDeleteMode -> {
                    AlertDialog.Builder(this)
                        .setTitle("Удалить услугу?")
                        .setMessage("Вы уверены, что хотите удалить ${service.title}?")
                        .setPositiveButton("Да") { _, _ ->
                            val deleted = dbHelper.deleteServiceById(service.id)
                            if (deleted) {
                                Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show()
                                serviceList = dbHelper.getAllServices().toMutableList()
                                adapter.updateData(serviceList)
                            } else {
                                Toast.makeText(this, "Ошибка удаления", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .setNegativeButton("Нет", null)
                        .show()
                }
                isEditMode -> {
                    showEditServiceDialog(service)
                }
                else -> {
                    val intent = Intent(this, ServiceDetailActivity::class.java).apply {
                        putExtra("serviceId", service.id)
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
            showAddServiceDialog()
        }
    }

    private fun showAddServiceDialog() {
        val dialogView = layoutInflater.inflate(R.layout.add_shop, null)

        val titleEditText = dialogView.findViewById<EditText>(R.id.editTitle)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.editDescription)
        val workHoursEditText = dialogView.findViewById<EditText>(R.id.editWorkHours)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editPhone)
        val linkEditText = dialogView.findViewById<EditText>(R.id.editLink)
        val imageEditText = dialogView.findViewById<EditText>(R.id.editImage)
        val detailImageEditText = dialogView.findViewById<EditText>(R.id.editDetailImage)

        AlertDialog.Builder(this)
            .setTitle("Добавить услугу")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                dbHelper.addService(
                    detailImageEditText.text.toString(),
                    titleEditText.text.toString(),
                    descriptionEditText.text.toString(),
                    workHoursEditText.text.toString(),
                    imageEditText.text.toString(),
                    phoneEditText.text.toString(),
                    linkEditText.text.toString()
                )
                serviceList = dbHelper.getAllServices().toMutableList()
                adapter.updateData(serviceList)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditServiceDialog(service: ServiceData) {
        val dialogView = layoutInflater.inflate(R.layout.add_shop, null)

        val titleEditText = dialogView.findViewById<EditText>(R.id.editTitle)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.editDescription)
        val workHoursEditText = dialogView.findViewById<EditText>(R.id.editWorkHours)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editPhone)
        val linkEditText = dialogView.findViewById<EditText>(R.id.editLink)
        val imageEditText = dialogView.findViewById<EditText>(R.id.editImage)
        val detailImageEditText = dialogView.findViewById<EditText>(R.id.editDetailImage)

        titleEditText.setText(service.title)
        descriptionEditText.setText(service.description)
        workHoursEditText.setText(service.workSchedule)
        phoneEditText.setText(service.phone)
        linkEditText.setText(service.socialLink)
        imageEditText.setText(service.imageResId)
        detailImageEditText.setText(service.detailImageResId)

        AlertDialog.Builder(this)
            .setTitle("Изменить услугу")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val updatedService = ServiceData(
                    id = service.id,
                    imageResId = imageEditText.text.toString(),
                    detailImageResId = detailImageEditText.text.toString(),
                    title = titleEditText.text.toString(),
                    description = descriptionEditText.text.toString(),
                    workSchedule = workHoursEditText.text.toString(),
                    phone = phoneEditText.text.toString(),
                    socialLink = linkEditText.text.toString()
                )
                dbHelper.updateService(updatedService)
                serviceList = dbHelper.getAllServices().toMutableList()
                adapter.updateData(serviceList)
                Toast.makeText(this, "Услуга обновлена", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
