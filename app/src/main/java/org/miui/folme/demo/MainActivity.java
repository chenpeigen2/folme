package org.miui.folme.demo;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Collection;
import java.util.Locale;
import java.util.Random;

import org.miui.animation.Folme;
import org.miui.animation.FolmeEase;
import org.miui.animation.IHoverStyle;
import org.miui.animation.ITouchStyle;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.EngineListener;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.physics.FlingAnimation;
import org.miui.animation.physics.SpringAnimation;
import org.miui.animation.physics.SpringAnimationSet;
import org.miui.animation.physics.SpringForce;
import org.miui.animation.physics.SpringStepForce;
import org.miui.animation.property.ViewProperty;
import org.miui.animation.property.ViewPropertyExt;
import org.miui.animation.styles.AlphaBlendingStateEffect;
import org.miui.animation.styles.ColorStateEffect;

public class MainActivity extends AppCompatActivity {

    private final int[] touchCounts = new int[4];
    private boolean isBannerVisible = true;
    private boolean isExpanded = false;
    private boolean isRaceAtEnd = false;
    private boolean isMorphExpanded = false;

    private float damping = 0.70f;
    private float response = 0.40f;

    private float downRawX, downRawY, startTransX, startTransY;
    private VelocityTracker velocityTracker;

    private float chainDownX, chainDownY, chainStartX, chainStartY;
    private float flingDownX, flingStartX;
    private VelocityTracker flingVelocityTracker;
    private FlingAnimation activeFling;

    private final Object gaugeHolder = new Object();
    private final Random random = new Random();
    private EngineListener engineListener;
    private AlphaBlendingStateEffect alphaStateEffect;
    private ColorStateEffect colorStateEffect;
    private boolean isHovered = false;
    private boolean isStepAtEnd = false;

