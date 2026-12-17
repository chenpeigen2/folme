package org.miui.animation.internal;

import org.miui.animation.utils.ObjectPool;

class AnimStats implements ObjectPool.IPoolObject {

    public static void add(AnimStats sumStats, AnimStats stats) {
        sumStats.animCount += stats.animCount;
        sumStats.prepareCount += stats.prepareCount;
        sumStats.startedCount += stats.startedCount;
        sumStats.failCount += stats.failCount;
        sumStats.updateCount += stats.updateCount;
        sumStats.cancelCount += stats.cancelCount;
        sumStats.endCount += stats.endCount;
    }

    public int prepareCount;
    public int startedCount;
    public int failCount;
    public int updateCount;
    public int cancelCount;
    public int endCount;

    public int animCount;

    public void prepareOnFrameStart() {
        updateCount = 0;
    }

    public boolean isNeedSetup() {
        return animCount > 0 && !isStarted();
    }

    public boolean isStarted() {
        return startedCount > 0;
    }

    public boolean isRunning() {
        return !isStarted() || (cancelCount + endCount + failCount) < animCount;
    }

    @Override
    public void clear() {
        animCount = 0;
        prepareCount = 0;
        startedCount = 0;
        failCount = 0;
        updateCount = 0;
        cancelCount = 0;
        endCount = 0;
    }

    @Override
    public String toString() {
        return "AnimStats{" +
                "total=" + animCount +
                ", p=" + prepareCount +
                ", s=" + startedCount +
                ", f=" + failCount +
                ", u=" + updateCount +
                ", c=" + cancelCount +
                ", e=" + endCount +
                '}';
    }
}
