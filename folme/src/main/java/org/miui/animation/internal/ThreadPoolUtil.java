package org.miui.animation.internal;

import android.os.Process;
import android.util.Log;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import androidx.annotation.NonNull;

/**
 * @hide
 */
public class ThreadPoolUtil {

    private static final int CPU_COUNT = Runtime.getRuntime().availableProcessors();

    public static final int MAX_SPLIT_COUNT = CPU_COUNT * 2 + 1;

    private static final int KEEP_POOL_SIZE = (CPU_COUNT < 4 ? 0 : CPU_COUNT / 2 + 1);

    public static int sThreadPriority = Process.THREAD_PRIORITY_FOREGROUND;

    private static final int KEEP_ALIVE = 30;

    private static final ThreadPoolExecutor sCacheThread = new ThreadPoolExecutor(
            KEEP_POOL_SIZE,
            MAX_SPLIT_COUNT + 3,
            KEEP_ALIVE,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(100),
            getThreadFactory("AnimThread"),
            new RejectedExecutionHandler() {
                @Override
                public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                    sSingleThread.execute(r);
                }
            });

    private static ThreadFactory getThreadFactory(final String factoryName) {
        return new ThreadFactory() {
            final AtomicInteger threadNumber = new AtomicInteger(1);

            @Override
            public Thread newThread(@NonNull final Runnable runnable) {
                Thread thread = new Thread(runnable, factoryName + "-" + this.threadNumber.getAndIncrement()) {
                    public void run() {
                        Process.setThreadPriority(ThreadPoolUtil.sThreadPriority);
                        super.run();
                    }
                };
                return thread;
            }
        };
    }

    private static final Executor sSingleThread =
            Executors.newSingleThreadExecutor(getThreadFactory("WorkThread"));

    public static void post(Runnable task) {
        sCacheThread.execute(task);
    }

    public static void getSplitCount(int animCount, int[] splitInfo) {
        int splitCount = animCount / AnimTask.MAX_SUB_THREAD_TASK_SIZE + 1;
        if (splitCount > ThreadPoolUtil.MAX_SPLIT_COUNT) {
            splitCount = ThreadPoolUtil.MAX_SPLIT_COUNT;
        }
        int singleCount = AnimTask.MAX_SUB_THREAD_TASK_SIZE;
        if (splitCount > 1) {
            singleCount = (int) Math.ceil((float) animCount / (splitCount - 1));
        }
        splitInfo[0] = splitCount;
        splitInfo[1] = singleCount;
    }

    public static void setThreadPriority(int priority) {
        sThreadPriority = priority;
    }
}
