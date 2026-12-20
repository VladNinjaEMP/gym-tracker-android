package com.example.gymtracker;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class AnatomyActivity extends AppCompatActivity {

    private FrameLayout anatomyContainer;
    private Dal dal;
    private ArrayList<Muscle> frontMuscles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_anatomy);

        anatomyContainer = findViewById(R.id.anatomyContainer);
        dal = new Dal(this);

        // שליפת שרירים קדמיים. נניח שכרגע המשתמש הוא זכר ("Male") לצורך הבדיקה.
        // בהמשך תוכל למשוך את ה-gender של המשתמש המחובר מה-Database.
        String currentGender = "Male";

        frontMuscles = dal.getMusclesByPosition("Front");

        // לולאה שעוברת על כל השרירים הקדמיים
        for (Muscle muscle : frontMuscles) {
            byte[] imageBytes = null;

            if (currentGender.equals("Male")) {
                imageBytes = muscle.getImageMale();
            } else {
                imageBytes = muscle.getImageFemale();
            }

            // אם קיימת תמונה לשריר, מוסיפים אותה כשכבה
            if (imageBytes != null && imageBytes.length > 0) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);

                ImageView muscleView = new ImageView(this);
                // הגדרת הגודל שיתפרס על כל ה-FrameLayout כדי לשמור על המיקום המקורי
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );
                muscleView.setLayoutParams(params);
                muscleView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                muscleView.setImageBitmap(bitmap);

                // הוספת השכבה ל-Container
                anatomyContainer.addView(muscleView);

                // הגדרת מאזין לחיצות חכם שבודק אם לחצו על השריר או על השקוף
                setupTouchListener(muscleView, bitmap, muscle.getName());
            }
        }
    }

    private void setupTouchListener(ImageView imageView, Bitmap bitmap, String muscleName) {
        imageView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                // המרת הקואורדינטות של הלחיצה במסך לקואורדינטות בתוך ה-Bitmap
                float touchX = event.getX();
                float touchY = event.getY();

                // חישוב יחס הגודל בין המסך לתמונה האמיתית
                float widthRatio = (float) bitmap.getWidth() / imageView.getWidth();
                float heightRatio = (float) bitmap.getHeight() / imageView.getHeight();

                // ב-FIT_CENTER יש שוליים שחורים שצריך לחשב, אבל נתחיל בבדיקה פשוטה.
                // נניח כרגע שהתמונה תופסת את כל המרחב (CENTER_CROP או התאמה מושלמת):
                int bitmapX = (int) (touchX * widthRatio);
                int bitmapY = (int) (touchY * heightRatio);

                // מוודא שהלחיצה היא בתוך גבולות התמונה
                if (bitmapX >= 0 && bitmapX < bitmap.getWidth() && bitmapY >= 0 && bitmapY < bitmap.getHeight()) {
                    int pixelColor = bitmap.getPixel(bitmapX, bitmapY);

                    // בדיקה אם הפיקסל לא שקוף
                    if (Color.alpha(pixelColor) > 0) {
                        Toast.makeText(AnatomyActivity.this, "Clicked on: " + muscleName, Toast.LENGTH_SHORT).show();

                        // כאן נצבע באדום בעתיד: imageView.setColorFilter(Color.RED, PorterDuff.Mode.SRC_ATOP);

                        return true; // הלחיצה נתפסה
                    }
                }
            }
            return false; // מעביר את הלחיצה לשכבות שמתחת (לשרירים האחרים)
        });
    }
}