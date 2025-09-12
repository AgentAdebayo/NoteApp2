package com.example.studentnotesapplication.utils

import com.example.studentnotesapplication.data.entity.Note
import com.example.studentnotesapplication.data.entity.Student
import com.example.studentnotesapplication.data.entity.Teacher
import com.example.studentnotesapplication.data.model.NoteWithStudent
import com.example.studentnotesapplication.data.model.NoteWithTeacher

object TestDataFactory {
    
    fun createStudent(
        id: Int = 1,
        rollNumber: String = "STU001",
        email: String = "student@test.com",
        firstName: String = "John",
        lastName: String = "Doe",
        password: String = "password123"
    ): Student {
        return Student(
            id = id,
            rollNumber = rollNumber,
            email = email,
            firstName = firstName,
            lastName = lastName,
            password = password
        )
    }
    
    fun createTeacher(
        id: Int = 1,
        email: String = "teacher@test.com",
        firstName: String = "Jane",
        lastName: String = "Smith",
        password: String = "password123",
        avatar: String? = null
    ): Teacher {
        return Teacher(
            id = id,
            email = email,
            firstName = firstName,
            lastName = lastName,
            password = password,
            avatar = avatar
        )
    }
    
    fun createNote(
        id: Int = 1,
        title: String = "Test Note",
        description: String = "This is a test note",
        mark: Int = 85,
        teacherId: Int = 1,
        studentId: Int = 1,
        imageUrls: List<String> = listOf("image1.jpg", "image2.jpg"),
        createdAt: Long = System.currentTimeMillis()
    ): Note {
        return Note(
            id = id,
            title = title,
            description = description,
            mark = mark,
            teacherId = teacherId,
            studentId = studentId,
            imageUrls = imageUrls,
            createdAt = createdAt
        )
    }
    
    fun createNoteWithStudent(
        note: Note = createNote(),
        studentFirstName: String? = "John",
        studentLastName: String? = "Doe",
        studentEmail: String? = "student@test.com",
        studentRollNumber: String? = "STU001"
    ): NoteWithStudent {
        return NoteWithStudent(note, studentFirstName, studentLastName, studentEmail, studentRollNumber)
    }
    
    fun createNoteWithTeacher(
        note: Note = createNote(),
        teacherFirstName: String? = "Jane",
        teacherLastName: String? = "Smith",
        teacherEmail: String? = "teacher@test.com",
        teacherAvatar: String? = null
    ): NoteWithTeacher {
        return NoteWithTeacher(note, teacherFirstName, teacherLastName, teacherEmail, teacherAvatar)
    }
    
    fun createNotesList(count: Int = 3): List<Note> {
        return (1..count).map { index ->
            createNote(
                id = index,
                title = "Note $index",
                description = "Description for note $index",
                mark = 70 + (index * 5)
            )
        }
    }
    
    fun createNotesWithStudentsList(count: Int = 3): List<NoteWithStudent> {
        return (1..count).map { index ->
            createNoteWithStudent(
                note = createNote(
                    id = index,
                    title = "Note $index",
                    description = "Description for note $index",
                    mark = 70 + (index * 5)
                ),
                studentFirstName = "Student$index",
                studentLastName = "Doe",
                studentEmail = "student$index@test.com",
                studentRollNumber = "STU00$index"
            )
        }
    }
    
    fun createNotesWithTeachersList(count: Int = 3): List<NoteWithTeacher> {
        return (1..count).map { index ->
            createNoteWithTeacher(
                note = createNote(
                    id = index,
                    title = "Note $index",
                    description = "Description for note $index",
                    mark = 70 + (index * 5)
                ),
                teacherFirstName = "Teacher$index",
                teacherLastName = "Smith",
                teacherEmail = "teacher$index@test.com",
                teacherAvatar = null
            )
        }
    }
}
