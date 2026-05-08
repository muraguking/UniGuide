package com.jeff.eduguide.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.tooling.preview.Preview
import com.jeff.eduguide.user.UserViewModel
import com.jeff.eduguide.ui.theme.*

private val allSubjects = listOf(
    "English", "Kiswahili", "Mathematics",
    "Biology", "Chemistry", "Physics", "Agriculture", "Computer Studies", "Home Science",
    "History & Government", "Geography", "CRE", "IRE", "HRE", "Business Studies",
    "Building & Construction", "Woodwork", "Metalwork", "Aviation Technology",
    "French", "German", "Arabic", "Mandarin"
)
private val gradeOptions = listOf("A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "D-", "E")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    onSkip: () -> Unit,
    userViewModel: UserViewModel = hiltViewModel()
) {
    var step by remember { mutableIntStateOf(0) }
    val selectedSubjects = remember { mutableStateMapOf<String, Boolean>() }
    val subjectGrades = remember { mutableStateMapOf<String, String>() }
    val isLoading by userViewModel.isLoading.collectAsState()

    val picked = selectedSubjects.filterValues { it }.keys.toList()
    val validSelection = picked.size in 7..8
    val allGradesSet = picked.isNotEmpty() && picked.all { !subjectGrades[it].isNullOrBlank() }

    Scaffold(containerColor = Creamy) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.md)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = Spacing.md)) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (i <= step) DeepGreen else CreamBorder)
                    )
                }
            }
            when (step) {
                0 -> {
                    Text("Which subjects did you study?", fontFamily = DmSerifDisplay, fontSize = 24.sp, color = InkBlack)
                    Text("Select your KCSE subjects (minimum 7, maximum 8)", fontFamily = PlusJakartaSans, color = MutedText)
                    Text("${picked.size} / 8 selected", color = if (picked.size > 8) Color.Red else DeepGreen, fontFamily = PlusJakartaSans, modifier = Modifier.padding(vertical = 8.dp))
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(allSubjects) { subject ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = selectedSubjects[subject] == true,
                                    onCheckedChange = { checked ->
                                        val currentCount = selectedSubjects.count { it.value }
                                        if (checked && currentCount >= 8) return@Checkbox
                                        selectedSubjects[subject] = checked
                                        if (!checked) subjectGrades.remove(subject)
                                    }
                                )
                                Text(subject, fontFamily = PlusJakartaSans)
                            }
                        }
                    }
                    Button(
                        onClick = { step = 1 },
                        enabled = validSelection && !isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Continue") }
                }
                1 -> {
                    Text("What grades did you achieve?", fontFamily = DmSerifDisplay, fontSize = 24.sp, color = InkBlack)
                    Text("Set a grade for each selected subject", fontFamily = PlusJakartaSans, color = MutedText)
                    Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        picked.forEach { subject ->
                            var expanded by remember(subject) { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                                OutlinedTextField(
                                    value = subjectGrades[subject].orEmpty(),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(subject) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    gradeOptions.forEach { grade ->
                                        DropdownMenuItem(text = { Text(grade) }, onClick = {
                                            subjectGrades[subject] = grade
                                            expanded = false
                                        })
                                    }
                                } 
                            }
                        }
                    }
                    Button(onClick = { step = 2 }, enabled = allGradesSet && !isLoading, modifier = Modifier.fillMaxWidth()) { Text("Continue") }
                }
                else -> {
                    Text("Your KCSE Profile", fontFamily = DmSerifDisplay, fontSize = 24.sp, color = InkBlack)
                    Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        picked.forEach { subject ->
                            Text("$subject — ${subjectGrades[subject].orEmpty()}", fontFamily = PlusJakartaSans, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                    Button(
                        onClick = {
                            userViewModel.saveSubjectsAndCompleteOnboarding(
                                subjects = picked.associateWith { subjectGrades[it].orEmpty() },
                                onSuccess = onGetStarted
                            )
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save & Start Exploring") }
                    TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) { Text("Skip for now") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    EduGuideTheme {
        OnboardingScreen(onGetStarted = {}, onSkip = {})
    }
}
