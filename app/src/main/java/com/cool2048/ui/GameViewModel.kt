package com.cool2048.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.cool2048.ai.AutoPlayer
import com.cool2048.core.Direction
import com.cool2048.core.GameEngine
import com.cool2048.core.MoveResult
import com.cool2048.core.TileEvent
import com.cool2048.data.AppSettings
import com.cool2048.data.GameRepository
import com.cool2048.data.SaveCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(private val repo: GameRepository) : ViewModel() {

    private var engine = GameEngine(4)
    private val autoPlayer = AutoPlayer()
    private val _ui = MutableStateFlow(GameUiState())
    val ui: StateFlow<GameUiState> = _ui.asStateFlow()

    private var timerJob: Job? = null
    private var aiJob: Job? = null
    private var unlocked: MutableSet<String> = mutableSetOf()
    private var timedOut = false

    init {
        viewModelScope.launch {
            val settings = repo.loadSettings()
            unlocked = repo.loadAchievements().toMutableSet()
            val mode = GameMode.from(settings.mode)
            _ui.update {
                it.copy(
                    gridSize = settings.gridSize, mode = mode, themeId = settings.themeId,
                    soundOn = settings.soundOn, hapticsOn = settings.hapticsOn
                )
            }
            engine = GameEngine(settings.gridSize)
            val saved = repo.loadSavedGame(mode.name, settings.gridSize)
                ?.let { SaveCodec.decode(it) }
            if (saved != null && saved.first == settings.gridSize) {
                engine.restore(saved.second)
                _ui.update { it.copy(wonDialogSeen = engine.won) }
            } else {
                engine.newGame()
            }
            _ui.update { it.copy(best = repo.loadBest(mode.name, settings.gridSize)) }
            publish(emptyList(), null)
            if (mode == GameMode.TIMED) startTimer()
        }
    }

    fun onSwipe(dir: Direction) {
        val s = _ui.value
        if (s.gameOver || timedOut) return
        if (s.mode == GameMode.AI_DEMO && s.aiPlaying) stopAi() // 接管
        val result = engine.move(dir)
        if (!result.moved) {
            _ui.update { it.copy(invalidMoveCounter = it.invalidMoveCounter + 1) }
            return
        }
        afterMove(result)
    }

    fun undo() {
        if (engine.undo()) {
            publish(emptyList(), null)
            viewModelScope.launch { saveGame() }
        }
    }

    fun newGame(mode: GameMode = _ui.value.mode, gridSize: Int = _ui.value.gridSize) {
        stopAi()
        timerJob?.cancel()
        timedOut = false
        engine = GameEngine(gridSize)
        engine.newGame()
        _ui.update {
            it.copy(
                mode = mode, gridSize = gridSize, won = false, wonDialogSeen = false,
                gameOver = false, timeLeftSec = 180, score = 0
            )
        }
        viewModelScope.launch {
            _ui.update { it.copy(best = repo.loadBest(mode.name, gridSize)) }
            persistSettings()
            saveGame()
        }
        publish(emptyList(), null)
        if (mode == GameMode.TIMED) startTimer()
    }

    fun setTheme(id: String) {
        _ui.update { it.copy(themeId = id) }
        viewModelScope.launch { persistSettings() }
    }

    fun setSoundOn(on: Boolean) {
        _ui.update { it.copy(soundOn = on) }
        viewModelScope.launch { persistSettings() }
    }

    fun setHapticsOn(on: Boolean) {
        _ui.update { it.copy(hapticsOn = on) }
        viewModelScope.launch { persistSettings() }
    }

    fun dismissWonDialog() = _ui.update { it.copy(wonDialogSeen = true) }

    fun consumeAchievement() = _ui.update { it.copy(newAchievement = null) }

    fun startAi() {
        if (aiJob?.isActive == true) return
        _ui.update { it.copy(aiPlaying = true) }
        aiJob = viewModelScope.launch {
            while (true) {
                delay(_ui.value.aiDelayMs)
                val s = _ui.value
                if (s.gameOver || timedOut) break
                val grid = engine.gridValues()
                // bestMove 为纯计算，放到后台线程避免阻塞 UI 动画
                val dir = withContext(Dispatchers.Default) { autoPlayer.bestMove(grid) } ?: break
                val result = engine.move(dir)
                if (result.moved) afterMove(result) else break
            }
            _ui.update { it.copy(aiPlaying = false) }
        }
    }

    fun stopAi() {
        aiJob?.cancel()
        _ui.update { it.copy(aiPlaying = false) }
    }

    fun setAiDelay(ms: Long) = _ui.update { it.copy(aiDelayMs = ms) }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_ui.value.timeLeftSec > 0 && !_ui.value.gameOver) {
                delay(1000)
                _ui.update { it.copy(timeLeftSec = it.timeLeftSec - 1) }
            }
            if (_ui.value.timeLeftSec <= 0) {
                timedOut = true
                _ui.update { it.copy(gameOver = true) }
            }
        }
    }

    private fun afterMove(result: MoveResult) {
        publish(result.events, result)
        val s = _ui.value
        viewModelScope.launch {
            if (s.score > s.best) {
                _ui.update { it.copy(best = s.score) }
                repo.saveBest(s.mode.name, s.gridSize, s.score)
            }
            val maxTile = engine.tiles.maxOfOrNull { it.value } ?: 0
            val fresh = AchievementChecker.check(
                s.score, maxTile, result.mergeCount, s.gridSize, unlocked
            )
            if (fresh.isNotEmpty()) {
                unlocked.addAll(fresh.map { it.id })
                repo.saveAchievements(unlocked)
                _ui.update { it.copy(newAchievement = fresh.first()) }
            }
            saveGame()
        }
    }

    private fun publish(events: List<TileEvent>, result: MoveResult?) {
        val spawnedIds = events.filterIsInstance<TileEvent.Spawned>().map { it.id }.toSet()
        val mergedIds = events.filterIsInstance<TileEvent.Merged>().map { it.newId }.toSet()
        _ui.update {
            it.copy(
                tiles = engine.tiles.map { t ->
                    UiTile(
                        id = t.id, value = t.value, row = t.row, col = t.col,
                        spawned = t.id in spawnedIds, merged = t.id in mergedIds
                    )
                },
                score = engine.score,
                gameOver = engine.gameOver || timedOut,
                won = engine.won,
                canUndo = engine.canUndo(),
                lastMoveEvents = events,
                combo = result?.mergeCount ?: 0,
                scoreDelta = result?.scoreDelta ?: 0,
                moveCounter = if (result != null) it.moveCounter + 1 else it.moveCounter
            )
        }
    }

    private suspend fun persistSettings() {
        val s = _ui.value
        repo.saveSettings(AppSettings(s.themeId, s.soundOn, s.hapticsOn, s.gridSize, s.mode.name))
    }

    private suspend fun saveGame() {
        val s = _ui.value
        repo.saveGame(s.mode.name, s.gridSize, SaveCodec.encode(engine.tiles, engine.score, engine.gridSize))
    }

    companion object {
        fun factory(repo: GameRepository) = viewModelFactory {
            initializer { GameViewModel(repo) }
        }
    }
}
