/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.styles;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import org.miui.animation.Folme;
import org.miui.animation.ITouchStyle;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.property.ViewPropertyExt;
import org.miui.animation.utils.CommonUtils;

/**
 * @hide
 */
public class TintDrawable extends Drawable {
    private final int TINT_STYLE_VIEW_SHAPE = 0x0001;
    private final int TINT_STYLE_RECT_ROUND = 0x0002;
    private final int TINT_STYLE_HOVER = 0x0004;
    private final float TOUCH_RADIUS_RECT_ROUND_DEFAULT = 26f;
    private Runnable mInitTintTask;

    @Override
    public void setAlpha(int alpha) {
        // do nothing
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        // do nothing
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSPARENT;
    }

    private static final View.OnAttachStateChangeListener sListener = new View.OnAttachStateChangeListener() {
        @Override
        public void onViewAttachedToWindow(View v) {
            // do nothing
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            TintDrawable sd = get(v);
            if (sd != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                final Drawable oriDrawable = sd.mOriDrawable;
                if (oriDrawable != null) {
                    v.setForeground(oriDrawable);
                }
                sd.clear();
                v.removeOnAttachStateChangeListener(this);
            }
        }
    };

    private View mView;

    private Bitmap mBitmap;
    private final Object mBitmapLock = new Object();
    private Paint mPaint = new Paint();
    private RectF mBounds = new RectF();
    private Rect mSrcRect = new Rect();
    private Drawable mOriDrawable;
    private RectF mCornerBounds = new RectF();
    private int mTintStyle = TINT_STYLE_VIEW_SHAPE;
    private float mHoverRadius = 0f;
    private float[] mTouchRadius = new float[]{0f};
    private RectF mTouchRectRoundRect = null;
    private RectF mTouchRectRoundPadding = new RectF();
    private ITouchStyle.TouchRectGravity mTouchRectGravity = ITouchStyle.TouchRectGravity.CENTER_IN_PARENT;

