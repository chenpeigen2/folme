package org.miui.animation.internal;

import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.List;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.utils.LinkNode;
import org.miui.animation.utils.LogUtils;

/* loaded from: C:\Users\peigen1.chen\.gemini\antigravity-cli\brain\10a6833f-7b0e-4b3c-b709-a2ee2ef15592\scratch\dex\classes2.dex */
public class AnimTask extends LinkNode<AnimTask> implements Runnable {
    public static final int MAX_ANIM_COUNT_SINGLE_TASK = 100;
    public static final int MAX_MAIN_THREAD_TASK_SIZE = 4000;
    public static final int MAX_SUB_THREAD_TASK_SIZE = Math.round(56000.0f / (ThreadPoolUtil.MAX_SPLIT_COUNT - 1));
    public static final byte OP_CANCEL = 4;
    public static final byte OP_END = 3;
    public static final byte OP_FAILED = 5;
    public static final byte OP_INVALID = 0;
    public static final byte OP_REUSE = 6;
    public static final byte OP_START = 1;
    public static final byte OP_UPDATE = 2;
    public final AnimStats animStats = new AnimStats();
    public double delta;
    public long deltaTNanos;
    public int frameCount;
    public TransitionInfo info;
    public boolean runInMainThread;

    @Nullable
    public AnimScheduler scheduler;
    public int startPos;
    public long totalTNanos;

    public static boolean isRunning(byte op) {
        return op == 1 || op == 2;
    }

    public static void start(AnimTask animTask, AnimScheduler animScheduler, long timeNanos, long timeNanos2, int value, double value2) {
        animTask.totalTNanos = timeNanos;
        animTask.deltaTNanos = timeNanos2;
        animTask.runInMainThread = true;
        animTask.scheduler = animScheduler;
        animTask.frameCount = value;
        animTask.delta = value2;
        animTask.run();
    }

    public static void asyncStart(AnimTask animTask, AnimScheduler animScheduler, long timeNanos, long timeNanos2, int value, double value2) {
        animTask.totalTNanos = timeNanos;
        animTask.deltaTNanos = timeNanos2;
        animTask.runInMainThread = false;
        animTask.scheduler = animScheduler;
        animTask.frameCount = value;
        animTask.delta = value2;
        ThreadPoolUtil.post(animTask);
    }

    public static int getAnimCountOfTaskStack(AnimTask animTask) {
        int i = 0;
        while (animTask != null) {
            i += animTask.animStats.animCount;
            animTask = (AnimTask) animTask.next;
        }
        return i;
    }

    public void setup(int value, int value2, int value3) {
        this.animStats.clear();
        AnimStats animStats = this.animStats;
        animStats.animCount = value2;
        animStats.focusCount = value3;
        this.startPos = value;
    }

    /* JADX WARN: Removed duplicated region for block: B:29:0x007b  */
    /* JADX WARN: Removed duplicated region for block: B:31:0x00b3  */
    /* JADX WARN: Removed duplicated region for block: B:43:? A[RETURN, SYNTHETIC] */
    @Override // java.lang.Runnable
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void run() {
        long j;
        String str;
        int iDecrementAndGet;
        long jCurrentTimeMillis = System.currentTimeMillis();
        long id = Thread.currentThread().getId();
        boolean zIsLogDetailEnable = LogUtils.isLogDetailEnable();
        if (zIsLogDetailEnable) {
            LogUtils.logThread("miuix_anim", "++++ AnimTask run stack onFrame start belong to Scheduler@" + this.scheduler.hashCode() + "-" + id);
        }
        j = jCurrentTimeMillis;
        str = "miuix_anim";
        try {
            AnimTaskStackRunner.doAnimationFrame(this, this.totalTNanos, this.deltaTNanos, this.frameCount, this.delta, true);
        } catch (Exception e) {
            LogUtils.logThread(str, "---- AnimTaskRunner.doAnimationFrame failed", Log.getStackTraceString(e));
        }
        iDecrementAndGet = this.scheduler.runningStackCount.decrementAndGet();
        if (zIsLogDetailEnable) {
            LogUtils.logThread(str, "---- AnimTask run stack onFrame end cost " + (System.currentTimeMillis() - j) + " runStackCount " + iDecrementAndGet + " belong to Scheduler@" + this.scheduler.hashCode() + "-" + id);
        }
        if (iDecrementAndGet == 0) {
            this.scheduler.executeUpdate();
        }
    }

    public int getAnimCount() {
        return this.animStats.animCount;
    }

    public void updateAnimStats() {
        List<UpdateInfo> list = this.info.updateList;
        int i = this.startPos;
        int i2 = this.animStats.animCount + i;
        while (i < i2) {
            UpdateInfo updateInfo = list.get(i);
            if (updateInfo != null) {
                if (updateInfo.animInfo.op == 0 || updateInfo.animInfo.op == 1) {
                    this.animStats.prepareCount++;
                } else {
                    this.animStats.startedCount++;
                    byte b = updateInfo.animInfo.op;
                    if (b == 3) {
                        this.animStats.endCount++;
                    } else if (b == 4) {
                        this.animStats.cancelCount++;
                    } else if (b == 5 || b == 6) {
                        this.animStats.failCount++;
                    }
                }
            }
            i++;
        }
    }

    @NonNull
    public String toString() {
        return "AnimTask@" + hashCode() + "{info.id=" + this.info.id + " start=" + this.startPos + " animStats=" + this.animStats + "}";
    }
}
