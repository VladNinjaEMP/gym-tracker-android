package com.example.gymtracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;

/**
 * פרגמנט הפרופיל האישי (ProfileFragment).
 * מנהל שני מצבים: מצב תצוגה נקי של נתוני המשתמש ומצב עריכה לעדכון מדדים, שריר מטרה ותמונת פרופיל.
 */
public class ProfileFragment extends Fragment {

    private LinearLayout layoutViewMode, layoutEditMode;

    private ImageView ivViewProfilePic;
    private TextView tvViewUsername, tvViewWeight, tvViewHeight, tvViewBirthYear, tvViewTargetMuscle;
    private Button btnSwitchToEdit;

    private ImageView ivEditProfilePic;
    private EditText etWeight, etHeight, etBirthYear;
    private Spinner spinnerTargetMuscle;
    private Button btnCamera, btnGallery, btnSaveProfile, btnCancelEdit;

    private Dal dal;
    private User currentUser;
    private ArrayList<Muscle> muscleList;
    private byte[] selectedImageBytes = null;

    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), uri);
                        setAndConvertBitmap(bitmap);
                    } catch (IOException e) {
                        Toast.makeText(getContext(), "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private final ActivityResultLauncher<Void> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(),
            bitmap -> {
                if (bitmap != null) {
                    setAndConvertBitmap(bitmap);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        layoutViewMode = view.findViewById(R.id.layoutViewMode);
        layoutEditMode = view.findViewById(R.id.layoutEditMode);

        ivViewProfilePic = view.findViewById(R.id.ivViewProfilePic);
        tvViewUsername = view.findViewById(R.id.tvViewUsername);
        tvViewWeight = view.findViewById(R.id.tvViewWeight);
        tvViewHeight = view.findViewById(R.id.tvViewHeight);
        tvViewBirthYear = view.findViewById(R.id.tvViewBirthYear);
        tvViewTargetMuscle = view.findViewById(R.id.tvViewTargetMuscle);
        btnSwitchToEdit = view.findViewById(R.id.btnSwitchToEdit);

        ivEditProfilePic = view.findViewById(R.id.ivEditProfilePic);
        etWeight = view.findViewById(R.id.etProfileWeight);
        etHeight = view.findViewById(R.id.etProfileHeight);
        etBirthYear = view.findViewById(R.id.etProfileBirthYear);
        spinnerTargetMuscle = view.findViewById(R.id.spinnerTargetMuscle);
        btnCamera = view.findViewById(R.id.btnCamera);
        btnGallery = view.findViewById(R.id.btnGallery);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnCancelEdit = view.findViewById(R.id.btnCancelEdit);

        dal = new Dal(getContext());

        loadMusclesSpinner();

        SharedPreferences prefs = requireActivity().getSharedPreferences("GymTrackerPrefs", Context.MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);

        if (userId != -1) {
            currentUser = dal.getUserById(userId);
            if (currentUser != null) {
                showViewMode();
            }
        }

        btnSwitchToEdit.setOnClickListener(v -> showEditMode());
        btnCancelEdit.setOnClickListener(v -> showViewMode());
        btnGallery.setOnClickListener(v -> galleryLauncher.launch("image/*"));
        btnCamera.setOnClickListener(v -> cameraLauncher.launch(null));
        btnSaveProfile.setOnClickListener(v -> saveProfileChanges());

        return view;
    }

    private void showViewMode() {
        layoutEditMode.setVisibility(View.GONE);
        layoutViewMode.setVisibility(View.VISIBLE);
        updateViewModeDisplay();
    }

    private void showEditMode() {
        selectedImageBytes = null;
        layoutViewMode.setVisibility(View.GONE);
        layoutEditMode.setVisibility(View.VISIBLE);
        populateEditFields();
    }

    private void loadMusclesSpinner() {
        muscleList = dal.getAllMuscles();
        ArrayList<String> muscleNames = new ArrayList<>();
        muscleNames.add("Select Target Muscle");
        for (Muscle m : muscleList) {
            muscleNames.add(m.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, muscleNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTargetMuscle.setAdapter(adapter);
    }

    private void updateViewModeDisplay() {
        if (currentUser == null) return;

        tvViewUsername.setText(currentUser.getUsername());
        tvViewWeight.setText("Weight: " + (currentUser.getBodyWeight() > 0 ? currentUser.getBodyWeight() + " kg" : "Not set"));
        tvViewHeight.setText("Height: " + (currentUser.getHeight() > 0 ? currentUser.getHeight() + " cm" : "Not set"));
        tvViewBirthYear.setText("Birth Year: " + (currentUser.getBirthYear() > 0 ? currentUser.getBirthYear() : "Not set"));

        String targetMuscleName = "Not selected";
        int savedMuscleId = currentUser.getTargetMuscleId();
        for (Muscle m : muscleList) {
            if (m.getMuscleId() == savedMuscleId) {
                targetMuscleName = m.getName();
                break;
            }
        }
        tvViewTargetMuscle.setText("Target Muscle: " + targetMuscleName);

        if (currentUser.getProfileImage() != null && currentUser.getProfileImage().length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(currentUser.getProfileImage(), 0, currentUser.getProfileImage().length);
            ivViewProfilePic.setImageBitmap(bitmap);
        } else {
            ivViewProfilePic.setImageResource(android.R.drawable.ic_menu_myplaces);
        }
    }

    private void populateEditFields() {
        if (currentUser == null) return;

        etWeight.setText(currentUser.getBodyWeight() > 0 ? String.valueOf(currentUser.getBodyWeight()) : "");
        etHeight.setText(currentUser.getHeight() > 0 ? String.valueOf(currentUser.getHeight()) : "");
        etBirthYear.setText(currentUser.getBirthYear() > 0 ? String.valueOf(currentUser.getBirthYear()) : "");

        if (currentUser.getProfileImage() != null && currentUser.getProfileImage().length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(currentUser.getProfileImage(), 0, currentUser.getProfileImage().length);
            ivEditProfilePic.setImageBitmap(bitmap);
        } else {
            ivEditProfilePic.setImageResource(android.R.drawable.ic_menu_myplaces);
        }

        int savedMuscleId = currentUser.getTargetMuscleId();
        spinnerTargetMuscle.setSelection(0);
        for (int i = 0; i < muscleList.size(); i++) {
            if (muscleList.get(i).getMuscleId() == savedMuscleId) {
                spinnerTargetMuscle.setSelection(i + 1);
                break;
            }
        }
    }

    private void setAndConvertBitmap(Bitmap original) {
        Bitmap scaled = Bitmap.createScaledBitmap(original, 300, 300, true);
        ivEditProfilePic.setImageBitmap(scaled);

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, 80, stream);
        selectedImageBytes = stream.toByteArray();
    }

    private void saveProfileChanges() {
        if (currentUser == null) {
            Toast.makeText(getContext(), "User not logged in!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String weightStr = etWeight.getText().toString().trim();
            String heightStr = etHeight.getText().toString().trim();
            String birthStr = etBirthYear.getText().toString().trim();

            currentUser.setBodyWeight(weightStr.isEmpty() ? 0 : Double.parseDouble(weightStr));
            currentUser.setHeight(heightStr.isEmpty() ? 0 : Double.parseDouble(heightStr));
            currentUser.setBirthYear(birthStr.isEmpty() ? 0 : Integer.parseInt(birthStr));

            int spinnerPos = spinnerTargetMuscle.getSelectedItemPosition();
            if (spinnerPos > 0) {
                currentUser.setTargetMuscleId(muscleList.get(spinnerPos - 1).getMuscleId());
            } else {
                currentUser.setTargetMuscleId(0);
            }

            if (selectedImageBytes != null) {
                currentUser.setProfileImage(selectedImageBytes);
            }

            if (dal.updateUserProfile(currentUser)) {
                Toast.makeText(getContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                showViewMode();
            } else {
                Toast.makeText(getContext(), "Error updating profile", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        }
    }
}