package com.example.trpokyrsach
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class ServiceData(
    val id: Int,
    val imageResId: String,
    val detailImageResId: String,
    val title: String,
    val description: String,
    val workSchedule: String,
    val phone: String,
    val socialLink: String
)

class ServiceAdapter(
    private var originalList: List<ServiceData>,
    private val onItemClick: (ServiceData) -> Unit
) : RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder>() {

    private var filteredList: List<ServiceData> = originalList.toList()

    inner class ServiceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.serviceImage)
        val title: TextView = view.findViewById(R.id.serviceTitle)
        val description: TextView = view.findViewById(R.id.serviceDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_service, parent, false)
        return ServiceViewHolder(view)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        val service = filteredList[position]

        val imageId = holder.itemView.context.resources.getIdentifier(
            service.imageResId, "drawable", holder.itemView.context.packageName
        )
        if (imageId != 0) {
            holder.image.setImageResource(imageId)
        } else {
            holder.image.setImageResource(R.drawable.leto) // запасной ресурс
        }

        holder.title.text = service.title
        holder.description.text = service.description

        holder.itemView.setOnClickListener {
            onItemClick(service)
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

    fun updateData(newList: List<ServiceData>) {
        originalList = newList.toMutableList()
        filteredList = originalList
        notifyDataSetChanged()
    }
}
