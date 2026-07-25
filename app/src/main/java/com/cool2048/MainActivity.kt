package com.cool2048

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import com.cool2048.data.GameRepository
import com.cool2048.ui.GameScreen
import com.cool2048.ui.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = GameRepository(applicationContext)
        val vm: GameViewModel by viewModels { GameViewModel.factory(repo) }
        setContent { MaterialTheme { GameScreen(vm) } }
    }
}
