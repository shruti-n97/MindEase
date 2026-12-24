package com.example.mindfullnessapp;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProgressActivity extends AppCompatActivity {

    private ProgressBar circularProgressBar;
    private TextView tvStressPercentage;
    private TextView reminderText; // Move declaration inside the class
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        // Initialize views and DatabaseHelper
        circularProgressBar = findViewById(R.id.circularProgressBar);
        tvStressPercentage = findViewById(R.id.tv_stress_percentage);  // New TextView for percentage
        LinearLayout btnTakeQuiz = findViewById(R.id.btn_take_quiz);
        reminderText = findViewById(R.id.reminder_text);  // Initialize reminderText here
        loadReminderTime();  // Load the reminder time from SharedPreferences

        dbHelper = new DatabaseHelper(this);

        // Load last stress level from database
        loadLastProgress();

        // Set up button click listener
        btnTakeQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProgressActivity.this, QuestionnaireActivity.class);
                startActivityForResult(intent, 1);  // Start QuestionnaireActivity for result
            }
        });

        // Example: Retrieving the last meditation time from SharedPreferences
        SharedPreferences preferences = getSharedPreferences("MindfulnessPreferences", MODE_PRIVATE);
        long lastMeditationTime = preferences.getLong("lastMeditationTime", 0);
        Toast.makeText(this, "Last Meditation Time: " + lastMeditationTime, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            // Retrieve the stress level from the returned Intent
            int stressLevel = data.getIntExtra("stressLevel", 0);
            updateProgressBar(stressLevel);
            Toast.makeText(this, "Stress Level: " + stressLevel + "%", Toast.LENGTH_SHORT).show();

            // Store in SQLite database
            dbHelper.insertProgress(stressLevel, 30);  // Example meditation time (replace with real data)
        }
    }

    // Method to update the circular progress bar with animation and show percentage in TextView
    private void updateProgressBar(int stressLevel) {
        // Animate the progress bar
        ObjectAnimator animation = ObjectAnimator.ofInt(circularProgressBar, "progress", 0, stressLevel);
        animation.setDuration(1000); // Duration in milliseconds
        animation.start();

        // Set the stress percentage in the TextView
        tvStressPercentage.setText(stressLevel + "%");
    }

    // Load the last saved progress from the database
    private void loadLastProgress() {
        Cursor cursor = dbHelper.getProgress();
        if (cursor.moveToFirst()) {
            @SuppressLint("Range") int lastStressLevel = cursor.getInt(cursor.getColumnIndex("stress_level"));
            updateProgressBar(lastStressLevel);
        }
    }

    private void loadReminderTime() {
        SharedPreferences sharedPreferences = getSharedPreferences("MindfulnessAppPrefs", Context.MODE_PRIVATE);
        int hour = sharedPreferences.getInt("reminderHour", -1);
        int minute = sharedPreferences.getInt("reminderMinute", -1);
        if (hour != -1 && minute != -1) {
            reminderText.setText("Reminder: " + hour + ":" + String.format("%02d", minute));
        } else {
            reminderText.setText("No reminder set");
        }
    }
}
