package com.example.mindfullnessapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class CircularProgressBar extends View {

    private Paint progressPaint;
    private Paint backgroundPaint;
    private float progress = 0;
    private float maxProgress = 100;

    public CircularProgressBar(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        backgroundPaint = new Paint();
        backgroundPaint.setColor(getResources().getColor(R.color.gray));
        backgroundPaint.setStrokeWidth(30);
        backgroundPaint.setStyle(Paint.Style.STROKE);
        backgroundPaint.setAntiAlias(true);

        progressPaint = new Paint();
        progressPaint.setColor(getResources().getColor(R.color.primaryDark));
        progressPaint.setStrokeWidth(30);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setAntiAlias(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2;
        float cy = getHeight() / 2;
        float radius = Math.min(cx, cy) - 30;

        // Draw background circle
        canvas.drawCircle(cx, cy, radius, backgroundPaint);

        // Draw progress arc
        float sweepAngle = (progress / maxProgress) * 360;
        canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius, -90, sweepAngle, false, progressPaint);
    }

    public void setProgress(float progress) {
        this.progress = progress;
        invalidate(); // Redraw the view
    }
}

