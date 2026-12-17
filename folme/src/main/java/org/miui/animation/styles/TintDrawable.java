package org.miui.animation.styles;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import org.miui.animation.Folme;
import org.miui.animation.ITouchStyle;
import org.miui.animation.R;
import org.miui.animation.property.ViewPropertyExt;
import org.miui.animation.utils.CommonUtils;

/* loaded from: classes2.dex */
public class TintDrawable extends Drawable {
    private static final View.OnAttachStateChangeListener sListener = new View.OnAttachStateChangeListener() { // from class: org.miui.animation.styles.TintDrawable.1
        @Override // android.view.View.OnAttachStateChangeListener
        public void onViewAttachedToWindow(View v) {
        }

        @Override // android.view.View.OnAttachStateChangeListener
        public void onViewDetachedFromWindow(View v) {
            TintDrawable tintDrawable = TintDrawable.get(v);
            if (tintDrawable != null) {
                Drawable drawable = tintDrawable.mOriDrawable;
                if (drawable != null) {
                    v.setForeground(drawable);
                }
                tintDrawable.clear();
                v.removeOnAttachStateChangeListener(this);
            }
        }
    };
    private Bitmap mBitmap;
    private Runnable mInitTintTask;
    private Drawable mOriDrawable;
    private View mView;
    private final int TINT_STYLE_VIEW_SHAPE = 1;
    private final int TINT_STYLE_RECT_ROUND = 2;
    private final int TINT_STYLE_HOVER = 4;
    private final float TOUCH_RADIUS_RECT_ROUND_DEFAULT = 26.0f;
    private final Object mBitmapLock = new Object();
    private Paint mPaint = new Paint();
    private RectF mBounds = new RectF();
    private Rect mSrcRect = new Rect();
    private RectF mCornerBounds = new RectF();
    private int mTintStyle = 1;
    private float mHoverRadius = 0.0f;
    private float[] mTouchRadius = {0.0f};
    private RectF mTouchRectRoundRect = null;
    private RectF mTouchRectRoundPadding = new RectF();
    private ITouchStyle.TouchRectGravity mTouchRectGravity = ITouchStyle.TouchRectGravity.CENTER_IN_PARENT;
    private int mTouchRectLocationMode = 1;

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -2;
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int alpha) {
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
    }

    public static TintDrawable get(View view) {
        Drawable foreground = view.getForeground();
        if (foreground instanceof TintDrawable) {
            return (TintDrawable) foreground;
        }
        return null;
    }

    public static TintDrawable setAndGet(final View view) {
        TintDrawable tintDrawable = get(view);
        if (tintDrawable != null) {
            return tintDrawable;
        }
        final TintDrawable tintDrawable2 = new TintDrawable();
        tintDrawable2.mView = view;
        tintDrawable2.setOriDrawable(view.getForeground());
        view.addOnAttachStateChangeListener(sListener);
        Folme.post(view, new Runnable() { // from class: org.miui.animation.styles.TintDrawable.2
            @Override // java.lang.Runnable
            public void run() {
                view.setForeground(tintDrawable2);
            }
        });
        return tintDrawable2;
    }

    private void setOriDrawable(Drawable drawable) {
        this.mOriDrawable = drawable;
    }

    public void setHoverCorner(float radius) {
        this.mTintStyle = radius != 0.0f ? 4 : this.mTintStyle;
        this.mHoverRadius = radius;
    }

    public synchronized void initTintBuffer(int tintMode) {
        try {
            if (this.mView == null) {
                return;
            }
            getRectRoundEnableFromView(tintMode);
            int i2 = this.mTintStyle;
            if (i2 == 2) {
                tintStyleLoadData();
            } else if (i2 != 4) {
                int width = this.mView.getWidth();
                int height = this.mView.getHeight();
                if (width > 0 && height > 0) {
                    if (createBitmap(width, height)) {
                        InitTintTask initTintTask = new InitTintTask(tintMode);
                        this.mInitTintTask = initTintTask;
                        this.mView.post(initTintTask);
                    }
                }
                recycleBitmap();
                Runnable runnable = this.mInitTintTask;
                if (runnable != null) {
                    this.mView.removeCallbacks(runnable);
                    this.mInitTintTask = null;
                }
            }
        } catch (Throwable th) {
            throw th;
        }
    }

    private void tintStyleLoadData() {
        getTouchLocationModeFromView();
        int i = this.mTouchRectLocationMode;
        if (i == 1) {
            getRectRoundRadiusFromView();
            return;
        }
        if (i == 2) {
            getRectRoundRadiusFromView();
            getTouchRectFromView();
        } else if (i == 4) {
            getRectRoundRadiusFromView();
            getRectRoundPaddingsFromView();
        } else {
            if (i != 4104) {
                return;
            }
            getRectRoundRadiusFromView();
            getTouchRectFromView();
            getRectRoundGravityFromView();
        }
    }

    private boolean createBitmap(int width, int height) {
        synchronized (this.mBitmapLock) {
            try {
                Bitmap bitmap = this.mBitmap;
                if (bitmap != null && bitmap.getWidth() == width && this.mBitmap.getHeight() == this.mView.getHeight()) {
                    Log.w("miuix_anim", "createBitmap failed " + this.mBitmap);
                    return false;
                }
                recycleBitmap();
                this.mPaint.setAntiAlias(true);
                try {
                    this.mBitmap = Bitmap.createBitmap(this.mView.getResources().getDisplayMetrics(), width, height, Bitmap.Config.ARGB_8888);
                    return true;
                } catch (OutOfMemoryError unused) {
                    Log.w("miuix_anim", "TintDrawable.createBitmap failed, out of memory");
                    return false;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clear() {
        recycleBitmap();
    }

    private void recycleBitmap() {
        synchronized (this.mBitmapLock) {
            try {
                Bitmap bitmap = this.mBitmap;
                if (bitmap != null) {
                    bitmap.recycle();
                    this.mBitmap = null;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initBitmap(int tintMode) {
        synchronized (this.mBitmapLock) {
            this.mInitTintTask = null;
            Bitmap bitmap = this.mBitmap;
            if (bitmap == null || bitmap.isRecycled()) {
                this.mView.setForeground(this.mOriDrawable);
                return;
            }
            try {
                this.mBitmap.eraseColor(0);
                Canvas canvas = new Canvas(this.mBitmap);
                canvas.translate(-this.mView.getScrollX(), -this.mView.getScrollY());
                this.mView.setForeground(this.mOriDrawable);
                this.mView.draw(canvas);
                if (tintMode == 0) {
                    try {
                        this.mPaint.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(new float[]{1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, Float.MAX_VALUE, 0.0f})));
                        canvas.drawBitmap(this.mBitmap, 0.0f, 0.0f, this.mPaint);
                    } catch (Exception unused) {
                        Log.w("miuix_anim", "the Bitmap empty or Recycled");
                    }
                }
                this.mView.setForeground(this);
                invalidateSelf();
            } catch (Exception e) {
                Log.w("miuix_anim", "TintDrawable.initBitmap failed, " + e);
            }
        }
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(@NonNull Canvas canvas) {
        int scrollX = this.mView.getScrollX();
        int scrollY = this.mView.getScrollY();
        int width = this.mView.getWidth();
        int height = this.mView.getHeight();
        this.mBounds.set(scrollX, scrollY, scrollX + width, scrollY + height);
        this.mSrcRect.set(0, 0, width, height);
        canvas.save();
        int intValue = ViewPropertyExt.FOREGROUND.getIntValue(this.mView);
        try {
            try {
                canvas.clipRect(this.mBounds);
                canvas.drawColor(0);
                Drawable drawable = this.mOriDrawable;
                if (drawable != null) {
                    drawable.draw(canvas);
                }
                int i = this.mTintStyle;
                if (i == 2) {
                    drawRectRound(canvas, intValue);
                } else if (i == 4) {
                    drawHoverTint(canvas, intValue);
                } else {
                    drawBlackeningByExtractingBg(canvas, intValue);
                }
                canvas.restore();
            } catch (RuntimeException e) {
                processingOOMForDrawBitmap(e, canvas);
                canvas.restore();
            }
        } catch (Throwable th) {
            canvas.restore();
            throw th;
        }
    }

    private void drawRectRound(@NonNull Canvas canvas, int color) {
        this.mPaint.setAntiAlias(true);
        this.mPaint.setShader(null);
        this.mPaint.setColorFilter(null);
        this.mPaint.setColor(color);
        int i2 = this.mTouchRectLocationMode;
        if (i2 == 1) {
            setBounds(this.mView.getWidth(), this.mView.getHeight());
            realPerFromDrawRoundRect(canvas, color, this.mBounds);
            return;
        }
        if (i2 != 4) {
            if (i2 != 4104) {
                return;
            }
            perFromDrawRoundRectRelative(canvas, color);
            return;
        }
        setBounds(this.mView.getWidth(), this.mView.getHeight());
        RectF rectF = this.mCornerBounds;
        float f = this.mSrcRect.left;
        RectF rectF2 = this.mTouchRectRoundPadding;
        rectF.left = f + rectF2.left;
        rectF.top = this.mSrcRect.top + rectF2.top;
        rectF.right = this.mSrcRect.right - rectF2.right;
        rectF.bottom = this.mSrcRect.bottom - rectF2.bottom;
        if (rectF.width() < 0.0f) {
            RectF rectF3 = this.mCornerBounds;
            rectF3.right = rectF3.left;
        }
        if (this.mCornerBounds.height() < 0.0f) {
            RectF rectF4 = this.mCornerBounds;
            rectF4.bottom = rectF4.top;
        }
        realPerFromDrawRoundRect(canvas, color, this.mCornerBounds);
    }

    /* renamed from: org.miui.animation.styles.TintDrawable$3, reason: invalid class name */
    public static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] $SwitchMap$miuix$animation$ITouchStyle$TouchRectGravity;

        static {
            int[] iArr = new int[ITouchStyle.TouchRectGravity.values().length];
            $SwitchMap$miuix$animation$ITouchStyle$TouchRectGravity = iArr;
            try {
                iArr[ITouchStyle.TouchRectGravity.TOP_LEFT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$miuix$animation$ITouchStyle$TouchRectGravity[ITouchStyle.TouchRectGravity.TOP_CENTER.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$miuix$animation$ITouchStyle$TouchRectGravity[ITouchStyle.TouchRectGravity.CENTER_LEFT.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$miuix$animation$ITouchStyle$TouchRectGravity[ITouchStyle.TouchRectGravity.CENTER_IN_PARENT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    private void perFromDrawRoundRectRelative(Canvas canvas, int color) {
        if (this.mTouchRectRoundRect != null) {
            int i2 = AnonymousClass3.$SwitchMap$miuix$animation$ITouchStyle$TouchRectGravity[this.mTouchRectGravity.ordinal()];
            if (i2 == 1) {
                setBounds(0.0f, 0.0f, Math.max(0.0f, this.mTouchRectRoundRect.width()), Math.max(0.0f, this.mTouchRectRoundRect.height()));
            } else if (i2 == 2) {
                setBounds((this.mView.getWidth() - Math.max(0.0f, this.mTouchRectRoundRect.width())) * 0.5f, 0.0f, Math.max(0.0f, this.mTouchRectRoundRect.width()), Math.max(0.0f, this.mTouchRectRoundRect.height()));
            } else if (i2 == 3) {
                setBounds(0.0f, (this.mView.getHeight() - Math.max(0.0f, this.mTouchRectRoundRect.height())) * 0.5f, Math.max(0.0f, this.mTouchRectRoundRect.width()), Math.max(0.0f, this.mTouchRectRoundRect.height()));
            } else {
                setBounds((this.mView.getWidth() - Math.max(0.0f, this.mTouchRectRoundRect.width())) * 0.5f, (this.mView.getHeight() - Math.max(0.0f, this.mTouchRectRoundRect.height())) * 0.5f, Math.max(0.0f, this.mTouchRectRoundRect.width()), Math.max(0.0f, this.mTouchRectRoundRect.height()));
            }
        }
        realPerFromDrawRoundRect(canvas, color, this.mBounds);
    }

    private void realPerFromDrawRoundRect(@NonNull Canvas canvas, int color, RectF rectF) {
        float[] fArr = this.mTouchRadius;
        if (fArr.length == 1) {
            float f = fArr[0];
            canvas.drawRoundRect(rectF, f, f, this.mPaint);
        } else if (fArr.length == 8) {
            Path path = new Path();
            path.addRoundRect(rectF, this.mTouchRadius, Path.Direction.CCW);
            canvas.drawPath(path, this.mPaint);
        }
    }

    private void setBounds(float rectWidth, float rectHeight) {
        float scrollX = this.mView.getScrollX();
        float scrollY = this.mView.getScrollY();
        this.mBounds.set(scrollX, scrollY, scrollX + rectWidth, scrollY + rectHeight);
        this.mSrcRect.set(0, 0, (int) rectWidth, (int) rectHeight);
    }

    private void setBounds(float offsetX, float offsetY, float rectWidth, float rectHeight) {
        this.mBounds.set(offsetX, offsetY, offsetX + rectWidth, offsetY + rectHeight);
        this.mSrcRect.set(0, 0, (int) rectWidth, (int) rectHeight);
    }

    private void drawHoverTint(@NonNull Canvas canvas, int color) {
        this.mCornerBounds.set(this.mSrcRect);
        this.mPaint.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
        RectF rectF = this.mCornerBounds;
        float f = this.mHoverRadius;
        canvas.drawRoundRect(rectF, f, f, this.mPaint);
    }

    private void drawBlackeningByExtractingBg(Canvas canvas, int color) {
        synchronized (this.mBitmapLock) {
            try {
                Bitmap bitmap = this.mBitmap;
                if (bitmap != null && !bitmap.isRecycled()) {
                    if (!this.mSrcRect.isEmpty() && !this.mBounds.isEmpty()) {
                        this.mPaint.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
                        canvas.drawBitmap(this.mBitmap, this.mSrcRect, this.mBounds, this.mPaint);
                    }
                    return;
                }
                this.mView.setForeground(this.mOriDrawable);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void processingOOMForDrawBitmap(RuntimeException runtimeException, Canvas canvas) {
        if (runtimeException.getMessage() != null && runtimeException.getMessage().length() > 0 && runtimeException.getMessage().contains("Canvas: trying to draw too large")) {
            try {
                synchronized (this.mBitmapLock) {
                    try {
                        if (!this.mSrcRect.isEmpty() && !this.mBounds.isEmpty()) {
                            Bitmap bitmapCompressImage = CommonUtils.compressImage(this.mBitmap, 50, 2);
                            this.mBitmap = bitmapCompressImage;
                            canvas.drawBitmap(bitmapCompressImage, this.mSrcRect, this.mBounds, this.mPaint);
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                }
                return;
            } catch (Exception e) {
                Log.w("miuix_anim", "TintDrawable.processingOOMForDrawBitmap failed, " + e);
                return;
            }
        }
        throw runtimeException;
    }

    private void getRectRoundEnableFromView(int tintMode) {
        this.mTintStyle = tintMode == 3 ? 2 : this.mTintStyle;
    }

    private void getRectRoundGravityFromView() {
        Object tag = this.mView.getTag(R.id.miuix_animation_tag_view_touch_rect_gravity);
        if (tag instanceof ITouchStyle.TouchRectGravity) {
            this.mTouchRectGravity = (ITouchStyle.TouchRectGravity) tag;
        }
    }

    private void getRectRoundRadiusFromView() {
        Object tag = this.mView.getTag(R.id.miuix_animation_tag_view_touch_corners);
        if (tag instanceof Float) {
            this.mTouchRadius = new float[]{((Float) tag).floatValue()};
            return;
        }
        if (tag instanceof Integer) {
            this.mTouchRadius = new float[]{((Integer) tag).intValue()};
            return;
        }
        if (tag instanceof RectF) {
            float[] fArr = {26.0f, 26.0f, 26.0f, 26.0f, 26.0f, 26.0f, 26.0f, 26.0f};
            this.mTouchRadius = fArr;
            RectF rectF = (RectF) tag;
            fArr[0] = Math.max(rectF.left, 0.0f);
            this.mTouchRadius[1] = Math.max(rectF.left, 0.0f);
            this.mTouchRadius[2] = Math.max(rectF.top, 0.0f);
            this.mTouchRadius[3] = Math.max(rectF.top, 0.0f);
            this.mTouchRadius[4] = Math.max(rectF.right, 0.0f);
            this.mTouchRadius[5] = Math.max(rectF.right, 0.0f);
            this.mTouchRadius[6] = Math.max(rectF.bottom, 0.0f);
            this.mTouchRadius[7] = Math.max(rectF.bottom, 0.0f);
            return;
        }
        this.mTouchRadius = new float[]{26.0f};
    }

    private void getRectRoundPaddingsFromView() {
        Object tag = this.mView.getTag(R.id.miuix_animation_tag_view_touch_padding_rect);
        if (tag instanceof RectF) {
            RectF rectF = (RectF) tag;
            this.mTouchRectRoundPadding.left = Math.max(rectF.left, 0.0f);
            this.mTouchRectRoundPadding.top = Math.max(rectF.top, 0.0f);
            this.mTouchRectRoundPadding.right = Math.max(rectF.right, 0.0f);
            this.mTouchRectRoundPadding.bottom = Math.max(rectF.bottom, 0.0f);
            return;
        }
        RectF rectF2 = this.mTouchRectRoundPadding;
        rectF2.left = 0.0f;
        rectF2.top = 0.0f;
        rectF2.right = 0.0f;
        rectF2.bottom = 0.0f;
    }

    private void getTouchRectFromView() {
        Object tag = this.mView.getTag(R.id.miuix_animation_tag_view_touch_rect);
        if (tag instanceof RectF) {
            this.mTouchRectRoundRect = new RectF((RectF) tag);
        } else {
            this.mTouchRectRoundRect = null;
        }
    }

    private void getTouchLocationModeFromView() {
        Object tag = this.mView.getTag(R.id.miuix_animation_tag_view_touch_rect_location_mode);
        if (tag instanceof Integer) {
            this.mTouchRectLocationMode = ((Integer) tag).intValue();
        } else {
            this.mTouchRectLocationMode = 1;
        }
    }

    public synchronized void restoreOriginalDrawable() {
        try {
            clear();
            Runnable runnable = this.mInitTintTask;
            if (runnable != null) {
                this.mView.removeCallbacks(runnable);
                this.mInitTintTask = null;
            }
            invalidateSelf();
        } catch (Throwable th) {
            throw th;
        }
    }

    public class InitTintTask implements Runnable {
        private final int mTintMode;

        public InitTintTask(int tintMode) {
            this.mTintMode = tintMode;
        }

        @Override // java.lang.Runnable
        public void run() {
            TintDrawable.this.initBitmap(this.mTintMode);
        }
    }
}
