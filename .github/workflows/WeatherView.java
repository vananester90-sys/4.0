package com.example.phantomstyle;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import java.util.Random;

/** Визуальная погода поверх экрана: снег, дождь, туман. Не связана с игрой. */
public class WeatherView extends View {
    public static final int NONE = 0, SNOW = 1, RAIN = 2, FOG = 3;
    private static final int MAX = 300;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random();
    private final float[] x = new float[MAX], y = new float[MAX], s = new float[MAX], v = new float[MAX];
    private int mode = NONE, count = 90;
    private float fog;
    private boolean running;
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!running) return;
            step();
            invalidate();
            postDelayed(this, 33);
        }
    };

    public WeatherView(Context c) {
        super(c);
    }

    private float w() { return getWidth() > 0 ? getWidth() : getResources().getDisplayMetrics().widthPixels; }
    private float h() { return getHeight() > 0 ? getHeight() : getResources().getDisplayMetrics().heightPixels; }

    private void seed() {
        for (int i = 0; i < MAX; i++) {
            x[i] = rnd.nextFloat() * w();
            y[i] = rnd.nextFloat() * h();
            s[i] = 2f + rnd.nextFloat() * 4f;
            v[i] = 3f + rnd.nextFloat() * 6f;
        }
    }

    public void setMode(int m) {
        mode = m;
        removeCallbacks(tick);
        running = m != NONE;
        if (running) {
            seed();
            post(tick);
        }
        invalidate();
    }

    public void setCount(int c) { count = Math.max(10, Math.min(MAX, c)); }

    private void step() {
        float w = w(), h = h();
        if (mode == FOG) { fog += 1.2f; return; }
        for (int i = 0; i < count; i++) {
            if (mode == SNOW) {
                y[i] += v[i] * 0.6f;
                x[i] += (float) Math.sin((y[i] + i * 13f) / 60f) * 0.9f;
            } else {
                y[i] += v[i] * 3f;
                x[i] -= 2.5f;
            }
            if (y[i] > h) { y[i] = -10f; x[i] = rnd.nextFloat() * (w + 40f); }
            if (x[i] < -20f) x[i] = w;
        }
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (mode == SNOW) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.argb(210, 255, 255, 255));
            for (int i = 0; i < count; i++) c.drawCircle(x[i], y[i], s[i] * 0.7f, p);
        } else if (mode == RAIN) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2f);
            p.setColor(Color.argb(150, 170, 200, 255));
            for (int i = 0; i < count; i++) c.drawLine(x[i], y[i], x[i] + 5f, y[i] - v[i] * 3.5f, p);
        } else if (mode == FOG) {
            c.drawColor(Color.argb(20, 205, 210, 215));
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.argb(30, 225, 230, 235));
            for (int k = 0; k < 6; k++) {
                float cx = ((k * w / 3f + fog * (1f + k * 0.3f)) % (w * 1.5f)) - w * 0.25f;
                float cy = h * (0.12f + k * 0.15f);
                c.drawCircle(cx, cy, w * 0.45f, p);
            }
        }
    }

    @Override protected void onDetachedFromWindow() {
        running = false;
        removeCallbacks(tick);
        super.onDetachedFromWindow();
    }
}
