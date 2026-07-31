package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun FilterChipRow(
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    selectedTag: String,
    allTags: List<String>,
    onTagSelected: (String) -> Unit,
    selectedLetter: String,
    onLetterSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val englishLetters = listOf("ALL") + ('A'..'Z').map { it.toString() }
    val arabicLetters = listOf("ALL") + listOf(
        "أ", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر", "ز", "س", "ش", "ص", "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ك", "ل", "م", "ن", "هـ", "و", "ي"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // Row 1: Language Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedLanguage == "ALL",
                onClick = { onLanguageSelected("ALL") },
                label = { Text("সব ভাষা") },
                modifier = Modifier.testTag("filter_lang_all"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
            FilterChip(
                selected = selectedLanguage == "ARABIC",
                onClick = { onLanguageSelected("ARABIC") },
                label = { Text("🌙 আরবি") },
                modifier = Modifier.testTag("filter_lang_arabic")
            )
            FilterChip(
                selected = selectedLanguage == "ENGLISH",
                onClick = { onLanguageSelected("ENGLISH") },
                label = { Text("🔤 English") },
                modifier = Modifier.testTag("filter_lang_english")
            )
        }

        // Row 2: Tag Selector Chips (if tags exist)
        if (allTags.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedTag == "ALL",
                    onClick = { onTagSelected("ALL") },
                    label = { Text("সব ট্যাগ") }
                )
                allTags.forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { onTagSelected(if (selectedTag == tag) "ALL" else tag) },
                        label = { Text("🏷️ $tag") }
                    )
                }
            }
        }

        // Row 3: Alphabetical / Harakat Quick Filter Bar
        val lettersToShow = if (selectedLanguage == "ARABIC") arabicLetters else englishLetters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            lettersToShow.forEach { letter ->
                val isSelected = selectedLetter == letter
                FilterChip(
                    selected = isSelected,
                    onClick = { onLetterSelected(if (isSelected) "ALL" else letter) },
                    label = { Text(if (letter == "ALL") "সব অক্ষর" else letter) },
                    modifier = Modifier.testTag("letter_filter_$letter")
                )
            }
        }
    }
}
