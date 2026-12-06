package com.example.foodorderingapp;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.text.Editable;
import android.text.TextWatcher;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    FirebaseFirestore db;

    TextView cartCount, totalAmount, cartDetails;
    TextView[] foodItems;

    EditText searchFood;

    Button[] addButtons;
    Button[] removeButtons;

    Button viewCart, checkout, orderHistoryButton;

    DatabaseHelper databaseHelper;

    String[] foodNames = {
            "Margherita Pizza",
            "Cheese Burger",
            "Paneer Pizza",
            "Veg Sandwich",
            "French Fries",
            "Chocolate Cake"
    };

    int[] prices = {199, 149, 249, 99, 89, 129};
    int[] quantities = new int[6];

    int totalItems = 0;
    int totalPrice = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        db=FirebaseFirestore.getInstance();

        databaseHelper = new DatabaseHelper(this);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(bars.left, bars.top,
                            bars.right, bars.bottom);

                    return insets;
                });

        cartCount = findViewById(R.id.cartCount);
        totalAmount = findViewById(R.id.totalAmount);
        cartDetails = findViewById(R.id.cartDetails);
        searchFood = findViewById(R.id.searchFood);

        foodItems = new TextView[]{
                findViewById(R.id.pizzaItem),
                findViewById(R.id.burgerItem),
                findViewById(R.id.paneerPizzaItem),
                findViewById(R.id.sandwichItem),
                findViewById(R.id.friesItem),
                findViewById(R.id.cakeItem)
        };

        addButtons = new Button[]{
                findViewById(R.id.addPizza),
                findViewById(R.id.addBurger),
                findViewById(R.id.addPaneerPizza),
                findViewById(R.id.addSandwich),
                findViewById(R.id.addFries),
                findViewById(R.id.addCake)
        };

        removeButtons = new Button[]{
                findViewById(R.id.removePizza),
                findViewById(R.id.removeBurger),
                findViewById(R.id.removePaneerPizza),
                findViewById(R.id.removeSandwich),
                findViewById(R.id.removeFries),
                findViewById(R.id.removeCake)
        };

        viewCart = findViewById(R.id.viewCart);
        checkout = findViewById(R.id.checkout);
        orderHistoryButton =
                findViewById(R.id.orderHistoryButton);

        for (int i = 0; i < 6; i++) {
            final int index = i;

            addButtons[i].setOnClickListener(v -> {
                quantities[index]++;
                updateCart();

                Toast.makeText(this,
                        foodNames[index] + " added!",
                        Toast.LENGTH_SHORT).show();
            });

            removeButtons[i].setOnClickListener(v -> {
                if (quantities[index] > 0) {
                    quantities[index]--;
                    updateCart();
                } else {
                    Toast.makeText(this,
                            "No " + foodNames[index] + " to remove",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        viewCart.setOnClickListener(v -> showCart());

        checkout.setOnClickListener(v -> placeOrder());

        orderHistoryButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    OrderHistoryActivity.class);

            startActivity(intent);
        });

        searchFood.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start,
                    int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start,
                    int before, int count) {

                String search = s.toString()
                        .trim().toLowerCase(Locale.ROOT);

                for (int i = 0; i < 6; i++) {
                    boolean visible =
                            foodNames[i].toLowerCase(Locale.ROOT)
                                    .contains(search);

                    foodItems[i].setVisibility(
                            visible ? View.VISIBLE : View.GONE);

                    addButtons[i].setVisibility(
                            visible ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        updateCart();
    }

    private void updateCart() {

        totalItems = 0;
        totalPrice = 0;

        StringBuilder details = new StringBuilder();

        for (int i = 0; i < 6; i++) {

            totalItems += quantities[i];
            totalPrice += quantities[i] * prices[i];

            if (quantities[i] > 0) {
                details.append(foodNames[i])
                        .append(": ")
                        .append(quantities[i])
                        .append(" x ₹")
                        .append(prices[i])
                        .append(" = ₹")
                        .append(quantities[i] * prices[i])
                        .append("\n");
            }
        }

        cartCount.setText("Cart (" + totalItems + ") 🛒");
        totalAmount.setText("Total: ₹" + totalPrice);

        if (totalItems == 0) {
            cartDetails.setText("Your cart is empty");
        } else {
            details.append("\nTotal Items: ").append(totalItems)
                    .append("\nTotal Amount: ₹").append(totalPrice);

            cartDetails.setText(details.toString());
        }
    }

    private void showCart() {

        if (totalItems == 0) {
            Toast.makeText(this, "Your cart is empty",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Shopping Cart 🛒")
                .setMessage(cartDetails.getText().toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private void placeOrder() {

        if (totalItems == 0) {
            Toast.makeText(this, "Please add food first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String orderDate = new SimpleDateFormat(
                "dd-MM-yyyy HH:mm",
                Locale.getDefault()).format(new Date());

        // Prepare order details for Firestore
        Map<String, Object> order = new HashMap<>();
        Map<String, Object> items = new HashMap<>();

        for (int i = 0; i < 6; i++) {
            if (quantities[i] > 0) {
                Map<String, Object> food = new HashMap<>();
                food.put("quantity", quantities[i]);
                food.put("price", prices[i]);

                items.put(foodNames[i], food);
            }
        }

        order.put("items", items);
        order.put("totalItems", totalItems);
        order.put("totalPrice", totalPrice);
        order.put("orderDate", orderDate);
        order.put("status", "Placed");

        // Save order in Firebase Firestore
        db.collection("orders")
                .add(order)
                .addOnSuccessListener(documentReference -> {

                    // Also save in existing local database
                    boolean saved = databaseHelper.insertOrder(
                            quantities[0],
                            quantities[1],
                            quantities[2],
                            quantities[3],
                            quantities[4],
                            quantities[5],
                            totalItems,
                            totalPrice,
                            orderDate
                    );

                    if (!saved) {
                        Toast.makeText(this,
                                "Order saved online, but local history failed",
                                Toast.LENGTH_LONG).show();
                    }

                    StringBuilder orderDetails =
                            new StringBuilder("Order placed successfully! 🎉\n\n");

                    for (int i = 0; i < 6; i++) {
                        if (quantities[i] > 0) {
                            orderDetails.append(foodNames[i])
                                    .append(": ")
                                    .append(quantities[i])
                                    .append("\n");
                        }
                    }

                    orderDetails.append("\nTotal Items: ")
                            .append(totalItems)
                            .append("\nTotal Amount: ₹")
                            .append(totalPrice)
                            .append("\nOrder Date: ")
                            .append(orderDate);

                    new AlertDialog.Builder(this)
                            .setTitle("Order Confirmation")
                            .setMessage(orderDetails.toString())
                            .setPositiveButton("Done", (dialog, which) -> {
                                quantities = new int[6];
                                updateCart();

                                Toast.makeText(this,
                                        "Order saved successfully!",
                                        Toast.LENGTH_LONG).show();
                            })
                            .show();

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this,
                            "Firebase error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}