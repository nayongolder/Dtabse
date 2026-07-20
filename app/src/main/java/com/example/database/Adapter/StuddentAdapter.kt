package com.example.database.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.database.Data.Student
import com.example.database.databinding.SaveditemBinding

class StudentAdapter(
    private val onEditClick: (Student) -> Unit,
    private val onDeleteClick: (Student) -> Unit
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    private var studentList = emptyList<Student>()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): StudentViewHolder {
        val binding = SaveditemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StudentViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: StudentViewHolder,
        position: Int
    ) {
        val student = studentList[position]
        holder.bind(student)
    }

    fun submitList(list: List<Student>) {
        studentList = list
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = studentList.size

    inner class StudentViewHolder(private val binding: SaveditemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(student: Student) {
            binding.name.text = student.name
            binding.mail.text = student.email
            binding.Pass.text = student.pass

            binding.btnEdit.setOnClickListener {
                onEditClick(student)
            }
            binding.btnDelete.setOnClickListener {
                onDeleteClick(student)
            }
        }
    }
}