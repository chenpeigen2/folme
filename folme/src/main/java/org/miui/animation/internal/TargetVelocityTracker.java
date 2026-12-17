package org.miui.animation.internal;

import android.util.ArrayMap;

import java.lang.ref.WeakReference;
import java.util.Map;

import org.miui.animation.IAnimTarget;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.VelocityMonitor;

/**
 * @hide
 */
public class TargetVelocityTracker {

    private static class MonitorInfo {
        VelocityMonitor monitor = new VelocityMonitor();
        ResetRunnable resetTask = new ResetRunnable(this);
    }

    private static class ResetRunnable implements Runnable {

        WeakReference<IAnimTarget> mTargetRef;
        FloatProperty mProperty;
        MonitorInfo mMonitorInfo;

        ResetRunnable(MonitorInfo monitorInfo) {
            mMonitorInfo = monitorInfo;
        }

        void post(IAnimTarget target, FloatProperty property) {
            target.handler.removeCallbacks(this);
            if (mTargetRef == null || mTargetRef.get() != target) {
                mTargetRef = new WeakReference<>(target);
            }
            mProperty = property;
            target.handler.postDelayed(this, 600);
        }

        @Override
        public void run() {
            IAnimTarget target = mTargetRef.get();
            if (target != null) {
                if (!target.isAnimRunning(mProperty)) {
                    target.setVelocity(mProperty, 0f);
                }
                mMonitorInfo.monitor.clear();
            }
        }
    }

    private Map<FloatProperty, MonitorInfo> mMonitors = new ArrayMap<>();

    /**
     * @hide
     */
    public void trackVelocity(IAnimTarget target, FloatProperty property, double value) {
        MonitorInfo info = getMonitor(property);
        info.monitor.update(value);
        float velocity = info.monitor.getVelocity(0);
        if (velocity != 0) {
            info.resetTask.post(target, property);
            target.setVelocity(property, velocity);
        }
    }

    private MonitorInfo getMonitor(FloatProperty property) {
        MonitorInfo info = mMonitors.get(property);
        if (info == null) {
            info = new MonitorInfo();
            mMonitors.put(property, info);
        }
        return info;
    }
}
