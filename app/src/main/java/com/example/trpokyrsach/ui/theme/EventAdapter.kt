package com.example.trpokyrsach

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class EventData(
    val id: Int,
    val imageResId: String,        // строка, имя ресурса картинки
    val detailImageResId: String,  // строка, имя детальной картинки
    val title: String,
    val description: String,
    val date: String,
    val phone: String,
    val socialLink: String,
    val category: String            // "Предстоящие" или "Прошедшие"
)

class EventAdapter(
    private var originalList: List<EventData>,
    private val onItemClick: (EventData) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    private var filteredList: List<EventData> = originalList.toList()

    inner class EventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.shopImage)
        val title: TextView = view.findViewById(R.id.shopTitle)
        val description: TextView = view.findViewById(R.id.shopDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_shop, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = filteredList[position]

        val imageId = holder.itemView.context.resources.getIdentifier(
            event.imageResId, "drawable", holder.itemView.context.packageName
        )
        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.leto) // запасной ресурс
        }

        holder.title.text = event.title
        holder.description.text = event.description

        holder.itemView.setOnClickListener {
            onItemClick(event)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isBlank() || query.equals("Все", ignoreCase = true)) {
            originalList
        } else {
            originalList.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }

    fun updateData(newList: List<EventData>) {
        originalList = newList.toList()
        filteredList = originalList
        notifyDataSetChanged()
    }
}
