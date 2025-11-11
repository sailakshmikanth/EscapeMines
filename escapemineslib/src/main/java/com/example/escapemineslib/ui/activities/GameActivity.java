package com.example.escapemineslib.ui.activities;


import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.escapemineslib.ui.fragments.GameFragment;
import com.example.escapemineslib.ui.fragments.OutFragment;
import com.example.escapemineslib.ui.fragments.WinFragment;
import com.example.escapemineslib.view.GameView;
import com.example.escapemineslib.R;

public class GameActivity extends AppCompatActivity {

    private long gameStartTime = 0L;
    private boolean gameEnded = false;
    long gameEndTime;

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
        if(gameEnded){
            gameEndTime = System.currentTimeMillis();
            long duration = findDuration(gameStartTime,gameEndTime);
        }

    }

    private long findDuration(long gameStartTime, long gameEndTime) {
        return (gameEndTime - gameStartTime) / 1000; // in seconds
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
       // update to database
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

    public void updateGameLogEntry() {

        // write start time, date and duration in databse
    }
}
