package com.example.coloumnshop;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Tarmoq so‘rovlarini boshqarish uchun yordamchi sinf.
 */
public class NetworkUtils {
    private static final OkHttpClient client = new OkHttpClient();
    private static final String BASE_URL = "http://10.0.2.2:5000";

    /**
     * Berilgan endpointga so‘rov yuborish.
     * @param endpoint API endpointi (masalan, "/customers")
     * @param method HTTP metodi (GET, POST, PUT, DELETE)
     * @param body So‘rov tanasi (agar kerak bo‘lsa)
     * @return Server javobi yoki xato xabari
     * @throws IOException Agar tarmoq xatosi yuzaga kelsa
     */
    public static String sendRequest(String endpoint, String method, RequestBody body) throws IOException {
        Request.Builder builder = new Request.Builder().url(BASE_URL + endpoint);
        if (method.equals("POST") || method.equals("PUT")) {
            builder.method(method, body);
        } else if (method.equals("GET")) {
            builder.get();
        } else if (method.equals("DELETE")) {
            builder.delete();
        }

        Request request = builder.build();
        try (Response response = client.newCall(request).execute()) {
            return response.body() != null ? response.body().string() : "Javob yo‘q";
        }
    }
}