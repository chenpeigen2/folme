package org.miui.folme.demo;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Collection;
import java.util.Locale;

import org.miui.animation.Folme;
import org.miui.animation.FolmeEase;
import org.miui.animation.ITouchStyle;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.EngineListener;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.ViewProperty;

public class MainActivity extends AppCompatActivity {

    private int touchCount = 0;
    private boolean isExpanded = false;
    private boolean isBannerVisible = true;
    private boolean isCounterHigh = false;

    private float damping = 0.70f;
    private float response = 0.40f;

    private float downRawX;
    private float downRawY;
    private float startTransX;
    private float startTransY;
    private VelocityTracker velocityTracker;

    private final Object valueHolder = new Object();

    private EngineListener engineListener;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Folme.appContext = getApplicationContext();
        setContentView(R.layout.activity_main);

        // Live EngineListener status badge (Folme 4.0 API)
        TextView tvEngineStatus = findViewById(R.id.tvEngineStatus);
        engineListener = new EngineListener() {
            @Override
            public void onBegin() {
                tvEngineStatus.post(() -> {
                    tvEngineStatus.setText("RUNNING");
                    tvEngineStatus.setTextColor(0xFF059669);
                });
            }

            @Override
            public void onDoFrame(long totalTimeNanos, long deltaNanos) {
            }

            @Override
            public void onComplete() {
                tvEngineStatus.post(() -> {
                    tvEngineStatus.setText("IDLE");
                    tvEngineStatus.setTextColor(0xFF475569);
                });
            }
        };
        Folme.addEngineListener(engineListener);

        // 1. Touch spring + click counter
        TextView cardTouch = findViewById(R.id.cardTouch);
        Folme.useAt(cardTouch)
                .touch()
                .setScale(0.92f, ITouchStyle.TouchType.DOWN)
                .setAlpha(0.85f, ITouchStyle.TouchType.DOWN)
                .handleTouchOf(cardTouch);
        cardTouch.setOnClickListener(v -> {
            touchCount++;
            cardTouch.setText(String.format(Locale.US, "按住 / 点击体验（已点击 %d 次）", touchCount));
        });

        // 2. Interactive Spring Parameter Lab
        View springTrack = findViewById(R.id.springTrack);
        View stateBox = findViewById(R.id.stateBox);
        TextView tvSpringParams = findViewById(R.id.tvSpringParams);
        SeekBar seekDamping = findViewById(R.id.seekDamping);
        SeekBar seekResponse = findViewById(R.id.seekResponse);
        Button btnToggleState = findViewById(R.id.btnToggleState);

        SeekBar.OnSeekBarChangeListener paramListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                damping = 0.20f + (seekDamping.getProgress() / 100.0f);
                response = 0.15f + (seekResponse.getProgress() / 100.0f);
                tvSpringParams.setText(String.format(Locale.US, "damping = %.2f  |  response = %.2f", damping, response));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        };
        seekDamping.setOnSeekBarChangeListener(paramListener);
        seekResponse.setOnSeekBarChangeListener(paramListener);

        btnToggleState.setOnClickListener(v -> {
            isExpanded = !isExpanded;
            float maxTravel = Math.max(200f, springTrack.getWidth() - springTrack.getPaddingLeft()
                    - springTrack.getPaddingRight() - stateBox.getWidth());
            AnimConfig springConfig = new AnimConfig().setEase(FolmeEase.spring(damping, response));
            AnimState targetState = new AnimState(isExpanded ? "expanded" : "collapsed")
                    .add(ViewProperty.TRANSLATION_X, isExpanded ? maxTravel : 0f)
                    .add(ViewProperty.ROTATION, isExpanded ? 180f : 0f)
                    .add(ViewProperty.SCALE_X, isExpanded ? 1.18f : 1.0f)
                    .add(ViewProperty.SCALE_Y, isExpanded ? 1.18f : 1.0f);
            Folme.useAt(stateBox).state().to(targetState, springConfig);
        });

        // 3. Draggable Spring Ball with velocity handoff & ScrollView disambiguation
        View dragBall = findViewById(R.id.dragBall);
        AnimConfig snapConfig = new AnimConfig().setEase(FolmeEase.spring(0.62f, 0.38f));

        dragBall.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    Folme.useAt(v).state().cancel();
                    if (velocityTracker != null) {
                        velocityTracker.recycle();
                    }
                    velocityTracker = VelocityTracker.obtain();
                    velocityTracker.addMovement(event);
                    downRawX = event.getRawX();
                    downRawY = event.getRawY();
                    startTransX = v.getTranslationX();
                    startTransY = v.getTranslationY();
                    Folme.useAt(v).state().to(
                            new AnimState("grab")
                                    .add(ViewProperty.SCALE_X, 1.14f)
                                    .add(ViewProperty.SCALE_Y, 1.14f),
                            snapConfig
                    );
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (velocityTracker != null) {
                        velocityTracker.addMovement(event);
                    }
                    v.setTranslationX(startTransX + (event.getRawX() - downRawX));
                    v.setTranslationY(startTransY + (event.getRawY() - downRawY));
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.getParent().requestDisallowInterceptTouchEvent(false);
                    float vx = 0f;
                    float vy = 0f;
                    if (velocityTracker != null) {
                        velocityTracker.computeCurrentVelocity(1000);
                        vx = velocityTracker.getXVelocity();
                        vy = velocityTracker.getYVelocity();
                        velocityTracker.recycle();
                        velocityTracker = null;
                    }
                    Folme.useAt(v).getTarget().setVelocity(ViewProperty.TRANSLATION_X, vx);
                    Folme.useAt(v).getTarget().setVelocity(ViewProperty.TRANSLATION_Y, vy);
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

        // 4. Visible & Blink
        View visibleBanner = findViewById(R.id.visibleBanner);
        Button btnToggleVisible = findViewById(R.id.btnToggleVisible);
        Button btnBlink = findViewById(R.id.btnBlink);

        btnToggleVisible.setOnClickListener(v -> {
            isBannerVisible = !isBannerVisible;
            if (isBannerVisible) {
                Folme.useAt(visibleBanner).visible().show();
            } else {
                Folme.useAt(visibleBanner).visible().hide();
            }
        });

        btnBlink.setOnClickListener(v -> {
            if (!isBannerVisible) {
                isBannerVisible = true;
                Folme.useAt(visibleBanner).visible().show();
            }
            Folme.useAt(visibleBanner).blink().startBlink(3);
        });

        // 5. ValueTarget numeric spring counter
        TextView tvValueCounter = findViewById(R.id.tvValueCounter);
        Button btnAnimateValue = findViewById(R.id.btnAnimateValue);
        AnimConfig valueConfig = new AnimConfig()
                .setEase(FolmeEase.spring(0.82f, 0.55f))
                .addListeners(new TransitionListener() {
                    @Override
                    public void onUpdate(Object toTag, Collection<UpdateInfo> updateList) {
                        UpdateInfo info = UpdateInfo.findByName(updateList, "num");
                        if (info != null) {
                            tvValueCounter.setText(String.format(Locale.US, "%.1f", info.getFloatValue()));
                        }
                    }
                });
        Folme.useValue(valueHolder).setTo("num", 0f);
        btnAnimateValue.setOnClickListener(v -> {
            isCounterHigh = !isCounterHigh;
            Folme.useValue(valueHolder).to("num", isCounterHigh ? 100f : 0f, valueConfig);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (engineListener != null) {
            Folme.removeEngineListener(engineListener);
        }
        Folme.clean(valueHolder);
    }
}
