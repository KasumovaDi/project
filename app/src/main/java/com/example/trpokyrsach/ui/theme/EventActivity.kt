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

class EventActivity : ComponentActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EventAdapter
    private lateinit var dbHelper: DbHelper
    private lateinit var eventList: MutableList<EventData>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.event)

        recyclerView = findViewById(R.id.eventRecyclerView) // если в layout id другой — исправь
        recyclerView.layoutManager = GridLayoutManager(this, 3)

        dbHelper = DbHelper(this, null)
        dbHelper.insertInitialEventsIfNeeded()

        eventList = dbHelper.getAllEvent().toMutableList()

        val isDeleteMode = intent.getBooleanExtra("deleteMode", false)
        val isEditMode = intent.getBooleanExtra("editMode", false)

        adapter = EventAdapter(eventList) { event ->
            when {
                isDeleteMode -> {
                    AlertDialog.Builder(this)
                        .setTitle("Удалить мероприятие?")
                        .setMessage("Вы уверены, что хотите удалить '${event.title}'?")
                        .setPositiveButton("Да") { _, _ ->
                            val deleted = dbHelper.deleteEventById(event.id)
                            if (deleted) {
                                Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show()
                                eventList = dbHelper.getAllEvent().toMutableList()
                                adapter.updateData(eventList)
                            } else {
                                Toast.makeText(this, "Ошибка удаления", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .setNegativeButton("Нет", null)
                        .show()
                }
                isEditMode -> {
                    showEditEventDialog(event)
                }
                else -> {
                    val intent = Intent(this, EventDetailActivity::class.java).apply {
                        putExtra("detailImageResId", event.detailImageResId)
                        putExtra("title", event.title)
                        putExtra("description", event.description)
                        putExtra("date", event.date)
                        putExtra("phone", event.phone)
                        putExtra("socialLink", event.socialLink)
                    }
                    startActivity(intent)
                }
            }
        }
        recyclerView.adapter = adapter

        findViewById<Button>(R.id.categoryPast).setOnClickListener {
            adapter.filter("Прошедшие")
        }
        findViewById<Button>(R.id.categoryPresent).setOnClickListener {
            adapter.filter("Предстоящие")
        }

        val shouldShowAddDialog = intent.getBooleanExtra("showAddDialog", false)
        if (shouldShowAddDialog) {
            showAddEventDialog()
        }
    }

    private fun showAddEventDialog() {
        val dialogView = layoutInflater.inflate(R.layout.add_event, null)

        val titleEditText = dialogView.findViewById<EditText>(R.id.editTitle)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.editDescription)
        val dateEditText = dialogView.findViewById<EditText>(R.id.editDate)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editPhone)
        val linkEditText = dialogView.findViewById<EditText>(R.id.editLink)
        val imageEditText = dialogView.findViewById<EditText>(R.id.editImage)
        val detailImageEditText = dialogView.findViewById<EditText>(R.id.editDetailImage)
        val categoryEditText = dialogView.findViewById<EditText>(R.id.editCategory)

        AlertDialog.Builder(this)
            .setTitle("Добавить мероприятие")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                dbHelper.addEvent(
                    imageEditText.text.toString(),
                    detailImageEditText.text.toString(),
                    titleEditText.text.toString(),
                    descriptionEditText.text.toString(),
                    dateEditText.text.toString(),
                    phoneEditText.text.toString(),
                    linkEditText.text.toString(),
                    categoryEditText.text.toString()
                )
                eventList = dbHelper.getAllEvent().toMutableList()
                adapter.updateData(eventList)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditEventDialog(event: EventData) {
        val dialogView = layoutInflater.inflate(R.layout.add_event, null)

        val titleEditText = dialogView.findViewById<EditText>(R.id.editTitle)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.editDescription)
        val dateEditText = dialogView.findViewById<EditText>(R.id.editDate)
        val phoneEditText = dialogView.findViewById<EditText>(R.id.editPhone)
        val linkEditText = dialogView.findViewById<EditText>(R.id.editLink)
        val imageEditText = dialogView.findViewById<EditText>(R.id.editImage)
        val detailImageEditText = dialogView.findViewById<EditText>(R.id.editDetailImage)
        val categoryEditText = dialogView.findViewById<EditText>(R.id.editCategory)

        titleEditText.setText(event.title)
        descriptionEditText.setText(event.description)
        dateEditText.setText(event.date)
        phoneEditText.setText(event.phone)
        linkEditText.setText(event.socialLink)
        imageEditText.setText(event.imageResId)
        detailImageEditText.setText(event.detailImageResId)
        categoryEditText.setText(event.category)

        AlertDialog.Builder(this)
            .setTitle("Редактировать мероприятие")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val updatedEvent = EventData(
                    id = event.id,
                    imageResId = imageEditText.text.toString(),
                    detailImageResId = detailImageEditText.text.toString(),
                    title = titleEditText.text.toString(),
                    description = descriptionEditText.text.toString(),
                    date = dateEditText.text.toString(),
                    phone = phoneEditText.text.toString(),
                    socialLink = linkEditText.text.toString(),
                    category = categoryEditText.text.toString()
                )
                dbHelper.updateEvent(updatedEvent)
                eventList = dbHelper.getAllEvent().toMutableList()
                adapter.updateData(eventList)
                Toast.makeText(this, "Мероприятие обновлено", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
