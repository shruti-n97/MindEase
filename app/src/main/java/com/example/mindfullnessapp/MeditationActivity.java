package com.example.mindfullnessapp;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MeditationActivity extends AppCompatActivity {

    private Button btnStopWatch;
    private ImageButton btnPlayMusic;
    private SeekBar audioSeekBar;
    private TextView startTime, endTime;

    private boolean isPlaying = false;
    private MediaPlayer mediaPlayer;
    private Handler handler = new Handler();

    private long startTimeInMillis;
    private boolean isStopwatchRunning = false;
    private Handler stopwatchHandler = new Handler();
    private Runnable stopwatchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meditation);

        // Stopwatch
        btnStopWatch = findViewById(R.id.btn_stopwatch);
        btnStopWatch.setOnClickListener(v -> handleStopWatch());

        // Music Player
        btnPlayMusic = findViewById(R.id.btn_play_music);
        audioSeekBar = findViewById(R.id.audio_seekbar);
        startTime = findViewById(R.id.start_time);
        endTime = findViewById(R.id.end_time);

        // Initialize media player with meditation audio
        mediaPlayer = MediaPlayer.create(this, R.raw.meditation_audio); // Add meditation_audio.mp3 in res/raw
        audioSeekBar.setMax(mediaPlayer.getDuration());

        btnPlayMusic.setOnClickListener(v -> togglePlayPause());

        audioSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Update seekbar and time continuously
        handler.postDelayed(updateSeekbar, 100);

        // Seekbar click event to navigate to next page
//        audioSeekBar.setOnClickListener(v -> {
//            Intent intent = new Intent(MeditationActivity.this, MeditationClassActivity.class); // Next activity
//            startActivity(intent);
//        });
    }

    private void togglePlayPause() {
        if (isPlaying) {
            mediaPlayer.pause();
            btnPlayMusic.setImageResource(android.R.drawable.ic_media_play);
        } else {
            mediaPlayer.start();
            btnPlayMusic.setImageResource(android.R.drawable.ic_media_pause);
        }
        isPlaying = !isPlaying;
    }

    private final Runnable updateSeekbar = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && isPlaying) {
                audioSeekBar.setProgress(mediaPlayer.getCurrentPosition());
                startTime.setText(formatTime(mediaPlayer.getCurrentPosition()));
            }
            handler.postDelayed(this, 1000);
        }
    };

    private String formatTime(int milliseconds) {
        int minutes = (milliseconds / 1000) / 60;
        int seconds = (milliseconds / 1000) % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    // Handle stopwatch
    private void handleStopWatch() {
        if (!isStopwatchRunning) {
            startTimeInMillis = System.currentTimeMillis();
            stopwatchRunnable = new Runnable() {
                @Override
                public void run() {
                    long elapsedMillis = System.currentTimeMillis() - startTimeInMillis;
                    btnStopWatch.setText(formatTime((int) elapsedMillis));
                    stopwatchHandler.postDelayed(this, 1000);
                }
            };
            stopwatchHandler.postDelayed(stopwatchRunnable, 0);
            btnStopWatch.setText("Stop");
        } else {
            stopwatchHandler.removeCallbacks(stopwatchRunnable);
            btnStopWatch.setText("Stop Watch");
        }
        isStopwatchRunning = !isStopwatchRunning;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        handler.removeCallbacks(updateSeekbar);
        stopwatchHandler.removeCallbacks(stopwatchRunnable);
    }
}
