package org.miui.folme.demo;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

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
import org.miui.animation.property.FloatValueHolder;
import org.miui.animation.property.ViewProperty;
import org.miui.animation.styles.AlphaBlendingStateEffect;
import org.miui.animation.styles.ColorStateEffect;
import org.miui.animation.utils.EaseManager;
import org.miui.animation.utils.SpringInterpolator;

/**
 * Comprehensive on-device API self-test suite exercising all major Folme 4.0 and :animation APIs.
 */
public class FolmeApiSelfTest {

    private static final String TAG = "FolmeSelfTest";

    public interface Callback {
        void onProgress(String report, int passed, int failed, int total, boolean finished);
    }

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void runAll(View scratchView, TextView scratchText, Callback callback) {
        final List<String> lines = new ArrayList<>();
        final AtomicInteger passed = new AtomicInteger(0);
        final AtomicInteger failed = new AtomicInteger(0);
        final int total = 16;

        Runnable emit = () -> {
            StringBuilder sb = new StringBuilder();
            for (String l : lines) {
                sb.append(l).append('\n');
            }
            boolean done = (passed.get() + failed.get()) >= total;
            if (done) {
                String summary = String.format(Locale.US, "=== DONE: %d/%d PASS, %d FAIL ===",
                        passed.get(), total, failed.get());
                sb.append(summary);
                Log.i(TAG, summary);
            }
            callback.onProgress(sb.toString(), passed.get(), failed.get(), total, done);
        };

        // Helper for sync tests
        java.util.function.BiConsumer<String, Runnable> runSync = (name, block) -> {
            long t0 = System.currentTimeMillis();
            try {
                block.run();
                passed.incrementAndGet();
                String msg = "[PASS] " + name + " (" + (System.currentTimeMillis() - t0) + "ms)";
                lines.add(msg);
                Log.i(TAG, msg);
            } catch (Throwable t) {
                failed.incrementAndGet();
                String msg = "[FAIL] " + name + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage();
                lines.add(msg);
                Log.e(TAG, msg, t);
            }
            emit.run();
        };

        // 1. AnimState all overloads (String/FloatProperty, float/int, add & addWithInit)
        runSync.accept("01. AnimState overloads (add & addWithInit)", () -> {
            AnimState st = new AnimState("test_state")
                    .add("fKey", 12.5f)
                    .add("iKey", 42)
                    .add(ViewProperty.ALPHA, 0.8f)
                    .add(ViewProperty.WIDTH, 120)
                    .addWithInit("initF", 0f, 100f)
                    .addWithInit("initI", 0, 50)
                    .addWithInit(ViewProperty.SCALE_X, 0.5f, 1.0f);
            if (!st.contains("fKey") || !st.contains("iKey") || !st.contains(ViewProperty.ALPHA)) {
                throw new AssertionError("Missing keys in AnimState");
            }
        });

        // 2. FolmeEase & EaseManager styles
        runSync.accept("02. FolmeEase & EaseManager styles", () -> {
            EaseManager.EaseStyle[] styles = {
                    FolmeEase.spring(0.75f, 0.40f),
                    FolmeEase.spring(1.0f, 0.35f),
                    FolmeEase.spring(1.2f, 0.50f),
                    FolmeEase.linear(300),
                    FolmeEase.sineOut(300),
                    FolmeEase.quadOut(300),
                    FolmeEase.cubicInOut(300),
                    FolmeEase.expoOut(300),
                    FolmeEase.bounce(400),
                    FolmeEase.friction(0.5f),
                    FolmeEase.accelerate(1.0f),
                    FolmeEase.bezier(300, 0.2f, 0.0f, 0.2f, 1.0f)
            };
            for (EaseManager.EaseStyle s : styles) {
                if (s == null) throw new AssertionError("Null EaseStyle");
            }
        });

        // 3. SpringInterpolator + Math prediction helpers
        runSync.accept("03. SpringInterpolator & Folme predict helpers", () -> {
            SpringInterpolator sp = new SpringInterpolator(0.7f, 0.4f);
            float mid = sp.getInterpolation(0.5f);
            float end = sp.getInterpolation(1.0f);
            if (Float.isNaN(mid) || Float.isNaN(end) || end < 0.9f) {
                throw new AssertionError("Bad SpringInterpolator output: mid=" + mid + " end=" + end);
            }
            float dist = Folme.getPredictDistance(1000f);
            float fric = Folme.afterFrictionValue(100f, 200f);
            if (dist <= 0f || fric <= 0f) {
                throw new AssertionError("Bad predict helpers: dist=" + dist + " fric=" + fric);
            }
        });

        // 4. AnimConfig + AnimSpecialConfig + FocusPropertyForComplete
        runSync.accept("04. AnimConfig (delay/special/focusProperty)", () -> {
            AnimConfig cfg = new AnimConfig()
                    .setEase(FolmeEase.spring(0.8f, 0.35f))
                    .setDelay(50)
                    .setSpecial(ViewProperty.ROTATION, FolmeEase.sineOut(200));
            cfg.addFocusPropertyForComplete(ViewProperty.TRANSLATION_X);
            if (!cfg.isFocusPropertyForComplete(ViewProperty.TRANSLATION_X)
                    || cfg.getFocusPropertyCount() != 1) {
                throw new AssertionError("FocusPropertyForComplete mismatch");
            }
            cfg.clearFocusPropertyForComplete();
            if (cfg.getFocusPropertyCount() != 0) {
                throw new AssertionError("clearFocusPropertyForComplete failed");
            }
        });

        // 5. Global time ratio (setAnimPlayRatio / getTimeRatio)
        runSync.accept("05. Folme.setAnimPlayRatio & getTimeRatio", () -> {
            float prev = Folme.getTimeRatio();
            Folme.setAnimPlayRatio(0.5f);
            float cur = Folme.getTimeRatio();
            Folme.setAnimPlayRatio(prev);
            if (Math.abs(cur - 0.5f) > 0.01f) {
                throw new AssertionError("Expected 0.5f, got " + cur);
            }
        });

        // 6. Folme.use(View) & Folme.useAt(View) & setTo/resetTo
        runSync.accept("06. Folme.use / useAt / setTo / resetTo", () -> {
            Folme.useAt(scratchView).state().setTo(ViewProperty.ALPHA, 1.0f);
            Folme.use(scratchView).state().resetTo(new AnimState("rst").add(ViewProperty.TRANSLATION_X, 0f));
            if (Folme.getTarget(scratchView) == null) {
                throw new AssertionError("getTarget returned null");
            }
        });

        // 7. ITouchStyle API
        runSync.accept("07. ITouchStyle (scale/alpha/tint/touchDown/Up)", () -> {
            ITouchStyle touch = Folme.useAt(scratchView).touch()
                    .setScale(0.92f, ITouchStyle.TouchType.DOWN)
                    .setAlpha(0.85f, ITouchStyle.TouchType.DOWN)
                    .setTint(0.15f, 0f, 0f, 0f);
            touch.touchDown();
            touch.touchUp();
        });

        // 8. IHoverStyle API
        runSync.accept("08. IHoverStyle (effect/hoverEnter/hoverExit)", () -> {
            IHoverStyle hover = Folme.useAt(scratchView).hover()
                    .setEffect(IHoverStyle.HoverEffect.FLOATED);
            hover.hoverEnter();
            hover.hoverExit();
        });

        // 9. IVisibleStyle & IBlinkStyle API
        runSync.accept("09. IVisibleStyle & IBlinkStyle", () -> {
            Folme.useAt(scratchView).visible().setHide().show();
            Folme.useAt(scratchView).blink().startBlink(1);
            Folme.useAt(scratchView).blink().stopBlink();
        });

        // 10. AlphaBlendingStateEffect (Folme 4.0)
        runSync.accept("10. AlphaBlendingStateEffect (4.0)", () -> {
            float[] lastAlpha = {-1f};
            AlphaBlendingStateEffect effect = new AlphaBlendingStateEffect(a -> lastAlpha[0] = a);
            effect.normalAlpha = 1.0f;
            effect.pressedAlpha = 0.6f;
            effect.disabledAlpha = 0.3f;
            effect.setEnableAnim(true);
            effect.initStates();
            effect.onStateChange(new int[]{android.R.attr.state_enabled, android.R.attr.state_pressed});
            effect.toDisableState();
            effect.onStateChange(new int[]{android.R.attr.state_enabled});
        });

        // 11. ColorStateEffect (Folme 4.0)
        runSync.accept("11. ColorStateEffect (4.0)", () -> {
            int[] lastColor = {0};
            ColorStateEffect effect = new ColorStateEffect(c -> lastColor[0] = c);
            effect.normalColor = 0xFF2563EB;
            effect.pressedColor = 0xFF1D4ED8;
            effect.hoveredColor = 0xFF3B82F6;
            effect.disabledColor = 0xFF94A3B8;
            effect.setEnableAnim(true);
            effect.initStates();
            effect.onStateChange(new int[]{android.R.attr.state_enabled, android.R.attr.state_pressed});
            effect.toDisableState();
            effect.onStateChange(new int[]{android.R.attr.state_enabled});
        });

        // 12. IVarFontStyle (useVarFontAt)
        runSync.accept("12. IVarFontStyle (Folme.useVarFontAt)", () -> {
            Folme.useVarFontAt(scratchText, Folme.FontType.MIUI, 400).to(700).to(400);
        });

        // 13. Async: ValueTarget spring animation (underdamped + onUpdate + onComplete)
        final Object valObj = new Object();
        final AtomicBoolean valDone = new AtomicBoolean(false);
        final AtomicInteger valUpdates = new AtomicInteger(0);
        final long t13 = System.currentTimeMillis();
        AnimConfig valCfg = new AnimConfig()
                .setEase(FolmeEase.spring(0.85f, 0.20f))
                .addListeners(new TransitionListener() {
                    @Override
                    public void onUpdate(Object toTag, Collection<UpdateInfo> updateList) {
                        valUpdates.incrementAndGet();
                    }

                    @Override
                    public void onComplete(Object toTag) {
                        if (valDone.compareAndSet(false, true)) {
                            Folme.clean(valObj);
                            if (valUpdates.get() > 0) {
                                passed.incrementAndGet();
                                String msg = "[PASS] 13. ValueTarget Spring async (" + valUpdates.get() + " frames, " + (System.currentTimeMillis() - t13) + "ms)";
                                lines.add(msg);
                                Log.i(TAG, msg);
                            } else {
                                failed.incrementAndGet();
                                lines.add("[FAIL] 13. ValueTarget Spring async -> 0 updates");
                            }
                            emit.run();
                        }
                    }
                });
        Folme.useValue(valObj).setTo("v", 0f).to("v", 100f, valCfg);
        mainHandler.postDelayed(() -> {
            if (valDone.compareAndSet(false, true)) {
                Folme.clean(valObj);
                failed.incrementAndGet();
                lines.add("[FAIL] 13. ValueTarget Spring async -> timeout");
                emit.run();
            }
        }, 2500);

        // 14. Async: EngineListener onBegin + onComplete
        final AtomicBoolean engBegin = new AtomicBoolean(false);
        final AtomicBoolean engDone = new AtomicBoolean(false);
        final long t14 = System.currentTimeMillis();
        final EngineListener[] holder = new EngineListener[1];
        holder[0] = new EngineListener() {
            @Override
            public void onBegin() {
                engBegin.set(true);
            }

            @Override
            public void onDoFrame(long totalTimeNanos, long deltaNanos) {
            }

            @Override
            public void onComplete() {
                if (engBegin.get() && engDone.compareAndSet(false, true)) {
                    Folme.removeEngineListener(holder[0]);
                    passed.incrementAndGet();
                    String msg = "[PASS] 14. EngineListener onBegin+onComplete (" + (System.currentTimeMillis() - t14) + "ms)";
                    lines.add(msg);
                    Log.i(TAG, msg);
                    emit.run();
                }
            }
        };
        Folme.addEngineListener(holder[0]);
        mainHandler.postDelayed(() -> {
            if (engDone.compareAndSet(false, true)) {
                Folme.removeEngineListener(holder[0]);
                failed.incrementAndGet();
                lines.add("[FAIL] 14. EngineListener -> timeout (begin=" + engBegin.get() + ")");
                emit.run();
            }
        }, 3000);

        // 15. Async: :animation SpringAnimation + SpringStepForce + SpringAnimationSet
        final AtomicBoolean physDone = new AtomicBoolean(false);
        final long t15 = System.currentTimeMillis();
        FloatValueHolder h1 = new FloatValueHolder(0f);
        FloatValueHolder h2 = new FloatValueHolder(0f);
        SpringAnimation sa1 = new SpringAnimation(h1)
                .setSpring(new SpringForce(100f).setDampingRatio(0.8f).setStiffness(400f));
        SpringStepForce stepForce = new SpringStepForce();
        stepForce.setFinalPosition(100f);
        stepForce.setDampingRatio(0.85f);
        stepForce.setStiffness(400f);
        SpringAnimation sa2 = new SpringAnimation(h2).setSpring(stepForce);
        sa2.addEndListener((anim, canceled, value, velocity) -> {
            if (physDone.compareAndSet(false, true)) {
                if (!canceled && Math.abs(value - 100f) < 2f) {
                    passed.incrementAndGet();
                    String msg = "[PASS] 15. SpringAnimation+SpringStepForce+Set (" + (System.currentTimeMillis() - t15) + "ms)";
                    lines.add(msg);
                    Log.i(TAG, msg);
                } else {
                    failed.incrementAndGet();
                    lines.add("[FAIL] 15. SpringStepForce -> endVal=" + value + " canceled=" + canceled);
                }
                emit.run();
            }
        });
        SpringAnimationSet set = new SpringAnimationSet();
        set.playTogether(sa1, sa2);
        set.start();
        mainHandler.postDelayed(() -> {
            if (physDone.compareAndSet(false, true)) {
                set.cancel();
                failed.incrementAndGet();
                lines.add("[FAIL] 15. SpringAnimationSet -> timeout");
                emit.run();
            }
        }, 2500);

        // 16. Async: :animation FlingAnimation
        final AtomicBoolean flingDone = new AtomicBoolean(false);
        final long t16 = System.currentTimeMillis();
        FloatValueHolder fh = new FloatValueHolder(0f);
        FlingAnimation fling = new FlingAnimation(fh)
                .setStartVelocity(1200f)
                .setMinValue(0f)
                .setMaxValue(500f)
                .setFriction(1.5f);
        fling.addEndListener((anim, canceled, value, velocity) -> {
            if (flingDone.compareAndSet(false, true)) {
                if (!canceled && value > 10f) {
                    passed.incrementAndGet();
                    String msg = String.format(Locale.US, "[PASS] 16. FlingAnimation (end=%.1f, %dms)", value, System.currentTimeMillis() - t16);
                    lines.add(msg);
                    Log.i(TAG, msg);
                } else {
                    failed.incrementAndGet();
                    lines.add("[FAIL] 16. FlingAnimation -> value=" + value);
                }
                emit.run();
            }
        });
        fling.start();
        mainHandler.postDelayed(() -> {
            if (flingDone.compareAndSet(false, true)) {
                fling.cancel();
                failed.incrementAndGet();
                lines.add("[FAIL] 16. FlingAnimation -> timeout");
                emit.run();
            }
        }, 2500);
    }
}
