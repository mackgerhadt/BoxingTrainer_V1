package com.boxingtrainer.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boxingtrainer.app.timer.Phase
import com.boxingtrainer.app.timer.TimerState
import com.boxingtrainer.app.timer.TimerViewModel

@Composable
fun TimerScreen(vm: TimerViewModel) {
    val s by vm.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (s.phase == Phase.IDLE) SetupPanel(s, vm) else RunningPanel(s, vm)
    }
}

@Composable
private fun SetupPanel(s: TimerState, vm: TimerViewModel) {
    Text(
        "Round timer",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(12.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TimerViewModel.presets.forEach { p ->
            AssistChip(onClick = { vm.applyPreset(p) }, label = { Text(p.name) })
        }
    }
    Spacer(Modifier.height(12.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Stepper(
                "Rounds", "${s.rounds}",
                onMinus = { vm.setRounds(s.rounds - 1) },
                onPlus = { vm.setRounds(s.rounds + 1) }
            )
            Stepper(
                "Round length", formatTime(s.roundSec),
                onMinus = { vm.setRoundSec(s.roundSec - 15) },
                onPlus = { vm.setRoundSec(s.roundSec + 15) }
            )
            Stepper(
                "Rest", formatTime(s.restSec),
                onMinus = { vm.setRestSec(s.restSec - 15) },
                onPlus = { vm.setRestSec(s.restSec + 15) }
            )
        }
    }

    val totalSec = TimerViewModel.READY_SECONDS + s.rounds * s.roundSec + (s.rounds - 1) * s.restSec
    Spacer(Modifier.height(12.dp))
    Text(
        "Total workout: ${formatTime(totalSec)}  (includes a ${TimerViewModel.READY_SECONDS}s get-ready countdown)",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(20.dp))
    Button(
        onClick = { vm.start() },
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Text("START", fontSize = 22.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun RunningPanel(s: TimerState, vm: TimerViewModel) {
    val color: Color = when (s.phase) {
        Phase.ROUND -> RoundRed
        Phase.REST -> RestGreen
        Phase.GET_READY -> ReadyAmber
        else -> MaterialTheme.colorScheme.onBackground
    }
    val label = when (s.phase) {
        Phase.ROUND -> "FIGHT!"
        Phase.REST -> "REST"
        Phase.GET_READY -> "GET READY"
        Phase.DONE -> "WORKOUT COMPLETE"
        else -> ""
    }

    Spacer(Modifier.height(16.dp))
    Text(label, color = color, fontSize = 30.sp, fontWeight = FontWeight.Black)

    if (s.phase != Phase.DONE) {
        Text(
            "Round ${s.currentRound} / ${s.rounds}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Text(
            formatTime(s.remaining),
            color = color,
            fontSize = 104.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        val progress = if (s.total > 0) 1f - s.remaining.toFloat() / s.total else 0f
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    } else {
        Spacer(Modifier.height(16.dp))
        Text(
            "${s.rounds} rounds done. Great work!",
            style = MaterialTheme.typography.titleMedium
        )
    }

    s.combo?.let { combo ->
        Spacer(Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    if (s.phase == Phase.ROUND) "THIS ROUND'S COMBO" else "NEXT ROUND'S COMBO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    combo.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    combo.steps.joinToString("  →  ") { it.substringAfter(". ") },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    Spacer(Modifier.height(28.dp))
    if (s.phase == Phase.DONE) {
        Button(
            onClick = { vm.reset() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) { Text("DONE", fontWeight = FontWeight.Bold) }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { vm.toggle() },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black)
            ) { Text(if (s.running) "PAUSE" else "RESUME", fontWeight = FontWeight.Bold) }
            OutlinedButton(
                onClick = { vm.skip() },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) { Text("SKIP") }
            OutlinedButton(
                onClick = { vm.reset() },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) { Text("STOP") }
        }
    }
}
