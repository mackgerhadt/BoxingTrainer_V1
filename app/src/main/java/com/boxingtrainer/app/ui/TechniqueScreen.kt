package com.boxingtrainer.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boxingtrainer.app.data.Technique

@Composable
fun TechniqueScreen(technique: Technique, onBack: () -> Unit) {
    var targetReps by remember { mutableIntStateOf(technique.reps) }
    var targetSets by remember { mutableIntStateOf(technique.sets) }
    var rep by remember { mutableIntStateOf(0) }
    var set by remember { mutableIntStateOf(1) }
    var finished by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    fun resetCounter() {
        rep = 0
        set = 1
        finished = false
    }

    fun tap() {
        if (finished) return
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        rep += 1
        if (rep >= targetReps) {
            if (set >= targetSets) {
                finished = true
            } else {
                set += 1
                rep = 0
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        technique.category.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        technique.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            Text(
                technique.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---------- Animated bag demo ----------
        item {
            val demo = remember(technique.id) { Demos.forTechnique(technique) }
            BagDemo(demo)
        }

        // ---------- Rep counter ----------
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Rep counter",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Stepper(
                        label = "Reps per set",
                        value = "$targetReps",
                        onMinus = { if (targetReps > 1) { targetReps -= 1; resetCounter() } },
                        onPlus = { if (targetReps < 200) { targetReps += 1; resetCounter() } }
                    )
                    Stepper(
                        label = "Sets",
                        value = "$targetSets",
                        onMinus = { if (targetSets > 1) { targetSets -= 1; resetCounter() } },
                        onPlus = { if (targetSets < 20) { targetSets += 1; resetCounter() } }
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .size(190.dp)
                            .clip(CircleShape)
                            .background(
                                if (finished) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.primary
                            )
                            .clickable { tap() },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (finished) {
                                Text(
                                    "DONE!",
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.background
                                )
                                Text(
                                    "$targetSets × $targetReps",
                                    color = MaterialTheme.colorScheme.background
                                )
                            } else {
                                Text(
                                    "$rep",
                                    fontSize = 64.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text(
                                    "of $targetReps · TAP",
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (finished) "All sets complete. Great work!"
                        else "Set $set of $targetSets",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Tap the circle after each punch you throw.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            if (rep > 0) rep -= 1 else if (finished) { finished = false; rep = targetReps - 1 }
                        }) { Text("Undo rep") }
                        Button(onClick = { resetCounter() }) { Text("Reset") }
                    }
                }
            }
        }

        // ---------- How to ----------
        item {
            Text(
                "How to do it",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        itemsIndexed(technique.steps) { i, step ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) { Text("${i + 1}", fontWeight = FontWeight.Bold) }
                Spacer(Modifier.size(12.dp))
                Text(step, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                "Coach's tips",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(technique.tips) { tip ->
            Text(
                "•  $tip",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
