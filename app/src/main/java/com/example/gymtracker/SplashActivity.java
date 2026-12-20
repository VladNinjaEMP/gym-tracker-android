package com.example.gymtracker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

/**
 * מסך פתיחה ממותג (SplashActivity).
 * מציג את תמונת הפתיחה והלוגו למשך 2.5 שניות ומעביר את המשתמש למסך ההתחברות או למסך הראשי.
 */
public class SplashActivity extends AppCompatActivity {

    // משך הזמן שבו מסך הפתיחה יוצג (2500 מילי-שניות = 2.5 שניות)
    private static final int SPLASH_DELAY = 2500;

    /**
     * אתחול מסך הפתיחה והפעלת טיימר השהיה למעבר למסך הבא.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // השהיית המעבר למסך הבא מבלי לתקוע את ממשק המשתמש
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // בדיקה האם המשתמש כבר התחבר בעבר ושמור ב-SharedPreferences
                SharedPreferences prefs = getSharedPreferences("GymTrackerPrefs", Context.MODE_PRIVATE);
                int userId = prefs.getInt("userId", -1);

                Intent intent;
                if (userId != -1) {
                    // המשתמש מחובר - מעבר ישיר למסך הראשי
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                } else {
                    // המשתמש לא מחובר - מעבר למסך ההתחברות
                    intent = new Intent(SplashActivity.this, LoginActivity.class);
                }

                startActivity(intent);
                // סגירת מסך הפתיחה כדי שלחיצה על "חזור" לא תחזיר אליו
                finish();
            }
        }, SPLASH_DELAY);
    }
}