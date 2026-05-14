package com.example.grama_suvidhaportal.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.grama_suvidhaportal.preferences.LanguagePreferences
import com.example.grama_suvidhaportal.util.rememberIsOffline
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Screen 1: Language selection entry point
@Composable
fun LanguageSelectionScreen(
    onEnglish: (String) -> Unit,
    onKannada: (String) -> Unit
) {
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0xFFE8F5E9))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(42.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(42.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Grama-Suvidha",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(90.dp)
                        .clickable { onEnglish(LanguagePreferences.LANG_EN) }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("English", style = MaterialTheme.typography.titleMedium)
                    }
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(90.dp)
                        .clickable { onKannada(LanguagePreferences.LANG_KN) }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("ಕನ್ನಡ", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Empowering Villages through Transparency / ಪಾರದರ್ಶಕತೆಯ ಮೂಲಕ ಹಳ್ಳಿಗಳ ಸಬಲೀಕರಣ",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    val canLogin = name.trim().length >= 2 && phone.trim().length >= 10

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(Color(0xFFF1F8E9), Color.White)))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Create your profile", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Name") }
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Phone") }
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onLogin(name.trim(), phone.trim()) },
                    enabled = canLogin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Login")
                }
            }
        }
    }
}

// Screen 2: Dashboard / Digital Notice Board
@Composable
fun DashboardScreen(
    viewModel: ProjectListViewModel,
    onProjectClick: (String) -> Unit
) {
    val projects by viewModel.uiState.collectAsState()
    val lang by viewModel.language.collectAsState()
    val isOffline = rememberIsOffline()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(isOffline) {
        if (isOffline) {
            snackbarHostState.showSnackbar("Viewing Offline Mode. Data last synced from mock.")
        }
    }

    var search by remember { mutableStateOf("") }
    val chips = listOf("All", "Roads", "Water", "Buildings", "Completed")
    var selectedChip by remember { mutableStateOf("All") }

    val filtered = projects
        .filter { it.titleBilingual.contains(search, ignoreCase = true) }
        .filter {
            when (selectedChip) {
                "All" -> true
                "Completed" -> it.statusTag.equals("Completed", ignoreCase = true)
                else -> it.category.equals(selectedChip, ignoreCase = true)
            }
        }

    val progressColor = if (isOffline) Color(0xFF607D8B) else MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.weight(1f),
                label = { Text(if (lang == LanguagePreferences.LANG_KN) "ಹುಡುಕಿ" else "Search") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = { }) {
                Icon(Icons.Default.Person, contentDescription = "Profile")
            }
            Spacer(modifier = Modifier.width(8.dp))
            AssistChip(
                onClick = {
                    val next = if (lang == LanguagePreferences.LANG_EN) LanguagePreferences.LANG_KN else LanguagePreferences.LANG_EN
                    viewModel.setLanguage(next)
                },
                label = { Text(if (lang == LanguagePreferences.LANG_KN) "KN" else "EN") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(chips) { chip ->
                FilterChip(
                    selected = selectedChip == chip,
                    onClick = { selectedChip = chip },
                    label = { Text(chip) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SnackbarHost(hostState = snackbarHostState)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered) { project ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onProjectClick(project.id) }
                ) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        AsyncImage(
                            model = project.thumbnailImage,
                            contentDescription = null,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.titleBilingual,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                AssistChip(
                                    onClick = {},
                                    label = { Text(project.statusTag) }
                                )
                                Text(
                                    text = project.category,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = project.progressPercent / 100f,
                                color = progressColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Budget: ₹${project.budget} | Deadline: ${project.deadline}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

// Screen 3: Detail view with "deep transparency"
@Composable
fun ProjectDetailScreen(
    viewModel: ProjectDetailViewModel,
    onBack: () -> Unit,
    onOpenFeedback: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOffline = rememberIsOffline()
    val progressColor = if (isOffline) Color(0xFF607D8B) else MaterialTheme.colorScheme.primary

    if (uiState == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val state = uiState!!
    val lang = state.language

    val lastUpdatedText = if (state.project.lastUpdatedEpochMs > 0) {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val date = sdf.format(Date(state.project.lastUpdatedEpochMs))
        if (lang == LanguagePreferences.LANG_KN) "ಕೊನೆಯ ನವೀಕರಣ: $date" else "Last updated: $date"
    } else {
        if (lang == LanguagePreferences.LANG_KN) "ಕೊನೆಯ ನವೀಕರಣ: ಲಭ್ಯವಿಲ್ಲ" else "Last updated: N/A"
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = if (lang == LanguagePreferences.LANG_KN) "ಯೋಜನೆ ವಿವರಗಳು" else "Project Details",
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${state.project.nameEn} / ${state.project.nameKn}",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(10.dp))

        AsyncImage(
            model = state.project.beforeImage ?: state.project.thumbnailImage,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(90.dp)) {
                CircularProgressIndicator(
                    progress = state.project.progressPercent / 100f,
                    color = progressColor,
                    modifier = Modifier.fillMaxSize()
                )
                Text("${state.project.progressPercent}%")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang == LanguagePreferences.LANG_KN) "${state.project.progressPercent}% ಪೂರ್ಣ" else "${state.project.progressPercent}% Complete",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(lastUpdatedText, style = MaterialTheme.typography.bodySmall)
                val lastMsg = state.updates.lastOrNull()?.message
                if (!lastMsg.isNullOrBlank()) {
                    Text(
                        text = if (lang == LanguagePreferences.LANG_KN) "ನವೀಕರಣ: $lastMsg" else "Update: $lastMsg",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (lang == LanguagePreferences.LANG_KN) "ಹಣಕಾಸು ವಿವರಗಳು" else "Financial Details",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(if (lang == LanguagePreferences.LANG_KN) "ಒಟ್ಟು ಬಜೆಟ್" else "Total Budget", style = MaterialTheme.typography.bodySmall)
                    Text("₹${state.project.budget}", style = MaterialTheme.typography.titleSmall)
                }
            }
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(if (lang == LanguagePreferences.LANG_KN) "ಹಂಚಿಕೆ" else "Allocated", style = MaterialTheme.typography.bodySmall)
                    Text("₹${state.project.allocated}", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(if (lang == LanguagePreferences.LANG_KN) "ಕಾಂಟ್ರಾಕ್ಟರ್" else "Contractor", style = MaterialTheme.typography.bodySmall)
                Text(state.project.contractor ?: "-", style = MaterialTheme.typography.titleSmall)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (lang == LanguagePreferences.LANG_KN) "ಟೈಮ್ಲೈನ್" else "Timeline",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        val timeline = listOf(
            TimelineStep("Approved", true),
            TimelineStep("Materials Arrived", true),
            TimelineStep("Construction Phase", true),
            TimelineStep("Target Completion", state.project.progressPercent >= 100)
        )
        timeline.forEach { step ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                val color = if (step.done) Color(0xFF2E7D32) else Color(0xFF9E9E9E)
                Icon(
                    imageVector = if (step.done) Icons.Default.Settings else Icons.Default.Warning,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(step.title)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Button(onClick = onOpenFeedback, modifier = Modifier.fillMaxWidth()) {
            Text(if (lang == LanguagePreferences.LANG_KN) "ಪ್ರತಿಕ್ರಿಯೆ / ಸಮಸ್ಯೆ ವರದಿ" else "Citizen Feedback / Report")
        }
    }
}

data class TimelineStep(val title: String, val done: Boolean)

// Screen 4: Citizen feedback & report
@Composable
fun FeedbackScreen(
    viewModel: ProjectDetailViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    if (uiState == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val lang = uiState!!.language
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var rating by remember { mutableIntStateOf(0) }
    var issueType by remember { mutableStateOf("Poor Material") }
    var issueText by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        photoUri = uri
    }

    val issueOptions = listOf("Poor Material", "No Workers", "Blocked Road")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        SnackbarHost(hostState = snackbarHostState)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (lang == LanguagePreferences.LANG_KN) "ಪ್ರತಿಕ್ರಿಯೆ ಮತ್ತು ವರದಿ" else "Feedback & Report",
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (lang == LanguagePreferences.LANG_KN) "ನಾಗರಿಕ ಪ್ರತಿಕ್ರಿಯೆ" else "Citizen Feedback",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(if (lang == LanguagePreferences.LANG_KN) "ಕೆಲಸದ ಬಗ್ಗೆ ನೀವು ಎಷ್ಟು ತೃಪ್ತರಾಗಿದ್ದೀರಿ?" else "How satisfied are you with the work?")
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..5).forEach { i ->
                val filled = i <= rating
                Text(
                    text = if (filled) "★" else "☆",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.clickable { rating = i }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { showForm = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (lang == LanguagePreferences.LANG_KN) "ವಿಳಂಬ/ಗುಣಮಟ್ಟ ಸಮಸ್ಯೆ ವರದಿ" else "Report Delay/Quality Issue")
        }

        if (showForm) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(if (lang == LanguagePreferences.LANG_KN) "ಸಮಸ್ಯೆ ಆಯ್ಕೆ" else "Select issue", fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(issueOptions) { opt ->
                    FilterChip(
                        selected = issueType == opt,
                        onClick = { issueType = opt },
                        label = { Text(opt) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = issueText,
                onValueChange = { issueText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(if (lang == LanguagePreferences.LANG_KN) "ವಿವರ" else "Details") }
            )
            Spacer(modifier = Modifier.height(10.dp))
            AssistChip(
                onClick = { photoPicker.launch("image/*") },
                leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                label = { Text(if (lang == LanguagePreferences.LANG_KN) "ಲೈವ್ ಫೋಟೋ ಅಪ್‌ಲೋಡ್" else "Upload Live Photo") }
            )
            if (photoUri != null) {
                Text(
                    text = if (lang == LanguagePreferences.LANG_KN) "ಫೋಟೋ ಆಯ್ಕೆ ಮಾಡಲಾಗಿದೆ" else "Photo selected",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    val finalText = buildString {
                        append("[$issueType] ")
                        append(issueText.trim())
                        if (photoUri != null) append(" | photo: ").append(photoUri.toString())
                    }.trim()
                    viewModel.submitIssue(rating.coerceAtLeast(1), finalText)
                    showForm = false
                    issueText = ""
                    photoUri = null
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (lang == LanguagePreferences.LANG_KN) "ಪ್ರತಿಕ್ರಿಯೆ ಸಲ್ಲಿಸಲಾಗಿದೆ" else "Feedback submitted"
                        )
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (lang == LanguagePreferences.LANG_KN) "ಸಲ್ಲಿಸಿ" else "Submit")
            }
        }
    }
}

