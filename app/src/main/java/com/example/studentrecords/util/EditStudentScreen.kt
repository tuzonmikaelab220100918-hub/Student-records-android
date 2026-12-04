package com.example.studentrecords.util

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studentrecords.StudentViewModel
import com.example.studentrecords.data.Student
import com.example.studentrecords.util.validateStudent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStudentScreen(viewModel: StudentViewModel, studentId: Int, onDone: () -> Unit) {
    var student by remember { mutableStateOf<Student?>(null) }
    var name by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(studentId) {
        val s = viewModel.getStudent(studentId)
        student = s
        if (s != null) {
            name = s.name
            course = s.course
            year = s.yearLevel.toString()
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Edit student") }) }) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(name, { name = it }, label = { Text("Name") },
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(course, { course = it }, label = { Text("Course") },
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(year, { year = it }, label = { Text("Year level (1-5)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth())

            error?.let { Text(it, color = Color.Red) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val msg = validateStudent(name, course, year)
                    if (msg != null) {
                        error = msg
                    } else {
                        student?.let {
                            viewModel.updateStudent(
                                it.copy(name = name.trim(), course = course.trim(),
                                    yearLevel = year.toInt())
                            )
                        }
                        onDone()
                    }
                }) { Text("Save") }

                OutlinedButton(onClick = onDone) { Text("Cancel") }

                Button(
                    onClick = { showDelete = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Delete") }
            }
        }
    }

    if (showDelete) {
        DeleteConfirmDialog(
            studentName = name,
            onConfirm = {
                student?.let { viewModel.deleteStudent(it) }
                showDelete = false
                onDone()
            },
            onDismiss = { showDelete = false }
        )
    }
}
