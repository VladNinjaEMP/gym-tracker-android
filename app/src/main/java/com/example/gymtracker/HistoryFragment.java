package com.example.gymtracker;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;

public class HistoryFragment extends Fragment {

    private Spinner spinnerExercise;
    private Button btnPickDate, btnAddLog;
    private EditText etSets, etReps, etWeight;
    private RecyclerView rvHistory;

    private Dal dal;
    private ArrayList<Exercise> exerciseList;
    private ArrayList<WorkoutLog> logList;
    private HistoryAdapter historyAdapter;

    private int userId = -1;
    private String selectedDate = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        spinnerExercise = view.findViewById(R.id.spinnerHistoryExercise);
        btnPickDate = view.findViewById(R.id.btnPickWorkoutDate);
        btnAddLog = view.findViewById(R.id.btnAddWorkoutLog);
        etSets = view.findViewById(R.id.etLogSets);
        etReps = view.findViewById(R.id.etLogReps);
        etWeight = view.findViewById(R.id.etLogWeight);
        rvHistory = view.findViewById(R.id.rvWorkoutHistory);

        dal = new Dal(getContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences("GymTrackerPrefs", Context.MODE_PRIVATE);
        userId = prefs.getInt("userId", -1);

        // הגדרת תאריך ברירת מחדל (היום)
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        selectedDate = day + "/" + (month + 1) + "/" + year;
        btnPickDate.setText(selectedDate);

        // פתיחת DatePickerDialog בבחירת תאריך
        btnPickDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    requireContext(),
                    (datePicker, selectedYear, selectedMonth, selectedDay) -> {
                        selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        btnPickDate.setText(selectedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });

        // טעינת רשימת התרגילים לתוך ה-Spinner
        loadExercisesSpinner();

        // הגדרת RecyclerView להיסטוריה
        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        loadWorkoutHistory();

        btnAddLog.setOnClickListener(v -> saveNewWorkoutLog());

        return view;
    }

    private void loadExercisesSpinner() {
        exerciseList = dal.getAllExercises();
        ArrayList<String> names = new ArrayList<>();
        for (Exercise e : exerciseList) {
            names.add(e.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerExercise.setAdapter(adapter);
    }

    private void loadWorkoutHistory() {
        if (userId != -1) {
            logList = dal.getUserWorkoutLogs(userId);
        } else {
            logList = new ArrayList<>();
        }
        historyAdapter = new HistoryAdapter(logList, dal);
        rvHistory.setAdapter(historyAdapter);
    }

    private void saveNewWorkoutLog() {
        if (userId == -1) {
            Toast.makeText(getContext(), "Please log in first", Toast.LENGTH_SHORT).show();
            return;
        }
        if (exerciseList.isEmpty()) return;

        String setsStr = etSets.getText().toString().trim();
        String repsStr = etReps.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();

        if (setsStr.isEmpty() || repsStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(getContext(), "Fill sets, reps and weight", Toast.LENGTH_SHORT).show();
            return;
        }

        int pos = spinnerExercise.getSelectedItemPosition();
        Exercise selectedExercise = exerciseList.get(pos);

        int sets = Integer.parseInt(setsStr);
        int reps = Integer.parseInt(repsStr);
        double weight = Double.parseDouble(weightStr);

        long res = dal.addWorkoutLog(userId, selectedExercise.getExerciseId(), selectedExercise.getName(), selectedDate, sets, reps, weight);
        if (res != -1) {
            Toast.makeText(getContext(), "Workout logged!", Toast.LENGTH_SHORT).show();
            etSets.setText("");
            etReps.setText("");
            etWeight.setText("");
            loadWorkoutHistory();
        } else {
            Toast.makeText(getContext(), "Error saving log", Toast.LENGTH_SHORT).show();
        }
    }
}