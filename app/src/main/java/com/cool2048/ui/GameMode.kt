package com.cool2048.ui

enum class GameMode(val displayName: String) {
    CLASSIC("经典"),
    TIMED("计时挑战"),
    ENDLESS("无尽"),
    AI_DEMO("AI 演示");

    companion object {
        fun from(name: String?): GameMode = entries.firstOrNull { it.name == name } ?: CLASSIC
    }
}
