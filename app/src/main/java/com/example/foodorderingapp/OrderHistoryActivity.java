package com.example.foodorderingapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.view.ViewGroup;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import androidx.appcompat.app.AppCompatActivity;

public class OrderHistoryActivity extends AppCompatActivity {



    DatabaseHelper databaseHelper;
    FirebaseFirestore db;
    LinearLayout orderList;
    Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        databaseHelper = new DatabaseHelper(this);
        db = FirebaseFirestore.getInstance();

        orderList = findViewById(R.id.orderList);
        backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> finish());

        displayOrderHistory();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && orderList != null) {
            displayOrderHistory();
        }
    }

    private void displayOrderHistory() {

        orderList.removeAllViews();

        Cursor cursor = databaseHelper.getAllOrders();

        if (cursor == null) {
            showEmptyMessage();
            return;
        }

        if (cursor.getCount() == 0) {
            cursor.close();
            showEmptyMessage();
            return;
        }

        try {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                int pizza = cursor.getInt(
                        cursor.getColumnIndexOrThrow("pizza"));

                int burger = cursor.getInt(
                        cursor.getColumnIndexOrThrow("burger"));

                int paneer = cursor.getInt(
                        cursor.getColumnIndexOrThrow("paneer_pizza"));

                int sandwich = cursor.getInt(
                        cursor.getColumnIndexOrThrow("sandwich"));

                int fries = cursor.getInt(
                        cursor.getColumnIndexOrThrow("fries"));

                int cake = cursor.getInt(
                        cursor.getColumnIndexOrThrow("cake"));

                int totalItems = cursor.getInt(
                        cursor.getColumnIndexOrThrow("total_items"));

                int amount = cursor.getInt(
                        cursor.getColumnIndexOrThrow("total_amount"));

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("order_date"));

                addOrderCard(
                        id, pizza, burger, paneer,
                        sandwich, fries, cake,
                        totalItems, amount, date);
            }
        } finally {
            cursor.close();
        }
    }

    private void addOrderCard(
            int id,
            int pizza,
            int burger,
            int paneer,
            int sandwich,
            int fries,
            int cake,
            int totalItems,
            int amount,
            String date) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);
        card.setBackgroundColor(0xFFFFFFFF);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        cardParams.setMargins(0, 10, 0, 10);
        card.setLayoutParams(cardParams);

        TextView details = new TextView(this);

        StringBuilder text = new StringBuilder();

        text.append("Order #").append(id).append("\n\n");

        appendFood(text, "Margherita Pizza", pizza);
        appendFood(text, "Cheese Burger", burger);
        appendFood(text, "Paneer Pizza", paneer);
        appendFood(text, "Veg Sandwich", sandwich);
        appendFood(text, "French Fries", fries);
        appendFood(text, "Chocolate Cake", cake);

        text.append("\nTotal Items: ").append(totalItems)
                .append("\nTotal Amount: ₹").append(amount)
                .append("\nOrder Date: ").append(date);

        details.setText(text.toString());
        details.setTextSize(16);
        details.setTextColor(0xFF333333);

        card.addView(details);

        Button cancelButton = new Button(this);
        cancelButton.setText("Cancel Order");
        cancelButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        0xFFE65100));

        cancelButton.setTextColor(0xFFFFFFFF);

        cancelButton.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Cancel Order?")
                    .setMessage(
                            "Are you sure you want to cancel Order #" +
                                    id + "?")
                    .setNegativeButton("No", null)
                    .setPositiveButton("Yes, Cancel", (dialog, which) -> {

                        boolean deleted =
                                databaseHelper.deleteOrder(id);

                        if (deleted) {
                            Toast.makeText(this,
                                    "Order cancelled successfully",
                                    Toast.LENGTH_SHORT).show();

                            displayOrderHistory();
                        } else {
                            Toast.makeText(this,
                                    "Unable to cancel order",
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .show();
        });

        card.addView(cancelButton);

        orderList.addView(card);
    }

    private void appendFood(
            StringBuilder text, String name, int quantity) {

        if (quantity > 0) {
            text.append(name)
                    .append(": ")
                    .append(quantity)
                    .append("\n");
        }
    }

    private void showEmptyMessage() {

        TextView empty = new TextView(this);

        empty.setText("No orders yet. Place your first order! 🍔");
        empty.setTextSize(18);
        empty.setPadding(15, 25, 15, 25);
        empty.setTextColor(0xFF555555);

        orderList.addView(empty);
    }
}