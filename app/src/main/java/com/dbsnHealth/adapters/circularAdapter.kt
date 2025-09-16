package com.dbsnHealth.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dbsnHealth.R
import com.dbsnHealth.models.circularsModel

class circularAdapter(private val circulars: List<circularsModel>) :
    RecyclerView.Adapter<circularAdapter.CircularViewHolder>() {

    inner class CircularViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.circularTitle)
        val date: TextView = itemView.findViewById(R.id.circularDate)
        val content: TextView = itemView.findViewById(R.id.circularContent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CircularViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_circular, parent, false)
        return CircularViewHolder(view)
    }

    override fun onBindViewHolder(holder: CircularViewHolder, position: Int) {
        val circular = circulars[position]
        holder.title.text = circular.title
        holder.date.text = circular.date
        holder.content.text = circular.content

        // expand/collapse toggle
        holder.content.visibility = if (circular.isExpanded) View.VISIBLE else View.GONE
        holder.itemView.setOnClickListener {
            circular.isExpanded = !circular.isExpanded
            notifyItemChanged(position)
        }
    }

    override fun getItemCount(): Int = circulars.size
}
