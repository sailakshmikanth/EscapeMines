package com.example.escapeminesclient.Activities.Login_Signup;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.escapeminesclient.Activities.DashBoard.HomeActivity;
import com.example.escapeminesclient.R;
import com.example.escapeminesclient.dataClass.LogEntry;
import com.example.escapeminesclient.dataClass.UserData;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    EditText email, password;
    Button login;
    TextView signUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        asigningAllVariables();

        login.setOnClickListener(v -> {
            if (validateInputs()) {
                if (checkLogin()) {
                    Toast.makeText(this, "Login success", Toast.LENGTH_SHORT).show();
                    callIntent(LoginActivity.this, HomeActivity.class); // replace with actual destination
                } else {
                    Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        signUp.setOnClickListener(v -> {
            callIntent(LoginActivity.this, RegisterActivity.class);
        });
    }

    private boolean validateInputs() {
        if (email.getText().toString().trim().isEmpty()) {
            email.setError("Enter email");
            return false;
        }
        if (password.getText().toString().trim().isEmpty()) {
            password.setError("Enter password");
            return false;
        }
        return true;
    }

    private boolean checkLogin() {
        SharedPreferences sharedPref = getSharedPreferences("UserData", MODE_PRIVATE);
        String json = sharedPref.getString("userMap", null);
        if (json == null) return false;

        Type type = new TypeToken<Map<String, UserData>>() {}.getType();
        Gson gson = new Gson();
        Map<String, UserData> userMap = gson.fromJson(json, type);

        String inputEmail = email.getText().toString();
        String inputPassword = password.getText().toString();

        UserData user = userMap.get(inputEmail);
        if (user == null || !user.getPassword().equals(inputPassword)) return false;

        // ✅ Add log entry
        user.getLogs().add(createNewLogEntry());

        // ✅ Save updated map
        String updatedJson = gson.toJson(userMap);

        sharedPref.edit()
                .putString("userMap", updatedJson)
                .putString("currentUserEmail", inputEmail)  // <-- save current user email here
                .apply();

        return true;
    }

    private LogEntry createNewLogEntry() {
        String currentTime = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        String currentDate = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        return new LogEntry(currentTime, null, currentDate, null);
    }


    private void callIntent(Context context, Class<?> cls) {
        Intent intent = new Intent(context, cls);
        startActivity(intent);
    }

    private void asigningAllVariables() {
        email = findViewById(R.id.edtEmail);
        password = findViewById(R.id.edtPassword);
        login = findViewById(R.id.btnLogin);
        signUp = findViewById(R.id.signup);
    }
}
