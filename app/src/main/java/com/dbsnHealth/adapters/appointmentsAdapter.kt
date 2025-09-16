package com.dbsnHealth.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dbsnHealth.R
import com.dbsnHealth.models.appointmentsModel
import com.google.firebase.firestore.FirebaseFirestore

class appointmentsAdapter(
    private val appointments: MutableList<appointmentsModel>,
    private val userId: String
) : RecyclerView.Adapter<appointmentsAdapter.AppointmentViewHolder>() {

    private val firestore = FirebaseFirestore.getInstance()

    inner class AppointmentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val clinicName: TextView = itemView.findViewById(R.id.clinicName)
        val reportingTime: TextView = itemView.findViewById(R.id.reportingTime)
        val cancelBtn: Button = itemView.findViewById(R.id.cancelAppointment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppointmentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_appointment, parent, false)
        return AppointmentViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppointmentViewHolder, position: Int) {
        val appointment = appointments[position]

        holder.clinicName.text = appointment.clinicName
        holder.reportingTime.text = appointment.rpTime.toString()

        if (appointment.isCancelled) {
            holder.cancelBtn.text = "Cancelled"
            holder.cancelBtn.isEnabled = false
        } else {
            holder.cancelBtn.text = "Cancel Appointment"
            holder.cancelBtn.isEnabled = true
            holder.cancelBtn.setOnClickListener {
                appointment.isCancelled = true
                notifyItemChanged(position)

                firestore.collection("users")
                    .document(userId)
                    .collection("appointments")
                    .document(appointment.id)
                    .update("isCancelled", true)
            }
        }
    }

    override fun getItemCount(): Int = appointments.size

    fun updateList(newAppointments: List<appointmentsModel>) {
        appointments.clear()
        appointments.addAll(newAppointments)
        notifyDataSetChanged()
    }
}
