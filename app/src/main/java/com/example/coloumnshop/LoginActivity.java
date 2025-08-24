package com.example.coloumnshop;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Kirish faoliyati, server orqali autentifikatsiya qiladi va ma'lumotlarni SharedPreferences ga saqlaydi.
 */
public class LoginActivity extends AppCompatActivity {
    private TextInputLayout emailLayout, passwordLayout;
    private TextInputEditText emailEditText, passwordEditText;
    private Button loginButton;
    private TextView signupLink;
    private SharedPreferences preferences;
    private final CustomerService customerService = new CustomerService();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // UI elementlarini bog‘lash
        emailLayout = findViewById(R.id.login_email_layout);
        passwordLayout = findViewById(R.id.login_password_layout);
        emailEditText = findViewById(R.id.login_email);
        passwordEditText = findViewById(R.id.login_password);
        loginButton = findViewById(R.id.login_button);
        signupLink = findViewById(R.id.signup_link);

        preferences = getSharedPreferences("UserData", MODE_PRIVATE);
       if( preferences.getString("first_name", "Noma'lum")!="Noma'lum"){
           Intent intent = new Intent(LoginActivity.this, MainActivity.class);
           startActivity(intent);
           finish();
       }
        loginButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            // Maydonlarni tekshirish
            emailLayout.setError(null);
            passwordLayout.setError(null);
            if (email.isEmpty()) {
                emailLayout.setError("Iltimos, emailingizni kiriting");
                emailEditText.requestFocus();
                return;
            }
            if (password.isEmpty()) {
                passwordLayout.setError("Iltimos, parolingizni kiriting");
                passwordEditText.requestFocus();
                return;
            }

            // Serverga so‘rov yuborish
            executor.execute(() -> {
                try {
                    String response = customerService.login(email, password);
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.has("error")) {
                        handler.post(() -> {
                            String error = jsonResponse.optString("error");
                            if (error.contains("Noto‘g‘ri email yoki parol")) {
                                emailLayout.setError(error);
                                passwordLayout.setError(error);
                                emailEditText.requestFocus();
                            } else {
                                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        // Ma'lumotlarni SharedPreferences ga saqlash
                        handler.post(() -> {
                            saveUserData(jsonResponse);
                            Toast.makeText(this, "Muvaffaqiyatli kirish", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        });
                    }
                } catch (IOException e) {
                    handler.post(() -> {
                        String error = e.getMessage();
                        if (error.contains("Noto‘g‘ri email yoki parol")) {
                            emailLayout.setError(error);
                            passwordLayout.setError(error);
                            emailEditText.requestFocus();
                        } else {
                            Toast.makeText(this, "Server xatosi: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (Exception e) {
                    handler.post(() -> Toast.makeText(this, "Javobni tahlil qilishda xato: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            });
        });

        signupLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Serverdan qaytgan ma'lumotlarni SharedPreferences ga saqlash.
     */
    private void saveUserData(JSONObject jsonResponse) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("first_name", jsonResponse.optString("first_name", ""));
        editor.putString("last_name", jsonResponse.optString("last_name", ""));
        editor.putString("phone", jsonResponse.optString("phone", ""));
        editor.putString("email", jsonResponse.optString("email", ""));
        editor.putString("gender", jsonResponse.optString("gender", "Male"));
        editor.putInt("birth_year", jsonResponse.optInt("birth_year", 0));
        editor.putString("twitter", jsonResponse.optString("twitter", ""));
        editor.putString("linkedin", jsonResponse.optString("linkedin", ""));
        editor.putString("whatsapp", jsonResponse.optString("whatsapp", ""));
        editor.putString("photo_path", jsonResponse.optString("photo", ""));
        editor.apply();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}