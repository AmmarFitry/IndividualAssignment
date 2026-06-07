package com.example.individualassignment; // Change this to your actual app package name

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Setup Settings
    private static final String DATABASE_NAME = "ElectricityBill.db";
    private static final int DATABASE_VERSION = 1;

    // Table and Column Structural Keys
    public static final String TABLE_NAME = "bills";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_MONTH = "month";
    public static final String COLUMN_UNITS = "units";
    public static final String COLUMN_TOTAL_CHARGES = "total_charges";
    public static final String COLUMN_REBATE = "rebate";
    public static final String COLUMN_FINAL_COST = "final_cost";

    // Constructor Context Setup
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Creates the local table automatically on first boot execution
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableQuery = "CREATE TABLE " + TABLE_NAME + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MONTH + " TEXT, "
                + COLUMN_UNITS + " REAL, "
                + COLUMN_TOTAL_CHARGES + " REAL, "
                + COLUMN_REBATE + " REAL, "
                + COLUMN_FINAL_COST + " REAL)";
        db.execSQL(createTableQuery);
    }

    // Handles safe upgrades if database schemas transform
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    /**
     * CREATE Operation: Inserts a fresh calculation tracking record
     */
    public long insertBill(String month, double units, double total, double rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COLUMN_MONTH, month);
        contentValues.put(COLUMN_UNITS, units);
        contentValues.put(COLUMN_TOTAL_CHARGES, total);
        contentValues.put(COLUMN_REBATE, rebate);
        contentValues.put(COLUMN_FINAL_COST, finalCost);

        return db.insert(TABLE_NAME, null, contentValues);
    }

    /**
     * READ Operation: Fetches full cursor matrix to feed into list row elements
     */
    public Cursor getAllBills() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
    }

    /**
     * UPDATE Operation: Overwrites values based on a given record ID match
     */
    public int updateBill(int id, String month, double units, double total, double rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COLUMN_MONTH, month);
        contentValues.put(COLUMN_UNITS, units);
        contentValues.put(COLUMN_TOTAL_CHARGES, total);
        contentValues.put(COLUMN_REBATE, rebate);
        contentValues.put(COLUMN_FINAL_COST, finalCost);

        return db.update(TABLE_NAME, contentValues, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }

    /**
     * DELETE Operation: Destroys a single specific historical tuple out of memory
     */
    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_NAME, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }
}