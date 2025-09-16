package com.dbsnHealth.fragments

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.preference.PreferenceManager
import com.dbsnHealth.R
import com.dbsnHealth.adapters.appointmentsAdapter
import com.dbsnHealth.models.appointmentsModel
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.*

class HealthFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: appointmentsAdapter
    private lateinit var appointmentsHeader: TextView
    private lateinit var addAppointmentButton: ImageButton
    private val firestore = FirebaseFirestore.getInstance()

    private var uid: String? = null
    private var userName: String? = null
    private var bloodGroup: String? = null
    private var allergies: Array<String>? = null
    private var conditions: Array<String>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            uid = it.getString("uid")
            userName = it.getString("name")
            bloodGroup = it.getString("bldgrp")
            allergies = it.getStringArray("allergies")
            conditions = it.getStringArray("conditions")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_health, container, false)

        val userNameTv: TextView = view.findViewById(R.id.userName)
        val bloodGroupTv: TextView = view.findViewById(R.id.bloodGroup)
        val allergiesTv: TextView = view.findViewById(R.id.allergies)
        val conditionsTv: TextView = view.findViewById(R.id.conditions)
        appointmentsHeader = view.findViewById(R.id.appointmentsHeader)
        addAppointmentButton = view.findViewById(R.id.addAppointmentButton)

        userNameTv.text = userName ?: "—"
        bloodGroupTv.text = "Blood Group: ${bloodGroup ?: "—"}"
        allergiesTv.text = "Allergies: ${allergies?.joinToString(", ") ?: "—"}"
        conditionsTv.text = "Conditions: ${conditions?.joinToString(", ") ?: "—"}"

        // RecyclerView setup
        recyclerView = view.findViewById(R.id.appointmentsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(context)
        adapter = appointmentsAdapter(mutableListOf(), uid ?: "")
        recyclerView.adapter = adapter

        // Load appointments realtime
        uid?.let { startRealtimeAppointmentsListener(it) }

        // Add appointment button click
        addAppointmentButton.setOnClickListener {
            showAddAppointmentDialog()
        }

        return view
    }

    private fun startRealtimeAppointmentsListener(userId: String) {
        firestore.collection("users")
            .document(userId)
            .collection("appointments")
            .addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) return@addSnapshotListener

                val newList = snapshot.documents.map { doc ->
                    appointmentsModel(
                        id = doc.id,
                        clinicName = doc.getString("clinicName") ?: "",
                        rpTime = doc.getTimestamp("rpTime")?.toDate(),
                        isCancelled = doc.getBoolean("isCancelled") ?: false
                    )
                }

                val nonCancelledList = newList.filter { !it.isCancelled }
                appointmentsHeader.text = "Your Appointments (${nonCancelledList.size}):"
                adapter.updateList(nonCancelledList)
            }
    }

    private fun showAddAppointmentDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_appointment, null)
        val mapView = dialogView.findViewById<MapView>(R.id.mapView)
        val selectedClinicText = dialogView.findViewById<TextView>(R.id.selectedClinicName)
        val dateInput = dialogView.findViewById<EditText>(R.id.appointmentDate)
        val timeInput = dialogView.findViewById<EditText>(R.id.appointmentTime)

        Configuration.getInstance().load(
            requireContext(),
            PreferenceManager.getDefaultSharedPreferences(requireContext())
        )

        mapView.setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        val mapController = mapView.controller
        mapController.setZoom(14.0)
        mapController.setCenter(GeoPoint(28.6139, 77.2090)) // Default to Delhi

        // Dummy clinics
        val clinics = listOf(
            "Clinic A" to GeoPoint(28.614, 77.209),
            "Clinic B" to GeoPoint(28.616, 77.210),
            "Clinic C" to GeoPoint(28.615, 77.208)
        )

        for ((name, point) in clinics) {
            val marker = Marker(mapView)
            marker.position = point
            marker.title = name
            marker.setOnMarkerClickListener { m, _ ->
                selectedClinicText.text = m.title
                true
            }
            mapView.overlays.add(marker)
        }
        mapView.invalidate()

        // Date picker
        dateInput.setOnClickListener {
            val cal = Calendar.getInstance()
            android.app.DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    dateInput.setText(
                        String.format(
                            "%02d/%02d/%04d",
                            dayOfMonth, month + 1, year
                        )
                    )
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Time picker
        timeInput.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    timeInput.setText(String.format("%02d:%02d", hour, minute))
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true
            ).show()
        }

        // Build dialog
        AlertDialog.Builder(requireContext())
            .setTitle("Add Appointment")
            .setView(dialogView)
            .setPositiveButton("Add") { dialog, _ ->
                val clinic = selectedClinicText.text.toString()
                val dateStr = dateInput.text.toString()
                val timeStr = timeInput.text.toString()

                if (clinic.isEmpty() || dateStr.isEmpty() || timeStr.isEmpty()) {
                    Toast.makeText(
                        context,
                        "Select clinic, date, and time",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val dateTime = sdf.parse("$dateStr $timeStr") ?: return@setPositiveButton

                val appointment = hashMapOf(
                    "clinicName" to clinic,
                    "rpTime" to Timestamp(dateTime),
                    "isCancelled" to false
                )

                uid?.let { userId ->
                    firestore.collection("users")
                        .document(userId)
                        .collection("appointments")
                        .add(appointment)
                        .addOnSuccessListener {
                            Toast.makeText(
                                context,
                                "Appointment added",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(
                                context,
                                "Failed to add appointment",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }

                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
