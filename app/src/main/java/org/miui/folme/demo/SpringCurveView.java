package org.miui.folme.demo;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import org.miui.animation.utils.SpringInterpolator;

/**
 * Real-time waveform visualizer for Folme's SpringInterpolator(damping, response).
 */
public class SpringCurveView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint targetLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint curvePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path curvePath = new Path();

    private float damping = 0.70f;
    private float response = 0.40f;

    public SpringCurveView(Context context) {
        super(context);
        init();
    }

    public SpringCurveView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint.setColor(0xFFE2E8F0);
        gridPaint.setStrokeWidth(2f);
        gridPaint.setStyle(Paint.Style.STROKE);

        targetLinePaint.setColor(0xFF94A3B8);
        targetLinePaint.setStrokeWidth(2f);
        targetLinePaint.setStyle(Paint.Style.STROKE);
        targetLinePaint.setPathEffect(new DashPathEffect(new float[]{10f, 8f}, 0f));

        curvePaint.setColor(0xFF2563EB);
        curvePaint.setStrokeWidth(6f);
        curvePaint.setStyle(Paint.Style.STROKE);
        curvePaint.setStrokeCap(Paint.Cap.ROUND);
        curvePaint.setStrokeJoin(Paint.Join.ROUND);
    }

    public void setSpringParams(float damping, float response) {
        this.damping = damping;
        this.response = response;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        float padX = 20f;
        float padTop = 26f;
        float padBottom = 20f;
        float usableW = w - padX * 2f;
        float usableH = h - padTop - padBottom;

        // Baseline (0.0) and target (1.0) with room for overshoot (up to 1.45)
        float maxVal = 1.45f;
        float baseY = h - padBottom;
        float targetY = baseY - (1.0f / maxVal) * usableH;

        canvas.drawLine(padX, baseY, w - padX, baseY, gridPaint);
        canvas.drawLine(padX, targetY, w - padX, targetY, targetLinePaint);

        SpringInterpolator interpolator = new SpringInterpolator(damping, response);
        curvePath.reset();
        int samples = 120;
        for (int i = 0; i <= samples; i++) {
            float t = i / (float) samples;
            float val = interpolator.getInterpolation(t);
            float x = padX + t * usableW;
            float y = baseY - (val / maxVal) * usableH;
            if (i == 0) {
                curvePath.moveTo(x, y);
            } else {
                curvePath.lineTo(x, y);
            }
        }
        canvas.drawPath(curvePath, curvePaint);
    }
}
