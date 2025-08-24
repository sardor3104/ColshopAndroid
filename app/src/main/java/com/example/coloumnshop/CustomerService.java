package com.example.coloumnshop;

import org.json.JSONObject;
import java.io.File;
import java.io.IOException;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Server bilan HTTP so‘rovlar orqali aloqa qiluvchi xizmat sinfi.
 */
public class CustomerService {
    private static final String BASE_URL = "http://10.0.2.2:5000"; // Emulator uchun
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Yangi foydalanuvchi yaratish (POST /customers).
     */
    public String createCustomer(String firstName, String lastName, String phone, String email,
                                 String gender, int birthYear, String photoPath, String password) throws IOException {
        MultipartBody.Builder builder = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("first_name", firstName)
                .addFormDataPart("last_name", lastName)
                .addFormDataPart("phone", phone)
                .addFormDataPart("email", email)
                .addFormDataPart("gender", gender)
                .addFormDataPart("birth_year", String.valueOf(birthYear))
                .addFormDataPart("password", password);

        if (photoPath != null && !photoPath.isEmpty()) {
            File file = new File(photoPath);
            if (file.exists()) {
                builder.addFormDataPart("photo", file.getName(),
                        RequestBody.create(file, MediaType.parse("image/jpeg")));
            } else {
                System.out.println("Rasm fayli topilmadi: " + photoPath);
            }
        }

        RequestBody requestBody = builder.build();
        System.out.println("Yuborilayotgan ma'lumotlar: firstName=" + firstName + ", lastName=" + lastName +
                ", phone=" + phone + ", email=" + email + ", gender=" + gender + ", birthYear=" + birthYear +
                ", password=" + password + ", photoPath=" + photoPath);

        Request request = new Request.Builder()
                .url(BASE_URL + "/customers")
                .post(requestBody)
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "{}";
            System.out.println("Server javobi (createCustomer): code=" + response.code() + ", body=" + responseBody);
            if (!response.isSuccessful()) {
                try {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    String error = jsonResponse.optString("error", "Noma'lum server xatosi");
                    throw new IOException(error + " (HTTP " + response.code() + ")");
                } catch (Exception e) {
                    throw new IOException("Server xatosi: " + response.code() + " " + response.message());
                }
            }
            return responseBody;
        }
    }

    /**
     * Foydalanuvchi kirishi (POST /login).
     */
    public String login(String email, String password) throws IOException {
        JSONObject json = new JSONObject();
        try {
            json.put("email", email);
            json.put("password", password);
        } catch (Exception e) {
            throw new IOException("JSON yaratishda xato: " + e.getMessage());
        }

        String jsonString = json.toString();
        System.out.println("Yuborilayotgan JSON (login): " + jsonString);
        RequestBody body = RequestBody.create(jsonString, JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/login")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "{}";
            System.out.println("Server javobi (login): code=" + response.code() + ", body=" + responseBody);
            if (!response.isSuccessful()) {
                try {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    String error = jsonResponse.optString("error", "Noma'lum server xatosi");
                    throw new IOException(error + " (HTTP " + response.code() + ")");
                } catch (Exception e) {
                    throw new IOException("Server xatosi: " + response.code() + " " + response.message());
                }
            }
            return responseBody;
        }
    }

    /**
     * Jadval buyurtma qo‘shish (POST /tables).
     */
    public String createTable(String phone, String tableType, String dimensions, int quantity,
                              float price, String address, String additionalInfo) throws IOException {
        JSONObject json = new JSONObject();
        try {
            json.put("phone", phone);
            json.put("table_type", tableType.toLowerCase());
            json.put("dimensions", dimensions);
            json.put("quantity", quantity);
            json.put("price", price);
            json.put("address", address);
            if (additionalInfo != null && !additionalInfo.trim().isEmpty()) {
                json.put("additional_info", additionalInfo);
            }
        } catch (Exception e) {
            throw new IOException("JSON yaratishda xato: " + e.getMessage());
        }

        String jsonString = json.toString();
        System.out.println("Yuborilayotgan JSON (createTable): " + jsonString);
        RequestBody body = RequestBody.create(jsonString, JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/tables")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "{}";
            System.out.println("Server javobi (createTable): code=" + response.code() + ", body=" + responseBody);
            if (!response.isSuccessful()) {
                try {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    String error = jsonResponse.optString("error", "Noma'lum server xatosi");
                    throw new IOException(error + " (HTTP " + response.code() + ")");
                } catch (Exception e) {
                    throw new IOException("Server xatosi: " + response.code() + " " + response.message());
                }
            }
            return responseBody;
        }
    }

    /**
     * Foydalanuvchi buyurtmalarini olish (GET /tables/<phone>).
     */
    public String getTables(String phone) throws IOException {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IOException("Telefon raqami bo‘sh bo‘lmasligi kerak");
        }

        String url = BASE_URL + "/tables/" + phone;
        System.out.println("So‘rov yuborilmoqda (getTables): url=" + url);
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "{}";
            System.out.println("Server javobi (getTables): code=" + response.code() + ", body=" + responseBody);
            if (!response.isSuccessful()) {
                try {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    String error = jsonResponse.optString("error", "Noma'lum server xatosi");
                    throw new IOException(error + " (HTTP " + response.code() + ")");
                } catch (Exception e) {
                    throw new IOException("Server xatosi: " + response.code() + " " + response.message());
                }
            }
            return responseBody;
        }
    }

    /**
     * Barcha buyurtmalarni olish (GET /tables).
     */
    public String getAllTables() throws IOException {
        String url = BASE_URL + "/tables";
        System.out.println("So‘rov yuborilmoqda (getAllTables): url=" + url);
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "{}";
            System.out.println("Server javobi (getAllTables): code=" + response.code() + ", body=" + responseBody);
            if (!response.isSuccessful()) {
                try {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    String error = jsonResponse.optString("error", "Noma'lum server xatosi");
                    throw new IOException(error + " (HTTP " + response.code() + ")");
                } catch (Exception e) {
                    throw new IOException("Server xatosi: " + response.code() + " " + response.message());
                }
            }
            return responseBody;
        }
    }

    /**
     * Buyurtma miqdorini yangilash (PATCH /tables/<id>).
     */
    public String updateTableQuantity(int id, int quantity) throws IOException {
        JSONObject json = new JSONObject();
        try {
            json.put("quantity", quantity);
        } catch (Exception e) {
            throw new IOException("JSON yaratishda xato: " + e.getMessage());
        }

        String jsonString = json.toString();
        System.out.println("Yuborilayotgan JSON (updateTableQuantity): id=" + id + ", json=" + jsonString);
        RequestBody body = RequestBody.create(jsonString, JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/tables/" + id)
                .patch(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "{}";
            System.out.println("Server javobi (updateTableQuantity): code=" + response.code() + ", body=" + responseBody);
            if (!response.isSuccessful()) {
                try {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    String error = jsonResponse.optString("error", "Noma'lum server xatosi");
                    throw new IOException(error + " (HTTP " + response.code() + ")");
                } catch (Exception e) {
                    throw new IOException("Server xatosi: " + response.code() + " " + response.message());
                }
            }
            return responseBody;
        }
    }

    /**
     * Buyurtma o‘chirish (DELETE /tables/<id>).
     */
    public String deleteTable(int id) throws IOException {
        System.out.println("So‘rov yuborilmoqda (deleteTable): id=" + id);
        Request request = new Request.Builder()
                .url(BASE_URL + "/tables/" + id)
                .delete()
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "{}";
            System.out.println("Server javobi (deleteTable): code=" + response.code() + ", body=" + responseBody);
            if (!response.isSuccessful()) {
                try {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    String error = jsonResponse.optString("error", "Noma'lum server xatosi");
                    throw new IOException(error + " (HTTP " + response.code() + ")");
                } catch (Exception e) {
                    throw new IOException("Server xatosi: " + response.code() + " " + response.message());
                }
            }
            return responseBody;
        }
    }
}