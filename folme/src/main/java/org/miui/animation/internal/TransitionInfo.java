package org.miui.animation.internal;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.miui.animation.IAnimTarget;
import org.miui.animation.ValueTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimConfigLink;
import org.miui.animation.controller.AnimState;
import org.miui.animation.listener.TransitionListener;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.ColorProperty;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.IntValueProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LinkNode;
import org.miui.animation.utils.LogUtils;

/* loaded from: classes2.dex */
class TransitionInfo extends LinkNode<TransitionInfo> implements DesignReview {
    public static final byte CANCEL = 3;
    public static final byte END = 4;
    public static final byte INIT = -1;
    public static final byte INVALID = -2;
    public static final byte PREPARE = 0;
    public static final byte SETUP = 1;
    public static final byte START = 2;
    private static final AtomicInteger sIdGenerator = new AtomicInteger();
    public List<AnimTask> animTasks;
    public volatile AnimConfig config;
    public long currentTime;
    public int frameCount;

    @Nullable
    public volatile AnimState from;
    public boolean hasOnStart;
    public boolean hasSendNotifyStart;
    public final int id;
    public volatile Object key;
    public Set<TransitionListener> listenerSetForNotify;
    private final AnimStats mInfoAnimStats;
    public long startTime;
    public byte state;
    public final Object tag;
    public final IAnimTarget target;

    @NonNull
    public volatile AnimState to;
    public List<UpdateInfo> updateList;
    public List<UpdateInfo> updateListForNotify;
    public Map<String, UpdateInfo> updateMap;

    public interface IUpdateInfoCreator {
        @NonNull
        UpdateInfo getUpdateInfo(FloatProperty floatProperty);
    }

    public static void decreasePrepareCountForDelayAnim(AnimStats animStats, AnimStats animStats2, UpdateInfo updateInfo, byte op) {
        int i;
        if (op != 1 || updateInfo.animInfo.delay <= 0 || (i = animStats.prepareCount) <= 0) {
            return;
        }
        animStats.prepareCount = i - 1;
        animStats2.prepareCount--;
    }

    public static void setupAllInfoToTarget(TransitionInfo transitionInfo) {
        IAnimTarget iAnimTarget = transitionInfo.target;
        do {
            iAnimTarget.animManager.setupTransition(transitionInfo);
            transitionInfo = transitionInfo.remove();
        } while (transitionInfo != null);
    }

    public static void tickOnFrame(TransitionInfo transitionInfo, long deltaNanos) {
        if (transitionInfo.frameCount != 0 || transitionInfo.config.startImmediately) {
            transitionInfo.currentTime += deltaNanos;
        }
        transitionInfo.frameCount++;
    }

    public TransitionInfo(IAnimTarget iAnimTarget, @Nullable AnimState animState, @NonNull AnimState animState2, AnimConfigLink animConfigLink) {
        int iIncrementAndGet = sIdGenerator.incrementAndGet();
        this.id = iIncrementAndGet;
        this.config = new AnimConfig();
        this.state = (byte) -1;
        this.updateMap = new HashMap();
        this.updateListForNotify = new ArrayList();
        this.listenerSetForNotify = new HashSet();
        this.animTasks = new ArrayList();
        this.mInfoAnimStats = new AnimStats();
        this.target = iAnimTarget;
        this.from = getState(animState);
        this.to = getState(animState2);
        Object tag = this.to.getTag();
        this.tag = tag;
        if (animState2.needDuplicate) {
            this.key = tag + String.valueOf(iIncrementAndGet);
        } else {
            this.key = tag;
        }
        this.updateList = null;
        initValueForColorProperty();
        this.config.copy(animState2.getConfig());
        if (animConfigLink != null) {
            animConfigLink.addTo(this.config);
        }
        iAnimTarget.getNotifier().addListeners(Integer.valueOf(iIncrementAndGet), this.config);
    }

    private AnimState getState(AnimState animState) {
        if (animState == null || !animState.needDuplicate) {
            return animState;
        }
        AnimState animState2 = new AnimState();
        animState2.set(animState);
        return animState2;
    }

