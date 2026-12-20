package com.example.gymtracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class WorkoutsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ExerciseAdapter adapter;
    private Dal dal;
    private ArrayList<Exercise> exerciseList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // טעינת קובץ העיצוב של הפרגמנט
        View view = inflater.inflate(R.layout.fragment_workouts, container, false);

        // קישור ה-RecyclerView
        recyclerView = view.findViewById(R.id.recyclerViewExercises);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // הבאת הנתונים מ-Dal
        dal = new Dal(getContext());
        exerciseList = dal.getAllExercises();

        // חיבור האדפטר
        adapter = new ExerciseAdapter(exerciseList);
        recyclerView.setAdapter(adapter);

        return view;
    }
}