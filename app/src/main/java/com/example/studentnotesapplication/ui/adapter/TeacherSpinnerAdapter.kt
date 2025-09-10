package com.example.studentnotesapplication.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.example.studentnotesapplication.data.entity.Teacher

class TeacherSpinnerAdapter(
    context: Context,
    private val teachers: List<Teacher>
) : ArrayAdapter<Teacher>(context, android.R.layout.simple_spinner_item, teachers) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(android.R.layout.simple_spinner_item, parent, false)
        
        val textView = view.findViewById<TextView>(android.R.id.text1)
        val teacher = teachers[position]
        textView.text = "${teacher.firstName} ${teacher.lastName}"
        
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(android.R.layout.simple_spinner_dropdown_item, parent, false)
        
        val textView = view.findViewById<TextView>(android.R.id.text1)
        val teacher = teachers[position]
        textView.text = "${teacher.firstName} ${teacher.lastName} (${teacher.email})"
        
        return view
    }
}
