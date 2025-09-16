package com.dbsnHealth.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dbsnHealth.R
import com.dbsnHealth.adapters.circularAdapter
import com.dbsnHealth.models.circularsModel

class CircularsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_circulars, container, false)

        val recyclerView = view.findViewById<RecyclerView>(R.id.circularRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(context)

        val circulars = listOf(
            circularsModel("Exam Schedule", "2025-08-20", "The exam will start from Sept 5."),
            circularsModel("Holiday Notice", "2025-08-15", "School will remain closed on Aug 31."),
            circularsModel("PTA Meeting", "2025-08-10", "Parents are invited on Sept 2.")
        )

        recyclerView.adapter = circularAdapter(circulars)

        return view
    }
}
