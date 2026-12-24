package com.example.mindfullnessapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MindfulnessApp.db";
    private static final int DATABASE_VERSION = 1;

    // Table for quiz answers and user progress
    private static final String TABLE_PROGRESS = "user_progress";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_STRESS_LEVEL = "stress_level";
    private static final String COLUMN_MEDITATION_TIME = "meditation_time";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_PROGRESS + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_STRESS_LEVEL + " INTEGER," +
                COLUMN_MEDITATION_TIME + " INTEGER)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROGRESS);
        onCreate(db);
    }

    // Insert progress data
    public boolean insertProgress(int stressLevel, int meditationTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STRESS_LEVEL, stressLevel);
        values.put(COLUMN_MEDITATION_TIME, meditationTime);

        long result = db.insert(TABLE_PROGRESS, null, values);
        return result != -1;  // Returns true if inserted successfully
    }

    // Get latest progress data
    public Cursor getProgress() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_PROGRESS + " ORDER BY " + COLUMN_ID + " DESC LIMIT 1", null);
    }
}
