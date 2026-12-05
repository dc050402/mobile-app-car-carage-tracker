
package com.example.garage_tracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.garage_tracker.model.Garage

class GarageAdapter(
    private val onClick: (Garage) -> Unit,
    private val onLongClick: (Garage) -> Unit
) : ListAdapter<Garage, GarageAdapter.GarageViewHolder>(GarageDiffCallback()) {

    class GarageViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val nameText: TextView =
            itemView.findViewById(R.id.nameText)

        val addressText: TextView =
            itemView.findViewById(R.id.addressText)

        val ratingText: TextView =
            itemView.findViewById(R.id.ratingText)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): GarageViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_garage, parent, false)

        return GarageViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: GarageViewHolder,
        position: Int
    ) {
        val garage = getItem(position)

        holder.nameText.text = garage.name
        holder.addressText.text = garage.address
        holder.ratingText.text = "Rating: ${garage.rating}"

        holder.itemView.setOnClickListener {
            onClick(garage)
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(garage)
            true
        }
    }

    private class GarageDiffCallback : DiffUtil.ItemCallback<Garage>() {

        override fun areItemsTheSame(
            oldItem: Garage,
            newItem: Garage
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: Garage,
            newItem: Garage
        ): Boolean {
            return oldItem == newItem
        }
    }
}
