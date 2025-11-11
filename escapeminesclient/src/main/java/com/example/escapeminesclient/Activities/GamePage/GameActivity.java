package com.example.escapeminesclient.Activities.GamePage;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.escapeminesclient.Fragments.GameFragment;
import com.example.escapeminesclient.Fragments.OutFragment;
import com.example.escapeminesclient.Fragments.WinFragment;
import com.example.escapeminesclient.GameLogic.GameView;
import com.example.escapeminesclient.R;
import com.example.escapeminesclient.dataClass.LogEntry;
import com.example.escapeminesclient.dataClass.UserData;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GameActivity extends AppCompatActivity {

    private long gameStartTime = 0L;
    private boolean gameEnded = false;

    ImageView up, down, left, right, speedUp, speedDown, pause;
    GameView gameView;
    TextView speedValue;
    int speedLevel = 1;
    int speedDelay;
    final int MAX_SPEED = 5;
    final int MIN_SPEED = 1;
    final int[] speedDelays = {500, 400, 300, 200, 100};
    GameFragment frag;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        asigningAllVariables();
        enableButtons();

        speedDelay = speedDelays[speedLevel - 1];
        speedValue.setText(String.valueOf(speedLevel));

        up.setOnClickListener(v -> startMovement(0, -1));
        down.setOnClickListener(v -> startMovement(0, 1));
        left.setOnClickListener(v -> startMovement(-1, 0));
        right.setOnClickListener(v -> startMovement(1, 0));
        pause.setOnClickListener(v -> gameonPause());

        speedUp.setOnClickListener(v -> {
            if (speedLevel < MAX_SPEED) {
                speedLevel++;
                updateSpeed(speedLevel);
            }
        });

        speedDown.setOnClickListener(v -> {
            if (speedLevel > MIN_SPEED) {
                speedLevel--;
                updateSpeed(speedLevel);
            }
        });

        gameView.setGameEventListener(new GameView.GameEventListener() {
            @Override
            public void onGameOver() {
                if (!gameEnded) {
                    gameEnded = true;
                    runOnUiThread(() -> onOut());
                }
            }

            @Override
            public void onGameWin() {
                if (!gameEnded) {
                    gameEnded = true;
                    runOnUiThread(() -> onWin());
                }
            }
        });

        gameStartTime = System.currentTimeMillis();


        Intent intent = new Intent();
        intent.setClassName("com.example.escapeminesserver", "com.example.escapeminesserver.GameStateService");
    }
    public void resetGameEndedFlag() {
        gameEnded = false;
    }


    private void startMovement(int dx, int dy) {
        gameView.stopMoving();
        gameView.startMoving(dx, dy, speedDelay);
    }

    private void onWin() {
        getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, new WinFragment()).commit();
        gameView.stopMoving();
        disableButtons();
    }

    private void onOut() {
        getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, new OutFragment()).commit();
        gameView.stopMoving();
        disableButtons();
    }

    private void updateSpeed(int i) {
        speedDelay = speedDelays[i - 1];
        speedValue.setText(String.valueOf(i));
    }

    private void asigningAllVariables() {
        gameView = findViewById(R.id.gameView);
        up = findViewById(R.id.btnUp);
        right = findViewById(R.id.btnRight);
        left = findViewById(R.id.btnLeft);
        down = findViewById(R.id.btnDown);
        speedUp = findViewById(R.id.btnSpeedUp);
        speedDown = findViewById(R.id.btnSpeedDown);
        speedValue = findViewById(R.id.speedValue);
        pause = findViewById(R.id.pause);
    }


    private void gameonPause() {
        if (frag == null)
            frag = new GameFragment();
        Toast.makeText(this, "on pause", Toast.LENGTH_SHORT).show();
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, frag)
                .commit();

        gameView.stopMoving();
        disableButtons();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        gameView.stopMoving();
        updateGameLogEntry(); // ✅ Update log with endTime and duration
    }

    public void disableButtons() {
        up.setEnabled(false);
        down.setEnabled(false);
        left.setEnabled(false);
        right.setEnabled(false);
        speedUp.setEnabled(false);
        speedDown.setEnabled(false);
    }

    public void enableButtons() {
        up.setEnabled(true);
        down.setEnabled(true);
        left.setEnabled(true);
        right.setEnabled(true);
        speedUp.setEnabled(true);
        speedDown.setEnabled(true);
    }

