package com.example.trpokyrsach

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class StockData(
    val id: Int,
    val imageResId: String,
    val detailImageResId: String,
    val title: String,
    val description: String,
    val workSchedule: String,
    val phone: String,
    val socialLink: String,
    val category: String
)

class StockAdapter(
    private var originalList: List<StockData>,
    private val onItemClick: (StockData) -> Unit
) : RecyclerView.Adapter<StockAdapter.StockViewHolder>() {

    private var filteredList: List<StockData> = originalList.toList()

    inner class StockViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.shopImage)
        val title: TextView = view.findViewById(R.id.shopTitle)
        val description: TextView = view.findViewById(R.id.shopDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_shop, parent, false)
        return StockViewHolder(view)
    }

    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
        val stock = filteredList[position]

        val imageId = holder.itemView.context.resources.getIdentifier(
            stock.imageResId, "drawable", holder.itemView.context.packageName
        )
        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.leto)
        }

        holder.title.text = stock.title
        holder.description.text = stock.description

        holder.itemView.setOnClickListener {
            onItemClick(stock)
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

    fun updateData(newList: List<StockData>) {
        originalList = newList.toList()
        filteredList = originalList
        notifyDataSetChanged()
    }


}
