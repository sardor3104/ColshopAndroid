package com.example.coloumnshop;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Buyurtmalar ro‘yxatini ko‘rsatadigan HomeFragment.
 */
public class HomeFragment extends Fragment {
    private RecyclerView recyclerView;
    private TextView noOrdersText;
    private TableAdapter tableAdapter;
    private List<Table> tableList;
    private SharedPreferences preferences;
    private final CustomerService customerService = new CustomerService();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // UI elementlarini bog‘lash
        recyclerView = view.findViewById(R.id.recycler_view);
        noOrdersText = view.findViewById(R.id.no_orders_text);

        // RecyclerView sozlamalari
        tableList = new ArrayList<>();
        tableAdapter = new TableAdapter(tableList, this::onBuyClicked);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(tableAdapter);

        // Barcha buyurtmalarni olish
        loadAllTables();

        return view;
    }

    private void loadAllTables() {
        executor.execute(() -> {
            try {
                String response = customerService.getAllTables();
                JSONObject jsonResponse = new JSONObject(response);
                if (jsonResponse.has("error")) {
                    handler.post(() -> {
                        noOrdersText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                        Toast.makeText(requireContext(), "Xato: " + jsonResponse.optString("error"), Toast.LENGTH_LONG).show();
                    });
                    return;
                }

                JSONArray tablesArray = jsonResponse.getJSONArray("tables");
                List<Table> newTables = new ArrayList<>();
                for (int i = 0; i < tablesArray.length(); i++) {
                    JSONObject tableJson = tablesArray.getJSONObject(i);
                    Table table = new Table(
                            tableJson.getInt("id"),
                            tableJson.getString("phone"),
                            tableJson.getString("table_type"),
                            tableJson.getString("dimensions"),
                            tableJson.getInt("quantity"),
                            (float) tableJson.getDouble("price"),
                            tableJson.getString("address"),
                            tableJson.getString("additional_info"),
                            tableJson.getString("order_date")
                    );
                    newTables.add(table);
                }

                handler.post(() -> {
                    tableList.clear();
                    tableList.addAll(newTables);
                    tableAdapter.notifyDataSetChanged();
                    if (tableList.isEmpty()) {
                        noOrdersText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        noOrdersText.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                });

            } catch (IOException e) {
                handler.post(() -> {
                    noOrdersText.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), "Server xatosi: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            } catch (Exception e) {
                handler.post(() -> {
                    noOrdersText.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), "Ma'lumotlarni o‘qishda xato: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void onBuyClicked(Table table) {
        int newQuantity = table.quantity - 1;
        executor.execute(() -> {
            try {
                String response = customerService.updateTableQuantity(table.id, newQuantity);
                JSONObject jsonResponse = new JSONObject(response);
                if (jsonResponse.has("error")) {
                    handler.post(() -> Toast.makeText(requireContext(), "Xato: " + jsonResponse.optString("error"), Toast.LENGTH_LONG).show());
                    return;
                }

                handler.post(() -> {
                    if (newQuantity == 0) {
                        tableList.remove(table);
                        Toast.makeText(requireContext(), "Buyurtma o‘chirildi", Toast.LENGTH_SHORT).show();
                    } else {
                        table.quantity = newQuantity;
                        Toast.makeText(requireContext(), "Miqdor yangilandi: " + newQuantity, Toast.LENGTH_SHORT).show();
                    }
                    tableAdapter.notifyDataSetChanged();
                    if (tableList.isEmpty()) {
                        noOrdersText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    }
                });

            } catch (IOException e) {
                handler.post(() -> Toast.makeText(requireContext(), "Server xatosi: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                handler.post(() -> Toast.makeText(requireContext(), "Javobni tahlil qilishda xato: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    // Table modeli
    public static class Table {
        public int id;
        public String phone;
        public String tableType;
        public String dimensions;
        public int quantity;
        public float price;
        public String address;
        public String additionalInfo;
        public String orderDate;

        public Table(int id, String phone, String tableType, String dimensions, int quantity,
                     float price, String address, String additionalInfo, String orderDate) {
            this.id = id;
            this.phone = phone;
            this.tableType = tableType;
            this.dimensions = dimensions;
            this.quantity = quantity;
            this.price = price;
            this.address = address;
            this.additionalInfo = additionalInfo;
            this.orderDate = orderDate;
        }
    }

    // RecyclerView Adapter
    private static class TableAdapter extends RecyclerView.Adapter<TableAdapter.ViewHolder> {
        private final List<Table> tables;
        private final OnBuyClickListener buyClickListener;
        private final SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS");
        private final SimpleDateFormat outputFormat = new SimpleDateFormat("dd.MM.yyyy");

        interface OnBuyClickListener {
            void onBuyClicked(Table table);
        }

        public TableAdapter(List<Table> tables, OnBuyClickListener buyClickListener) {
            this.tables = tables;
            this.buyClickListener = buyClickListener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_table, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Table table = tables.get(position);
            holder.idText.setText("ID: " + table.id);
            holder.phoneText.setText("Telefon: " + table.phone);
            holder.tableTypeText.setText("Turi: " + table.tableType);
            holder.dimensionsText.setText("O‘lchamlar: " + table.dimensions);
            holder.quantityText.setText("Miqdor: " + table.quantity);
            holder.priceText.setText("Narx: " + table.price);
            holder.addressText.setText("Manzil: " + table.address);
            holder.additionalInfoText.setText("Qo‘shimcha: " + (table.additionalInfo.isEmpty() ? "Yo‘q" : table.additionalInfo));

            // Sana formatini oddiyroq qilish
            try {
                Date date = inputFormat.parse(table.orderDate);
                String formattedDate = outputFormat.format(date);
                holder.orderDateText.setText("Sana: " + formattedDate);
            } catch (Exception e) {
                holder.orderDateText.setText("Sana: " + table.orderDate); // Xato bo‘lsa, xom sanani ko‘rsatish
            }

            holder.buyButton.setOnClickListener(v -> buyClickListener.onBuyClicked(table));
        }

        @Override
        public int getItemCount() {
            return tables.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView idText, phoneText, tableTypeText, dimensionsText, quantityText, priceText, addressText, additionalInfoText, orderDateText;
            Button buyButton;

            ViewHolder(View itemView) {
                super(itemView);
                idText = itemView.findViewById(R.id.id_text);
                phoneText = itemView.findViewById(R.id.phone_text);
                tableTypeText = itemView.findViewById(R.id.table_type_text);
                dimensionsText = itemView.findViewById(R.id.dimensions_text);
                quantityText = itemView.findViewById(R.id.quantity_text);
                priceText = itemView.findViewById(R.id.price_text);
                addressText = itemView.findViewById(R.id.address_text);
                additionalInfoText = itemView.findViewById(R.id.additional_info_text);
                orderDateText = itemView.findViewById(R.id.order_date_text);
                buyButton = itemView.findViewById(R.id.buy_button);
            }
        }
    }
}