package com.example.gymtracker;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ExerciseDetailsActivity extends AppCompatActivity {

    private ImageView ivDetailImage;
    private TextView tvDetailName, tvDetailDesc, tvDetailNutrition;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise_details);

        ivDetailImage = findViewById(R.id.ivDetailImage);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailDesc = findViewById(R.id.tvDetailDesc);
        tvDetailNutrition = findViewById(R.id.tvDetailNutrition);
        btnBack = findViewById(R.id.btnBack);

        // 1. קליטת ה-ID שנשלח מהרשימה
        int exerciseId = getIntent().getIntExtra("exerciseId", -1);

        // 2. שליפת התרגיל ממסד הנתונים והצגתו
        if (exerciseId != -1) {
            Dal dal = new Dal(this);
            Exercise exercise = dal.getExerciseById(exerciseId);

            if (exercise != null) {
                tvDetailName.setText(exercise.getName());
                tvDetailDesc.setText(exercise.getDescription());
                tvDetailNutrition.setText(exercise.getNutritionAdvice());

                byte[] imageBytes = exercise.getImage();
                if (imageBytes != null && imageBytes.length > 0) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                    ivDetailImage.setImageBitmap(bitmap);
                }
            }
        }

        // כפתור חזרה לרשימת התרגילים
        btnBack.setOnClickListener(v -> finish());
    }
}