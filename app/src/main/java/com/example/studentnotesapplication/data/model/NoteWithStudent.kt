package com.example.studentnotesapplication.data.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.example.studentnotesapplication.data.entity.Note
import com.example.studentnotesapplication.data.entity.Student

data class NoteWithStudent(
    @Embedded val note: Note,
    @ColumnInfo(name = "first_name") val studentFirstName: String?,
    @ColumnInfo(name = "last_name") val studentLastName: String?,
    @ColumnInfo(name = "email_id") val studentEmail: String?,
    @ColumnInfo(name = "roll_number") val studentRollNumber: String?
) {
    val studentName: String
        get() = if (studentFirstName != null && studentLastName != null) {
            "$studentFirstName $studentLastName"
        } else {
            "Unknown Student"
        }
}
