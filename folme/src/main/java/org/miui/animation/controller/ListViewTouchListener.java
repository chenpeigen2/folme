package org.miui.animation.controller;

import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.AbsListView;

import java.util.Map;
import java.util.WeakHashMap;

public class ListViewTouchListener implements View.OnTouchListener {

    private WeakHashMap<View, View.OnTouchListener> mListeners = new WeakHashMap<>();

    private Rect mRect = new Rect();
    private float mDownX = Float.MAX_VALUE, mDownY = Float.MAX_VALUE;
    private int mTouchSlop;

    ListViewTouchListener(AbsListView v) {
        mTouchSlop = ViewConfiguration.get(v.getContext()).getScaledTouchSlop();
    }

    @Override
    public boolean onTouch(View v, final MotionEvent event) {
        boolean isScrolling = false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                mDownX = event.getRawX();
                mDownY = event.getRawY();
                break;
            case MotionEvent.ACTION_MOVE:
                isScrolling = event.getRawY() - mDownY > mTouchSlop
                        || event.getRawX() - mDownX > mTouchSlop;
                break;
            default:
                mDownX = mDownY = Float.MAX_VALUE;
                break;
        }
        notifyItemListeners((AbsListView) v, event, isScrolling);
        return false;
    }

    public void putListener(View view, View.OnTouchListener touchListener) {
        mListeners.put(view, touchListener);
    }

    private void notifyItemListeners(AbsListView listView, MotionEvent event, boolean isScrolling) {
        View touchedView = getTouchedItemView(listView, event);
        for (Map.Entry<View, View.OnTouchListener> entry : mListeners.entrySet()) {
            View view = entry.getKey();
            boolean isOnTouchView = !isScrolling && view == touchedView;
            entry.getValue().onTouch(view, isOnTouchView ? event : null);
        }
    }

    private View getTouchedItemView(AbsListView listView, MotionEvent event) {
        int x = (int) event.getX();
        int y = (int) event.getY();
        for (int i = 0, n = listView.getChildCount(); i < n; i++) {
            View child = listView.getChildAt(i);
            child.getLocalVisibleRect(mRect);
            mRect.offset(child.getLeft(), child.getTop());
            if (mRect.contains(x, y)) {
                return child;
            }
        }
        return null;
    }
}
