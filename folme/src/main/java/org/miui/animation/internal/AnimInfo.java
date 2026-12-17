package org.miui.animation.internal;

import org.miui.animation.base.AnimConfig;

/**
 * @hide
 * used with UpdateInfo
 */
public class AnimInfo {
    public volatile byte op; // must be set by UserInfo.setOp
    public long delay;
    public long initTime;
    public long startTime;
    public double progress;
    public int tintMode = AnimConfig.TINT_AUTO;
    public double startValue = Double.MAX_VALUE;
    public double targetValue = Double.MAX_VALUE;
    public double value = Double.MAX_VALUE;
    public double setToValue = Double.MAX_VALUE;
    public double frameInterval; // 当前计算用的帧间隔时间，单位：秒

    public boolean justEnd;

    public void clear() {
        op = AnimTask.OP_INVALID;
        delay = 0;
        initTime = 0;
        startTime = 0;
        progress = 0;
        tintMode = AnimConfig.TINT_AUTO;
        startValue = Double.MAX_VALUE;
        targetValue = Double.MAX_VALUE;
        value = Double.MAX_VALUE;
        setToValue = Double.MAX_VALUE;
        justEnd = false;
        frameInterval = 0;
    }

    /**
     * 在下次动画开始后重新启用该属性
     *
     * 当某个动画中，如果某个UpdateInfo（需要动画的属性）的 startValue 等于 targetValue，
     * 则会将这个UpdateInfo.animInfo 的 op 置为 AnimTask.OP_FAILED,
     * 在复用这个UpdateInfo的新动画进行setup时，会对op为 AnimTask.OP_FAILED的属性进行reuse操作，
     * 表明这个属性在下次动画时可以被进行重新使用（类似start操作，但是部分逻辑和start不同）,
     * 需要注意，reuse中，不会将value复位为初始值，
     * 防止在多线程中获取属性值时拿到MAX_VALUE这种容易引起业务侧问题的过程值
     */
    public void reuse() {
        op = AnimTask.OP_REUSE;
        delay = 0;
        initTime = 0;
        startTime = 0;
        progress = 0;
        tintMode = AnimConfig.TINT_AUTO;
        startValue = Double.MAX_VALUE;
        targetValue = Double.MAX_VALUE;
        justEnd = false;
        frameInterval = 0;
    }

    @Override
    public String toString() {
        return "AnimInfo{" +
                "op=" + op +
                ", delay=" + delay +
                ", v=" + value +
                ", start-v=" + startValue +
                ", target-v=" + targetValue +
                ", setTo-v=" + setToValue +
                ", init-t=" + initTime +
                ", start-t=" + startTime +
                ", progress=" + progress +
                ", config=" + tintMode +
                ", frameInterval=" + frameInterval +
                '}';
    }
}
