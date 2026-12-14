package com.yiligram.ui;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;

import com.exteragram.messenger.ExteraConfig;
import org.telegram.ui.ActionBar.Theme;

/** Draw behind the controls. No overlay views, touch handling or per-frame allocations. */
public final class WinterHeader {
    private static final int[] BULBS = {0xffff655c, 0xffffce62, 0xff39cfa5, 0xff70bcff, 0xffc28aff};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wire = new Path();

    public void draw(View bar, Canvas canvas, int bottom, int height) {
        if (height <= 0 || bottom <= 0 || bar.getWidth() == 0) return;
        float dp = bar.getResources().getDisplayMetrics().density;
        float width = bar.getWidth();
        boolean motion = org.telegram.messenger.LiteMode.isEnabled(org.telegram.messenger.LiteMode.FLAG_CHAT_BACKGROUND)
                && bar.hasWindowFocus() && bar.isShown()
                && (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled());
        float time = motion ? SystemClock.uptimeMillis() % 600000L / 1000f : 0f;
        boolean dark = Theme.isCurrentThemeDark();
        canvas.save();
        canvas.translate(0, Math.max(0, bottom - height));
        canvas.clipRect(0, 0, width, height);
        if (ExteraConfig.getYiliSnow()) {
            int flakes = Math.min(42, Math.max(10, (int) (width / (17 * dp))));
            paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < flakes; i++) {
                float phase = (i * 0.618034f + time * (0.10f + (i % 5) * 0.025f)) % 1;
                float x = width * ((i * 0.381966f + 0.05f) % 1) + dp * 6 * (float) Math.sin(time + i);
                float y = height * phase;
                float r = dp * (0.65f + 0.38f * (i % 3));
                paint.setColor(dark ? 0xffe6f4ff : 0xff4987be);
                paint.setAlpha((int) ((dark ? 125 : 94) * Math.sin(Math.PI * phase)));
                canvas.drawCircle(x, y, r, paint);
                if (i % 5 == 0) {
                    paint.setStrokeWidth(dp * 0.65f);
                    canvas.drawLine(x - 2*r, y, x + 2*r, y, paint);
                    canvas.drawLine(x, y - 2*r, x, y + 2*r, paint);
                }
            }
        }
        if (ExteraConfig.getYiliLights()) {
            int arcs = Math.max(2, Math.round(width / (108 * dp)));
            float step = width / arcs;
            wire.rewind();
            wire.moveTo(0, 0);
            for (int i = 0; i < arcs; i++) {
                wire.quadTo((i + 0.5f) * step, dp * 8, (i + 1) * step, 0);
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp * 0.65f);
            paint.setColor(dark ? 0x5577bba2 : 0x55407663);
            canvas.drawPath(wire, paint);
            paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < arcs * 4; i++) {
                float t = (i % 4 + 0.5f) / 4;
                float x = (i / 4 + t) * step;
                float y = dp * (16 * t * (1 - t) + 1.4f);
                float light = 0.81f + 0.19f * (float) Math.sin(time * 2.2 + i * 1.7);
                paint.setColor(BULBS[i % BULBS.length]);
                paint.setAlpha((int) (light * 42));
                canvas.drawCircle(x, y, dp * 4.1f, paint);
                paint.setAlpha((int) (light * 245));
                canvas.drawOval(x - 1.55f*dp, y - 2*dp, x + 1.55f*dp, y + 2*dp, paint);
                paint.setColor(0xaaffffff);
                canvas.drawCircle(x - dp * 0.35f, y - dp * 0.6f, dp * 0.55f, paint);
            }
        }
        canvas.restore();
        if (motion) bar.postInvalidateDelayed(ExteraConfig.getYiliSnow() ? 40 : 100);
    }
}
