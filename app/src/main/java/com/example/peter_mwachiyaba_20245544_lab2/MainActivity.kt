package com.example.peter_mwachiyaba_20245544_lab2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.util.*

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private val tag = "CampusCompanionLifecycle"
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "onCreate called")
        tts = TextToSpeech(this, this)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF1E88E5), // Vibrant Blue
                    secondary = Color(0xFFD81B60), // Vibrant Pink/Berry
                    tertiary = Color(0xFFFF8F00), // Vibrant Orange
                    primaryContainer = Color(0xFFE3F2FD),
                    secondaryContainer = Color(0xFFFCE4EC),
                ),
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    CampusCompanionApp(::speak)
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
        }
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
        Log.d(tag, "onDestroy called")
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "onResume called")
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "onStop called")
    }
}

data class NavigationItem(val title: String, val icon: ImageVector)
data class Announcement(val id: String = UUID.randomUUID().toString(), var title: String, var desc: String, val icon: ImageVector, val isUserReport: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusCompanionApp(onSpeak: (String) -> Unit) {
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }

    if (!isLoggedIn) {
        LoginScreen(onLoginSuccess = {
            isLoggedIn = true
            onSpeak("Access accepted")
        }, onLoginFailure = {
            onSpeak("Access denied")
        })
        return
    }

    val navItems = listOf(
        NavigationItem("Home", Icons.Default.Home),
        NavigationItem("Timetable", Icons.AutoMirrored.Filled.List),
        NavigationItem("Notices", Icons.Default.Notifications),
    )

    val pagerState = rememberPagerState { navItems.size }
    val coroutineScope = rememberCoroutineScope()
    
    // Shared state for announcements and reports
    val announcements = remember {
        mutableStateListOf(
            Announcement(title = "Lab Submissions due this Friday.", desc = "Please upload all assignments to the portal.", icon = Icons.Default.Warning),
            Announcement(title = "Registration window is now open.", desc = "Ensure you register for next semester courses.", icon = Icons.Default.AccountCircle),
            Announcement(title = "Guest Lecture on AI", desc = "Happening this Saturday at 10 AM in the Main Hall.", icon = Icons.Default.Star),
            Announcement(title = "Library Maintenance", desc = "The library will be closed this Sunday for maintenance.", icon = Icons.Default.Settings),
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Campus Companion", fontWeight = FontWeight.Bold)
                        Text(
                            "Kwame Nkrumah University",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                ),
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                    )
                }
            }
        },
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            verticalAlignment = Alignment.Top,
        ) { page ->
            when (page) {
                0 -> HomeScreen(announcements)
                1 -> TimetableScreen()
                2 -> NoticesScreen(announcements)
            }
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onLoginFailure: () -> Unit) {
    var studentId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(24.dp))
        Text("Student Login", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(32.dp))
        
        OutlinedTextField(
            value = studentId,
            onValueChange = { studentId = it },
            label = { Text("Student ID") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.height(16.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.height(32.dp))
        
        Button(
            onClick = {
                // Simulation: Accept any non-empty password for ID 20245544
                if (studentId == "20245544" && password.isNotEmpty()) {
                    onLoginSuccess()
                } else {
                    onLoginFailure()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Login")
        }
        
        TextButton(onClick = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://portal.knu.ac.zm/"))
            context.startActivity(intent)
        }) {
            Text("Go to Student Portal")
        }
    }
}

@Composable
fun HomeScreen(announcements: MutableList<Announcement>) {
    var complaintText by rememberSaveable { mutableStateOf("") }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
            Color.White,
        ),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = "Welcome Back, Peter!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(8.dp),
                    shape = RoundedCornerShape(24.dp),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Student ID: 20245544", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("University: Kwame Nkrumah University", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("Course: B.Sc. in Computer Science", fontSize = 14.sp)
                        Text("Current Semester: 2", fontSize = 14.sp)
                    }
                }
            }

            item {
                Text("Quick Actions", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickActionItem("Map", Icons.Default.Place, "https://maps.google.com", Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer)
                    QuickActionItem("Library", Icons.Default.Search, "https://www.knu.ac.zm/library", Modifier.weight(1f), MaterialTheme.colorScheme.tertiaryContainer)
                    QuickActionItem("Portal", Icons.Default.Language, "https://portal.knu.ac.zm/", Modifier.weight(1f), MaterialTheme.colorScheme.primaryContainer)
                }
            }

            item {
                Text("Report an Issue", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = complaintText,
                            onValueChange = { complaintText = it },
                            label = { Text("Describe the complaint / report") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Warning, contentDescription = null) },
                            shape = RoundedCornerShape(12.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (complaintText.isNotBlank()) {
                                    announcements.add(0, Announcement(
                                        title = "User Report: ${complaintText.take(20)}...",
                                        desc = complaintText,
                                        icon = Icons.Default.CheckCircle,
                                        isUserReport = true
                                    ))
                                    complaintText = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Submit Report", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            val userReports = announcements.filter { it.isUserReport }
            if (userReports.isNotEmpty()) {
                item {
                    Text("My Recent Reports", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
                
                items(userReports) { report ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(report.desc, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { announcements.remove(report) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionItem(title: String, icon: ImageVector, url: String, modifier: Modifier = Modifier, containerColor: Color = MaterialTheme.colorScheme.surfaceVariant) {
    val context = LocalContext.current
    ElevatedCard(
        onClick = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        },
        modifier = modifier.height(90.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TimetableScreen() {
    data class ScheduleItem(val course: String, val timeLocation: String, val icon: ImageVector)

    val schedule = listOf(
        ScheduleItem("ICT361", "Monday 08:00 AM - Lab 1", Icons.Default.Keyboard),
        ScheduleItem("MAT210", "Wednesday 10:00 AM - Room 4", Icons.Default.Edit),
        ScheduleItem("ENG101", "Thursday 02:00 PM - Hall B", Icons.Default.MenuBook),
        ScheduleItem("PHY102", "Friday 09:00 AM - Lab 3", Icons.Default.Build),
    )

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
            Color.White,
        ),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Your Weekly Schedule",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(schedule) { item ->
                    ListItem(
                        headlineContent = { Text(item.course, fontWeight = FontWeight.Bold) },
                        supportingContent = { Text(item.timeLocation) },
                        leadingContent = {
                            Icon(
                                item.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(4.dp),
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
fun NoticesScreen(announcements: MutableList<Announcement>) {
    var editingAnnouncement by remember { mutableStateOf<Announcement?>(null) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.2f),
            Color.White,
        ),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Campus Announcements",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )
            Spacer(Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(announcements) { announcement ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(6.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(announcement.icon, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(announcement.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1f))
                                IconButton(onClick = { editingAnnouncement = announcement }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(announcement.desc, fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
        
        // Simple Edit Dialog
        editingAnnouncement?.let { announcement ->
            AlertDialog(
                onDismissRequest = { editingAnnouncement = null },
                title = { Text("Edit Announcement") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = announcement.title,
                            onValueChange = { announcement.title = it },
                            label = { Text("Title") }
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = announcement.desc,
                            onValueChange = { announcement.desc = it },
                            label = { Text("Description") }
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { editingAnnouncement = null }) {
                        Text("Save")
                    }
                }
            )
        }
    }
}


