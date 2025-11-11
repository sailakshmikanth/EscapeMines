package com.example.escapeminesserver;

import java.util.List;

parcelable GameState;

interface GameStatee {
    void saveGameStart(in GameState gameState);
    void saveGameEnd(in GameState gameState);
    List<GameState> getUserGameSessions(String userEmail);
}