    public int getAnimCount() {
        if (this.state >= 1) {
            return this.updateMap.size();
        }
        return this.to.keySet().size();
    }

    public boolean containsProperty(FloatProperty floatProperty) {
        return this.to.contains(floatProperty);
    }

    public boolean containsPropertyInUpdateList(FloatProperty floatProperty) {
        return this.updateMap.containsKey(floatProperty.getName());
    }

    public boolean hasUpdateInfo() {
        List<UpdateInfo> list = this.updateList;
        return (list == null || list.isEmpty()) ? false : true;
    }

    private void initValueForColorProperty() {
        if (this.from == null) {
            return;
        }
        Iterator<Object> it = this.to.keySet().iterator();
        while (it.hasNext()) {
            FloatProperty tempProperty = this.to.getTempProperty(it.next());
            if ((tempProperty instanceof ColorProperty) && !AnimValueUtils.isValid(AnimValueUtils.getValueOfTarget(this.target, tempProperty, Double.MAX_VALUE))) {
                double d = this.from.get(this.target, tempProperty);
                if (AnimValueUtils.isValid(d)) {
                    this.target.setIntValue((ColorProperty) tempProperty, (int) d);
                }
            }
        }
    }

    public boolean initUpdateList(IUpdateInfoCreator iUpdateInfoCreator) {
        boolean z;
        Iterator<Object> it;
        double d;
        boolean z2;
        Integer num;
        AnimState animState;
        IUpdateInfoCreator iUpdateInfoCreator2 = iUpdateInfoCreator;
        long jNanoTime = System.nanoTime();
        this.startTime = jNanoTime;
        this.currentTime = jNanoTime;
        boolean z3 = false;
        this.frameCount = 0;
        AnimState animState2 = this.from;
        AnimState animState3 = this.to;
        boolean zIsLogMainEnabled = LogUtils.isLogMainEnabled();
        if (zIsLogMainEnabled) {
            LogUtils.debug("----- initUpdateList, id=" + this.id + ", key=" + this.key + "@" + this.key.hashCode() + ", start-t=" + this.startTime + ",\nf=" + animState2 + ",\nt=" + animState3 + ",\ntarget=" + this.target + ",\nconfig=" + this.config, new Object[0]);
        }
        ArrayList arrayList = new ArrayList();
        this.updateMap.clear();
        Iterator<Object> it2 = animState3.keySet().iterator();
        while (it2.hasNext()) {
            FloatProperty property = animState3.getProperty(this.target, it2.next());
            UpdateInfo updateInfo = iUpdateInfoCreator2.getUpdateInfo(property);
            boolean zHasFlags = CommonUtils.hasFlags(animState3.getConfigFlags(property), 8L);
            if (PredictTask.sCreator != iUpdateInfoCreator2 && ((num = updateInfo.preparedTransitionId) == null || num.intValue() != this.id)) {
                if (!zHasFlags || updateInfo.preparedTransitionId == null) {
                    animState = animState2;
                } else {
                    animState = animState2;
                    processInitValue(this.target, animState3, property, updateInfo, AnimValueUtils.isValid(AnimValueUtils.getValueOfTarget(this.target, property, updateInfo.animInfo.startValue)), zIsLogMainEnabled);
                }
                if (zIsLogMainEnabled) {
                    LogUtils.debug(" |---- init stop ", "update name=" + updateInfo.property.getName(), "id=" + updateInfo.hashCode(), "needInit=" + zHasFlags, "preparedTransitionId=" + updateInfo.preparedTransitionId, " continue");
                }
                animState2 = animState;
                z3 = false;
            } else {
                AnimState animState4 = animState2;
                boolean zHandleSetToValue = AnimValueUtils.handleSetToValue(updateInfo);
                if (zIsLogMainEnabled) {
                    StringBuilder sb = new StringBuilder();
                    z = zIsLogMainEnabled;
                    sb.append("hasSetTo=");
                    sb.append(zHandleSetToValue);
                    LogUtils.debug(" |---- start get", "update name=" + updateInfo.property.getName(), "id=" + updateInfo.hashCode(), "needInit=" + zHasFlags, sb.toString(), " " + updateInfo);
                } else {
                    z = zIsLogMainEnabled;
                }
                arrayList.add(updateInfo);
                this.updateMap.put(property.getName(), updateInfo);
                if (updateInfo.animInfo.op == 5) {
                    updateInfo.animInfo.reuse();
                    if (z) {
                        LogUtils.debug(" |---- reset", "update name=" + updateInfo.property.getName(), "id=" + updateInfo.hashCode(), " " + updateInfo);
                    }
                }
                updateInfo.animInfo.targetValue = animState3.get(this.target, property);
                if (animState4 != null) {
                    updateInfo.animInfo.startValue = animState4.get(this.target, property);
                    it = it2;
                    zIsLogMainEnabled = z;
                } else {
                    double d2 = updateInfo.animInfo.startValue;
                    double valueOfTarget = AnimValueUtils.getValueOfTarget(this.target, property, d2);
                    boolean zIsValid = AnimValueUtils.isValid(valueOfTarget);
                    if (zIsValid) {
                        updateInfo.animInfo.startValue = valueOfTarget;
                    }
                    if (zHasFlags) {
                        it = it2;
                        zIsLogMainEnabled = z;
                        d = d2;
                        processInitValue(this.target, animState3, property, updateInfo, zIsValid, zIsLogMainEnabled);
                    } else {
                        it = it2;
                        zIsLogMainEnabled = z;
                        d = d2;
                    }
                    if (zIsLogMainEnabled) {
                        LogUtils.debug(" |---- f is null op=" + ((int) updateInfo.animInfo.op) + " start-v=" + d + " value=" + valueOfTarget, new Object[0]);
                    }
                }
                if (updateInfo.animInfo.op == 5) {
                    AnimInfo animInfo = updateInfo.animInfo;
                    animInfo.value = animInfo.startValue;
                    if (zIsLogMainEnabled) {
                        LogUtils.debug(" |---- after reset value <= start-v=" + updateInfo.animInfo.startValue + " " + updateInfo, new Object[0]);
                    }
                }
                updateInfo.preparedTransitionId = null;
                if (zIsLogMainEnabled) {
                    z2 = false;
                    LogUtils.debug(" |---- finish get " + zHandleSetToValue + ", op=" + ((int) updateInfo.animInfo.op), new Object[0]);
                } else {
                    z2 = false;
                }
                it2 = it;
                z3 = z2;
                animState2 = animState4;
                iUpdateInfoCreator2 = iUpdateInfoCreator;
            }
        }
        boolean z4 = z3;
        if (arrayList.isEmpty()) {
            return z4;
        }
        refreshTasks(arrayList, true);
        return true;
    }

