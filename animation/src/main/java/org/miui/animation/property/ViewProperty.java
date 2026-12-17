/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.property;

import android.os.Build;
import android.view.View;

import androidx.annotation.RequiresApi;

import org.miui.animation.R;
import org.miui.animation.physics.DynamicAnimation;

/**
 * ViewProperty holds the access of a property of a {@link View}. When an miui.animation is
 * created with a {@link ViewProperty} instance, the corresponding property value of the view
 * will be updated through this ViewProperty instance.
 */
public abstract class ViewProperty extends FloatProperty<View> {

    public ViewProperty(String name) {
        super(name, 1f);
    }

    public ViewProperty(String name, float minVisibleChange) {
        super(name, minVisibleChange);
    }

    @Override
    public String toString() {
        return "ViewProperty{" +
                "name='" + mPropertyName + '\'' +
                ",min='" + mMinVisibleChange + '\'' +
                '}';
    }

    /**
     * View's translationX property.
     */
    public static final ViewProperty TRANSLATION_X = new ViewProperty("translationX", 1f) {
        @Override
        public void setValue(View view, float value) {
            view.setTranslationX(value);
        }

        @Override
        public float getValue(View view) {
            return view.getTranslationX();
        }
    };

    /**
     * View's translationY property.
     */
    public static final ViewProperty TRANSLATION_Y = new ViewProperty("translationY", 1f) {
        @Override
        public void setValue(View view, float value) {
            view.setTranslationY(value);
        }

        @Override
        public float getValue(View view) {
            return view.getTranslationY();
        }
    };

