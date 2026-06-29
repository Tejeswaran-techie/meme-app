package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MemeIdea
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiState
import com.example.ui.viewmodel.MemeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeeMeeDashboardScreen(
    viewModel: MemeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val memes by viewModel.allMemes.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var activeCategoryFilter by remember { mutableStateOf("All") }
    var conceptInput by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("FUNNY") }

    // Dialog State
    var showAddCustomDialog by remember { mutableStateOf(false) }

    // Custom meme dialog fields
    var customTitle by remember { mutableStateOf("") }
    var customCaption by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf("Instagram Reels") }
    var customMood by remember { mutableStateOf("FUNNY") }

    val categories = listOf("All", "Instagram Reels", "X Posts", "Trend Folders")
    val moods = listOf("FUNNY", "RELATABLE", "SARCASM", "DARK", "ANIME")

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Gold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("M", fontWeight = FontWeight.Black, color = Ink)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "MeeMee Studio",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    Text(
                        text = currentUser.substringBefore("@"),
                        color = Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Log out",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = InkSoft
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddCustomDialog = true },
                containerColor = Gold,
                contentColor = Ink,
                modifier = Modifier
                    .padding(16.dp)
                    .testTag("add_idea_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add custom meme idea")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundLight)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
            ) {
                // SECTION 1: AI Caption Generator
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Paper)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Caption Generator",
                                    tint = GoldDark,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Gemini Caption Generator",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Ink
                                )
                            }

                            Text(
                                text = "Enter a funny scenario or joke concept, choose your vibe tone, and let Gemini cook up three viral captions!",
                                color = Muted,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )

                            // Scenario Input Field
                            OutlinedTextField(
                                value = conceptInput,
                                onValueChange = { conceptInput = it },
                                placeholder = { Text("e.g. When my code builds on the first try but fails instantly at startup") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                                    .testTag("concept_input"),
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold,
                                    unfocusedBorderColor = Line,
                                    focusedContainerColor = Color(0xFFFFFDF9),
                                    unfocusedContainerColor = Color(0xFFFFFDF9)
                                )
                            )

                            // Mood Selector Tabs
                            Column {
                                Text(
                                    text = "VIBE MOOD",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Muted,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    moods.forEach { mood ->
                                        val isSelected = selectedMood == mood
                                        val color = when (mood) {
                                            "FUNNY" -> Cyan
                                            "RELATABLE" -> Gold
                                            "SARCASM" -> Pink
                                            "DARK" -> Ink
                                            "ANIME" -> Violet
                                            else -> Gold
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (isSelected) color else color.copy(alpha = 0.15f)
                                                )
                                                .clickable { selectedMood = mood }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mood,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (isSelected) {
                                                    if (color == Ink) Color.White else Ink
                                                } else {
                                                    if (color == Ink) Ink else color
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (conceptInput.isBlank()) {
                                        Toast.makeText(context, "Please write a concept idea first!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.generateCaptions(conceptInput, selectedMood)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("generate_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Ink,
                                    contentColor = Gold
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate viral captions with Gemini", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            // Dynamic state output
                            AnimatedContent(targetState = aiState, label = "aiStateAnim") { state ->
                                when (state) {
                                    is AiState.Loading -> {
                                        val loadingMessage = when (selectedMood) {
                                            "SARCASM" -> "Assembling dynamic eye rolls..."
                                            "FUNNY" -> "Tickling our servers' funny bones..."
                                            "DARK" -> "Summoning spooky shadows..."
                                            "ANIME" -> "Powering up anime friendship beams..."
                                            else -> "Consulting the joke files..."
                                        }
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            LinearProgressIndicator(color = Gold, modifier = Modifier.fillMaxWidth())
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = loadingMessage,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = GoldDark
                                            )
                                        }
                                    }

                                    is AiState.Success -> {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.padding(top = 8.dp)
                                        ) {
                                            Text(
                                                text = "GEMINI SUGGESTED:",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black,
                                                color = GoldDark
                                            )
                                            state.captions.forEachIndexed { idx, caption ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(Color(0xFFFFFDF5), RoundedCornerShape(8.dp))
                                                        .border(1.dp, Line, RoundedCornerShape(8.dp))
                                                        .padding(12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = caption,
                                                        modifier = Modifier.weight(1f),
                                                        fontSize = 13.sp,
                                                        lineHeight = 18.sp,
                                                        color = Ink
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        IconButton(
                                                            onClick = {
                                                                clipboardManager.setText(AnnotatedString(caption))
                                                                Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                                            },
                                                            modifier = Modifier.size(28.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.ContentCopy,
                                                                contentDescription = "Copy",
                                                                tint = Muted,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                val defaultCategory = when (idx) {
                                                                    0 -> "Instagram Reels"
                                                                    1 -> "X Posts"
                                                                    else -> "Trend Folders"
                                                                }
                                                                viewModel.addMemeIdea(
                                                                    title = "AI Gen: " + (if (conceptInput.length > 25) conceptInput.take(25) + "..." else conceptInput),
                                                                    caption = caption,
                                                                    category = defaultCategory,
                                                                    mood = selectedMood
                                                                )
                                                                Toast.makeText(context, "Saved to your board!", Toast.LENGTH_SHORT).show()
                                                            },
                                                            modifier = Modifier.size(28.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.CloudUpload,
                                                                contentDescription = "Save to Board",
                                                                tint = GoldDark,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    is AiState.Error -> {
                                        Text(
                                            text = state.message,
                                            color = Color.Red,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(top = 8.dp)
                                        )
                                    }

                                    else -> {}
                                }
                            }
                        }
                    }
                }

                // SECTION 2: Filterable Ideas Board Header
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Offline Ideas Board",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink
                        )

                        // Filters Scrollable Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { cat ->
                                val isSelected = activeCategoryFilter == cat
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { activeCategoryFilter = cat },
                                    label = { Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Gold,
                                        selectedLabelColor = Ink,
                                        containerColor = Paper,
                                        labelColor = Muted
                                    )
                                )
                            }
                        }
                    }
                }

                // Local Saved Meme Ideas List
                val filteredMemes = if (activeCategoryFilter == "All") {
                    memes
                } else {
                    memes.filter { it.category.equals(activeCategoryFilter, ignoreCase = true) }
                }

                if (filteredMemes.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = Paper.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = Muted.copy(alpha = 0.4f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No saved ideas in this category.",
                                    fontSize = 13.sp,
                                    color = Muted,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Tap the FAB in the corner to create a custom draft, or generate ideas with Gemini above!",
                                    fontSize = 11.sp,
                                    color = Muted.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    items(filteredMemes, key = { it.id }) { meme ->
                        MemeIdeaCard(
                            meme = meme,
                            onTogglePosted = { viewModel.toggleMemePosted(meme) },
                            onDelete = { viewModel.deleteMeme(meme) },
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(meme.caption))
                                Toast.makeText(context, "Caption Copied!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            // Custom Dialog for Manual Meme Add
            if (showAddCustomDialog) {
                AlertDialog(
                    onDismissRequest = { showAddCustomDialog = false },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (customTitle.isBlank() || customCaption.isBlank()) {
                                    Toast.makeText(context, "Please fill out all fields!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.addMemeIdea(
                                        title = customTitle,
                                        caption = customCaption,
                                        category = customCategory,
                                        mood = customMood
                                    )
                                    showAddCustomDialog = false
                                    // Reset Fields
                                    customTitle = ""
                                    customCaption = ""
                                    customCategory = "Instagram Reels"
                                    customMood = "FUNNY"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)
                        ) {
                            Text("Save Draft", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddCustomDialog = false }) {
                            Text("Cancel", color = Ink)
                        }
                    },
                    title = {
                        Text("Add Manual Meme Draft", fontWeight = FontWeight.Black, fontSize = 16.sp)
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Concept Title
                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = { customTitle = it },
                                label = { Text("Title Concept") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )

                            // Meme Caption text
                            OutlinedTextField(
                                value = customCaption,
                                onValueChange = { customCaption = it },
                                label = { Text("Meme Text / Caption") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                shape = RoundedCornerShape(8.dp)
                            )

                            // Category Option Selector
                            Text("Post To Channel:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Muted)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Instagram Reels", "X Posts", "Trend Folders").forEach { cat ->
                                    val isSel = customCategory == cat
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSel) Gold else SoftIvory)
                                            .clickable { customCategory = cat }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cat.substringBefore(" "),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Ink
                                        )
                                    }
                                }
                            }

                            // Mood Selector
                            Text("Mood Style:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Muted)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("FUNNY", "RELATABLE", "SARCASM", "DARK", "ANIME").forEach { mood ->
                                    val isSel = customMood == mood
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (isSel) Cyan else SoftIvory)
                                            .clickable { customMood = mood }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = mood.take(3),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Ink
                                        )
                                    }
                                }
                            }
                        }
                    },
                    containerColor = Paper
                )
            }
        }
    }
}