    public void refreshTasks(List<UpdateInfo> newUpdateList, boolean isInit) {
        boolean zIsLogMainEnabled = LogUtils.isLogMainEnabled();
        this.updateList = newUpdateList;
        int size = newUpdateList.size();
        int iMax = Math.max(1, size / 100);
        int iCeil = (int) Math.ceil(size / iMax);
        if (this.animTasks.size() < iMax) {
            for (int size2 = this.animTasks.size(); size2 < iMax; size2++) {
                this.animTasks.add(new AnimTask());
            }
        } else {
            List<AnimTask> list2 = this.animTasks;
            list2.subList(iMax, list2.size()).clear();
        }
        int i = 0;
        for (AnimTask animTask : this.animTasks) {
            animTask.info = this;
            int i2 = i + iCeil > size ? size - i : iCeil;
            int i3 = 0;
            if (this.config.getFocusPropertyCount() > 0) {
                for (int i4 = i; i4 < i + i2; i4++) {
                    if (this.config.isFocusPropertyForComplete(this.updateList.get(i4).property)) {
                        i3++;
                    }
                }
            }
            if (zIsLogMainEnabled) {
                LogUtils.debug(" |---- refreshTasks startPos=" + i + " amount=" + i2 + " config.focusCount=" + this.config.getFocusPropertyCount() + " focusCount=" + i3, new Object[0]);
            }
            animTask.setup(i, i2, i3);
            if (isInit) {
                animTask.animStats.prepareCount = i2;
            } else {
                animTask.updateAnimStats();
            }
            i += i2;
        }
    }

