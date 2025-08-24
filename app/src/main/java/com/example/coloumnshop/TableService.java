package com.example.coloumnshop;

import com.google.gson.JsonObject;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.RequestBody;

/**
 * Stollar bilan bog‘liq API so‘rovlarini boshqarish sinfi.
 */
public class TableService {

    /**
     * Yangi stol yaratish uchun so‘rov.
     * @param customerId Mijoz IDsi
     * @param materialType Material turi (Yog‘och, Metall, Beton)
     * @param woodSubtype Yog‘och kichik turi (ixtiyoriy)
     * @param length Stol uzunligi
     * @param thickness Stol qalinligi
     * @param address Manzil
     * @param price Narx
     * @return Server javobi
     * @throws IOException Agar tarmoq xatosi yuzaga kelsa
     */
    public String createTable(int customerId, String materialType, String woodSubtype,
                              double length, double thickness, String address, double price) throws IOException {
        JsonObject data = new JsonObject();
        data.addProperty("material_type", materialType);
        if (woodSubtype != null) {
            data.addProperty("wood_subtype", woodSubtype);
        }
        data.addProperty("length", length);
        data.addProperty("thickness", thickness);
        data.addProperty("address", address);
        data.addProperty("price", price);
        return NetworkUtils.sendRequest("/customers/" + customerId + "/tables", "POST",
                RequestBody.create(data.toString(), MediaType.parse("application/json; charset=utf-8")));
    }

    /**
     * Mijozning stollarini olish uchun so‘rov.
     * @param customerId Mijoz IDsi
     * @return Server javobi
     * @throws IOException Agar tarmoq xatosi yuzaga kelsa
     */
    public String getTables(int customerId) throws IOException {
        return NetworkUtils.sendRequest("/customers/" + customerId + "/tables", "GET", null);
    }
}