package com.example.gymtracker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    private EditText etNewUserName, etNewPassword;
    private RadioGroup radioGroupGender;
    private Button btnRegister;
    private Dal dal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        dal = new Dal(this);

        etNewUserName = findViewById(R.id.etNewUserName);
        etNewPassword = findViewById(R.id.etNewPassword);
        radioGroupGender = findViewById(R.id.radioGroupGender);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String userName = etNewUserName.getText().toString().trim();
            String password = etNewPassword.getText().toString().trim();

            // בדיקה שכל השדות מלאים
            if (userName.isEmpty() || password.isEmpty() || radioGroupGender.getCheckedRadioButtonId() == -1) {
                Toast.makeText(SignUpActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // מציאת המגדר שנבחר
            RadioButton selectedGenderBtn = findViewById(radioGroupGender.getCheckedRadioButtonId());
            String gender = selectedGenderBtn.getText().toString(); // "Male" או "Female"

            // בדיקה אם המשתמש כבר קיים
            if (dal.isUserExists(userName)) {
                Toast.makeText(SignUpActivity.this, "Username already exists!", Toast.LENGTH_SHORT).show();
                return;
            }

            // הוספה למסד הנתונים
            long newUserId = dal.addUser(userName, password, gender);

            if (newUserId != -1) {
                // נשמור את המשתמש החדש כדי שיישאר מחובר
                SharedPreferences sharedPreferences = getSharedPreferences("GymTrackerPrefs", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt("userId", (int) newUserId);
                editor.putString("gender", gender); // שומרים גם מגדר בשביל השלד בהמשך
                editor.apply();

                Toast.makeText(SignUpActivity.this, "Account created!", Toast.LENGTH_SHORT).show();

                // מעבר למסך הראשי
                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(SignUpActivity.this, "Error creating account", Toast.LENGTH_SHORT).show();
            }
        });
    }
}