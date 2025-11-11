package com.example.escapeminesclient.Activities.DashBoard;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.escapeminesclient.Activities.GamePage.GameActivity;
import com.example.escapeminesclient.Activities.Login_Signup.LoginActivity;
import com.example.escapeminesclient.R;
import com.example.escapeminesclient.dataClass.LogEntry;
import com.example.escapeminesclient.dataClass.UserData;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;


import java.text.SimpleDateFormat;
import java.util.Date;

import java.util.Locale;
import java.util.Map;


public class HomeActivity extends AppCompatActivity {

    ImageView iconProfile, iconLogout;
    Button btnStartGame;
    VideoView gameAnimation;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        iconProfile = findViewById(R.id.icon_profile);
        iconLogout = findViewById(R.id.icon_logout);
        btnStartGame = findViewById(R.id.btn_start_game);
        gameAnimation = findViewById(R.id.game_animation);

        // Set looping background animation
        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.background_video);
        gameAnimation.setVideoURI(videoUri);
        gameAnimation.setOnPreparedListener(mp -> {
            mp.setLooping(true);
            gameAnimation.start();
        });

        SharedPreferences sharedPref = getSharedPreferences("UserData", MODE_PRIVATE);
        String currentEmail = sharedPref.getString("currentUserEmail", null);

        if (currentEmail != null) {
            String userMapJson = sharedPref.getString("userMap", null);
            if (userMapJson != null) {
                Gson gson = new Gson();
                Type type = new TypeToken<Map<String, UserData>>(){}.getType();
                Map<String, UserData> userMap = gson.fromJson(userMapJson, type);

                UserData currentUser = userMap.get(currentEmail);
                if (currentUser != null) {
                    String imagePath = currentUser.getImagePath();
                    if (imagePath != null && !imagePath.isEmpty()) {
                        Glide.with(this)
                                .load(imagePath)
                                .placeholder(R.drawable.name_icon)
                                .circleCrop()
                                .into(iconProfile);
                    } else {
                        iconProfile.setImageResource(R.drawable.name_icon); // fallback
                    }
                }
            }
        } else {
            // No logged-in user
            iconProfile.setImageResource(R.drawable.name_icon);
        }

        iconProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        iconLogout.setOnClickListener(v -> {
            sharedPref.edit().clear().apply();
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();

            Intent logoutIntent = new Intent(this, LoginActivity.class);
            logoutIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
        });



        btnStartGame.setOnClickListener(v -> {
            long startMillis = System.currentTimeMillis();

            String startTime = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(startMillis));
            String date = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(new Date(startMillis));
            String duration = ""; // Will be set when game ends

            LogEntry newLog = new LogEntry(startTime, "", duration, date);


            String userMapJson = sharedPref.getString("userMap", null);

            if (currentEmail != null && userMapJson != null) {
                Gson gson = new Gson();
                Type type = new TypeToken<Map<String, UserData>>() {}.getType();
                Map<String, UserData> userMap = gson.fromJson(userMapJson, type);

                UserData currentUser = userMap.get(currentEmail);
                if (currentUser != null) {
                    if (currentUser.getLogs() != null) {
                        currentUser.getLogs().add(0, newLog); // Add new log to the top
                    }

                    userMap.put(currentEmail, currentUser);
                    String updatedMapJson = gson.toJson(userMap);
                    sharedPref.edit().putString("userMap", updatedMapJson).apply();
                }
            }

            Toast.makeText(this, "Game started!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, GameActivity.class));
        });






    }
}
