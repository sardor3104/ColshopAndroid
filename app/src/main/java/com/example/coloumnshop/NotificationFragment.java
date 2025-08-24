package com.example.coloumnshop;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Jadval buyurtma qo‘shish uchun NotificationFragment.
 */
public class NotificationFragment extends Fragment {
    private TextInputLayout phoneLayout, dimensionsLayout, quantityLayout, priceLayout, addressLayout, additionalInfoLayout;
    private TextInputEditText phoneEditText, dimensionsEditText, quantityEditText, priceEditText, addressEditText, additionalInfoEditText;
    private Spinner tableTypeSpinner;
    private Button submitButton;
    private SharedPreferences preferences;
    private final CustomerService customerService = new CustomerService();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notification, container, false);

        // UI elementlarini bog‘lash
        phoneLayout = view.findViewById(R.id.phone_layout);
        dimensionsLayout = view.findViewById(R.id.dimensions_layout);
        quantityLayout = view.findViewById(R.id.quantity_layout);
        priceLayout = view.findViewById(R.id.price_layout);
        addressLayout = view.findViewById(R.id.address_layout);
        additionalInfoLayout = view.findViewById(R.id.additional_info_layout);

        phoneEditText = view.findViewById(R.id.phone);
        dimensionsEditText = view.findViewById(R.id.dimensions);
        quantityEditText = view.findViewById(R.id.quantity);
        priceEditText = view.findViewById(R.id.price);
        addressEditText = view.findViewById(R.id.address);
        additionalInfoEditText = view.findViewById(R.id.additional_info);

        tableTypeSpinner = view.findViewById(R.id.table_type);
        submitButton = view.findViewById(R.id.add_table_button);

        // SharedPreferences dan telefon raqamini olish
        preferences = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String savedPhone = preferences.getString("phone", "");
        phoneEditText.setText(savedPhone);

        // Spinner uchun stalba turlari
        String[] tableTypes = {"yogoch", "metall", "beton"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, tableTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tableTypeSpinner.setAdapter(adapter);

        submitButton.setOnClickListener(v -> {
            String phone = phoneEditText.getText().toString().trim();
            String tableType = tableTypeSpinner.getSelectedItem().toString();
            String dimensions = dimensionsEditText.getText().toString().trim();
            String quantityStr = quantityEditText.getText().toString().trim();
            String priceStr = priceEditText.getText().toString().trim();
            String address = addressEditText.getText().toString().trim();
            String additionalInfo = additionalInfoEditText.getText().toString().trim();

            // Log kiruvchi ma'lumotlar
            System.out.println("Kiritilgan ma'lumotlar: phone=" + phone + ", tableType=" + tableType +
                    ", dimensions=" + dimensions + ", quantity=" + quantityStr + ", price=" + priceStr +
                    ", address=" + address + ", additionalInfo=" + additionalInfo);

            // Maydonlarni tekshirish
            clearErrors();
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
            if (dimensions.isEmpty()) {
                dimensionsLayout.setError("O‘lchamlar bo‘sh bo‘lmasligi kerak");
                dimensionsEditText.requestFocus();
                return;
            }
            if (!dimensions.matches("\\d+x\\d+x\\d+(\\.\\d+)?")) {
                dimensionsLayout.setError("O‘lchamlar to‘g‘ri formatda bo‘lishi kerak (masalan, 2x1x0.5)");
                dimensionsEditText.requestFocus();
                return;
            }
            if (quantityStr.isEmpty()) {
                quantityLayout.setError("Miqdor bo‘sh bo‘lmasligi kerak");
                quantityEditText.requestFocus();
                return;
            }
            int quantity;
            try {
                quantity = Integer.parseInt(quantityStr);
                if (quantity <= 0) {
                    quantityLayout.setError("Miqdor musbat bo‘lishi kerak");
                    quantityEditText.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                quantityLayout.setError("Miqdor raqam bo‘lishi kerak");
                quantityEditText.requestFocus();
                return;
            }
            if (priceStr.isEmpty()) {
                priceLayout.setError("Narx bo‘sh bo‘lmasligi kerak");
                priceEditText.requestFocus();
                return;
            }
            float price;
            try {
                price = Float.parseFloat(priceStr);
                if (price <= 0) {
                    priceLayout.setError("Narx musbat bo‘lishi kerak");
                    priceEditText.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                priceLayout.setError("Narx raqam bo‘lishi kerak");
                priceEditText.requestFocus();
                return;
            }
            if (address.isEmpty()) {
                addressLayout.setError("Manzil bo‘sh bo‘lmasligi kerak");
                addressEditText.requestFocus();
                return;
            }

            // Serverga so‘rov yuborish
            executor.execute(() -> {
                try {
                    String response = customerService.createTable(phone, tableType, dimensions, quantity, price, address, additionalInfo);
                    JSONObject jsonResponse = new JSONObject(response);
                    if (jsonResponse.has("error")) {
                        handler.post(() -> {
                            String error = jsonResponse.optString("error");
                            if (error.contains("Telefon raqami topilmadi")) {
                                phoneLayout.setError(error);
                                phoneEditText.requestFocus();
                            } else if (error.contains("Stalba turi")) {
                                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(requireContext(), "Xato: " + error, Toast.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        handler.post(() -> {
                            Toast.makeText(requireContext(), "Jadval muvaffaqiyatli qo‘shildi", Toast.LENGTH_SHORT).show();
                            // Formani tozalash
                            clearForm();
                        });
                    }
                } catch (IOException e) {
                    handler.post(() -> {
                        String error = e.getMessage();
                        if (error.contains("Telefon raqami topilmadi")) {
                            phoneLayout.setError(error);
                            phoneEditText.requestFocus();
                        } else {
                            Toast.makeText(requireContext(), "Server xatosi: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (Exception e) {
                    handler.post(() -> Toast.makeText(requireContext(), "Javobni tahlil qilishda xato: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            });
        });

        return view;
    }

    private void clearErrors() {
        phoneLayout.setError(null);
        dimensionsLayout.setError(null);
        quantityLayout.setError(null);
        priceLayout.setError(null);
        addressLayout.setError(null);
        additionalInfoLayout.setError(null);
    }

    private void clearForm() {
        dimensionsEditText.setText("");
        quantityEditText.setText("");
        priceEditText.setText("");
        addressEditText.setText("");
        additionalInfoEditText.setText("");
        tableTypeSpinner.setSelection(0);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}