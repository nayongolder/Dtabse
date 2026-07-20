package com.example.database.Repo

import com.example.database.Data.Student
import com.example.database.Data.StudentDao
import kotlinx.coroutines.flow.Flow

class StudentRepository(private val studentDao: StudentDao) {



    val allStudents : Flow<List<Student>> =studentDao.getAllStudents()

    suspend fun insert(student: Student){
        studentDao.insertStudent(student)
    }
    suspend fun update(student: Student){
        studentDao.updateStudent(student)
    }
    suspend fun delete(student: Student){
        studentDao.deleteStudent(student)
    }

}