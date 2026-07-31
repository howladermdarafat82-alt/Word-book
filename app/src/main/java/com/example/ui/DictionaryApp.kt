package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.VocabularyEntity
import com.example.ui.components.AddWordBottomSheet
import com.example.ui.components.FilterChipRow
import com.example.ui.components.FlashcardQuizView
import com.example.ui.components.ProfileDialog
import com.example.ui.components.StatisticsView
import com.example.ui.components.WordCard
import com.example.ui.theme.LisanTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryApp(
    viewModel: VocabularyViewModel = viewModel()
) {
    val darkThemeOverride by viewModel.darkThemeOverride.collectAsState()
    val isDarkTheme = darkThemeOverride ?: androidx.compose.foundation.isSystemInDarkTheme()

    LisanTheme(darkTheme = isDarkTheme) {
        val vocabularyList by viewModel.vocabularyList.collectAsState()
        val addedTodayList by viewModel.addedTodayList.collectAsState()
        val dueForReviewList by viewModel.dueForReviewList.collectAsState()
        val allTags by viewModel.allTags.collectAsState()
        val profiles by viewModel.profiles.collectAsState()
        val activeProfileId by viewModel.activeProfileId.collectAsState()

        val searchQuery by viewModel.searchQuery.collectAsState()
        val selectedLanguageFilter by viewModel.selectedLanguageFilter.collectAsState()
        val selectedTagFilter by viewModel.selectedTagFilter.collectAsState()
        val selectedLetterFilter by viewModel.selectedLetterFilter.collectAsState()

        var currentNavTab by remember { mutableIntStateOf(0) } // 0=Dictionary, 1=Added Today, 2=Review & Quiz, 3=Tags, 4=Stats
        var showAddSheet by remember { mutableStateOf(false) }
        var showProfileDialog by remember { mutableStateOf(false) }

        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val scope = rememberCoroutineScope()

        val activeProfile = profiles.find { it.id == activeProfileId }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "শব্দকোষ Lisan",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.clickable { showProfileDialog = true }
                                ) {
                                    Text(
                                        text = "${activeProfile?.icon ?: "📚"} ${activeProfile?.name ?: ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleTheme() },
                            modifier = Modifier.testTag("app_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "থিম পরিবর্তন"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentNavTab == 0,
                        onClick = { currentNavTab = 0 },
                        icon = { Icon(Icons.Default.Book, contentDescription = "অভিধান") },
                        label = { Text("অভিধান") },
                        modifier = Modifier.testTag("nav_dictionary")
                    )
                    NavigationBarItem(
                        selected = currentNavTab == 1,
                        onClick = { currentNavTab = 1 },
                        icon = { Icon(Icons.Default.Today, contentDescription = "আজ যোগ") },
                        label = { Text("আজ যোগ (${addedTodayList.size})") },
                        modifier = Modifier.testTag("nav_today")
                    )
                    NavigationBarItem(
                        selected = currentNavTab == 2,
                        onClick = { currentNavTab = 2 },
                        icon = { Icon(Icons.Default.Psychology, contentDescription = "রিভিশন") },
                        label = { Text("রিভিশন (${dueForReviewList.size})") },
                        modifier = Modifier.testTag("nav_review")
                    )
                    NavigationBarItem(
                        selected = currentNavTab == 3,
                        onClick = { currentNavTab = 3 },
                        icon = { Icon(Icons.Default.Bookmark, contentDescription = "ট্যাগ") },
                        label = { Text("ট্যাগ") },
                        modifier = Modifier.testTag("nav_tags")
                    )
                    NavigationBarItem(
                        selected = currentNavTab == 4,
                        onClick = { currentNavTab = 4 },
                        icon = { Icon(Icons.Default.QueryStats, contentDescription = "পরিসংখ্যান") },
                        label = { Text("পরিসংখ্যান") },
                        modifier = Modifier.testTag("nav_stats")
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_word_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "নতুন শব্দ যোগ")
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (currentNavTab) {
                    0 -> DictionaryListView(
                        vocabularyList = vocabularyList,
                        searchQuery = searchQuery,
                        onQueryChange = { viewModel.searchQuery.value = it },
                        selectedLanguage = selectedLanguageFilter,
                        onLanguageSelected = { viewModel.selectedLanguageFilter.value = it },
                        selectedTag = selectedTagFilter,
                        allTags = allTags,
                        onTagSelected = { viewModel.selectedTagFilter.value = it },
                        selectedLetter = selectedLetterFilter,
                        onLetterSelected = { viewModel.selectedLetterFilter.value = it },
                        onSpeak = { word, lang -> viewModel.speakWord(word, lang) },
                        onToggleMastered = { item -> viewModel.toggleMastered(item) },
                        onEdit = { item -> /* Future edit modal */ },
                        onDelete = { item -> viewModel.deleteVocabulary(item) }
                    )

                    1 -> AddedTodayListView(
                        addedTodayList = addedTodayList,
                        onSpeak = { word, lang -> viewModel.speakWord(word, lang) },
                        onToggleMastered = { item -> viewModel.toggleMastered(item) },
                        onDelete = { item -> viewModel.deleteVocabulary(item) }
                    )

                    2 -> FlashcardQuizView(
                        dueWords = dueForReviewList,
                        allWords = vocabularyList,
                        onRateWord = { item, rating -> viewModel.processReviewRating(item, rating) },
                        onSpeak = { word, lang -> viewModel.speakWord(word, lang) }
                    )

                    3 -> GroupedTagsView(
                        vocabularyList = vocabularyList,
                        allTags = allTags,
                        onSelectTag = { tag ->
                            viewModel.selectedTagFilter.value = tag
                            currentNavTab = 0
                        }
                    )

                    4 -> StatisticsView(
                        viewModel = viewModel,
                        words = vocabularyList,
                        profiles = profiles,
                        activeProfileId = activeProfileId,
                        onOpenProfileDialog = { showProfileDialog = true }
                    )
                }
            }
        }

        // Add Word Sheet
        if (showAddSheet) {
            AddWordBottomSheet(
                viewModel = viewModel,
                sheetState = sheetState,
                onDismiss = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            showAddSheet = false
                        }
                    }
                }
            )
        }

        // Profile Manager Dialog
        if (showProfileDialog) {
            ProfileDialog(
                profiles = profiles,
                activeProfileId = activeProfileId,
                onSelectProfile = { id -> viewModel.switchProfile(id) },
                onCreateProfile = { name, icon -> viewModel.createProfile(name, icon) },
                onDismiss = { showProfileDialog = false }
            )
        }
    }
}

