package com.example.foodorderingapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Foodie.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_ORDERS = "orders";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_ORDERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "pizza INTEGER DEFAULT 0, " +
                "burger INTEGER DEFAULT 0, " +
                "paneer_pizza INTEGER DEFAULT 0, " +
                "sandwich INTEGER DEFAULT 0, " +
                "fries INTEGER DEFAULT 0, " +
                "cake INTEGER DEFAULT 0, " +
                "total_items INTEGER, " +
                "total_amount INTEGER, " +
                "order_date TEXT)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE orders ADD COLUMN paneer_pizza INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE orders ADD COLUMN sandwich INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE orders ADD COLUMN fries INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE orders ADD COLUMN cake INTEGER DEFAULT 0");
        }
    }

    // Save all food items
    public boolean insertOrder(
            int pizza,
            int burger,
            int paneerPizza,
            int sandwich,
            int fries,
            int cake,
            int totalItems,
            int totalAmount,
            String orderDate) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("pizza", pizza);
        values.put("burger", burger);
        values.put("paneer_pizza", paneerPizza);
        values.put("sandwich", sandwich);
        values.put("fries", fries);
        values.put("cake", cake);
        values.put("total_items", totalItems);
        values.put("total_amount", totalAmount);
        values.put("order_date", orderDate);

        long result = db.insert(TABLE_ORDERS, null, values);

        db.close();

        return result != -1;
    }

    // Keep compatibility with the earlier checkout code
    public boolean insertOrder(
            int pizza,
            int burger,
            int totalItems,
            int totalAmount,
            String orderDate) {

        return insertOrder(
                pizza, burger, 0, 0, 0, 0,
                totalItems, totalAmount, orderDate);
    }

    // Display all orders
    public Cursor getAllOrders() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM orders ORDER BY id DESC",
                null);
    }

    // Cancel an order using its ID
    public boolean deleteOrder(int orderId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_ORDERS,
                "id = ?",
                new String[]{String.valueOf(orderId)}
        );

        db.close();

        return result > 0;
    }
}