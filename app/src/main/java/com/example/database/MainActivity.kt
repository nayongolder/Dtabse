package com.example.database

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.database.Adapter.StudentAdapter
import com.example.database.Data.Student
import com.example.database.Data.StudentDatabase
import com.example.database.Repo.StudentRepository
import com.example.database.ViewModel.StudentViewModel
import com.example.database.ViewModel.StudentViewModelFactory
import com.example.database.databinding.ActivityMainBinding
import com.example.database.databinding.SaveBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: StudentViewModel
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // database setup
        val dao = StudentDatabase.getDatabase(this).studentDao()
        val repository = StudentRepository(dao)
        viewModel = ViewModelProvider(
            this, StudentViewModelFactory(repository)
        ).get(StudentViewModel::class.java)

        adapter = StudentAdapter(
            onEditClick = { student ->
                showStudentDialog(student)
            },
            onDeleteClick = { student ->
                viewModel.delete(student)
                Toast.makeText(this, "Data deleted", Toast.LENGTH_SHORT).show()
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        // collect flow
        lifecycleScope.launch {
            viewModel.allStudents.collect { students ->
                adapter.submitList(students)
            }
        }

        binding.fab.setOnClickListener {
            showStudentDialog(null)
        }
    }

    private fun showStudentDialog(student: Student? = null) {
        val dialogBinding = SaveBinding.inflate(layoutInflater)

        if (student != null) {
            dialogBinding.btnSave.text = "Update"
            dialogBinding.name.setText(student.name)
            dialogBinding.mail.setText(student.email)
            dialogBinding.pass.setText(student.pass)
        }

        val dialog = MaterialAlertDialogBuilder(this).setView(dialogBinding.root).create()
        dialog.show()

        dialogBinding.btnSave.setOnClickListener {
            val name = dialogBinding.name.text.toString().trim()
            val email = dialogBinding.mail.text.toString().trim()
            val password = dialogBinding.pass.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (student == null) {
                viewModel.insert(Student(name = name, email = email, pass = password))
                Toast.makeText(this, "Data saved", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.update(
                    Student(
                        id = student.id,
                        name = name,
                        email = email,
                        pass = password
                    )
                )
                Toast.makeText(this, "Data updated", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }
    }
}