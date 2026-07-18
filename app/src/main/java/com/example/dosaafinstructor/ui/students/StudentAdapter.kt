package com.example.dosaafinstructor.ui.students

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dosaafinstructor.R
import com.example.dosaafinstructor.data.models.Student
import com.example.dosaafinstructor.databinding.ItemStudentBinding

class StudentAdapter(
    private var students: List<Student>
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val binding = ItemStudentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StudentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        holder.bind(students[position])
    }

    override fun getItemCount(): Int = students.size

    fun updateData(newStudents: List<Student>) {
        students = newStudents
        notifyDataSetChanged()
    }

    inner class StudentViewHolder(
        private val binding: ItemStudentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(student: Student) {
            binding.apply {
                ivStudentAvatar.setImageResource(R.drawable.ic_student_default)
                tvStudentName.text = student.fullName
                tvStudentPhone.text = student.phone
                tvStudentCategory.text = "Категория: ${student.category}"  // Добавлено

                val progressPercent = if (student.totalHours > 0) {
                    (student.progressHours.toFloat() / student.totalHours * 100).toInt()
                } else {
                    0
                }

                progressBar.progress = progressPercent
                tvProgressText.text = "$progressPercent%"
            }
        }
    }
}