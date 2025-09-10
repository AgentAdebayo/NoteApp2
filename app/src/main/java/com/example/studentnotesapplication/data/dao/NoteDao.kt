package com.example.studentnotesapplication.data.dao

import androidx.room.*
import com.example.studentnotesapplication.data.entity.Note
import com.example.studentnotesapplication.data.entity.Student
import com.example.studentnotesapplication.data.entity.Teacher
import com.example.studentnotesapplication.data.model.NoteWithStudent
import com.example.studentnotesapplication.data.model.NoteWithTeacher
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    
    @Query("SELECT * FROM notes ORDER BY created_at DESC")
    fun getAllNotes(): Flow<List<Note>>
    
    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Int): Note?
    
    @Query("SELECT * FROM notes WHERE student_id = :studentId ORDER BY created_at DESC")
    fun getNotesByStudent(studentId: Int): Flow<List<Note>>
    
    @Query("SELECT * FROM notes WHERE teacher_id = :teacherId ORDER BY created_at DESC")
    fun getNotesByTeacher(teacherId: Int): Flow<List<Note>>
    
    @Query("SELECT * FROM notes WHERE teacher_id = :teacherId ORDER BY created_at DESC")
    fun getAllNotesForTeacher(teacherId: Int): Flow<List<Note>>
    
    @Query("""
        SELECT n.*, s.first_name, s.last_name, s.email_id, s.roll_number, s.password
        FROM notes n 
        LEFT JOIN student s ON n.student_id = s.id 
        WHERE n.teacher_id = :teacherId 
        ORDER BY n.created_at DESC
    """)
    fun getNotesWithStudentsForTeacher(teacherId: Int): Flow<List<NoteWithStudent>>
    
    @Query("""
        SELECT n.*, t.first_name, t.last_name, t.email_id, t.avatar
        FROM notes n 
        LEFT JOIN teacher t ON n.teacher_id = t.id 
        WHERE n.student_id = :studentId 
        ORDER BY n.created_at DESC
    """)
    fun getNotesWithTeachersForStudent(studentId: Int): Flow<List<NoteWithTeacher>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long
    
    @Update
    suspend fun updateNote(note: Note)
    
    @Delete
    suspend fun deleteNote(note: Note)
    
    @Query("UPDATE notes SET mark = :mark WHERE id = :noteId")
    suspend fun updateNoteMark(noteId: Int, mark: Int)
}
