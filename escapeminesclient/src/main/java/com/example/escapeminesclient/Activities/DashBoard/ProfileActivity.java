package com.example.escapeminesclient.Activities.DashBoard;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.escapeminesclient.Adapter.LogAdapter;
import com.example.escapeminesclient.dataClass.LogEntry;
import com.example.escapeminesclient.R;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;


import com.example.escapeminesclient.dataClass.UserData;
import com.example.escapeminesclient.dataClass.LogEntry;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;




public class ProfileActivity extends AppCompatActivity {

    ImageView backButton, profileImage;
    TextView username, email;
    RecyclerView recyclerView;
    ArrayList<LogEntry> logs = new ArrayList<>();
    LogAdapter adapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        backButton = findViewById(R.id.back_button);
        profileImage = findViewById(R.id.profile_icon);
        username = findViewById(R.id.user_name);
        email = findViewById(R.id.user_email);
        recyclerView = findViewById(R.id.log_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new LogAdapter(logs);
        recyclerView.setAdapter(adapter);

        loadCurrentUserData();

        backButton.setOnClickListener(v -> finish());
    }

    private void loadCurrentUserData() {
        SharedPreferences sharedPref = getSharedPreferences("UserData", MODE_PRIVATE);
        String currentEmail = sharedPref.getString("currentUserEmail", null);
        if (currentEmail == null) {
            Toast.makeText(this, "No logged-in user found", Toast.LENGTH_SHORT).show();
            return;
        }

        String json = sharedPref.getString("userMap", null);
        if (json == null) {
            Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
            return;
        }

        Type type = new TypeToken<Map<String, UserData>>(){}.getType();
        Gson gson = new Gson();
        Map<String, UserData> userMap = gson.fromJson(json, type);

        UserData currentUser = userMap.get(currentEmail);
        if (currentUser == null) {
            Toast.makeText(this, "Current user data missing", Toast.LENGTH_SHORT).show();
            return;
        }




        // Set user info views
        username.setText(currentUser.getName());
        email.setText(currentUser.getEmail());


        String imagePath = currentUser.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            Glide.with(this)
                    .load(imagePath)
                    .placeholder(R.drawable.name_icon)
                    .circleCrop()
                    .into(profileImage);
        } else {
            profileImage.setImageResource(R.drawable.name_icon); // fallback
        }


        // Update logs in adapter list
        List<LogEntry> userLogs = currentUser.getLogs();
        if (userLogs != null) {
            logs.addAll(userLogs);
        }
        for (LogEntry log : logs) {
            Log.d("ProfileDebug", "Log Date: " + log.getDate() + ", Start: " + log.getStartTime());
        }

        adapter.notifyDataSetChanged();

        if (logs.isEmpty()) {
            Toast.makeText(this, "No game sessions found", Toast.LENGTH_SHORT).show();
        }
    }


    private void loadGameSessions() {
        SharedPreferences prefs = getSharedPreferences("gameSessions", MODE_PRIVATE);
        String sessionsJson = prefs.getString("sessions", "[]");

        try {
            JSONArray array = new JSONArray(sessionsJson);
            logs.clear();

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String dateTime = obj.getString("date");
                long startTime = obj.getLong("startTime");
                long endTime = obj.getLong("endTime");
                long duration = endTime - startTime;

                logs.add(new LogEntry(startTime+"",endTime+"",formatDuration(duration),dateTime));
            }

            adapter.notifyDataSetChanged();

            if (logs.isEmpty()) {
                Toast.makeText(this, "No game sessions found", Toast.LENGTH_SHORT).show();
            }

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to load game sessions", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatDuration(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format(Locale.getDefault(), "%dmin %dsec", minutes, seconds);
    }
}
