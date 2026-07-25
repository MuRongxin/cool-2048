package com.cool2048.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun AchievementBanner(state: GameUiState, vm: GameViewModel, modifier: Modifier = Modifier) {
    val achievement = state.newAchievement
    LaunchedEffect(achievement?.id) {
        if (achievement != null) {
            delay(2500)
            vm.consumeAchievement()
        }
    }
    AnimatedVisibility(
        visible = achievement != null,
        enter = slideInVertically { -it },
        exit = slideOutVertically { -it },
        modifier = modifier
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                Text("🏆 ${achievement?.title ?: ""}", fontWeight = FontWeight.Bold)
                Text(achievement?.desc ?: "", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