    private TextView tvFps;
    private long fpsStartNanos = 0L;
    private int fpsFrameCount = 0;
    private boolean fpsTracking = false;
    private final Choreographer.FrameCallback fpsCallback = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            if (!fpsTracking) {
                return;
            }
            if (fpsStartNanos == 0L) {
                fpsStartNanos = frameTimeNanos;
            }
            fpsFrameCount++;
            long elapsedNanos = frameTimeNanos - fpsStartNanos;
            if (elapsedNanos >= 500_000_000L) {
                int fps = Math.round((fpsFrameCount * 1_000_000_000f) / elapsedNanos);
                if (tvFps != null) {
                    tvFps.setText(fps + " FPS");
                    if (fps >= 55) {
                        tvFps.setTextColor(0xFF059669);
                    } else if (fps >= 30) {
                        tvFps.setTextColor(0xFFD97706);
                    } else {
                        tvFps.setTextColor(0xFFDC2626);
                    }
                }
                fpsStartNanos = frameTimeNanos;
                fpsFrameCount = 0;
            }
            Choreographer.getInstance().postFrameCallback(this);
        }
    };

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Folme.appContext = getApplicationContext();
        setContentView(R.layout.activity_main);

        tvFps = findViewById(R.id.tvFps);
        setupEngineBadge();
        setupTabs();
        setupPageTouch();
        setupPagePhysics();
        setupPageGesture();
        setupPageMorph();
        setupPageApi();
    }

    private void setupEngineBadge() {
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
    }

    private void setupTabs() {
        TextView[] tabs = new TextView[]{
                findViewById(R.id.tabTouch),
                findViewById(R.id.tabPhysics),
                findViewById(R.id.tabGesture),
                findViewById(R.id.tabMorph),
                findViewById(R.id.tabApi)
        };
        View[] pages = new View[]{
                findViewById(R.id.pageTouch),
                findViewById(R.id.pagePhysics),
                findViewById(R.id.pageGesture),
                findViewById(R.id.pageMorph),
                findViewById(R.id.pageApi)
        };
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            Folme.useAt(tabs[i]).touch().setScale(0.94f, ITouchStyle.TouchType.DOWN).handleTouchOf(tabs[i]);
            tabs[i].setOnClickListener(v -> {
                for (int j = 0; j < tabs.length; j++) {
                    boolean selected = (j == index);
                    tabs[j].setBackgroundResource(selected ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
                    tabs[j].setTextColor(selected ? 0xFFFFFFFF : 0xFF334155);
                    pages[j].setVisibility(selected ? View.VISIBLE : View.GONE);
                }
            });
        }
    }

    private void setupPageTouch() {
        int[] cardIds = {R.id.cardTouch1, R.id.cardTouch2, R.id.cardTouch3, R.id.cardTouch4};
        String[] labels = {"标准 0.92x", "Q弹 0.84x", "轻按 0.96x", "Tint 高亮"};
        float[] scales = {0.92f, 0.84f, 0.96f, 0.94f};

        for (int i = 0; i < cardIds.length; i++) {
            final int idx = i;
            TextView card = findViewById(cardIds[i]);
            ITouchStyle touch = Folme.useAt(card).touch()
                    .setScale(scales[i], ITouchStyle.TouchType.DOWN);
            if (i == 3) {
                touch.setTint(0.22f, 0.15f, 0.39f, 0.92f);
            } else {
                touch.setAlpha(0.86f, ITouchStyle.TouchType.DOWN);
            }
            touch.handleTouchOf(card);
            card.setOnClickListener(v -> {
                touchCounts[idx]++;
                card.setText(String.format(Locale.US, "%s\n点击 %d", labels[idx], touchCounts[idx]));
            });
        }

        // Visible & Blink
        View visibleBanner = findViewById(R.id.visibleBanner);
        findViewById(R.id.btnToggleVisible).setOnClickListener(v -> {
            isBannerVisible = !isBannerVisible;
            if (isBannerVisible) {
                Folme.useAt(visibleBanner).visible().show();
            } else {
                Folme.useAt(visibleBanner).visible().hide();
            }
        });
        findViewById(R.id.btnBlink).setOnClickListener(v -> {
            if (!isBannerVisible) {
                isBannerVisible = true;
                Folme.useAt(visibleBanner).visible().show();
            }
            Folme.useAt(visibleBanner).blink().startBlink(3);
        });

        // Folme 4.0 AlphaBlendingStateEffect
        TextView effectTarget = findViewById(R.id.stateEffectTarget);
        alphaStateEffect = new AlphaBlendingStateEffect(alpha -> {
            effectTarget.setAlpha(alpha);
            effectTarget.setText(String.format(Locale.US, "当前透明度 alpha = %.2f", alpha));
        });
        alphaStateEffect.normalAlpha = 1.0f;
        alphaStateEffect.pressedAlpha = 0.60f;
        alphaStateEffect.hoveredAlpha = 0.85f;
        alphaStateEffect.disabledAlpha = 0.35f;
        alphaStateEffect.setEnableAnim(true);
        alphaStateEffect.initStates();

        findViewById(R.id.btnEffectNormal).setOnClickListener(v ->
                alphaStateEffect.onStateChange(new int[]{android.R.attr.state_enabled}));
        findViewById(R.id.btnEffectPressed).setOnClickListener(v ->
                alphaStateEffect.onStateChange(new int[]{android.R.attr.state_enabled, android.R.attr.state_pressed}));
        findViewById(R.id.btnEffectDisabled).setOnClickListener(v ->
                alphaStateEffect.onStateChange(new int[]{}));
    }

    private void setupPagePhysics() {
        View springTrack = findViewById(R.id.springTrack);
        View stateBox = findViewById(R.id.stateBox);
        TextView tvSpringParams = findViewById(R.id.tvSpringParams);
        SpringCurveView curveView = findViewById(R.id.springCurveView);
        SeekBar seekDamping = findViewById(R.id.seekDamping);
        SeekBar seekResponse = findViewById(R.id.seekResponse);

        Runnable syncParams = () -> {
            damping = 0.15f + (seekDamping.getProgress() / 100.0f);
            response = 0.12f + (seekResponse.getProgress() / 100.0f);
            tvSpringParams.setText(String.format(Locale.US, "damping = %.2f  |  response = %.2f", damping, response));
            curveView.setSpringParams(damping, response);
        };
        syncParams.run();

        SeekBar.OnSeekBarChangeListener seekListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                syncParams.run();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        };
        seekDamping.setOnSeekBarChangeListener(seekListener);
        seekResponse.setOnSeekBarChangeListener(seekListener);

        findViewById(R.id.btnPresetBouncy).setOnClickListener(v -> {
            seekDamping.setProgress(30); // 0.45
            seekResponse.setProgress(23); // 0.35
        });
        findViewById(R.id.btnPresetMiui).setOnClickListener(v -> {
            seekDamping.setProgress(70); // 0.85
            seekResponse.setProgress(23); // 0.35
        });
        findViewById(R.id.btnPresetCritical).setOnClickListener(v -> {
            seekDamping.setProgress(85); // 1.00
            seekResponse.setProgress(28); // 0.40
        });
        findViewById(R.id.btnPresetHeavy).setOnClickListener(v -> {
            seekDamping.setProgress(105); // 1.20
            seekResponse.setProgress(43); // 0.55
        });

        findViewById(R.id.btnToggleState).setOnClickListener(v -> {
            isExpanded = !isExpanded;
            float maxTravel = Math.max(200f, springTrack.getWidth() - springTrack.getPaddingLeft()
                    - springTrack.getPaddingRight() - stateBox.getWidth());
            AnimConfig springConfig = new AnimConfig().setEase(FolmeEase.spring(damping, response));
            AnimState targetState = new AnimState(isExpanded ? "expanded" : "collapsed")
                    .add(ViewProperty.TRANSLATION_X, isExpanded ? maxTravel : 0f)
                    .add(ViewProperty.ROTATION, isExpanded ? 180f : 0f)
                    .add(ViewProperty.SCALE_X, isExpanded ? 1.16f : 1.0f)
                    .add(ViewProperty.SCALE_Y, isExpanded ? 1.16f : 1.0f);
            Folme.useAt(stateBox).state().to(targetState, springConfig);
        });

        // Easing Race
        View raceTrack = findViewById(R.id.raceTrack);
        View[] dots = {
                findViewById(R.id.raceDot1),
                findViewById(R.id.raceDot2),
                findViewById(R.id.raceDot3),
                findViewById(R.id.raceDot4),
                findViewById(R.id.raceDot5),
                findViewById(R.id.raceDot6)
        };
        AnimConfig[] raceConfigs = {
                new AnimConfig().setEase(FolmeEase.spring(0.75f, 0.45f)),
                new AnimConfig().setEase(FolmeEase.sineOut(500)),
                new AnimConfig().setEase(FolmeEase.expoOut(500)),
                new AnimConfig().setEase(FolmeEase.cubicInOut(500)),
                new AnimConfig().setEase(FolmeEase.bounce(600)),
                new AnimConfig().setEase(FolmeEase.linear(500))
        };
        findViewById(R.id.btnStartRace).setOnClickListener(v -> {
            isRaceAtEnd = !isRaceAtEnd;
            float dist = Math.max(220f, raceTrack.getWidth() - raceTrack.getPaddingLeft()
                    - raceTrack.getPaddingRight() - dots[0].getWidth());
            for (int i = 0; i < dots.length; i++) {
                Folme.useAt(dots[i]).state().to(ViewProperty.TRANSLATION_X, isRaceAtEnd ? dist : 0f, raceConfigs[i]);
            }
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupPageGesture() {
        // 1. Free drag + velocity handoff
        View dragBall = findViewById(R.id.dragBall);
        TextView tvDragVelocity = findViewById(R.id.tvDragVelocity);
        AnimConfig snapConfig = new AnimConfig().setEase(FolmeEase.spring(0.60f, 0.38f));

        dragBall.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    Folme.useAt(v).state().cancel();
                    if (velocityTracker != null) velocityTracker.recycle();
                    velocityTracker = VelocityTracker.obtain();
                    velocityTracker.addMovement(event);
                    downRawX = event.getRawX();
                    downRawY = event.getRawY();
                    startTransX = v.getTranslationX();
                    startTransY = v.getTranslationY();
                    Folme.useAt(v).state().to(
                            new AnimState("grab").add(ViewProperty.SCALE_X, 1.15f).add(ViewProperty.SCALE_Y, 1.15f),
                            snapConfig
                    );
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (velocityTracker != null) velocityTracker.addMovement(event);
                    v.setTranslationX(startTransX + (event.getRawX() - downRawX));
                    v.setTranslationY(startTransY + (event.getRawY() - downRawY));
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.getParent().requestDisallowInterceptTouchEvent(false);
                    float vx = 0f, vy = 0f;
                    if (velocityTracker != null) {
                        velocityTracker.computeCurrentVelocity(1000);
                        vx = velocityTracker.getXVelocity();
                        vy = velocityTracker.getYVelocity();
                        velocityTracker.recycle();
                        velocityTracker = null;
                    }
                    tvDragVelocity.setText(String.format(Locale.US, "松手速度：vx = %.0f px/s, vy = %.0f px/s", vx, vy));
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

        // 2. Spring Chain
        View leader = findViewById(R.id.chainLeader);
        View[] followers = {
                findViewById(R.id.chainBall1),
                findViewById(R.id.chainBall2),
                findViewById(R.id.chainBall3),
                findViewById(R.id.chainBall4)
        };
        AnimConfig[] chainConfigs = {
                new AnimConfig().setEase(FolmeEase.spring(0.70f, 0.28f)),
                new AnimConfig().setEase(FolmeEase.spring(0.70f, 0.40f)),
                new AnimConfig().setEase(FolmeEase.spring(0.70f, 0.54f)),
                new AnimConfig().setEase(FolmeEase.spring(0.70f, 0.70f))
        };
        leader.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    Folme.useAt(v).state().cancel();
                    chainDownX = event.getRawX();
                    chainDownY = event.getRawY();
                    chainStartX = v.getTranslationX();
                    chainStartY = v.getTranslationY();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float tx = chainStartX + (event.getRawX() - chainDownX);
                    float ty = chainStartY + (event.getRawY() - chainDownY);
                    v.setTranslationX(tx);
                    v.setTranslationY(ty);
                    for (int i = 0; i < followers.length; i++) {
                        Folme.useAt(followers[i]).state().to(
                                new AnimState("follow")
                                        .add(ViewProperty.TRANSLATION_X, tx)
                                        .add(ViewProperty.TRANSLATION_Y, ty),
                                chainConfigs[i]
                        );
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.getParent().requestDisallowInterceptTouchEvent(false);
                    Folme.useAt(v).state().to(
                            new AnimState("reset").add(ViewProperty.TRANSLATION_X, 0f).add(ViewProperty.TRANSLATION_Y, 0f),
                            snapConfig
                    );
                    for (int i = 0; i < followers.length; i++) {
                        Folme.useAt(followers[i]).state().to(
                                new AnimState("reset").add(ViewProperty.TRANSLATION_X, 0f).add(ViewProperty.TRANSLATION_Y, 0f),
                                chainConfigs[i]
                        );
                    }
                    return true;
                default:
                    return false;
            }
        });

        // 3. FlingAnimation Track (:animation physics)
        View flingTrack = findViewById(R.id.flingTrack);
        View flingPuck = findViewById(R.id.flingPuck);
        flingPuck.setOnTouchListener((v, event) -> {
            float maxX = Math.max(100f, flingTrack.getWidth() - flingTrack.getPaddingLeft()
                    - flingTrack.getPaddingRight() - v.getWidth());
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    if (activeFling != null) activeFling.cancel();
                    if (flingVelocityTracker != null) flingVelocityTracker.recycle();
                    flingVelocityTracker = VelocityTracker.obtain();
                    flingVelocityTracker.addMovement(event);
                    flingDownX = event.getRawX();
                    flingStartX = v.getTranslationX();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (flingVelocityTracker != null) flingVelocityTracker.addMovement(event);
                    float nextX = Math.max(0f, Math.min(maxX, flingStartX + (event.getRawX() - flingDownX)));
                    v.setTranslationX(nextX);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.getParent().requestDisallowInterceptTouchEvent(false);
                    float vx = 0f;
                    if (flingVelocityTracker != null) {
                        flingVelocityTracker.computeCurrentVelocity(1000);
                        vx = flingVelocityTracker.getXVelocity();
                        flingVelocityTracker.recycle();
                        flingVelocityTracker = null;
                    }
                    activeFling = new FlingAnimation(v, ViewProperty.TRANSLATION_X)
                            .setStartVelocity(vx)
                            .setMinValue(0f)
                            .setMaxValue(maxX)
                            .setFriction(0.9f);
                    activeFling.start();
                    return true;
                default:
                    return false;
            }
        });
    }

    private void setupPageMorph() {
        // 1. Expandable Morph Card
        View morphCard = findViewById(R.id.morphCard);
        View morphDetail = findViewById(R.id.morphDetail);
        float density = getResources().getDisplayMetrics().density;
        int collapsedH = (int) (76 * density);
        int expandedH = (int) (164 * density);
        AnimConfig morphConfig = new AnimConfig().setEase(FolmeEase.spring(0.82f, 0.42f));

        morphCard.setOnClickListener(v -> {
            isMorphExpanded = !isMorphExpanded;
            Folme.useAt(morphCard).state().to(ViewProperty.HEIGHT, isMorphExpanded ? expandedH : collapsedH, morphConfig);
            Folme.useAt(morphDetail).state().to(ViewProperty.ALPHA, isMorphExpanded ? 1f : 0f, morphConfig);
        });

        // 2. ColorProperty background transition
        View colorStage = findViewById(R.id.colorStage);
        AnimConfig colorConfig = new AnimConfig().setEase(FolmeEase.spring(0.90f, 0.50f));
        int[] btnIds = {R.id.btnColorBlue, R.id.btnColorGreen, R.id.btnColorPurple, R.id.btnColorOrange, R.id.btnColorRose};
        int[] colors = {0xFF2563EB, 0xFF10B981, 0xFF7C3AED, 0xFFF59E0B, 0xFFE11D48};
        for (int i = 0; i < btnIds.length; i++) {
            final int color = colors[i];
            findViewById(btnIds[i]).setOnClickListener(v ->
                    Folme.useAt(colorStage).state().to(ViewPropertyExt.BACKGROUND, color, colorConfig));
        }

        // 3. ValueTarget Radial Gauge
        CircularGaugeView gauge = findViewById(R.id.circularGauge);
        AnimConfig gaugeConfig = new AnimConfig()
                .setEase(FolmeEase.spring(0.72f, 0.50f))
                .addListeners(new TransitionListener() {
                    @Override
                    public void onUpdate(Object toTag, Collection<UpdateInfo> updateList) {
                        UpdateInfo info = UpdateInfo.findByName(updateList, "gauge");
                        if (info != null) {
                            gauge.setProgress(info.getFloatValue());
                        }
                    }
                });
        Folme.useValue(gaugeHolder).setTo("gauge", 0f);
        findViewById(R.id.btnGauge0).setOnClickListener(v -> Folme.useValue(gaugeHolder).to("gauge", 0f, gaugeConfig));
        findViewById(R.id.btnGauge35).setOnClickListener(v -> Folme.useValue(gaugeHolder).to("gauge", 35f, gaugeConfig));
        findViewById(R.id.btnGauge78).setOnClickListener(v -> Folme.useValue(gaugeHolder).to("gauge", 78f, gaugeConfig));
        findViewById(R.id.btnGauge100).setOnClickListener(v -> Folme.useValue(gaugeHolder).to("gauge", 100f, gaugeConfig));
        findViewById(R.id.btnGaugeRand).setOnClickListener(v ->
                Folme.useValue(gaugeHolder).to("gauge", 10f + random.nextInt(91), gaugeConfig));
    }

    private void setupPageApi() {
        // 1. One-Click 16-case API Self-Test
        TextView tvSummary = findViewById(R.id.tvSelfTestSummary);
        TextView tvLog = findViewById(R.id.tvSelfTestLog);
        View apiBox = findViewById(R.id.apiBox);
        TextView colorEffectBox = findViewById(R.id.colorEffectBox);
        FolmeApiSelfTest selfTest = new FolmeApiSelfTest();

        findViewById(R.id.btnRunSelfTest).setOnClickListener(v -> {
            tvLog.setText("Running 16 API tests...");
            selfTest.runAll(apiBox, colorEffectBox, (report, passed, failed, total, finished) -> {
                tvLog.setText(report);
                tvSummary.setText(String.format(Locale.US, "进度：%d/%d PASS, %d FAIL%s",
                        passed, total, failed, finished ? "（已完成）" : "..."));
                tvSummary.setTextColor(failed > 0 ? 0xFFDC2626 : (finished ? 0xFF059669 : 0xFF0284C7));
            });
        });

        // 2. Global Time Ratio
        TextView tvTimeRatio = findViewById(R.id.tvTimeRatio);
        View.OnClickListener ratioClick = v -> {
            float r = 1.0f;
            int id = v.getId();
            if (id == R.id.btnRatio025) r = 0.25f;
            else if (id == R.id.btnRatio050) r = 0.50f;
            else if (id == R.id.btnRatio200) r = 2.00f;
            Folme.setAnimPlayRatio(r);
            tvTimeRatio.setText(String.format(Locale.US, "全局动画速率 Folme.setAnimPlayRatio = %.2fx", Folme.getTimeRatio()));
        };
        findViewById(R.id.btnRatio025).setOnClickListener(ratioClick);
        findViewById(R.id.btnRatio050).setOnClickListener(ratioClick);
        findViewById(R.id.btnRatio100).setOnClickListener(ratioClick);
        findViewById(R.id.btnRatio200).setOnClickListener(ratioClick);

        // 3. Chained State API: fromTo + then + setSpecial + setDelay + focusProperty + resetTo
        View apiTrack = findViewById(R.id.apiTrack);
        TextView tvChainLifecycle = findViewById(R.id.tvChainLifecycle);
        findViewById(R.id.btnApiFromToThen).setOnClickListener(v -> {
            float maxX = Math.max(200f, apiTrack.getWidth() - apiTrack.getPaddingLeft()
                    - apiTrack.getPaddingRight() - apiBox.getWidth());
            AnimConfig cfg = new AnimConfig()
                    .setEase(FolmeEase.spring(0.75f, 0.42f))
                    .setSpecial(ViewProperty.ROTATION, FolmeEase.bounce(650))
                    .addListeners(new TransitionListener() {
                        @Override
                        public void onBegin(Object toTag) {
                            tvChainLifecycle.setText("Lifecycle: onBegin(" + toTag + ")");
                        }

                        @Override
                        public void onComplete(Object toTag) {
                            tvChainLifecycle.setText("Lifecycle: onComplete(" + toTag + ")");
                        }
                    });
            cfg.addFocusPropertyForComplete(ViewProperty.TRANSLATION_X);
            AnimState from = new AnimState("start")
                    .add(ViewProperty.TRANSLATION_X, 0f)
                    .add(ViewProperty.ROTATION, 0f)
                    .add(ViewProperty.SCALE_X, 0.85f)
                    .add(ViewProperty.SCALE_Y, 0.85f);
            AnimState mid = new AnimState("mid")
                    .add(ViewProperty.TRANSLATION_X, maxX)
                    .add(ViewProperty.ROTATION, 360f)
                    .add(ViewProperty.SCALE_X, 1.15f)
                    .add(ViewProperty.SCALE_Y, 1.15f);
            AnimState end = new AnimState("back")
                    .add(ViewProperty.TRANSLATION_X, maxX * 0.4f)
                    .add(ViewProperty.ROTATION, 180f)
                    .add(ViewProperty.SCALE_X, 1.0f)
                    .add(ViewProperty.SCALE_Y, 1.0f);
            Folme.use(apiBox).state().fromTo(from, mid, cfg).then(end, new AnimConfig().setDelay(180).setEase(FolmeEase.spring(0.7f, 0.35f)));
        });

        findViewById(R.id.btnApiResetTo).setOnClickListener(v -> {
            Folme.use(apiBox).state().resetTo(new AnimState("zero")
                    .add(ViewProperty.TRANSLATION_X, 0f)
                    .add(ViewProperty.ROTATION, 0f)
                    .add(ViewProperty.SCALE_X, 1f)
                    .add(ViewProperty.SCALE_Y, 1f));
            tvChainLifecycle.setText("Lifecycle: resetTo(zero)");
        });

        // 4. Folme 4.0 ColorStateEffect + IHoverStyle + IVarFontStyle
        colorStateEffect = new ColorStateEffect(colorEffectBox::setBackgroundColor);
        colorStateEffect.normalColor = 0xFF2563EB;
        colorStateEffect.pressedColor = 0xFF7C3AED;
        colorStateEffect.hoveredColor = 0xFF0EA5E9;
        colorStateEffect.disabledColor = 0xFF94A3B8;
        colorStateEffect.setEnableAnim(true);
        colorStateEffect.initStates();

        findViewById(R.id.btnColorEffNormal).setOnClickListener(v ->
                colorStateEffect.onStateChange(new int[]{android.R.attr.state_enabled}));
        findViewById(R.id.btnColorEffPress).setOnClickListener(v ->
                colorStateEffect.onStateChange(new int[]{android.R.attr.state_enabled, android.R.attr.state_pressed}));
        findViewById(R.id.btnColorEffDisable).setOnClickListener(v ->
                colorStateEffect.onStateChange(new int[]{}));
        findViewById(R.id.btnHoverToggle).setOnClickListener(v -> {
            isHovered = !isHovered;
            IHoverStyle hover = Folme.useAt(colorEffectBox).hover().setEffect(IHoverStyle.HoverEffect.FLOATED);
            if (isHovered) {
                hover.hoverEnter();
                Folme.useVarFontAt(colorEffectBox, Folme.FontType.MIUI, 400).to(700);
            } else {
                hover.hoverExit();
                Folme.useVarFontAt(colorEffectBox, Folme.FontType.MIUI, 700).to(400);
            }
        });

        // 5. :animation SpringStepForce + SpringAnimationSet
        View stepTrack = findViewById(R.id.stepTrack);
        View stepBox = findViewById(R.id.stepBox);
        findViewById(R.id.btnRunStepForce).setOnClickListener(v -> {
            isStepAtEnd = !isStepAtEnd;
            float targetX = isStepAtEnd ? Math.max(200f, stepTrack.getWidth() - stepTrack.getPaddingLeft()
                    - stepTrack.getPaddingRight() - stepBox.getWidth()) : 0f;
            SpringStepForce stepForce = new SpringStepForce();
            stepForce.setFinalPosition(targetX);
            stepForce.setDampingRatio(0.68f);
            stepForce.setStiffness(280f);
            SpringAnimation moveAnim = new SpringAnimation(stepBox, ViewProperty.TRANSLATION_X).setSpring(stepForce);
            SpringAnimation scaleAnim = new SpringAnimation(stepBox, ViewProperty.SCALE_X)
                    .setSpring(new SpringForce(isStepAtEnd ? 1.25f : 1.0f).setDampingRatio(0.6f).setStiffness(300f));
            SpringAnimationSet animSet = new SpringAnimationSet();
            animSet.playTogether(moveAnim, scaleAnim);
            animSet.start();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fpsTracking = true;
        fpsStartNanos = 0L;
        fpsFrameCount = 0;
        Choreographer.getInstance().postFrameCallback(fpsCallback);
    }

    @Override
    protected void onPause() {
        super.onPause();
        fpsTracking = false;
        Choreographer.getInstance().removeFrameCallback(fpsCallback);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (engineListener != null) {
            Folme.removeEngineListener(engineListener);
        }
        Folme.clean(gaugeHolder);
    }
}
