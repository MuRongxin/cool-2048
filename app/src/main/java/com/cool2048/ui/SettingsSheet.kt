package com.cool2048.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.cool2048.theme.Themes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(state: GameUiState, vm: GameViewModel, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 32.dp)) {
            Text("主题", style = MaterialTheme.typography.titleMedium)
            Themes.all.forEach { theme ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { vm.setTheme(theme.id) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = state.themeId == theme.id, onClick = { vm.setTheme(theme.id) })
                    Box(
                        Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(theme.particleColors.first())
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(theme.displayName)
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            Text("棋盘尺寸", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row {
                listOf(4, 5, 6).forEach { size ->
                    FilterChip(
                        selected = state.gridSize == size,
                        onClick = { vm.newGame(gridSize = size) },
                        label = { Text("${size}×${size}") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            Text("游戏模式", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row {
                GameMode.entries.take(2).forEach { m ->
                    FilterChip(
                        selected = state.mode == m,
                        onClick = { vm.newGame(mode = m) },
                        label = { Text(m.displayName) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row {
                GameMode.entries.drop(2).forEach { m ->
                    FilterChip(
                        selected = state.mode == m,
                        onClick = { vm.newGame(mode = m) },
                        label = { Text(m.displayName) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            if (state.mode == GameMode.AI_DEMO) {
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                Text("AI 速度", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row {
                    listOf(600L to "慢", 350L to "中", 150L to "快").forEach { (ms, label) ->
                        FilterChip(
                            selected = state.aiDelayMs == ms,
                            onClick = { vm.setAiDelay(ms) },
                            label = { Text(label) },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("音效")
                Spacer(Modifier.weight(1f))
                Switch(checked = state.soundOn, onCheckedChange = vm::setSoundOn)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("震动")
                Spacer(Modifier.weight(1f))
                Switch(checked = state.hapticsOn, onCheckedChange = vm::setHapticsOn)
            }
        }
    }
}