@Composable
fun MemeIdeaCard(
    meme: MemeIdea,
    onTogglePosted: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit
) {
    val categoryColor = when (meme.category.lowercase()) {
        "instagram reels" -> Gold
        "x posts" -> Cyan
        "trend folders" -> Pink
        else -> Gold
    }

    val moodColor = when (meme.mood.uppercase()) {
        "FUNNY" -> Cyan
        "RELATABLE" -> Gold
        "SARCASM" -> Pink
        "DARK" -> InkSoft
        "ANIME" -> Violet
        else -> Gold
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(8.dp))
            .border(
                width = 1.dp,
                color = Line.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp)
            ),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Paper)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Card Header: Title & Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Category Indicator Bar
                    Box(
                        modifier = Modifier
                            .size(width = 4.dp, height = 18.dp)
                            .background(categoryColor, RoundedCornerShape(2.dp))
                    )
                    Text(
                        text = meme.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete idea",
                        tint = Pink.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Meme Caption Text block
            Text(
                text = meme.caption,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = InkSoft,
                modifier = Modifier.fillMaxWidth()
            )

            // Badges & Tag Indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(categoryColor.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = meme.category,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = if (categoryColor == InkSoft) Color.White else categoryColor
                    )
                }

                // Mood Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(moodColor.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = meme.mood,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = if (moodColor == InkSoft) InkSoft else moodColor
                    )
                }

                // Posted indicator badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (meme.isPosted) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        )
                        .clickable { onTogglePosted() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (meme.isPosted) Color(0xFF4CAF50) else Color(0xFFF44336)
                                )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (meme.isPosted) "Posted" else "Draft",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (meme.isPosted) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                    }
                }
            }

            HorizontalDivider(color = Line.copy(alpha = 0.3f), thickness = 1.dp)

            // Simulated Creator Metrics & Copy Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Metric Counters
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            tint = Muted,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatEngagement(meme.viewsCount) + " views",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Muted
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ThumbUp,
                            contentDescription = null,
                            tint = Muted,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatEngagement(meme.likesCount) + " likes",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Muted
                        )
                    }
                }

                // Copy Action Button
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy meme text",
                        tint = GoldDark,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

fun formatEngagement(count: Int): String {
    return if (count >= 1000) {
        val thousands = count / 1000f
        String.format("%.1fK", thousands).replace(".0", "")
    } else {
        count.toString()
    }
}