    public static TintDrawable get(View view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Drawable fg = view.getForeground();
            if (fg instanceof TintDrawable) {
                return (TintDrawable) fg;
            }
        }
        return null;
    }

    static TintDrawable setAndGet(final View view) {
        TintDrawable sd = get(view);
        if (sd == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            sd = new TintDrawable();
            sd.mView = view;
            sd.setOriDrawable(view.getForeground());
            final TintDrawable ref = sd;
            view.addOnAttachStateChangeListener(sListener);
            Folme.post(view, new Runnable() {
                @Override
                public void run() {
                    view.setForeground(ref);
                }
            });
        }
        return sd;
    }

    private void setOriDrawable(Drawable d) {
        mOriDrawable = d;
    }

    void setHoverCorner(float radius) {
        mTintStyle = (radius != 0f) ? TINT_STYLE_HOVER : mTintStyle;
        mHoverRadius = radius;
    }

    // work from cache thread
    synchronized void initTintBuffer(int tintMode) {
        if (mView == null) {
            return;
        }
        // Checks whether the user has set mandatory rounding
        getRectRoundEnableFromView(tintMode);

        switch (mTintStyle) {
            case TINT_STYLE_RECT_ROUND:
                //读取相关数据
                tintStyleLoadData();
                break;
            case TINT_STYLE_HOVER:
                // do nothing
                break;
            case TINT_STYLE_VIEW_SHAPE:
            default:
                int width = mView.getWidth();
                int height = mView.getHeight();
                if (width == 0 || height == 0) {
                    recycleBitmap();
                    if (mInitTintTask != null) {
                        mView.removeCallbacks(mInitTintTask);
                        mInitTintTask = null;
                    }
                    return;
                }
                if (createBitmap(width, height)) {
                    mInitTintTask = new InitTintTask(tintMode);
                    mView.post(mInitTintTask);
                }
        }
    }

    private void tintStyleLoadData() {
        //When the user sets the rounded corner mode, the fill mode of the rounded rectangle position is loaded first
        getTouchLocationModeFromView();

        switch (mTouchRectLocationMode) {
            case ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_CLEAR:
                break;
            case ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_DEFAULT:
                getRectRoundRadiusFromView();
                break;
            case ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_ABSOLUTE:
                getRectRoundRadiusFromView();
                getTouchRectFromView();
                break;
            case ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_PADDING:
                getRectRoundRadiusFromView();
                getRectRoundPaddingsFromView();
                break;
            case ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_RELATIVE:
                getRectRoundRadiusFromView();
                getTouchRectFromView();
                getRectRoundGravityFromView();
                break;

            default:
        }
    }


    private boolean createBitmap(int width, int height) {
        synchronized (mBitmapLock) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                    || (mBitmap != null && mBitmap.getWidth() == width
                    && mBitmap.getHeight() == mView.getHeight())) {
                Log.w(CommonUtils.TAG, "createBitmap failed " + mBitmap);
                return false;
            }
            recycleBitmap();
            mPaint.setAntiAlias(true);
            try {
                mBitmap = Bitmap.createBitmap(mView.getResources().getDisplayMetrics(), width, height, Bitmap.Config.ARGB_8888);
            } catch (OutOfMemoryError e) {
                Log.w(CommonUtils.TAG, "TintDrawable.createBitmap failed, out of memory");
                return false;
            }
            return true;
        }
    }

    private void clear() {
        recycleBitmap();
    }

    private void recycleBitmap() {
        synchronized (mBitmapLock) {
            if (mBitmap != null) {
                mBitmap.recycle();
                mBitmap = null;
            }
        }
    }

    private void initBitmap(int tintMode) {
        synchronized (mBitmapLock) {
            mInitTintTask = null;
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                return;
            }
            if (mBitmap == null || mBitmap.isRecycled()) {
                mView.setForeground(mOriDrawable);
                return;
            }
            try {
                mBitmap.eraseColor(Color.TRANSPARENT);
                Canvas canvas = new Canvas(mBitmap);
                int left = mView.getScrollX();
                int top = mView.getScrollY();
                canvas.translate(-left, -top);
                mView.setForeground(mOriDrawable);
                mView.draw(canvas);
                if (tintMode == AnimConfig.TINT_ALPHA) {
                    try {
                        //for alpha >= 255 in TINT_ALPHA
                        ColorMatrix colorMatrix = new ColorMatrix(new float[]{
                                1, 0, 0, 0, 0,
                                0, 1, 0, 0, 0,
                                0, 0, 1, 0, 0,
                                0, 0, 0, Float.MAX_VALUE, 0,
                        });
                        mPaint.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
                        canvas.drawBitmap(mBitmap, 0, 0, mPaint);
                    } catch (Exception e) {
                        Log.w(CommonUtils.TAG, "the Bitmap empty or Recycled");
                    }
                }
                mView.setForeground(TintDrawable.this);
                invalidateSelf();
            } catch (Exception e) {
                Log.w(CommonUtils.TAG, "TintDrawable.initBitmap failed, " + e);
            }
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        int left = mView.getScrollX();
        int top = mView.getScrollY();
        int width = mView.getWidth();
        int height = mView.getHeight();
        mBounds.set(left, top, left + width, top + height);
        mSrcRect.set(0, 0, width, height);
        canvas.save();
        int color = ViewPropertyExt.FOREGROUND.getIntValue(mView);
        try {
            canvas.clipRect(mBounds);
            canvas.drawColor(Color.TRANSPARENT);
            if (mOriDrawable != null) {
                mOriDrawable.draw(canvas);
            }
            switch (mTintStyle) {
                case TINT_STYLE_RECT_ROUND:
                    // 优先级，设置padding的方式最高
                    drawRectRound(canvas, color);
                    break;
                case TINT_STYLE_HOVER:
                    drawHoverTint(canvas, color);
                    break;
                case TINT_STYLE_VIEW_SHAPE:
                default:
                    drawBlackeningByExtractingBg(canvas, color);
            }
        } catch (RuntimeException e) {
            processingOOMForDrawBitmap(e, canvas);
        } finally {
            canvas.restore();
        }
    }

    /**
     * Draw rounded rectangle and press black
     */
    private void drawRectRound(@NonNull Canvas canvas, int color) {
        mPaint.setAntiAlias(true);
        mPaint.setShader(null);
        mPaint.setColorFilter(null);
        mPaint.setColor(color);

        switch (mTouchRectLocationMode) {
            case ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_CLEAR:
                //do nothing
                break;
            case ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_DEFAULT:
                setBounds(mView.getWidth(), mView.getHeight());
                realPerFromDrawRoundRect(canvas, color, mBounds);
                break;
            case ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_ABSOLUTE:
                // do nothing
                break;
            case ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_PADDING:
                setBounds(mView.getWidth(), mView.getHeight());
                mCornerBounds.left = mSrcRect.left + mTouchRectRoundPadding.left;
                mCornerBounds.top = mSrcRect.top + mTouchRectRoundPadding.top;
                mCornerBounds.right = mSrcRect.right - mTouchRectRoundPadding.right;
                mCornerBounds.bottom = mSrcRect.bottom - mTouchRectRoundPadding.bottom;
                // Adjust the parameters set by the user, and limit the remaining width height when it is less than 0
                if (mCornerBounds.width() < 0) {
                    mCornerBounds.right = mCornerBounds.left;
                }
                if (mCornerBounds.height() < 0) {
                    mCornerBounds.bottom = mCornerBounds.top;
                }
                realPerFromDrawRoundRect(canvas, color, mCornerBounds);
                break;
            case ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_RELATIVE:
                perFromDrawRoundRectRelative(canvas, color);
                break;

            default:
        }
    }

    private void perFromDrawRoundRectRelative(Canvas canvas, int color) {
        float offsetX = 0f;
        float offsetY = 0f;
        switch (mTouchRectGravity) {
            case TOP_LEFT:
                offsetX = 0f;
                offsetY = 0f;
                setBounds(offsetX, offsetY, Math.max(0, mTouchRectRoundRect.width()), Math.max(0, mTouchRectRoundRect.height()));
                break;
            case TOP_CENTER:
                offsetX = (mView.getWidth() - Math.max(0, mTouchRectRoundRect.width())) * 0.5f;
                offsetY = 0f;
                setBounds(offsetX, offsetY, Math.max(0, mTouchRectRoundRect.width()), Math.max(0, mTouchRectRoundRect.height()));
                break;
            case CENTER_LEFT:
                offsetX = 0f;
                offsetY = (mView.getHeight() - Math.max(0, mTouchRectRoundRect.height())) * 0.5f;
                setBounds(offsetX, offsetY, Math.max(0, mTouchRectRoundRect.width()), Math.max(0, mTouchRectRoundRect.height()));
                break;
            case CENTER_IN_PARENT:
            default:
                offsetX = (mView.getWidth() - Math.max(0, mTouchRectRoundRect.width())) * 0.5f;
                offsetY = (mView.getHeight() - Math.max(0, mTouchRectRoundRect.height())) * 0.5f;
                setBounds(offsetX, offsetY, Math.max(0, mTouchRectRoundRect.width()), Math.max(0, mTouchRectRoundRect.height()));
        }
        realPerFromDrawRoundRect(canvas, color, mBounds);
    }

    /**
     * 执行圆角矩形压黑色绘制
     *
     * @param canvas
     * @param color
     */
    private void realPerFromDrawRoundRect(@NonNull Canvas canvas, int color, RectF boundRect) {
        if (mTouchRadius.length == 1) {  //这个是直接设置矩形 + 圆角的形式
            canvas.drawRoundRect(boundRect, mTouchRadius[0], mTouchRadius[0], mPaint);
        } else if (mTouchRadius.length == 8) { //设置多个圆角的处理
            Path path = new Path();
            path.addRoundRect(boundRect, mTouchRadius, Path.Direction.CCW);
            canvas.drawPath(path, mPaint);
        }
    }

    /**
     * 设置压黑区域的矩形区域，View具有Scroll属性，内部会通过 getScrollX 和 getScrollY 进行适配
     *
     * @param rectWidth  矩形区域的宽度
     * @param rectHeight 矩形区域的高度
     */
    private void setBounds(float rectWidth, float rectHeight) {
        float left = mView.getScrollX();
        float top = mView.getScrollY();

        float width = rectWidth;
        float height = rectHeight;
        mBounds.set(left, top, left + width, top + height);
        mSrcRect.set(0, 0, (int) width, (int) height);
    }

    /**
     * 设置压黑区域的矩形区域，View具有Scroll属性，需要在这里通过 offsetX 和 offsetY 进行适配
     *
     * @param offsetX    矩形区域x的偏移量
     * @param offsetY    矩形区域y的偏移量
     * @param rectWidth  矩形区域的宽度
     * @param rectHeight 矩形区域的高度
     */
    private void setBounds(float offsetX, float offsetY, float rectWidth, float rectHeight) {
        float width = rectWidth;
        float height = rectHeight;
        mBounds.set(offsetX, offsetY, offsetX + width, offsetY + height);
        mSrcRect.set(0, 0, (int) width, (int) height);
    }

    /**
     * Draw Hover pressure black
     *
     * @param canvas TintDrawable canvas
     * @param color  tintColor
     */
    private void drawHoverTint(@NonNull Canvas canvas, int color) {
        mCornerBounds.set(mSrcRect);
        mPaint.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
        canvas.drawRoundRect(mCornerBounds, mHoverRadius, mHoverRadius, mPaint);
    }


    /**
     * Draw a blackened layer by extracting a copy of the View
     *
     * @param canvas Drawable canvas
     * @param color
     */
    private void drawBlackeningByExtractingBg(Canvas canvas, int color) {
        synchronized (mBitmapLock) {
            if (mBitmap == null || mBitmap.isRecycled()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    mView.setForeground(mOriDrawable);
                }
                return;
            }
            if (!mSrcRect.isEmpty() && !mBounds.isEmpty()) {
                mPaint.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
                canvas.drawBitmap(mBitmap, mSrcRect, mBounds, mPaint);
            }
        }
    }

    /**
     * Resolve drawBitmap OOM problem by compressing image size
     *
     * @param runtimeException RuntimeException
     * @param canvas           Canvas
     */
    private void processingOOMForDrawBitmap(RuntimeException runtimeException, Canvas canvas) {
        if (runtimeException.getMessage() != null
                && runtimeException.getMessage().length() > 0
                && runtimeException.getMessage().contains("Canvas: trying to draw too large")) {

            try {
                synchronized (mBitmapLock) {
                    if (!mSrcRect.isEmpty() && !mBounds.isEmpty()) {
                        mBitmap = CommonUtils.compressImage(mBitmap, 50, 2);
                        canvas.drawBitmap(mBitmap, mSrcRect, mBounds, mPaint);
                    }
                }
            } catch (Exception e) {
                Log.w(CommonUtils.TAG, "TintDrawable.processingOOMForDrawBitmap failed, " + e);
            }
        } else {
            throw runtimeException;
        }
    }

    private void getRectRoundEnableFromView(int tintMode) {
        mTintStyle = tintMode == AnimConfig.TINT_REGION_USER_DEFINED ? TINT_STYLE_RECT_ROUND : mTintStyle;
    }

    private void getRectRoundGravityFromView() {
        Object object = mView.getTag(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect_gravity);
        if (object instanceof ITouchStyle.TouchRectGravity) {
            mTouchRectGravity = (ITouchStyle.TouchRectGravity) object;
        }
    }

    private void getRectRoundRadiusFromView() {
        Object object = mView.getTag(org.miui.animation.R.id.miuix_animation_tag_view_touch_corners);
        if (object instanceof Float || object instanceof Integer) {
            mTouchRadius = new float[]{(Float) object};
        } else if (object instanceof RectF) {
            mTouchRadius = new float[]{TOUCH_RADIUS_RECT_ROUND_DEFAULT, TOUCH_RADIUS_RECT_ROUND_DEFAULT, TOUCH_RADIUS_RECT_ROUND_DEFAULT, TOUCH_RADIUS_RECT_ROUND_DEFAULT, TOUCH_RADIUS_RECT_ROUND_DEFAULT, TOUCH_RADIUS_RECT_ROUND_DEFAULT, TOUCH_RADIUS_RECT_ROUND_DEFAULT, TOUCH_RADIUS_RECT_ROUND_DEFAULT};
            RectF rectF = (RectF) object;
            mTouchRadius[0] = Math.max(rectF.left, 0);
            mTouchRadius[1] = Math.max(rectF.left, 0);
            mTouchRadius[2] = Math.max(rectF.top, 0);
            mTouchRadius[3] = Math.max(rectF.top, 0);
            mTouchRadius[4] = Math.max(rectF.right, 0);
            mTouchRadius[5] = Math.max(rectF.right, 0);
            mTouchRadius[6] = Math.max(rectF.bottom, 0);
            mTouchRadius[7] = Math.max(rectF.bottom, 0);
        } else {
            mTouchRadius = new float[]{TOUCH_RADIUS_RECT_ROUND_DEFAULT};
        }
    }

    private void getRectRoundPaddingsFromView() {
        Object object = mView.getTag(org.miui.animation.R.id.miuix_animation_tag_view_touch_padding_rect);
        if (object instanceof RectF) {
            RectF rectF = (RectF) object;
            mTouchRectRoundPadding.left = Math.max(rectF.left, 0);
            mTouchRectRoundPadding.top = Math.max(rectF.top, 0);
            mTouchRectRoundPadding.right = Math.max(rectF.right, 0);
            mTouchRectRoundPadding.bottom = Math.max(rectF.bottom, 0);
        } else {
            mTouchRectRoundPadding.left = 0f;
            mTouchRectRoundPadding.top = 0f;
            mTouchRectRoundPadding.right = 0f;
            mTouchRectRoundPadding.bottom = 0f;
        }
    }

    private void getTouchRectFromView() {
        Object object = mView.getTag(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect);
        if (object instanceof RectF) {
            RectF rectF = (RectF) object;
            mTouchRectRoundRect = new RectF(rectF);
        } else {
            mTouchRectRoundRect = null;
        }
    }

    private int mTouchRectLocationMode = ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_DEFAULT;

    private void getTouchLocationModeFromView() {
        Object object = mView.getTag(org.miui.animation.R.id.miuix_animation_tag_view_touch_rect_location_mode);
        if (object instanceof Integer) {
            mTouchRectLocationMode = (int) object;
        } else {
            mTouchRectLocationMode = ForegroundColorStyle.MIUIX_TOUCH_RECT_LOCATION_MODE_DEFAULT;
        }
    }

    synchronized void restoreOriginalDrawable() {
        clear();
        if (mInitTintTask != null) {
            mView.removeCallbacks(mInitTintTask);
            mInitTintTask = null;
        }
        invalidateSelf();
    }

    private class InitTintTask implements Runnable {
        private final int mTintMode;

        public InitTintTask(int tintMode) {
            mTintMode = tintMode;
        }

        @Override
        public void run() {
            initBitmap(mTintMode);
        }
    }
}