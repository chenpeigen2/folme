package org.miui.animation.internal;

import java.util.ArrayList;
import java.util.List;

import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.LinkNode;
import org.miui.animation.utils.LogUtils;

/**
 * @hide
 */
public class AnimTask extends LinkNode<AnimTask> implements Runnable {

    // 单线程中最大任务数
    public static final int MAX_SINGLE_TASK_SIZE = 100;
    public static final int MAX_MAIN_THREAD_TASK_SIZE = 4000;
    public static final int MAX_SUB_THREAD_TASK_SIZE
            = Math.round((60000 - MAX_MAIN_THREAD_TASK_SIZE) * 1.0f / (ThreadPoolUtil.MAX_SPLIT_COUNT - 1));

    public static final byte OP_INVALID = 0;
    public static final byte OP_START = 1;
    public static final byte OP_UPDATE = 2;
    public static final byte OP_END = 3;
    public static final byte OP_CANCEL = 4;
    public static final byte OP_FAILED = 5;
    public static final byte OP_REUSE = 6;

    // 只有AnimTaskStack的头节点有scheduler和runInMainThread
    public AnimScheduler scheduler;
    public boolean runInMainThread;
    public final AnimStats animStats = new AnimStats();

    public int startPos;

    public TransitionInfo info;

    public long totalTNanos;
    public long deltaTNanos;
    public int frameCount;
    public double delta;

    public static boolean isRunning(byte op) {
        return op == OP_START || op == OP_UPDATE;
    }

    // work in Scheduler thread
    // trace: Scheduler.runAnimTaskOnFrame
    // delta 单位:秒
    static void start(AnimTask stackHead, AnimScheduler scheduler,
                      long totalTNanos, long deltaTNanos, int frameCount, double delta) {
        stackHead.totalTNanos = totalTNanos;
        stackHead.deltaTNanos = deltaTNanos;
        stackHead.runInMainThread = true;
        stackHead.scheduler = scheduler;
        stackHead.frameCount = frameCount;
        stackHead.delta = delta;
        stackHead.run();
    }

    // work in Scheduler thread
    // trace: Scheduler.runAnimTaskOnFrame
    // delta 单位:秒
    static void asyncStart(AnimTask stackHead, AnimScheduler scheduler,
                           long totalTNanos, long deltaTNanos, int frameCount, double delta) {
        stackHead.totalTNanos = totalTNanos;
        stackHead.deltaTNanos = deltaTNanos;
        stackHead.runInMainThread = false;
        stackHead.scheduler = scheduler;
        stackHead.frameCount = frameCount;
        stackHead.delta = delta;
        ThreadPoolUtil.post(stackHead);
    }

    public static int getAnimCountOfTaskStack(AnimTask task) {
        int count = 0;
        //int taskCount = 0;
        while (task != null) {
            //taskCount++;
            count += task.animStats.animCount;
            task = task.next;
        }
        return count;
    }

    // new AnimTask in TransitionInfo.setupTasks
    public AnimTask() {
        // do init
    }

    void setup(int pos, int amount) {
        animStats.clear();
        animStats.animCount = amount;
        startPos = pos;
    }

    @Override
    public void run() {
        long startTime = System.currentTimeMillis();
        long tid = Thread.currentThread().getId();
        boolean enableFullLog = LogUtils.isLogDetailEnable();
        if (enableFullLog) {
            LogUtils.logThread(CommonUtils.TAG,"++++ AnimTask run stack onFrame start " +
                    "belong to Scheduler@" + scheduler.hashCode() + "-" + tid);
        }
        /*
        if (!runInMainThread) {
            AndroidEngine.turboThreadIfNeed((int) tid);
        }
         */
        try {
            AnimTaskStackRunner.doAnimationFrame(this, totalTNanos, deltaTNanos, frameCount, delta,true);
        } catch (Exception e) {
            LogUtils.logThread(CommonUtils.TAG, "---- AnimTaskRunner.doAnimationFrame failed", e);
        }
        int runStackCount = scheduler.runningStackCount.decrementAndGet();
        if (enableFullLog) {
            long costTime = System.currentTimeMillis() - startTime;
            LogUtils.logThread(CommonUtils.TAG,"---- AnimTask run stack onFrame end cost "+ costTime
                    + " runStackCount " + runStackCount + " belong to Scheduler@" + scheduler.hashCode() + "-" + tid);
        }
        if (runStackCount == 0) {
            // main thread or anim-task thread
            scheduler.executeUpdate();
        }
    }

    public int getAnimCount() {
        return animStats.animCount;
    }

    void updateAnimStats() {
        List<UpdateInfo> updateList = info.updateList;
        for (int i = startPos, n = startPos + animStats.animCount; i < n; i++) {
            UpdateInfo update = updateList.get(i);
            if (update == null) {
                continue;
            }
            if (update.animInfo.op == AnimTask.OP_INVALID || update.animInfo.op == AnimTask.OP_START) {
                animStats.prepareCount++;
            } else {
                animStats.startedCount++;
                switch (update.animInfo.op) {
                    case AnimTask.OP_FAILED:
                    case AnimTask.OP_REUSE:
                        animStats.failCount++;
                        break;
                    case AnimTask.OP_CANCEL:
                        animStats.cancelCount++;
                        break;
                    case AnimTask.OP_END:
                        animStats.endCount++;
                        break;
                    default:
                        break;
                }
            }
        }
    }
}
