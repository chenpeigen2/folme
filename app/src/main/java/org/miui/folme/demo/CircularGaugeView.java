package org.miui.folme.demo;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.Locale;

/**
 * Radial progress gauge driven by Folme ValueTarget physics animations.
 */
public class CircularGaugeView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private float progress = 0f; // 0..100

    public CircularGaugeView(Context context) {
        super(context);
        init();
    }

    public CircularGaugeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        trackPaint.setColor(0xFFE2E8F0);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(22f);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);

        arcPaint.setColor(0xFF2563EB);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(22f);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);

        textPaint.setColor(0xFF0F172A);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(64f);
        textPaint.setFakeBoldText(true);
    }

    public void setProgress(float value) {
        this.progress = value;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth(), getHeight());
        float pad = 28f;
        float left = (getWidth() - size) / 2f + pad;
        float top = (getHeight() - size) / 2f + pad;
        oval.set(left, top, left + size - pad * 2f, top + size - pad * 2f);

        canvas.drawArc(oval, 135f, 270f, false, trackPaint);
        float sweep = Math.max(0f, Math.min(115f, progress)) * 2.7f;
        canvas.drawArc(oval, 135f, sweep, false, arcPaint);

        String label = String.format(Locale.US, "%.0f%%", progress);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textY = getHeight() / 2f - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(label, getWidth() / 2f, textY, textPaint);
    }
}
