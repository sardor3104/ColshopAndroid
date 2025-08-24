package com.example.coloumnshop;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import java.io.IOException;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SignUpActivity extends AppCompatActivity {
    private TextInputLayout firstNameLayout, lastNameLayout, phoneLayout, emailLayout, passwordLayout, birthDateLayout;
    private TextInputEditText firstNameEditText, lastNameEditText, phoneEditText, emailEditText, passwordEditText, birthDateEditText;
    private ToggleButton genderToggle;
    private Button sendButton, signUpButton;
    private String photoPath;
    private final CustomerService customerService = new CustomerService();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    photoPath = imageUri.getPath();
                    Toast.makeText(this, "Rasm tanlandi: " + photoPath, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // UI elementlarini bog‘lash
        firstNameLayout = findViewById(R.id.first_name_layout);
        lastNameLayout = findViewById(R.id.last_name_layout);
        phoneLayout = findViewById(R.id.phone_number_layout);
        emailLayout = findViewById(R.id.email_address_layout);
        passwordLayout = findViewById(R.id.password_field_layout);
        birthDateLayout = findViewById(R.id.birth_date_layout);

        firstNameEditText = findViewById(R.id.first_name);
        lastNameEditText = findViewById(R.id.last_name);
        phoneEditText = findViewById(R.id.phone_number);
        emailEditText = findViewById(R.id.email_address);
        passwordEditText = findViewById(R.id.password_field);
        birthDateEditText = findViewById(R.id.birth_date);

        genderToggle = findViewById(R.id.gender);
        sendButton = findViewById(R.id.buttonSend);
        signUpButton = findViewById(R.id.buttonsign);

        // DatePicker uchun tug‘ilgan sana maydoni
        birthDateEditText.setOnClickListener(v -> showDatePicker());

        // Rasm tanlash
        sendButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImageLauncher.launch(intent);
        });

        signUpButton.setOnClickListener(v -> {
            String firstName = firstNameEditText.getText().toString().trim();
            String lastName = lastNameEditText.getText().toString().trim();
            String phone = phoneEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();
            String birthDate = birthDateEditText.getText().toString().trim();
            String gender = genderToggle.isChecked() ? "Female" : "Male";

            // Log kiruvchi ma'lumotlar
            System.out.println("Kiritilgan ma'lumotlar: firstName=" + firstName + ", lastName=" + lastName +
                    ", phone=" + phone + ", email=" + email + ", password=" + password +
                    ", birthDate=" + birthDate + ", gender=" + gender + ", photoPath=" + photoPath);

            // Maydonlarni tekshirish
            clearErrors();
            if (firstName.isEmpty()) {
                firstNameLayout.setError("Ism bo‘sh bo‘lmasligi kerak");
                firstNameEditText.requestFocus();
                return;
            }
            if (lastName.isEmpty()) {
                lastNameLayout.setError("Familiya bo‘sh bo‘lmasligi kerak");
                lastNameEditText.requestFocus();
                return;
            }
            if (phone.isEmpty()) {
                phoneLayout.setError("Telefon raqami bo‘sh bo‘lmasligi kerak");
                phoneEditText.requestFocus();
                return;
            }
            if (!phone.matches("\\+\\d{10,15}")) {
                phoneLayout.setError("To‘g‘ri telefon raqami kiriting (masalan, +998901234567)");
                phoneEditText.requestFocus();
                return;
            }
            if (email.isEmpty()) {
                emailLayout.setError("Email bo‘sh bo‘lmasligi kerak");
                emailEditText.requestFocus();
                return;
            }
            if (!email.matches("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")) {
                emailLayout.setError("To‘g‘ri email kiriting");
                emailEditText.requestFocus();
                return;
            }
            if (password.isEmpty()) {
                passwordLayout.setError("Parol bo‘sh bo‘lmasligi kerak");
                passwordEditText.requestFocus();
                return;
            }
            if (password.length() < 6) {
                passwordLayout.setError("Parol kamida 6 belgi bo‘lishi kerak");
                passwordEditText.requestFocus();
                return;
            }
            if (birthDate.isEmpty()) {
                birthDateLayout.setError("Tug‘ilgan sana bo‘sh bo‘lmasligi kerak");
                birthDateEditText.requestFocus();
                return;
            }

            int birthYear;
            try {
                // Sana formatidan yilni ajratib olish (masalan, "12/05/1995" -> 1995)
                String[] dateParts = birthDate.split("/");
                birthYear = Integer.parseInt(dateParts[2]);
                if (birthYear < 1900 || birthYear > 2025) {
                    birthDateLayout.setError("Tug‘ilgan yil 1900-2025 oralig‘ida bo‘lishi kerak");
                    birthDateEditText.requestFocus();
                    return;
                }
            } catch (Exception e) {
                birthDateLayout.setError("To‘g‘ri sana kiriting (kun/oy/yil)");
                birthDateEditText.requestFocus();
                return;
            }

            // Serverga so‘rov yuborish
            executor.execute(() -> {
                try {
                    String response = customerService.createCustomer(
                            firstName, lastName, phone, email, gender, birthYear, photoPath, password
                    );
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.has("error")) {
                        String error = jsonResponse.getString("error");
                        handler.post(() -> {
                            if (error.contains("email allaqachon")) {
                                emailLayout.setError(error);
                                emailEditText.requestFocus();
                            } else if (error.contains("telefon raqami allaqachon")) {
                                phoneLayout.setError(error);
                                phoneEditText.requestFocus();
                            } else {
                                Toast.makeText(SignUpActivity.this, "Xato: " + error, Toast.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        handler.post(() -> {
                            Toast.makeText(SignUpActivity.this, "Ro‘yxatdan o‘tish muvaffaqiyatli", Toast.LENGTH_SHORT).show();
                            finish(); // Activity ni yopish
                        });
                    }
                } catch (IOException e) {
                    handler.post(() -> {
                        String error = e.getMessage();
                        if (error.contains("email allaqachon")) {
                            emailLayout.setError(error);
                            emailEditText.requestFocus();
                        } else if (error.contains("telefon raqami allaqachon")) {
                            phoneLayout.setError(error);
                            phoneEditText.requestFocus();
                        } else {
                            Toast.makeText(SignUpActivity.this, "Server xatosi: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (Exception e) {
                    handler.post(() -> Toast.makeText(SignUpActivity.this, "Javobni tahlil qilishda xato: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            });
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear);
                    birthDateEditText.setText(selectedDate);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void clearErrors() {
        firstNameLayout.setError(null);
        lastNameLayout.setError(null);
        phoneLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        birthDateLayout.setError(null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}