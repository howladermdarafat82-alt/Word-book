package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VocabularyEntity
import com.example.ui.ReviewRating

@Composable
fun FlashcardQuizView(
    dueWords: List<VocabularyEntity>,
    allWords: List<VocabularyEntity>,
    onRateWord: (VocabularyEntity, ReviewRating) -> Unit,
    onSpeak: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Flashcards, 1 = Quiz

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("⚡ রিভিশন ফ্ল্যাশকার্ড (${dueWords.size})", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("tab_flashcards")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("🎯 কুইজ প্র্যাকটিস", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("tab_quiz")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == 0) {
            FlashcardSection(
                dueWords = dueWords,
                onRateWord = onRateWord,
                onSpeak = onSpeak
            )
        } else {
            MultipleChoiceQuizSection(
                allWords = allWords,
                onSpeak = onSpeak
            )
        }
    }
}

@Composable
fun FlashcardSection(
    dueWords: List<VocabularyEntity>,
    onRateWord: (VocabularyEntity, ReviewRating) -> Unit,
    onSpeak: (String, String) -> Unit
) {
    if (dueWords.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "🎉", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "আজকের সব শব্দের রিভিশন সম্পন্ন হয়েছে!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "নতুন শব্দ পড়ার পর প্রতিদিন এই সেকশনে ফিরে এসে রিভিশন দিলে মনে রাখা অনেক সহজ হবে।",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    val safeIndex = currentIndex.coerceIn(0, dueWords.size - 1)
    val currentItem = dueWords[safeIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Progress bar
        Text(
            text = "কার্ড ${safeIndex + 1} / ${dueWords.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (safeIndex + 1).toFloat() / dueWords.size },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Main Flashcard Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clickable { isFlipped = !isFlipped }
                .testTag("flashcard_main"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isFlipped) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = { onSpeak(currentItem.word, currentItem.language) },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "উচ্চারণ",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!isFlipped) {
                        Text(
                            text = currentItem.word,
                            fontSize = if (currentItem.language == "ARABIC") 36.sp else 28.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (!currentItem.transliteration.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "(${currentItem.transliteration})",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "👆 ট্যাপ করে বাংলা অর্থ দেখুন",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        Text(
                            text = currentItem.banglaMeaning,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        if (!currentItem.exampleSentence.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "প্রয়োগ: ${currentItem.exampleSentence}",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Rating Buttons
        AnimatedVisibility(visible = isFlipped) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "আপনার জন্য শব্দটি কতটা সহজ ছিল?",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            onRateWord(currentItem, ReviewRating.HARD)
                            isFlipped = false
                            if (safeIndex < dueWords.size - 1) currentIndex++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp)
                            .testTag("rate_hard")
                    ) {
                        Text("কঠিন (Hard)")
                    }

                    Button(
                        onClick = {
                            onRateWord(currentItem, ReviewRating.MEDIUM)
                            isFlipped = false
                            if (safeIndex < dueWords.size - 1) currentIndex++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF57C00)),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .testTag("rate_medium")
                    ) {
                        Text("মাঝারি")
                    }

                    Button(
                        onClick = {
                            onRateWord(currentItem, ReviewRating.EASY)
                            isFlipped = false
                            if (safeIndex < dueWords.size - 1) currentIndex++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp)
                            .testTag("rate_easy")
                    ) {
                        Text("সহজ (Easy)")
                    }
                }
            }
        }
    }
}

@Composable
fun MultipleChoiceQuizSection(
    allWords: List<VocabularyEntity>,
    onSpeak: (String, String) -> Unit
) {
    if (allWords.size < 4) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "কুইজ শুরু করতে অন্তত ৪টি শব্দ জমা থাকা প্রয়োজন। অনুগ্রহ করে আরও শব্দ যোগ করুন!",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var questionCount by remember { mutableIntStateOf(0) }

    var currentQuestionWord by remember { mutableStateOf(allWords.random()) }
    var options by remember {
        mutableStateOf(
            (listOf(currentQuestionWord.banglaMeaning) + allWords.filter { it.id != currentQuestionWord.id }
                .shuffled().take(3).map { it.banglaMeaning }).shuffled()
        )
    }

    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswered by remember { mutableStateOf(false) }

    fun nextQuestion() {
        selectedOption = null
        isAnswered = false
        currentQuestionWord = allWords.random()
        val distractors = allWords.filter { it.id != currentQuestionWord.id }.shuffled().take(3).map { it.banglaMeaning }
        options = (listOf(currentQuestionWord.banglaMeaning) + distractors).shuffled()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Score Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "স্কোর: $score / $questionCount",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)
            ) {
                Text(
                    text = "🔥 স্ট্রিক: $streak",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Question Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "সঠিক বাংলা অর্থ কোনটি?",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = currentQuestionWord.word,
                        fontSize = if (currentQuestionWord.language == "ARABIC") 32.sp else 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = { onSpeak(currentQuestionWord.word, currentQuestionWord.language) }) {
                        Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "উচ্চারণ")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Options
        options.forEach { option ->
            val isCorrect = option == currentQuestionWord.banglaMeaning
            val isSelected = selectedOption == option

            val buttonColor = when {
                !isAnswered -> MaterialTheme.colorScheme.surface
                isCorrect -> Color(0xFFC8E6C9)
                isSelected -> Color(0xFFFFCDD2)
                else -> MaterialTheme.colorScheme.surface
            }

            OutlinedButton(
                onClick = {
                    if (!isAnswered) {
                        selectedOption = option
                        isAnswered = true
                        questionCount++
                        if (isCorrect) {
                            score++
                            streak++
                        } else {
                            streak = 0
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = buttonColor)
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isAnswered) {
            Button(
                onClick = { nextQuestion() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("quiz_next_button")
            ) {
                Text("পরবর্তী প্রশ্ন  ➔")
            }
        }
    }
}
