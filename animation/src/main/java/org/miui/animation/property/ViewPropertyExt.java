package org.miui.animation.property;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;

import org.miui.animation.R;

public class ViewPropertyExt {

    private ViewPropertyExt() {}

    public static class ForegroundProperty extends ViewProperty implements IIntValueProperty<View> {

        private ForegroundProperty() {
            super("foreground", 1f / 256f);
        }

        @Override
        public float getValue(View object) {
            return 0;
        }

        @Override
        public void setValue(View object, float value) {
            // do nothing
        }

        @Override
        public int getIntValue(View view) {
            Object tag = view.getTag(R.id.miuix_animation_tag_foreground_color);
            return tag instanceof Integer ? (Integer) tag : 0;
        }

        @Override
        public void setIntValue(View view, int value) {
            view.setTag(R.id.miuix_animation_tag_foreground_color, value);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Drawable fg = view.getForeground();
                if (fg != null) {
                    fg.invalidateSelf();
                }
            }
        }
    }

    public static class BackgroundProperty extends ViewProperty implements IIntValueProperty<View> {

        private BackgroundProperty() {
            super("background", 1f / 256f);
        }

        @Override
        public float getValue(View object) {
            return 0;
        }

        @Override
        public void setValue(View object, float value) {
            // do nothing
        }

        @Override
        public void setIntValue(View target, int value) {
            target.setBackgroundColor(value);
        }

        @Override
        public int getIntValue(View target) {
            Drawable bg = target.getBackground();
            if (bg instanceof ColorDrawable) {
                return ((ColorDrawable) bg).getColor();
            }
            return 0;
        }
    }

    public static final ForegroundProperty FOREGROUND = new ForegroundProperty();

    public static final BackgroundProperty BACKGROUND = new BackgroundProperty();
}