    public AnimStats getInfoAnimStats() {
        this.mInfoAnimStats.clear();
        Iterator<AnimTask> it = this.animTasks.iterator();
        while (it.hasNext()) {
            AnimStats.add(this.mInfoAnimStats, it.next().animStats);
        }
        return this.mInfoAnimStats;
    }

    public static void processInitValue(IAnimTarget iAnimTarget, AnimState animState, FloatProperty floatProperty, UpdateInfo updateInfo, boolean z, boolean z2) {
        double init = animState.getInit(iAnimTarget, floatProperty);
        if (z2) {
            LogUtils.debug(" |---- processInitValue initValue=" + init + " property.name=" + floatProperty.getName() + " isCurValueValid=" + z, new Object[0]);
        }
        if (AnimValueUtils.isValid(init)) {
            if (z) {
                if (z2) {
                    LogUtils.debug(" |---- processInitValue target.isIdle()=" + iAnimTarget.isIdle() + " target.isAnimRunning()=" + iAnimTarget.isAnimRunning(new FloatProperty[0]) + " target.isValidFlag()=" + iAnimTarget.isValidFlag(), new Object[0]);
                }
                if (iAnimTarget.animManager.isRunningAnimStateContainsProperty(updateInfo.property)) {
                    return;
                }
                AnimInfo animInfo = updateInfo.animInfo;
                animInfo.setToValue = Double.MAX_VALUE;
                animInfo.startValue = init;
                animInfo.value = init;
                if (floatProperty instanceof IntValueProperty) {
                    iAnimTarget.setValue(floatProperty, (int) init);
                } else {
                    iAnimTarget.setValue(floatProperty, (float) init);
                }
                if (z2) {
                    LogUtils.debug(" |---- processInitValue force set startValue / value with init when this property is not running, op=" + ((int) updateInfo.animInfo.op) + " start-v=init-v=" + init + " value=" + updateInfo.animInfo.value, new Object[0]);
                    return;
                }
                return;
            }
            updateInfo.animInfo.startValue = init;
            if (z2) {
                LogUtils.debug(" |---- processInitValue set startValue with init op=" + ((int) updateInfo.animInfo.op) + " start-v=init-v=" + init + " value=" + updateInfo.animInfo.value, new Object[0]);
            }
        }
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("TransInfo{id=");
        sb.append(this.id);
        sb.append(", key=");
        sb.append(this.key);
        sb.append("@");
        sb.append(this.key.hashCode());
        sb.append(", state=");
        sb.append((int) this.state);
        sb.append(", propSize=");
        sb.append(this.to.keySet().size());
        sb.append(", delay=");
        sb.append(this.config.delay);
        sb.append(", start-t=");
        sb.append(this.startTime);
        sb.append(", target=");
        IAnimTarget iAnimTarget = this.target;
        boolean z = iAnimTarget instanceof ValueTarget;
        Object targetObject = iAnimTarget;
        if (z) {
            targetObject = iAnimTarget.getTargetObject();
        }
        sb.append(targetObject);
        sb.append(", next=");
        sb.append(this.next);
        sb.append('}');
        return sb.toString();
    }

    @Override // org.miui.animation.internal.DesignReview
    public String getDesignInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        if (this.from != null) {
            sb.append("\"");
            sb.append("fromState");
            sb.append("\": ");
            sb.append(this.from.getDesignInfo());
            sb.append(", ");
        }
        sb.append("\"");
        sb.append("toState");
        sb.append("\": ");
        sb.append(this.to.getDesignInfo());
        sb.append(", ");
        sb.append("\"");
        sb.append("config");
        sb.append("\": ");
        sb.append(this.config.getDesignInfo());
        sb.append('}');
        return sb.toString();
    }
}
