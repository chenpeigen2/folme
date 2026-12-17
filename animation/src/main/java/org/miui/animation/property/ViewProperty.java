package org.miui.animation.property;

import android.view.View;
import androidx.annotation.RequiresApi;
import org.miui.animation.R;

/* loaded from: classes2.dex */
public abstract class ViewProperty extends FloatProperty<View> {
    public static final ViewProperty ALPHA;
    public static final ViewProperty AUTO_ALPHA;
    public static final ViewProperty BACKGROUND;
    public static final ViewProperty BIG_VIEW_SCALE_X;
    public static final ViewProperty BIG_VIEW_SCALE_Y;
    public static final ViewProperty ELEVATION;
    public static final ViewProperty FOREGROUND;
    public static final ViewProperty HEIGHT;
    public static final ViewProperty ROTATION;
    public static final ViewProperty ROTATION_X;
    public static final ViewProperty ROTATION_Y;
    public static final ViewProperty SCALE_X;
    public static final ViewProperty SCALE_Y;
    public static final ViewProperty SCROLL_X;
    public static final ViewProperty SCROLL_Y;

    @RequiresApi
    public static final ViewProperty TRANSITION_ALPHA;
    public static final ViewProperty TRANSLATION_X;
    public static final ViewProperty TRANSLATION_Y;
    public static final ViewProperty TRANSLATION_Z;
    public static final ViewProperty WIDTH;
    public static final ViewProperty X;
    public static final ViewProperty Y;
    public static final ViewProperty Z;

    public ViewProperty(String name) {
        super(name, 1.0f);
    }

    public ViewProperty(String name, float minVisibleChange) {
        super(name, minVisibleChange);
    }

    @Override // org.miui.animation.property.FloatProperty
    public String toString() {
        return "ViewProperty{name='" + this.mPropertyName + "',min='" + this.mMinVisibleChange + "'}";
    }

    static {
        float f = 1.0f;
        TRANSLATION_X = new ViewProperty("translationX", f) { // from class: org.miui.animation.property.ViewProperty.1
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setTranslationX(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getTranslationX();
            }
        };
        TRANSLATION_Y = new ViewProperty("translationY", f) { // from class: org.miui.animation.property.ViewProperty.2
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setTranslationY(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getTranslationY();
            }
        };
        TRANSLATION_Z = new ViewProperty("translationZ", f) { // from class: org.miui.animation.property.ViewProperty.3
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setTranslationZ(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getTranslationZ();
            }
        };
        float f2 = 0.004f;
        SCALE_X = new ViewProperty("scaleX", f2) { // from class: org.miui.animation.property.ViewProperty.4
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setScaleX(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getScaleX();
            }
        };
        SCALE_Y = new ViewProperty("scaleY", f2) { // from class: org.miui.animation.property.ViewProperty.5
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setScaleY(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getScaleY();
            }
        };
        float f3 = 0.1f;
        ROTATION = new ViewProperty("rotation", f3) { // from class: org.miui.animation.property.ViewProperty.6
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setRotation(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getRotation();
            }
        };
        ROTATION_X = new ViewProperty("rotationX", f3) { // from class: org.miui.animation.property.ViewProperty.7
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setRotationX(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getRotationX();
            }
        };
        ROTATION_Y = new ViewProperty("rotationY", f3) { // from class: org.miui.animation.property.ViewProperty.8
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setRotationY(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getRotationY();
            }
        };
        X = new ViewProperty("x", f) { // from class: org.miui.animation.property.ViewProperty.9
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setX(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getX();
            }
        };
        Y = new ViewProperty("y", f) { // from class: org.miui.animation.property.ViewProperty.10
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setY(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getY();
            }
        };
        Z = new ViewProperty("z", f) { // from class: org.miui.animation.property.ViewProperty.11
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setZ(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getZ();
            }
        };
        HEIGHT = new ViewProperty("height", f) { // from class: org.miui.animation.property.ViewProperty.12
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.getLayoutParams().height = (int) value;
                view.setTag(R.id.miuix_animation_tag_set_height, Float.valueOf(value));
                view.requestLayout();
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                int height = view.getHeight();
                Float f4 = (Float) view.getTag(R.id.miuix_animation_tag_set_height);
                if (f4 == null) {
                    if (height == 0 && ViewProperty.isInInitLayout(view)) {
                        height = view.getMeasuredHeight();
                    }
                    return height;
                }
                return f4.floatValue();
            }
        };
        WIDTH = new ViewProperty("width", f) { // from class: org.miui.animation.property.ViewProperty.13
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.getLayoutParams().width = (int) value;
                view.setTag(R.id.miuix_animation_tag_set_width, Float.valueOf(value));
                view.requestLayout();
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                int width = view.getWidth();
                Float f4 = (Float) view.getTag(R.id.miuix_animation_tag_set_width);
                if (f4 == null) {
                    if (width == 0 && ViewProperty.isInInitLayout(view)) {
                        width = view.getMeasuredWidth();
                    }
                    return width;
                }
                return f4.floatValue();
            }
        };
        float f4 = 0.00390625f;
        ALPHA = new ViewProperty("alpha", f4) { // from class: org.miui.animation.property.ViewProperty.14
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setAlpha(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getAlpha();
            }
        };
        TRANSITION_ALPHA = new ViewProperty("transitionAlpha", f4) { // from class: org.miui.animation.property.ViewProperty.15
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setTransitionAlpha(value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getTransitionAlpha();
            }
        };
        AUTO_ALPHA = new ViewProperty("autoAlpha", f4) { // from class: org.miui.animation.property.ViewProperty.16
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setAlpha(value);
                boolean z = Math.abs(value) <= 0.00390625f;
                if (view.getVisibility() != 0 && value > 0.0f && !z) {
                    view.setVisibility(0);
                } else if (z) {
                    view.setVisibility(8);
                }
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getAlpha();
            }
        };
        SCROLL_X = new ViewProperty("scrollX", f) { // from class: org.miui.animation.property.ViewProperty.17
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setScrollX((int) value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getScrollX();
            }
        };
        SCROLL_Y = new ViewProperty("scrollY", f) { // from class: org.miui.animation.property.ViewProperty.18
            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setScrollY((int) value);
            }

            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getScrollY();
            }
        };
        FOREGROUND = new ViewProperty("deprecated_foreground", f4) { // from class: org.miui.animation.property.ViewProperty.19
            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return 0.0f;
            }

            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
            }
        };
        BACKGROUND = new ViewProperty("deprecated_background", f4) { // from class: org.miui.animation.property.ViewProperty.20
            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return 0.0f;
            }

            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
            }
        };
        ELEVATION = new ViewProperty("elevation", f3) { // from class: org.miui.animation.property.ViewProperty.21
            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getElevation();
            }

            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setElevation(value);
            }
        };
        float f5 = 3.3333333E-4f;
        BIG_VIEW_SCALE_X = new ViewProperty("bigViewScaleX", f5) { // from class: org.miui.animation.property.ViewProperty.22
            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getScaleX();
            }

            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setScaleX(value);
            }
        };
        BIG_VIEW_SCALE_Y = new ViewProperty("bigViewScaleY", f5) { // from class: org.miui.animation.property.ViewProperty.23
            @Override // org.miui.animation.property.FloatProperty
            public float getValue(View view) {
                return view.getScaleY();
            }

            @Override // org.miui.animation.property.FloatProperty
            public void setValue(View view, float value) {
                view.setScaleY(value);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isInInitLayout(View view) {
        return view.getTag(R.id.miuix_animation_tag_init_layout) != null;
    }
}
