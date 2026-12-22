package com.flux.files.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flux.files.data.AiHelper
import com.flux.files.data.FileRepo
import com.flux.files.ui.theme.Ink
import com.flux.files.ui.theme.Muted
import com.flux.files.ui.theme.OnPri
import com.flux.files.ui.theme.Pri
import com.flux.files.ui.theme.Surf
import com.flux.files.ui.theme.SurfHigh
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FluxAiSheet(
    title: String,
    prompt: String,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var answer by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(prompt, FileRepo.aiApiKey) {
        loading = true
        error = null
        val res = withContext(Dispatchers.IO) {
            AiHelper.ask(FileRepo.aiApiKey, FileRepo.aiModel, prompt)
        }
        res.onSuccess { answer = it }.onFailure { error = it.message ?: "AI request failed." }
        loading = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Surf,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Pri, modifier = Modifier.size(22.dp))
                FluxText(title, size = 20, weight = FontWeight.ExtraBold)
            }
            when {
                loading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(color = Pri, strokeWidth = 3.dp, modifier = Modifier.size(24.dp))
                        FluxText("Thinking with Flux AI…", size = 14, color = Muted)
                    }
                }
                error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(SurfHigh)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FluxText(error!!, size = 14, color = Ink, maxLines = 6)
                        if (FileRepo.aiApiKey.isBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Pri)
                                    .clickable {
                                        onDismiss()
                                        onOpenSettings()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                FluxText("Add Gemini API key", size = 13, color = OnPri, weight = FontWeight.Bold)
                            }
                        }
                    }
                }
                answer != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState())
                            .clip(RoundedCornerShape(18.dp))
                            .background(SurfHigh)
                            .padding(14.dp),
                    ) {
                        FluxText(answer!!, size = 14, color = Ink, weight = FontWeight.Normal, maxLines = 200)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
