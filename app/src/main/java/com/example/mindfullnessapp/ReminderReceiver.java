package com.example.mindfullnessapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // Show a toast notification or any other action when the reminder goes off
        Toast.makeText(context, "It's time for your mindfulness session!", Toast.LENGTH_SHORT).show();
    }
}