@Composable
fun DictionaryListView(
    vocabularyList: List<VocabularyEntity>,
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    selectedTag: String,
    allTags: List<String>,
    onTagSelected: (String) -> Unit,
    selectedLetter: String,
    onLetterSelected: (String) -> Unit,
    onSpeak: (String, String) -> Unit,
    onToggleMastered: (VocabularyEntity) -> Unit,
    onEdit: (VocabularyEntity) -> Unit,
    onDelete: (VocabularyEntity) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Search Input Box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            placeholder = { Text("শব্দ, বাংলা অর্থ বা ট্যাগ সার্চ করুন...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "খুঁজুন") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "মুছুন")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("main_search_bar"),
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        // Filter Bar (Language, Tags, Letter Index)
        FilterChipRow(
            selectedLanguage = selectedLanguage,
            onLanguageSelected = onLanguageSelected,
            selectedTag = selectedTag,
            allTags = allTags,
            onTagSelected = onTagSelected,
            selectedLetter = selectedLetter,
            onLetterSelected = onLetterSelected
        )

        Spacer(modifier = Modifier.height(4.dp))

        if (vocabularyList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📖", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "কোনো শব্দ পাওয়া যায়নি",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "নিচের (+) বাটনে ক্লিক করে নতুন আরবি বা ইংরেজি শব্দ যুক্ত করুন!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(vocabularyList, key = { it.id }) { item ->
                    WordCard(
                        item = item,
                        onSpeak = onSpeak,
                        onToggleMastered = onToggleMastered,
                        onEdit = onEdit,
                        onDelete = onDelete
                    )
                }
            }
        }
    }
}

@Composable
fun AddedTodayListView(
    addedTodayList: List<VocabularyEntity>,
    onSpeak: (String, String) -> Unit,
    onToggleMastered: (VocabularyEntity) -> Unit,
    onDelete: (VocabularyEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "☀️ আজ যোগ করা শব্দসমূহ (${addedTodayList.size} টি)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "বই পড়ার পর আজ যেসব নতুন শব্দ সংগৃহীত হয়েছে তা এখানে আলাদা করে দেওয়া হলো, যাতে দিনের পড়া চোখ বুলিয়ে নেওয়া সহজ হয়।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (addedTodayList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "আজ এখনও কোনো নতুন শব্দ যোগ করা হয়নি।",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(addedTodayList, key = { it.id }) { item ->
                    WordCard(
                        item = item,
                        onSpeak = onSpeak,
                        onToggleMastered = onToggleMastered,
                        onEdit = {},
                        onDelete = onDelete
                    )
                }
            }
        }
    }
}

@Composable
fun GroupedTagsView(
    vocabularyList: List<VocabularyEntity>,
    allTags: List<String>,
    onSelectTag: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "📚 বই ও অধ্যায় অনুযায়ী ট্যাগসমূহ",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "ক্যাটাগরিতে ক্লিক করে ওই বইয়ের নির্দিষ্ট শব্দভাণ্ডার ফিল্টার করুন:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (allTags.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "কোনো ট্যাগ পাওয়া যায়নি।")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(allTags) { tag ->
                    val tagCount = vocabularyList.count { it.tag == tag }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTag(tag) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "🏷️ $tag",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "সংগৃহীত শব্দ: $tagCount টি",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            Text(
                                text = "দেখুন ➔",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
