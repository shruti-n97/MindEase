package com.example.mindfullnessapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class ExerciseActivity extends AppCompatActivity {
    private static final int SESSION_SECONDS = 150;
    private static final int[] STARTS = {0, 30, 40, 70, 80, 110, 120};
    private static final int[] ENDS = {30, 40, 70, 80, 110, 120, 150};
    private static final String[] TITLES = {
            "Shoulder rolls", "Take a breath", "Reach and lengthen", "Take a breath",
            "Seated march", "Take a breath", "Gentle seated twist"
    };
    private static final String[] DETAILS = {
            "Sit or stand tall. Slowly circle your shoulders back, then forward.",
            "Relax your arms and let your breathing settle before the next move.",
            "Reach both arms comfortably overhead, then lower them with control.",
            "Let your shoulders soften. Keep the movement easy and unhurried.",
            "Lift one knee at a time in a gentle march. Stay seated if you prefer.",
            "Pause, release any tension, and get comfortable for the final move.",
            "With feet grounded, turn your chest slightly to each side. Keep it gentle."
    };
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView title;
    private TextView detail;
    private TextView timer;
    private TextView step;
    private TextView startButton;
    private int elapsed;
    private boolean running;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!running) return;
            if (elapsed >= SESSION_SECONDS) {
                running = false;
                title.setText("Session complete");
                detail.setText("Nice work making a little space to move. Take your time before you go on.");
                timer.setText("02:30");
                step.setText("YOU DID IT");
                startButton.setText("Start again");
                return;
            }
            int index = 0;
            while (index < STARTS.length - 1 && elapsed >= ENDS[index]) index++;
            title.setText(TITLES[index]);
            detail.setText(DETAILS[index]);
            timer.setText(formatTime(ENDS[index] - elapsed));
            step.setText(String.format(Locale.getDefault(), "MOVE %d OF 4  ·  %s", Math.min(index / 2 + 1, 4),
                    index % 2 == 1 ? "REST" : "EASY PACE"));
            elapsed++;
            handler.postDelayed(this, 1000);
        }
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise);
        title = findViewById(R.id.exercise_move_title);
        detail = findViewById(R.id.exercise_move_detail);
        timer = findViewById(R.id.exercise_timer);
        step = findViewById(R.id.exercise_step);
        startButton = findViewById(R.id.exercise_start);
        findViewById(R.id.exercise_back).setOnClickListener(v -> finish());
        startButton.setOnClickListener(v -> toggleSession());
        findViewById(R.id.exercise_reset).setOnClickListener(v -> resetSession());
    }

    private void toggleSession() {
        if (elapsed >= SESSION_SECONDS) elapsed = 0;
        running = !running;
        startButton.setText(running ? "Pause session" : "Continue session");
        if (running) handler.post(tick); else handler.removeCallbacks(tick);
    }

    private void resetSession() {
        running = false;
        handler.removeCallbacks(tick);
        elapsed = 0;
        title.setText("Shoulder rolls");
        detail.setText(DETAILS[0]);
        timer.setText("00:30");
        step.setText("MOVE 1 OF 4  ·  EASY PACE");
        startButton.setText("Start moving");
    }

    private String formatTime(int seconds) {
        return String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
