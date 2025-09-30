package com.example.trpokyrsach

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class ShopDate(
    val id: Int,
    val imageResId: String,
    val detailImageResId: String,
    val title: String,
    val description: String,
    val workSchedule: String,
    val phone: String,
    val socialLink: String
)

class ShopAdapter(
    private var originalList: List<ShopDate>,
    private val onItemClick: (ShopDate) -> Unit,
) : RecyclerView.Adapter<ShopAdapter.ShopViewHolder>() {

    private var filteredList: List<ShopDate> = originalList.toList()

    inner class ShopViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.shopImage)
        val title: TextView = view.findViewById(R.id.shopTitle)
        val description: TextView = view.findViewById(R.id.shopDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShopViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_shop, parent, false)
        return ShopViewHolder(view)
    }

    override fun onBindViewHolder(holder: ShopViewHolder, position: Int) {
        val shop = filteredList[position]


        val imageId = holder.itemView.context.resources.getIdentifier(
            shop.imageResId, "drawable", holder.itemView.context.packageName
        )
        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.leto)
        }
        holder.title.text = shop.title
        holder.description.text = shop.description

        holder.itemView.setOnClickListener {
            onItemClick(shop)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isBlank()) {
            originalList
        } else {
            originalList.filter {
                it.title.contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }
    fun updateData(newList: List<ShopDate>) {
        originalList = newList.toMutableList()
        filteredList = originalList
        notifyDataSetChanged()
    }

}
