package com.example.mindfullnessapp;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.TimePicker;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class TypeSelectionActivity extends AppCompatActivity {

    private Button btnSetReminder;
    private TextView reminderTimeText;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_type_selection);

        btnSetReminder = findViewById(R.id.btn_set_reminder);
        reminderTimeText = findViewById(R.id.reminder_time_text);
        sharedPreferences = getSharedPreferences("MindfulnessAppPrefs", Context.MODE_PRIVATE);


        findViewById(R.id.meditation_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TypeSelectionActivity.this, MeditationActivity.class);
                startActivity(intent);
            }
        });

        findViewById(R.id.breathing_button).setOnClickListener(v ->
                startActivity(new Intent(TypeSelectionActivity.this, BreathingActivity.class)));

        findViewById(R.id.exercise_button).setOnClickListener(v ->
                startActivity(new Intent(TypeSelectionActivity.this, ExerciseActivity.class)));


        // Load the existing reminder time from SharedPreferences
        loadReminderTime();

        // Set up the button to select a reminder time
        btnSetReminder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePickerDialog();
            }
        });

        findViewById(R.id.btn_progress).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TypeSelectionActivity.this, ProgressActivity.class);
                startActivity(intent);
            }
        });
    }

    private void showTimePickerDialog() {
        // Get the current time to pre-fill the TimePicker
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                setReminder(hourOfDay, minute);
            }
        }, hour, minute, true);
        timePickerDialog.show();
    }

    private void setReminder(int hour, int minute) {
        // Save the selected time in SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("reminderHour", hour);
        editor.putInt("reminderMinute", minute);
        editor.apply();

        // Set up the AlarmManager to trigger the reminder
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        Intent intent = new Intent(this, ReminderReceiver.class); // ReminderReceiver is a BroadcastReceiver
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }

        reminderTimeText.setText("Reminder set for: " + hour + ":" + String.format("%02d", minute));
    }

    private void loadReminderTime() {
        int hour = sharedPreferences.getInt("reminderHour", -1);
        int minute = sharedPreferences.getInt("reminderMinute", -1);
        if (hour != -1 && minute != -1) {
            reminderTimeText.setText("Reminder set for: " + hour + ":" + String.format("%02d", minute));
        } else {
            reminderTimeText.setText("No reminder set");
        }
    }
}
