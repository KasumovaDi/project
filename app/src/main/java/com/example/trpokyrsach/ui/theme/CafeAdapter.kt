package com.example.trpokyrsach

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class CafeData(
    val id: Int,
    val imageResId: String,
    val detailImageResId: String,
    val title: String,
    val description: String,
    val workSchedule: String,
    val phone: String,
    val socialLink: String
)

class CafeAdapter(
    private var originalList: List<CafeData>,
    private val onItemClick: (CafeData) -> Unit
) : RecyclerView.Adapter<CafeAdapter.CafeViewHolder>() {

    private var filteredList: List<CafeData> = originalList.toList()

    inner class CafeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.cafeImage)
        val title: TextView = view.findViewById(R.id.cafeTitle)
        val description: TextView = view.findViewById(R.id.cafeDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CafeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cafe, parent, false)
        return CafeViewHolder(view)
    }

    override fun onBindViewHolder(holder: CafeViewHolder, position: Int) {
        val cafe = filteredList[position]

        val imageId = holder.itemView.context.resources.getIdentifier(
            cafe.imageResId, "drawable", holder.itemView.context.packageName
        )
        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.leto)
        }

        holder.title.text = cafe.title
        holder.description.text = cafe.description

        holder.itemView.setOnClickListener {
            onItemClick(cafe)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isBlank()) {
            originalList.toList()
        } else {
            originalList.filter {
                it.title.contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }

    fun updateData(newList: List<CafeData>) {
        originalList = newList.toList()
        filteredList = originalList.toList()
        notifyDataSetChanged()
    }
}
