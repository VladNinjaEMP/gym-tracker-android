package com.example.gymtracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;

public class AnatomyFragment extends Fragment {

    private Spinner spinnerMuscles;
    private ImageView ivMuscleOverlay;
    private Dal dal;
    private ArrayList<Muscle> muscleList;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_anatomy, container, false);

        spinnerMuscles = view.findViewById(R.id.spinnerAnatomyMuscles);
        ivMuscleOverlay = view.findViewById(R.id.ivMuscleOverlay);
        dal = new Dal(getContext());

        // שליפת המשתמש המחובר כדי לדעת את המגדר (לתמונת Male/Female) ואת שריר המטרה
        SharedPreferences prefs = requireActivity().getSharedPreferences("GymTrackerPrefs", Context.MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);
        if (userId != -1) {
            currentUser = dal.getUserById(userId);
        }

        loadMusclesToSpinner();

        // מאזין לבחירת שריר מהרשימה
        spinnerMuscles.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) { // התעלמות מהשורה "Select Target Muscle"
                    Muscle selectedMuscle = muscleList.get(position - 1);
                    displayMuscleOverlay(selectedMuscle);
                } else {
                    // אם נבחרה השורה הריקה, ננקה את השכבה
                    ivMuscleOverlay.setImageBitmap(null);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                ivMuscleOverlay.setImageBitmap(null);
            }
        });

        return view;
    }

    private void loadMusclesToSpinner() {
        muscleList = dal.getAllMuscles();
        ArrayList<String> muscleNames = new ArrayList<>();
        muscleNames.add("-- View All --"); // אפשרות ברירת מחדל ריקה

        int targetPosition = 0;

        // בניית רשימת השמות ואיתור המיקום של שריר המטרה של המשתמש (אם בחר כזה)
        for (int i = 0; i < muscleList.size(); i++) {
            Muscle m = muscleList.get(i);
            muscleNames.add(m.getName());

            if (currentUser != null && m.getMuscleId() == currentUser.getTargetMuscleId()) {
                targetPosition = i + 1; // +1 בגלל שורת ה"-- View All --"
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, muscleNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMuscles.setAdapter(adapter);

        // אם למשתמש יש שריר מטרה מוגדר, נבחר אותו אוטומטית עם פתיחת המסך
        if (targetPosition > 0) {
            spinnerMuscles.setSelection(targetPosition);
        }
    }

    private void displayMuscleOverlay(Muscle muscle) {
        byte[] imageBytes = null;

        // בדיקה איזה תמונה לטעון לפי מגדר המשתמש (ברירת מחדל: Male)
        if (currentUser != null && "Female".equalsIgnoreCase(currentUser.getGender())) {
            imageBytes = muscle.getImageFemale();
        } else {
            imageBytes = muscle.getImageMale();
        }

        // המרת מערך הבתים מה-Database חזרה לתמונה (Bitmap) והצגה
        if (imageBytes != null && imageBytes.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
            ivMuscleOverlay.setImageBitmap(bitmap);
        } else {
            ivMuscleOverlay.setImageBitmap(null);
            Toast.makeText(getContext(), "No image found for " + muscle.getName(), Toast.LENGTH_SHORT).show();
        }
    }
}