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
) : ArrayAdapter<Any>(context, android.R.layout.simple_spinner_item, createItemsList(teachers)) {

    companion object {
        private const val PLACEHOLDER_TEXT = "Please select a teacher"
        
        private fun createItemsList(teachers: List<Teacher>): List<Any> {
            return listOf(PLACEHOLDER_TEXT) + teachers
        }
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(android.R.layout.simple_spinner_item, parent, false)
        
        val textView = view.findViewById<TextView>(android.R.id.text1)
        val item = getItem(position)
        
        when (item) {
            is String -> textView.text = item
            is Teacher -> textView.text = "${item.firstName} ${item.lastName}"
        }
        
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(android.R.layout.simple_spinner_dropdown_item, parent, false)
        
        val textView = view.findViewById<TextView>(android.R.id.text1)
        val item = getItem(position)
        
        when (item) {
            is String -> textView.text = item
            is Teacher -> textView.text = "${item.firstName} ${item.lastName} (${item.email})"
        }
        
        return view
    }
    
    fun getTeacherAtPosition(position: Int): Teacher? {
        return if (position > 0 && position <= teachers.size) {
            teachers[position - 1]
        } else {
            null
        }
    }
}
