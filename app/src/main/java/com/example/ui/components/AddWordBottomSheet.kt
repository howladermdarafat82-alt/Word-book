package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.network.LanguageDetector
import com.example.ui.TranslationUiState
import com.example.ui.VocabularyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWordBottomSheet(
    viewModel: VocabularyViewModel,
    sheetState: SheetState,
    onDismiss: () -> Unit
) {
    var wordInput by remember { mutableStateOf("") }
    var detectedLang by remember { mutableStateOf("ENGLISH") }
    var banglaMeaningInput by remember { mutableStateOf("") }
    var transliterationInput by remember { mutableStateOf("") }
    var rootWordInput by remember { mutableStateOf("") }
    var exampleSentenceInput by remember { mutableStateOf("") }
    var wordTypeInput by remember { mutableStateOf("") }
    var tagInput by remember { mutableStateOf("সাধারণ") }
    var imageUriString by remember { mutableStateOf<String?>(null) }

    val translationState by viewModel.translationState.collectAsState()

    // Photo picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { imageUriString = it.toString() }
    }

    // Auto detect language as user types
    LaunchedEffect(wordInput) {
        if (wordInput.isNotBlank()) {
            detectedLang = LanguageDetector.detectLanguage(wordInput)
        }
    }

    // Populate fields when AI translation completes
    LaunchedEffect(translationState) {
        if (translationState is TranslationUiState.Success) {
            val result = (translationState as TranslationUiState.Success).result
            detectedLang = result.language
            banglaMeaningInput = result.banglaMeaning
            transliterationInput = result.transliteration ?: ""
            rootWordInput = result.rootWord ?: ""
            exampleSentenceInput = result.exampleSentence ?: ""
            wordTypeInput = result.wordType ?: ""
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState())
                .testTag("add_word_bottom_sheet")
        ) {
            Text(
                text = "নতুন শব্দ যোগ করুন",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "শব্দ টাইপ করলেই ভাষা স্বয়ংক্রিয়ভাবে শনাক্ত হবে। AI অনুবাদ দিয়ে দ্রুত অর্থ বের করুন!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Word Input & AI Translate Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = wordInput,
                    onValueChange = { wordInput = it },
                    label = { Text("শব্দ টাইপ করুন (আরবি বা ইংরেজি)") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("word_input_field"),
                    singleLine = true,
                    trailingIcon = {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (detectedLang == "ARABIC") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text(
                                text = if (detectedLang == "ARABIC") "আরবি" else "ENGLISH",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { viewModel.translateWord(wordInput) },
                    enabled = wordInput.isNotBlank() && translationState !is TranslationUiState.Loading,
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("ai_translate_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (translationState is TranslationUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI অনুবাদ",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AI অর্থ")
                    }
                }
            }

            if (translationState is TranslationUiState.Error) {
                val errorMsg = (translationState as TranslationUiState.Error).message
                Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bangla Meaning
            OutlinedTextField(
                value = banglaMeaningInput,
                onValueChange = { banglaMeaningInput = it },
                label = { Text("বাংলা অর্থ (Dictionary Definition)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bangla_meaning_input_field"),
                minLines = 2
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Transliteration & Root Word Row
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = transliterationInput,
                    onValueChange = { transliterationInput = it },
                    label = { Text("বাংলায় উচ্চারণ") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                if (detectedLang == "ARABIC") {
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = rootWordInput,
                        onValueChange = { rootWordInput = it },
                        label = { Text("মূল বর্ণ (Root)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Book / Chapter Tag & Word Type
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = tagInput,
                    onValueChange = { tagInput = it },
                    label = { Text("বই / অধ্যায় ট্যাগ (যেমন: নাহু ৩)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedTextField(
                    value = wordTypeInput,
                    onValueChange = { wordTypeInput = it },
                    label = { Text("শব্দের ধরন") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Example Sentence
            OutlinedTextField(
                value = exampleSentenceInput,
                onValueChange = { exampleSentenceInput = it },
                label = { Text("প্রয়োগিক বাক্য (Example Sentence)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Image Attachment Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = { photoPickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Icon(imageVector = Icons.Default.Image, contentDescription = "ছবি যুক্ত করুন")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (imageUriString == null) "বইয়ের পাতার ছবি জুড়ুন" else "ছবি পরিবর্তন করুন",
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                if (imageUriString != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = imageUriString,
                            contentDescription = "প্রিভিউ",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        IconButton(onClick = { imageUriString = null }) {
                            Text("❌", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Save Button
            Button(
                onClick = {
                    if (wordInput.isNotBlank() && banglaMeaningInput.isNotBlank()) {
                        viewModel.saveVocabulary(
                            word = wordInput,
                            language = detectedLang,
                            banglaMeaning = banglaMeaningInput,
                            transliteration = transliterationInput,
                            rootWord = rootWordInput,
                            exampleSentence = exampleSentenceInput,
                            wordType = wordTypeInput,
                            tag = tagInput,
                            imageUri = imageUriString
                        )
                        onDismiss()
                    }
                },
                enabled = wordInput.isNotBlank() && banglaMeaningInput.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_word_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = "সেভ করুন")
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "শব্দকোষে সেভ করুন", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