//    public void updateGameLogEntry() {
//        SharedPreferences sharedPref = getSharedPreferences("UserData", MODE_PRIVATE);
//        String json = sharedPref.getString("userMap", null);
//        String currentEmail = sharedPref.getString("currentUserEmail", null);
//
//        if (json == null || currentEmail == null) return;
//
//        Gson gson = new Gson();
//        Type type = new TypeToken<Map<String, UserData>>() {}.getType();
//        Map<String, UserData> userMap = gson.fromJson(json, type);
//
//        UserData user = userMap.get(currentEmail);
//        if (user == null || user.getLogs().isEmpty()) return;
//
//        List<LogEntry> logs = user.getLogs();
//        LogEntry lastEntry = logs.get(logs.size()-1); // ✅ Get most recent log (top)
//
//        String endTime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
//        lastEntry.setEndTime(endTime);
//
//        try {
//            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
//            Date start = sdf.parse(lastEntry.getStartTime());
//            Date end = sdf.parse(endTime);
//
//            long durationMillis = end.getTime() - start.getTime();
//            long minutes = (durationMillis / 1000) / 60;
//            long seconds = (durationMillis / 1000) % 60;
//            String duration = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
//            lastEntry.setDuration(duration);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        String updatedJson = gson.toJson(userMap);
//        sharedPref.edit().putString("userMap", updatedJson).apply();
//    }

    public void updateGameLogEntry() {
        SharedPreferences sharedPref = getSharedPreferences("UserData", MODE_PRIVATE);
        String json = sharedPref.getString("userMap", null);
        String currentEmail = sharedPref.getString("currentUserEmail", null);

        if (json == null || currentEmail == null) return;

        Gson gson = new Gson();
        Type type = new TypeToken<Map<String, UserData>>() {}.getType();
        Map<String, UserData> userMap = gson.fromJson(json, type);

        UserData user = userMap.get(currentEmail);
        if (user == null) return;

        // Game session log
        long endTime = System.currentTimeMillis();
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        long duration = (endTime - gameStartTime) / 1000; // in seconds

        LogEntry entry = new LogEntry();
        entry.setStartTime(gameStartTime+"");
        entry.setEndTime(endTime+"");
        entry.setDuration(duration+"");
        entry.setDate(date);

        // Save to list
        List<LogEntry> logs = user.getLogs();
        if (logs == null) {
            logs = new java.util.ArrayList<>();
            user.setLogs(logs);
        }
        logs.add(entry);
        Log.d("asl",logs.size()+"   my current position  "+logs.get(0).getStartTime()+"   "+logs.get(0).getDuration());

        // Update and re-save the map
        userMap.put(currentEmail, user);
        String updatedJson = gson.toJson(userMap);
        sharedPref.edit().putString("userMap", updatedJson).apply();
    }
    public void updateDuration() {
        SharedPreferences sharedPref = getSharedPreferences("UserData", MODE_PRIVATE);
        String json = sharedPref.getString("userMap", null);
        String currentEmail = sharedPref.getString("currentUserEmail", null);

        if (json == null || currentEmail == null) return;

        Gson gson = new Gson();
        Type type = new TypeToken<Map<String, UserData>>() {}.getType();
        Map<String, UserData> userMap = gson.fromJson(json, type);

        UserData user = userMap.get(currentEmail);
        if (user == null) return;

        // Game session log
        long endTime = System.currentTimeMillis();
        long duration = (endTime - gameStartTime) / 1000; // in seconds


        // Save to list
        List<LogEntry> logs = user.getLogs();
        if (logs == null) {
            logs = new java.util.ArrayList<>();
            user.setLogs(logs);
        }
        logs.get(0).setDuration(duration+" sec");
        Log.d("asl",logs.size()+"   my current position  "+logs.get(0).getStartTime()+"   "+logs.get(0).getDuration());

        // Update and re-save the map
        userMap.put(currentEmail, user);
        String updatedJson = gson.toJson(userMap);
        sharedPref.edit().putString("userMap", updatedJson).apply();
    }
}
