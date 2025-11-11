package com.example.escapeminesserver;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GameStateService extends Service {

    // Store multiple game sessions per user email
    private final HashMap<String, List<GameState>> userGameSessions = new HashMap<>();

    private final GameStatee.Stub binder = new GameStatee.Stub() {

        @Override
        public synchronized void saveGameStart(GameState gameState) throws RemoteException {
            if (gameState != null && gameState.getUserEmail() != null) {
                List<GameState> sessions = userGameSessions.get(gameState.getUserEmail());
                if (sessions == null) {
                    sessions = new ArrayList<>();
                    userGameSessions.put(gameState.getUserEmail(), sessions);
                }
                // Add new game session at start (endTime can be 0 or -1 until game ends)
                sessions.add(gameState);
                Log.d("GameStateService", "Saved game start for " + gameState.getUserEmail() + " at " + gameState.getStartTime());
            }
        }

        @Override
        public synchronized void saveGameEnd(GameState gameState) throws RemoteException {
            if (gameState != null && gameState.getUserEmail() != null) {
                List<GameState> sessions = userGameSessions.get(gameState.getUserEmail());
                if (sessions != null && !sessions.isEmpty()) {
                    // Find matching session by startTime or latest session
                    GameState lastSession = sessions.get(sessions.size() - 1);
                    if (lastSession.getStartTime() == gameState.getStartTime()) {
                        // Update the last session with endTime and other details
                        lastSession.setEndTime(gameState.getEndTime());
                        lastSession.setPlayerX(gameState.getPlayerX());
                        lastSession.setPlayerY(gameState.getPlayerY());
                        lastSession.setSpeed(gameState.getSpeed());
                        Log.d("GameStateService", "Updated game end for " + gameState.getUserEmail() + " at " + gameState.getEndTime());
                    } else {
                        Log.w("GameStateService", "No matching start session found to update for user " + gameState.getUserEmail());
                    }
                }
            }
        }

        @Override
        public synchronized List<GameState> getUserGameSessions(String userEmail) throws RemoteException {
            if (userEmail != null && userGameSessions.containsKey(userEmail)) {
                Log.d("GameStateService", "Returning " + userGameSessions.get(userEmail).size() + " sessions for " + userEmail);
                return userGameSessions.get(userEmail);
            }
            Log.d("GameStateService", "No sessions found for " + userEmail);
            return new ArrayList<>();
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }
}
