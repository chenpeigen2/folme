package org.miui.animation.internal;

import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimSpecialConfig;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.EaseManager;
import org.miui.animation.utils.LogUtils;

/**
 * @hide
 */
public class AnimData {

    public FloatProperty property;

    public double velocity;

    public int frameCount;
    public double frameInterval; // 当前计算用的帧间隔时间，单位：秒

    public boolean isCompleted;

    public byte op; // must be set by UserInfo.setOp

    public EaseManager.EaseStyle ease;

    public long delay;

    public long initTime;

    public long startTime;

    public int tintMode = AnimConfig.TINT_AUTO;

    public double progress;
    public double duration;

    public double startValue = Double.MAX_VALUE;

    public double targetValue = Double.MAX_VALUE;

    public double value = Double.MAX_VALUE;

    boolean justStart = true;
    boolean justEnd;

    boolean logEnabled;

    void reset() {
        isCompleted = false;
        frameCount = 0;
        justStart = true;
        justEnd = false;
        frameInterval = 0;
    }

    void clear() {
        property = null;
        ease = null;
        frameInterval = 0;
    }

    public void setOp(byte op) {
        this.op = op;
        if (LogUtils.MORE_LOG_ENABLE) {
            LogUtils.logThread(CommonUtils.TAG, "----- AnimData setOp " + op);
        }
        isCompleted = op == AnimTask.OP_INVALID || op > AnimTask.OP_UPDATE;
    }

    void from(UpdateInfo update, AnimConfig config, AnimSpecialConfig sc) {
        property = update.property;
        velocity = update.velocity;
        frameCount = update.frameCount;
        if (LogUtils.MORE_LOG_ENABLE) {
            LogUtils.logThread(CommonUtils.TAG,"----- AnimData from last op " + op
                    + " justEnd " + justEnd
                    + " update " + update.hashCode()
                    + " update.justStart " + update.justStart
                    + " update.velocity " + update.velocity
                    + " update.property " + update.property
                    + " update.animInfo " + update.animInfo.hashCode()
                    + " update.animInfo.op " + update.animInfo.op
                    + " update.animInfo.justEnd " + update.animInfo.justEnd
            );
        }
        op = update.animInfo.op;
        frameInterval = update.animInfo.frameInterval;
        initTime = update.animInfo.initTime;
        startTime = update.animInfo.startTime;
        progress = update.animInfo.progress;
        startValue = update.animInfo.startValue;
        targetValue = update.animInfo.targetValue;
        value = update.animInfo.value;
        isCompleted = update.isCompleted;
        justStart = update.justStart;
        justEnd = update.animInfo.justEnd;

        tintMode = AnimConfigUtils.getTintMode(config, sc);
        ease = AnimConfigUtils.getEase(config, sc);
        delay = AnimConfigUtils.getDelay(config, sc);
    }

    void to(UpdateInfo update) {
        update.frameCount = frameCount;
        if (LogUtils.MORE_LOG_ENABLE) {
            LogUtils.logThread(CommonUtils.TAG,"----- AnimData to new op " + op
                    + " justEnd " + justEnd
                    + " update " + update.hashCode()
                    + " update.justStart " + update.justStart
                    + " update.velocity " + update.velocity
                    + " update.animInfo " + update.animInfo.hashCode()
                    + " update.animInfo.op " + update.animInfo.op
                    + " update.animInfo.justEnd " + update.animInfo.justEnd
            );
        }
        update.animInfo.op = op;
        update.animInfo.delay = delay;
        update.animInfo.tintMode = tintMode;
        update.animInfo.initTime = initTime;
        update.animInfo.startTime = startTime;
        update.animInfo.progress = progress;
        update.animInfo.startValue = startValue;
        update.animInfo.targetValue = targetValue;
        update.isCompleted = isCompleted;
        update.animInfo.value = value;
        update.velocity = velocity;
        update.justStart = justStart;
        update.animInfo.justEnd = justEnd;
        update.animInfo.frameInterval = frameInterval;
        clear();
    }
}
