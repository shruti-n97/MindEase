package com.example.mindfullnessapp;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class BreathingActivity extends AppCompatActivity {
    private static final int SESSION_SECONDS = 120;
    private static final int CYCLE_SECONDS = 12;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView phaseText;
    private TextView timerText;
    private TextView cycleText;
    private TextView actionButton;
    private View orb;
    private ObjectAnimator orbAnimator;
    private int remaining = SESSION_SECONDS;
    private int lastPhase = -1;
    private boolean running;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!running) return;
            if (remaining <= 0) {
                running = false;
                phaseText.setText("Lovely work");
                cycleText.setText("Take a moment before you continue");
                timerText.setText("02:00");
                actionButton.setText("Start again");
                animateOrb(1f, 1f, 500);
                return;
            }
            int elapsed = SESSION_SECONDS - remaining;
            int phase = elapsed % CYCLE_SECONDS;
            int phaseIndex = phase < 4 ? 0 : (phase < 6 ? 1 : 2);
            if (phaseIndex != lastPhase) showPhase(phaseIndex);
            timerText.setText(formatTime(remaining));
            cycleText.setText(String.format(Locale.getDefault(), "ROUND %d OF 10", elapsed / CYCLE_SECONDS + 1));
            remaining--;
            handler.postDelayed(this, 1000);
        }
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_breathing);
        phaseText = findViewById(R.id.breathing_phase);
        timerText = findViewById(R.id.breathing_timer);
        cycleText = findViewById(R.id.breathing_round);
        actionButton = findViewById(R.id.breathing_start);
        orb = findViewById(R.id.breathing_orb);
        findViewById(R.id.breathing_back).setOnClickListener(v -> finish());
        actionButton.setOnClickListener(v -> toggleSession());
        findViewById(R.id.breathing_reset).setOnClickListener(v -> resetSession());
    }

    private void toggleSession() {
        if (remaining <= 0) remaining = SESSION_SECONDS;
        running = !running;
        actionButton.setText(running ? "Pause session" : "Continue session");
        if (running) {
            lastPhase = -1;
            handler.post(tick);
        } else {
            handler.removeCallbacks(tick);
            if (orbAnimator != null) orbAnimator.cancel();
        }
    }

    private void resetSession() {
        running = false;
        handler.removeCallbacks(tick);
        if (orbAnimator != null) orbAnimator.cancel();
        remaining = SESSION_SECONDS;
        lastPhase = -1;
        phaseText.setText("Ready when you are");
        timerText.setText("02:00");
        cycleText.setText("A gentle two-minute reset");
        actionButton.setText("Begin breathing");
        orb.setScaleX(1f);
        orb.setScaleY(1f);
    }

    private void showPhase(int phase) {
        lastPhase = phase;
        if (phase == 0) {
            phaseText.setText("Breathe in");
            animateOrb(orb.getScaleX(), 1.2f, 4000);
        } else if (phase == 1) {
            phaseText.setText("Gently hold");
            animateOrb(1.2f, 1.2f, 1800);
        } else {
            phaseText.setText("Breathe out");
            animateOrb(1.2f, 1f, 6000);
        }
    }

    private void animateOrb(float from, float to, long duration) {
        if (orbAnimator != null) orbAnimator.cancel();
        orbAnimator = ObjectAnimator.ofPropertyValuesHolder(orb,
                PropertyValuesHolder.ofFloat(View.SCALE_X, from, to),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, from, to));
        orbAnimator.setDuration(duration);
        orbAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        orbAnimator.start();
    }

    private String formatTime(int seconds) {
        return String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (orbAnimator != null) orbAnimator.cancel();
        super.onDestroy();
    }
}