    /**
     * View's translationZ property.
     */
    public static final ViewProperty TRANSLATION_Z = new ViewProperty("translationZ", 1f) {
        @Override
        public void setValue(View view, float value) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                view.setTranslationZ(value);
            }
        }

        @Override
        public float getValue(View view) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                return view.getTranslationZ();
            }
            return 0f;
        }
    };

    /**
     * View's scaleX property.
     */
    public static final ViewProperty SCALE_X = new ViewProperty("scaleX", 1 / 250f) {
        @Override
        public void setValue(View view, float value) {
            view.setScaleX(value);
        }

        @Override
        public float getValue(View view) {
            return view.getScaleX();
        }
    };

    /**
     * View's scaleY property.
     */
    public static final ViewProperty SCALE_Y = new ViewProperty("scaleY", 1 / 250f) {
        @Override
        public void setValue(View view, float value) {
            view.setScaleY(value);
        }

        @Override
        public float getValue(View view) {
            return view.getScaleY();
        }
    };

    /**
     * View's rotation property.
     */
    public static final ViewProperty ROTATION = new ViewProperty("rotation", 1 / 10f) {
        @Override
        public void setValue(View view, float value) {
            view.setRotation(value);
        }

        @Override
        public float getValue(View view) {
            return view.getRotation();
        }
    };

    /**
     * View's rotationX property.
     */
    public static final ViewProperty ROTATION_X = new ViewProperty("rotationX", 1 / 10f) {
        @Override
        public void setValue(View view, float value) {
            view.setRotationX(value);
        }

        @Override
        public float getValue(View view) {
            return view.getRotationX();
        }
    };

    /**
     * View's rotationY property.
     */
    public static final ViewProperty ROTATION_Y = new ViewProperty("rotationY", 1 / 10f) {
        @Override
        public void setValue(View view, float value) {
            view.setRotationY(value);
        }

        @Override
        public float getValue(View view) {
            return view.getRotationY();
        }
    };

    /**
     * View's x property.
     */
    public static final ViewProperty X = new ViewProperty("x", 1f) {
        @Override
        public void setValue(View view, float value) {
            view.setX(value);
        }

        @Override
        public float getValue(View view) {
            return view.getX();
        }
    };

    /**
     * View's y property.
     */
    public static final ViewProperty Y = new ViewProperty("y", 1f) {
        @Override
        public void setValue(View view, float value) {
            view.setY(value);
        }

        @Override
        public float getValue(View view) {
            return view.getY();
        }
    };

    /**
     * View's z property.
     */
    public static final ViewProperty Z = new ViewProperty("z", 1f) {
        @Override
        public void setValue(View view, float value) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                view.setZ(value);
            }
        }

        @Override
        public float getValue(View view) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                return view.getZ();
            }
            return 0f;
        }
    };

    /**
     * View's height property.
     */
    public static final ViewProperty HEIGHT = new ViewProperty("height", 1f) {

        @Override
        public void setValue(View view, float value) {
            view.getLayoutParams().height = (int) value;
            view.setTag(R.id.miuix_animation_tag_set_height, value);
            view.requestLayout();
        }

        @Override
        public float getValue(View view) {
            int height = view.getHeight();
            Float value = (Float) view.getTag(R.id.miuix_animation_tag_set_height);
            if (value != null) {
                return value;
            }
            if (height == 0 && ViewProperty.isInInitLayout(view)) {
                height = view.getMeasuredHeight();
            }
            return height;
        }
    };

    /**
     * View's width property.
     */
    public static final ViewProperty WIDTH = new ViewProperty("width", 1f) {

        @Override
        public void setValue(View view, float value) {
            view.getLayoutParams().width = (int) value;
            view.setTag(R.id.miuix_animation_tag_set_width, value);
            view.requestLayout();
        }

        @Override
        public float getValue(View view) {
            int width = view.getWidth();
            Float value = (Float) view.getTag(R.id.miuix_animation_tag_set_width);
            if (value != null) {
                return value;
            }
            if (width == 0 && ViewProperty.isInInitLayout(view)) {
                width = view.getMeasuredWidth();
            }
            return width;
        }
    };

    /**
     * View's alpha property.
     */
    public static final ViewProperty ALPHA = new ViewProperty("alpha", 1 / 256f) {
        @Override
        public void setValue(View view, float value) {
            view.setAlpha(value);
        }

        @Override
        public float getValue(View view) {
            return view.getAlpha();
        }
    };

    /**
     * View's alpha property.
     */
    @RequiresApi(api = Build.VERSION_CODES.Q)
    public static final ViewProperty TRANSITION_ALPHA = new ViewProperty("transitionAlpha", 1 / 256f) {
        @Override
        public void setValue(View view, float value) {
            view.setTransitionAlpha(value);
        }

        @Override
        public float getValue(View view) {
            return view.getTransitionAlpha();
        }
    };


    /**
     * View's alpha property.
     */
    public static final ViewProperty AUTO_ALPHA = new ViewProperty("autoAlpha", 1 / 256f) {
        @Override
        public void setValue(View view, float value) {
            view.setAlpha(value);
            boolean isTransparent = Math.abs(value) <= DynamicAnimation.MIN_VISIBLE_CHANGE_ALPHA;
            if (view.getVisibility() != View.VISIBLE && value > 0 && !isTransparent) {
                view.setVisibility(View.VISIBLE);
            } else if (isTransparent) {
                view.setVisibility(View.GONE);
            }
        }

        @Override
        public float getValue(View view) {
            return view.getAlpha();
        }
    };

    // Properties below are not RenderThread compatible
    /**
     * View's scrollX property.
     */
    public static final ViewProperty SCROLL_X = new ViewProperty("scrollX", 1f) {
        @Override
        public void setValue(View view, float value) {
            view.setScrollX((int) value);
        }

        @Override
        public float getValue(View view) {
            return view.getScrollX();
        }
    };

    /**
     * View's scrollY property.
     */
    public static final ViewProperty SCROLL_Y = new ViewProperty("scrollY", 1f) {
        @Override
        public void setValue(View view, float value) {
            view.setScrollY((int) value);
        }

        @Override
        public float getValue(View view) {
            return view.getScrollY();
        }
    };

    /**
     * View's foreground property.
     *
     * @Deprecated use ViewPropertyExt.FOREGROUND instead
     */
    public static final ViewProperty FOREGROUND = new ViewProperty("deprecated_foreground", 1f / 256f) {
        @Override
        public void setValue(View view, float value) {
            // do nothing
        }

        @Override
        public float getValue(View view) {
            return 0;
        }
    };

    /**
     * View's background property.
     *
     * @Deprecated
     */
    public static final ViewProperty BACKGROUND = new ViewProperty("deprecated_background", 1f / 256f) {
        @Override
        public void setValue(View view, float value) {
            // do nothing
        }

        @Override
        public float getValue(View view) {
            return 0;
        }
    };

    public static final ViewProperty ELEVATION = new ViewProperty("elevation", 1f / 10f) {
        @Override
        public float getValue(View view) {
            return view.getElevation();
        }

        @Override
        public void setValue(View view, float value) {
            view.setElevation(value);
        }
    };

    private static boolean isInInitLayout(View view) {
        return view.getTag(R.id.miuix_animation_tag_init_layout) != null;
    }
}
