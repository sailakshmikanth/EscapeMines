package com.example.escapeminesclient.Activities.Login_Signup;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.escapeminesclient.Activities.DashBoard.HomeActivity;
import com.example.escapeminesclient.R;
import com.example.escapeminesclient.dataClass.LogEntry;
import com.example.escapeminesclient.dataClass.UserData;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class RegisterActivity extends AppCompatActivity {

    Button signup;
    EditText email,password1,password2,name;
    TextView login;
    Button signUp;
    CircleImageView profileImage;
    Uri imageUri;
    static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_CAMERA_PERMISSION = 100;

    SharedPreferences preferences;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        asigningAllVariables(); // assigning all widgets to a particular variable by using id

        login.setOnClickListener(v->{
            callIntent(this,LoginActivity.class);
        });

        signUp.setOnClickListener(v->{
            if(validateInputs()) { // checking that password is entered correctly or not
                saveData(); // saving data into local storage
                Toast.makeText(this, "Signup success", Toast.LENGTH_SHORT).show();
                Intent it = new Intent(this, HomeActivity.class);
                startActivity(it);
            }
        });

        profileImage.setOnClickListener(v -> checkForCamera());
        preferences = getSharedPreferences("UserData", MODE_PRIVATE);



    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                dispatchTakePictureIntent();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void checkForCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        } else {
            dispatchTakePictureIntent();
        }
    }


    private void saveData() {
        Gson gson = new Gson();
        String emailStr = email.getText().toString();

        // Load existing user map
        String json = preferences.getString("userMap", null);
        Type type = new TypeToken<Map<String, UserData>>() {}.getType();
        Map<String, UserData> userMap = json == null ? new HashMap<>() : gson.fromJson(json, type);

        // Generate unique image filename
        String fileName = emailStr.replaceAll("[^a-zA-Z0-9]", "_") + "_profile.jpg";

        // Save image file
        File file = new File(getFilesDir(), fileName);
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Create UserData and put in map
        String imagePath = file.getAbsolutePath();
        List<LogEntry> logs = new ArrayList<>();
        logs.add(createNewLogEntry());  // ⬅️ Add the initial log
        UserData newUser = new UserData(imagePath, name.getText().toString(), emailStr, password1.getText().toString(), logs);

        userMap.put(emailStr, newUser);

        // Save map back to SharedPreferences
        String updatedJson = gson.toJson(userMap);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("userMap", updatedJson);
        editor.putString("currentUserEmail", email.getText().toString()) ; // <-- save current user email here
        editor.apply();
    }


    private void dispatchTakePictureIntent() {


        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    private boolean validateInputs() {
        if (name.getText().toString().isEmpty()) {
            name.setError("Name is required");
            return false;
        }
        if (email.getText().toString().isEmpty()) {
            email.setError("Email is required");
            return false;
        }
        if (password1.getText().toString().isEmpty()) {
            password1.setError("Password is required");
            return false;
        }
        if (!password1.getText().toString().equals(password2.getText().toString())) {
            password2.setError("Passwords do not match");
            return false;
        }
        if (imageUri == null) {
            Toast.makeText(this, "Please capture a profile photo", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void callIntent(RegisterActivity registerActivity, Class<LoginActivity> loginActivityClass) {
        Intent it = new Intent(registerActivity,loginActivityClass);
        startActivity(it);
    }

    private void asigningAllVariables() {
        name = findViewById(R.id.name);
        email = findViewById(R.id.editTextTextEmailAddress);
        password1 = findViewById(R.id.editTextTextPassword);
        password2 = findViewById(R.id.editTextTextPassword2);
        login = findViewById(R.id.txtlogin);
        signUp = findViewById(R.id.signup);
        profileImage = findViewById(R.id.profile_image);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");
            profileImage.setImageBitmap(imageBitmap);

            // Save image to internal storage
            try {
                File file = new File(getFilesDir(), "profile.jpg");
                FileOutputStream fos = new FileOutputStream(file);
                imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                fos.close();
                imageUri = Uri.fromFile(file);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private LogEntry createNewLogEntry() {
        String currentTime = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        String currentDate = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        return new LogEntry(currentTime, null, currentDate, null);
    }

}