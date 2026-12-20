package com.example.gymtracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.readystatesoftware.sqliteasset.SQLiteAssetHelper;
import java.util.ArrayList;

public class Dal extends SQLiteAssetHelper {

    private static final String DATABASE_NAME = "GymTrackerVK.db";
    private static final int DATABASE_VERSION = 1;

    public Dal(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    private void ensureProfileImageColumn(SQLiteDatabase db) {
        try {
            db.execSQL("ALTER TABLE Users ADD COLUMN profileImage BLOB");
        } catch (Exception ignored) {
        }
    }

    private void ensureWorkoutHistoryTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS WorkoutHistory (" +
                "logId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, " +
                "exerciseId INTEGER, " +
                "exerciseName TEXT, " +
                "workoutDate TEXT, " +
                "sets INTEGER, " +
                "reps INTEGER, " +
                "weight REAL)");
    }

    public ArrayList<Exercise> getAllExercises() {
        ArrayList<Exercise> list = new ArrayList<>();
        String query = "SELECT * FROM Exercises";
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        while (cursor.moveToNext()) {
            Exercise e = new Exercise();
            e.setExerciseId(cursor.getInt(cursor.getColumnIndexOrThrow("exerciseId")));
            e.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            e.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
            e.setNutritionAdvice(cursor.getString(cursor.getColumnIndexOrThrow("nutritionAdvice")));
            e.setImage(cursor.getBlob(cursor.getColumnIndexOrThrow("image")));
            list.add(e);
        }
        cursor.close();
        return list;
    }

    public Exercise getExerciseById(int exerciseId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Exercises WHERE exerciseId = ?", new String[]{String.valueOf(exerciseId)});
        Exercise exercise = null;

        if (cursor.moveToFirst()) {
            exercise = new Exercise();
            exercise.setExerciseId(cursor.getInt(cursor.getColumnIndexOrThrow("exerciseId")));
            exercise.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            exercise.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
            exercise.setNutritionAdvice(cursor.getString(cursor.getColumnIndexOrThrow("nutritionAdvice")));
            exercise.setImage(cursor.getBlob(cursor.getColumnIndexOrThrow("image")));
        }
        cursor.close();
        return exercise;
    }

    public ArrayList<Muscle> getAllMuscles() {
        ArrayList<Muscle> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Muscles", null);

        while (cursor.moveToNext()) {
            Muscle m = new Muscle();
            m.setMuscleId(cursor.getInt(cursor.getColumnIndexOrThrow("muscleId")));
            m.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            m.setPosition(cursor.getString(cursor.getColumnIndexOrThrow("position")));
            list.add(m);
        }
        cursor.close();
        return list;
    }

    public ArrayList<Muscle> getMusclesByPosition(String position) {
        ArrayList<Muscle> list = new ArrayList<>();
        String query = "SELECT * FROM Muscles WHERE position = ?";
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{position});

        while (cursor.moveToNext()) {
            Muscle m = new Muscle();
            m.setMuscleId(cursor.getInt(cursor.getColumnIndexOrThrow("muscleId")));
            m.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            m.setPosition(cursor.getString(cursor.getColumnIndexOrThrow("position")));
            m.setImageMale(cursor.getBlob(cursor.getColumnIndexOrThrow("imageMale")));
            m.setImageFemale(cursor.getBlob(cursor.getColumnIndexOrThrow("imageFemale")));
            list.add(m);
        }
        cursor.close();
        return list;
    }

    public int checkUser(String userName, String password) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT userId FROM Users WHERE username = ? AND password = ?";
        Cursor cursor = db.rawQuery(query, new String[]{userName, password});

        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));
        }
        cursor.close();
        return userId;
    }

    public boolean isUserExists(String userName) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Users WHERE username = ?", new String[]{userName});
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    public long addUser(String userName, String password, String gender) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", userName);
        values.put("password", password);
        values.put("gender", gender);
        return db.insert("Users", null, values);
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = getWritableDatabase();
        ensureProfileImageColumn(db);
        Cursor cursor = db.rawQuery("SELECT * FROM Users WHERE userId = ?", new String[]{String.valueOf(userId)});
        User user = null;

        if (cursor.moveToFirst()) {
            user = new User();
            user.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("userId")));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("password")));
            user.setBodyWeight(cursor.getDouble(cursor.getColumnIndexOrThrow("bodyWeight")));
            user.setHeight(cursor.getDouble(cursor.getColumnIndexOrThrow("height")));
            user.setBirthYear(cursor.getInt(cursor.getColumnIndexOrThrow("birthYear")));
            user.setGender(cursor.getString(cursor.getColumnIndexOrThrow("gender")));
            user.setTargetMuscleId(cursor.getInt(cursor.getColumnIndexOrThrow("targetMuscleId")));
            user.setProfileImage(cursor.getBlob(cursor.getColumnIndexOrThrow("profileImage")));
        }
        cursor.close();
        return user;
    }

    public boolean updateUserProfile(User user) {
        SQLiteDatabase db = getWritableDatabase();
        ensureProfileImageColumn(db);
        ContentValues values = new ContentValues();
        values.put("bodyWeight", user.getBodyWeight());
        values.put("height", user.getHeight());
        values.put("birthYear", user.getBirthYear());
        values.put("targetMuscleId", user.getTargetMuscleId());
        if (user.getProfileImage() != null) {
            values.put("profileImage", user.getProfileImage());
        }

        int rows = db.update("Users", values, "userId = ?", new String[]{String.valueOf(user.getUserId())});
        return rows > 0;
    }

    // --- פעולות עבור היסטוריית אימונים ---

    public long addWorkoutLog(int userId, int exerciseId, String exerciseName, String date, int sets, int reps, double weight) {
        SQLiteDatabase db = getWritableDatabase();
        ensureWorkoutHistoryTable(db);
        ContentValues values = new ContentValues();
        values.put("userId", userId);
        values.put("exerciseId", exerciseId);
        values.put("exerciseName", exerciseName);
        values.put("workoutDate", date);
        values.put("sets", sets);
        values.put("reps", reps);
        values.put("weight", weight);
        return db.insert("WorkoutHistory", null, values);
    }

    public ArrayList<WorkoutLog> getUserWorkoutLogs(int userId) {
        ArrayList<WorkoutLog> list = new ArrayList<>();
        SQLiteDatabase db = getWritableDatabase();
        ensureWorkoutHistoryTable(db);
        Cursor cursor = db.rawQuery("SELECT * FROM WorkoutHistory WHERE userId = ? ORDER BY logId DESC",
                new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            WorkoutLog log = new WorkoutLog();
            log.setLogId(cursor.getInt(cursor.getColumnIndexOrThrow("logId")));
            log.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("userId")));
            log.setExerciseId(cursor.getInt(cursor.getColumnIndexOrThrow("exerciseId")));
            log.setExerciseName(cursor.getString(cursor.getColumnIndexOrThrow("exerciseName")));
            log.setWorkoutDate(cursor.getString(cursor.getColumnIndexOrThrow("workoutDate")));
            log.setSets(cursor.getInt(cursor.getColumnIndexOrThrow("sets")));
            log.setReps(cursor.getInt(cursor.getColumnIndexOrThrow("reps")));
            log.setWeight(cursor.getDouble(cursor.getColumnIndexOrThrow("weight")));
            list.add(log);
        }
        cursor.close();
        return list;
    }

    public boolean deleteWorkoutLog(int logId) {
        SQLiteDatabase db = getWritableDatabase();
        ensureWorkoutHistoryTable(db);
        return db.delete("WorkoutHistory", "logId = ?", new String[]{String.valueOf(logId)}) > 0;
    }
}