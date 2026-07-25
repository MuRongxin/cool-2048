package com.cool2048.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun GameDialogs(state: GameUiState, vm: GameViewModel) {
    if (state.won && !state.wonDialogSeen && !state.gameOver) {
        AlertDialog(
            onDismissRequest = vm::dismissWonDialog,
            title = { Text("🎉 合成 2048！") },
            text = { Text("当前得分 ${state.score}，继续冲击更高分吧！") },
            confirmButton = {
                TextButton(onClick = vm::dismissWonDialog) { Text("继续游戏") }
            },
            dismissButton = {
                TextButton(onClick = { vm.dismissWonDialog(); vm.newGame() }) { Text("重新开始") }
            }
        )
    }
    if (state.gameOver) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("游戏结束") },
            text = { Text("得分 ${state.score}　最高 ${state.best}") },
            confirmButton = {
                TextButton(onClick = { vm.newGame() }) { Text("再来一局") }
            }
        )
    }
}
