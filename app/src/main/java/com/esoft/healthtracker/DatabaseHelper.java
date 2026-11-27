package com.esoft.healthtracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HealthTracker.db";
    private static final int DATABASE_VERSION = 3;

    // Health Records Table
    public static final String TABLE_LOGS = "health_records";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_STEPS = "steps";
    public static final String COLUMN_CALORIES = "calories";
    public static final String COLUMN_WATER = "water";
    public static final String COLUMN_WEIGHT = "weight";

    // Users Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_USERNAME = "username";
    public static final String COLUMN_USER_PASSWORD = "password";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create health_records table with id (PK), date, steps, calories, water, weight
        String CREATE_LOGS_TABLE = "CREATE TABLE " + TABLE_LOGS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_DATE + " TEXT UNIQUE, "
                + COLUMN_STEPS + " INTEGER, "
                + COLUMN_CALORIES + " INTEGER, "
                + COLUMN_WATER + " INTEGER, "
                + COLUMN_WEIGHT + " REAL)";
        db.execSQL(CREATE_LOGS_TABLE);

        // Create users table for Login / Register
        String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USER_EMAIL + " TEXT, "
                + COLUMN_USER_USERNAME + " TEXT UNIQUE, "
                + COLUMN_USER_PASSWORD + " TEXT)";
        db.execSQL(CREATE_USER_TABLE);

        // Provide dummy
        insertDummyRecords(db);
    }

    private void insertDummyRecords(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + TABLE_LOGS + " (" + COLUMN_DATE + ", " + COLUMN_STEPS + ", " + COLUMN_CALORIES + ", " + COLUMN_WATER + ", " + COLUMN_WEIGHT + ") VALUES "
                + "('2026-11-24', 6500, 450, 2000, 68.5), "
                + "('2026-11-23', 8200, 520, 2500, 68.8), "
                + "('2026-11-22', 4300, 310, 1500, 69.0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // User Register & Login
    public boolean registerUser(String email, String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_USERNAME, username);
        values.put(COLUMN_USER_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_USERNAME + " = ? AND " + COLUMN_USER_PASSWORD + " = ?",
                new String[]{username, password}, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    // CRUD Operations
    // CREATE / UPDATE
    public boolean saveOrUpdateLog(String date, int steps, int calories, int water, double weight) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_STEPS, steps);
        values.put(COLUMN_CALORIES, calories);
        values.put(COLUMN_WATER, water);
        values.put(COLUMN_WEIGHT, weight);

        int rows = db.update(TABLE_LOGS, values, COLUMN_DATE + " = ?", new String[]{date});
        if (rows == 0) {
            long result = db.insert(TABLE_LOGS, null, values);
            db.close();
            return result != -1;
        }
        db.close();
        return true;
    }

    // READ ALL
    public Cursor getAllLogs() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_LOGS + " ORDER BY " + COLUMN_DATE + " DESC", null);
    }

    // READ BY DATE SEARCH
    public Cursor getLogByDate(String dateQuery) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (dateQuery == null || dateQuery.trim().isEmpty()) {
            return getAllLogs();
        }
        return db.rawQuery("SELECT * FROM " + TABLE_LOGS + " WHERE " + COLUMN_DATE +
                " LIKE ? ORDER BY " + COLUMN_DATE + " DESC", new String[]{"%" + dateQuery + "%"});
    }

    // DELETE
    public void deleteLog(String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_LOGS, COLUMN_DATE + " = ?", new String[]{date});
        db.close();
    }
}
