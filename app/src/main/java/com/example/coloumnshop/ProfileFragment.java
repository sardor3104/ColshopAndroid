package com.example.coloumnshop;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.android.material.imageview.ShapeableImageView;

import java.io.File;
import java.util.Calendar;

/**
 * Displays the user profile by reading data from SharedPreferences.
 */
public class ProfileFragment extends Fragment {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;
    private SharedPreferences preferences;
    private TextView profileNameTextView, profileGenderTextView, profileAgeTextView,
            profileBirthDateTextView, profileMobileTextView, profileEmailTextView;
    private ShapeableImageView profilePhotoImageView;

    public ProfileFragment() {
        // Required empty public constructor
    }

    public static ProfileFragment newInstance(String param1, String param2) {
        ProfileFragment fragment = new ProfileFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        // Initialize SharedPreferences
        preferences = requireContext().getSharedPreferences("UserData", Context.MODE_PRIVATE);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the fragment layout
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Bind UI elements
        profileNameTextView = view.findViewById(R.id.profile_name);
        profileGenderTextView = view.findViewById(R.id.profile_gender);
        profileAgeTextView = view.findViewById(R.id.profile_age);
        profileBirthDateTextView = view.findViewById(R.id.profile_birth_date);
        profileMobileTextView = view.findViewById(R.id.profile_mobile);
        profileEmailTextView = view.findViewById(R.id.profile_email);
        profilePhotoImageView = view.findViewById(R.id.profile_photo);

        // Load user data
        loadUserData();

        return view;
    }

    /**
     * Reads user data from SharedPreferences and displays it.
     */
    private void loadUserData() {
        // Read data with default values
        String firstName = preferences.getString("first_name", "Unknown");
        String lastName = preferences.getString("last_name", "Unknown");
        String phone = preferences.getString("phone", "Unknown");
        String email = preferences.getString("email", "Unknown");
        String gender = preferences.getString("gender", "Unknown");
        int birthYear = preferences.getInt("birth_year", 0);
        int birthMonth = preferences.getInt("birth_month", 0); // Not used by server
        int birthDay = preferences.getInt("birth_day", 0);     // Not used by server
        String photoPath = preferences.getString("photo_path", null);

        // Display full name
        String fullName = firstName + " " + lastName;
        profileNameTextView.setText(fullName.equals("Unknown Unknown") ? "Name not found" : fullName);

        // Display gender
        profileGenderTextView.setText(gender.equals("Female") ? "Ayol" : gender.equals("Male") ? "Erkak" : "Unknown");

        // Handle birth date and age
        if (birthYear != 0) {
            // Display birth year only (since month and day are not provided by server)
            profileBirthDateTextView.setText(String.valueOf(birthYear));
            // Calculate age based on year only
            int age = calculateAge(birthYear);
            profileAgeTextView.setText(String.valueOf(age));
        } else {
            profileBirthDateTextView.setText("Unknown");
            profileAgeTextView.setText("Unknown");
        }

        // Display phone and email
        profileMobileTextView.setText(phone.equals("Unknown") ? "Unknown" : phone);
        profileEmailTextView.setText(email.equals("Unknown") ? "Unknown" : email);

        // Load profile photo
        if (photoPath != null && !photoPath.isEmpty()) {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(photoPath);
                if (bitmap != null) {
                    profilePhotoImageView.setImageBitmap(bitmap);
                } else {
                    profilePhotoImageView.setImageResource(R.drawable.user); // Default image
                }
            } else {
                profilePhotoImageView.setImageResource(R.drawable.user);
            }
        } else {
            profilePhotoImageView.setImageResource(R.drawable.user);
        }

        // Show toast to confirm data loading
        Toast.makeText(requireContext(), "Data loaded", Toast.LENGTH_SHORT).show();
    }

    /**
     * Calculates age based on birth year only.
     */
    private int calculateAge(int birthYear) {
        Calendar today = Calendar.getInstance();
        int currentYear = today.get(Calendar.YEAR);
        return currentYear - birthYear; // Simplified age calculation
    }
}