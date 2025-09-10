package com.example.studentnotesapplication.data.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.example.studentnotesapplication.data.entity.Note
import com.example.studentnotesapplication.data.entity.Teacher

data class NoteWithTeacher(
    @Embedded val note: Note,
    @ColumnInfo(name = "first_name") val teacherFirstName: String?,
    @ColumnInfo(name = "last_name") val teacherLastName: String?,
    @ColumnInfo(name = "email_id") val teacherEmail: String?,
    @ColumnInfo(name = "avatar") val teacherAvatar: String?
) {
    val teacherName: String
        get() = if (teacherFirstName != null && teacherLastName != null) {
            "$teacherFirstName $teacherLastName"
        } else {
            "Unknown Teacher"
        }
}
