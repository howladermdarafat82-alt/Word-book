package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfileEntity
import com.example.data.VocabularyEntity
import com.example.ui.VocabularyViewModel

@Composable
fun StatisticsView(
    viewModel: VocabularyViewModel,
    words: List<VocabularyEntity>,
    profiles: List<UserProfileEntity>,
    activeProfileId: Long,
    onOpenProfileDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showClearConfirm by remember { mutableStateOf(false) }

    val totalWords = words.size
    val masteredWords = words.count { it.isMastered }
    val masteredPercent = if (totalWords > 0) (masteredWords.toFloat() / totalWords * 100).toInt() else 0

    val arabicCount = words.count { it.language.equals("ARABIC", ignoreCase = true) }
    val englishCount = words.count { it.language.equals("ENGLISH", ignoreCase = true) }

    val currentProfile = profiles.find { it.id == activeProfileId }

    // JSON File Import Launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val jsonStr = inputStream?.bufferedReader()?.use { reader -> reader.readText() }
                if (jsonStr != null) {
                    viewModel.importFromJson(jsonStr, context)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "ফাইল পড়তে ব্যর্থ: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showClearConfirm) {
        ConfirmDialog(
            title = "সব শব্দ মুছে ফেলবেন?",
            message = "সতর্কতা: বর্তমান প্রোফাইলের (${currentProfile?.name ?: ""}) সব শব্দ স্থায়ীভাবে মুছে যাবে! আপনি কি নিশ্চিত?",
            confirmText = "হ্যাঁ, সব মুছুন",
            onConfirm = {
                showClearConfirm = false
                viewModel.clearAllVocabulary()
            },
            onDismiss = { showClearConfirm = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Card Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = currentProfile?.icon ?: "📚", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = currentProfile?.name ?: "আমার শব্দকোষ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "বর্তমান সক্রিয় শব্দভাণ্ডার প্রোফাইল",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }

                Button(
                    onClick = onOpenProfileDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("switch_profile_button")
                ) {
                    Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "প্রোফাইল")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("সুইচ করুন")
                }
            }
        }

        // Progress Overview Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "📊 শেখার অগ্রগতি পরিসংখ্যান",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatBox("মোট শব্দ", "$totalWords টি")
                    StatBox("মুখস্ত শব্দ", "$masteredWords টি")
                    StatBox("মুখস্ত হার", "$masteredPercent%")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "সামগ্রিক মুখস্ত করার প্রোগ্রেস:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { if (totalWords > 0) masteredWords.toFloat() / totalWords else 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Language Distribution Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "🌐 ভাষা ভিত্তিক বিন্যাস",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f).padding(end = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🌙 আরবি শব্দ", style = MaterialTheme.typography.labelMedium)
                            Text("$arabicCount টি", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.weight(1f).padding(start = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🔤 English Words", style = MaterialTheme.typography.labelMedium)
                            Text("$englishCount টি", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Backup, Export & Share Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "💾 ব্যাকআপ ও শেয়ারিং (Backup & Export)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "আপনার মূল্যবান শব্দভাণ্ডার কখনোই হারাবে না। আপনি JSON ফাইল ব্যাকআপ করে যেকোনো সময় রিস্টোর করতে পারবেন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            val jsonStr = viewModel.exportToJsonString()
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Lisan Backup JSON", jsonStr)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "সব শব্দ JSON ক্লিপবোর্ডে কপি করা হয়েছে!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp)
                            .testTag("export_copy_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "কপি করুন")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("JSON কপি")
                    }

                    OutlinedButton(
                        onClick = { filePickerLauncher.launch("application/json") },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp)
                            .testTag("import_file_button")
                    ) {
                        Icon(imageVector = Icons.Default.Upload, contentDescription = "ইমপোর্ট")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("রিস্টোর")
                    }
                }
            }
        }

        // Dark Theme & Reset Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { viewModel.toggleTheme() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.testTag("theme_toggle_button")
            ) {
                Icon(imageVector = Icons.Default.LightMode, contentDescription = "থিম")
                Spacer(modifier = Modifier.width(6.dp))
                Text("ডার্ক/লাইট থিম টগল", color = MaterialTheme.colorScheme.onSecondaryContainer)
            }

            OutlinedButton(
                onClick = { showClearConfirm = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("clear_all_button")
            ) {
                Text("সব শব্দ রিসেট")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun StatBox(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}
