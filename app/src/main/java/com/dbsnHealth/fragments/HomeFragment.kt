package com.dbsnHealth.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.dbsnHealth.R

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val name = arguments?.getString("name") ?: "—"
        val userClass = arguments?.getString("class") ?: "—"
        val grno = arguments?.getString("grno") ?: "—"
        val age = arguments?.getInt("age") ?: 0

        val nameValue: TextView = view.findViewById(R.id.userName)
        val classValue: TextView = view.findViewById(R.id.klass)
        val grValue: TextView = view.findViewById(R.id.grno)
        val ageValue: TextView = view.findViewById(R.id.age)

        nameValue.text = nameValue.text.toString() + name
        classValue.text = classValue.text.toString() + userClass
        grValue.text = grValue.text.toString() + grno
        ageValue.text = ageValue.text.toString() + age.toString()

        val btnAttendance = view.findViewById<CardView>(R.id.btnAttendance)
        val btnAssignments = view.findViewById<CardView>(R.id.btnAssignments)
        val btnTimetable = view.findViewById<CardView>(R.id.btnTimetable)
        val btnFiles = view.findViewById<CardView>(R.id.btnFiles)

        btnAttendance.setOnClickListener {
            startActivity(Intent(requireContext(), AttendanceActivity::class.java))
        }

        btnAssignments.setOnClickListener {
            startActivity(Intent(requireContext(), AssignmentsActivity::class.java))
        }

        btnTimetable.setOnClickListener {
            startActivity(Intent(requireContext(), TimetableActivity::class.java))
        }

        btnFiles.setOnClickListener {
            startActivity(Intent(requireContext(), FilesActivity::class.java))
        }
    }
}
