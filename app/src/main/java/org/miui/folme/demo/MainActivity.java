package org.miui.folme.demo;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import org.miui.animation.Folme;
import org.miui.animation.ITouchStyle;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.controller.AnimState;
import org.miui.animation.property.ViewProperty;
import org.miui.animation.utils.EaseManager;

public class MainActivity extends AppCompatActivity {

    private boolean isExpanded = false;
    private boolean isBannerVisible = true;
    private float downRawX;
    private float downRawY;
    private float startTransX;
    private float startTransY;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Touch spring animation
        View cardTouch = findViewById(R.id.cardTouch);
        Folme.useAt(cardTouch)
                .touch()
                .setScale(0.92f, ITouchStyle.TouchType.DOWN)
                .setAlpha(0.85f, ITouchStyle.TouchType.DOWN)
                .handleTouchOf(cardTouch);

        // 2. State spring transition
        View stateBox = findViewById(R.id.stateBox);
        Button btnToggleState = findViewById(R.id.btnToggleState);
        AnimConfig springConfig = new AnimConfig()
                .setEase(EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING_PHY, 0.75f, 0.45f));

        btnToggleState.setOnClickListener(v -> {
            isExpanded = !isExpanded;
            AnimState targetState = new AnimState(isExpanded ? "expanded" : "collapsed")
                    .add(ViewProperty.TRANSLATION_X, isExpanded ? 360f : 0f)
                    .add(ViewProperty.ROTATION, isExpanded ? 180f : 0f)
                    .add(ViewProperty.SCALE_X, isExpanded ? 1.25f : 1.0f)
                    .add(ViewProperty.SCALE_Y, isExpanded ? 1.25f : 1.0f);
            Folme.useAt(stateBox).state().to(targetState, springConfig);
        });

        // 3. Visible show / hide animation
        View visibleBanner = findViewById(R.id.visibleBanner);
        Button btnToggleVisible = findViewById(R.id.btnToggleVisible);
        btnToggleVisible.setOnClickListener(v -> {
            isBannerVisible = !isBannerVisible;
            if (isBannerVisible) {
                Folme.useAt(visibleBanner).visible().show();
            } else {
                Folme.useAt(visibleBanner).visible().hide();
            }
        });

        // 4. Drag & spring snap-back
        View dragBall = findViewById(R.id.dragBall);
        AnimConfig snapConfig = new AnimConfig()
                .setEase(EaseManager.getStyle(EaseManager.EaseStyleDef.SPRING_PHY, 0.65f, 0.35f));

        dragBall.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    Folme.useAt(v).state().cancel();
                    downRawX = event.getRawX();
                    downRawY = event.getRawY();
                    startTransX = v.getTranslationX();
                    startTransY = v.getTranslationY();
                    Folme.useAt(v).state().to(
                            new AnimState("grab")
                                    .add(ViewProperty.SCALE_X, 1.12f)
                                    .add(ViewProperty.SCALE_Y, 1.12f),
                            snapConfig
                    );
                    return true;
                case MotionEvent.ACTION_MOVE:
                    v.setTranslationX(startTransX + (event.getRawX() - downRawX));
                    v.setTranslationY(startTransY + (event.getRawY() - downRawY));
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    Folme.useAt(v).state().to(
                            new AnimState("origin")
                                    .add(ViewProperty.TRANSLATION_X, 0f)
                                    .add(ViewProperty.TRANSLATION_Y, 0f)
                                    .add(ViewProperty.SCALE_X, 1.0f)
                                    .add(ViewProperty.SCALE_Y, 1.0f),
                            snapConfig
                    );
                    return true;
                default:
                    return false;
            }
        });
    }
}
