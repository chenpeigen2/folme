package org.miui.animation.base;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.miui.animation.internal.AnimConfigUtils;
import org.miui.animation.utils.EaseManager;
import org.miui.animation.utils.LogUtils;

/**
 * @hide
 */
public class AnimConfigLink {

    private static final AtomicInteger sIdGenerator = new AtomicInteger();

    private final int id = sIdGenerator.getAndIncrement();

    private final List<AnimConfig> mConfigList = new ArrayList<>();
    private final AnimConfig mHeadConfig = new AnimConfig();

    public static AnimConfigLink linkConfig(AnimConfig... configs) {
        AnimConfigLink link = new AnimConfigLink();
        for (AnimConfig config : configs) {
            link.add(config);
        }
        return link;
    }

    public AnimConfigLink() {
        super();
    }

    public void add(AnimConfig config, boolean... copy) {
        if (config != null && !mConfigList.contains(config)) {
            if (copy.length > 0 && copy[0]) {
                AnimConfig c = new AnimConfig(config);
                mConfigList.add(c);
            } else {
                mConfigList.add(config);
            }
        }
    }

    public void add(AnimConfigLink configLink, boolean... copy) {
        if (configLink == null) {
            return;
        }
        for (AnimConfig config : configLink.mConfigList) {
            add(config, copy);
        }
    }

    public int size() {
        return mConfigList.size();
    }

    public void remove(AnimConfig config) {
        if (config != null) {
            mConfigList.remove(config);
            if (mConfigList.isEmpty()) {
                mHeadConfig.clear();
                mConfigList.add(mHeadConfig);
            }
        }
    }

    public void copy(AnimConfigLink configLink) {
        doClear();
        if (configLink != null) {
            mConfigList.addAll(configLink.mConfigList);
        }
    }

    public synchronized void addTo(@NonNull AnimConfig config) {
        int size = mConfigList.size();
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("AnimConfigLink addTo config listSize=" + mConfigList.size(),
                    "trace:" + LogUtils.getStackTrace(10));
        }
        for (int i = size - 1; i >= 0; i--) {
            AnimConfig c = mConfigList.get(i);
            EaseManager.EaseStyle configEase = config.ease;
            EaseManager.EaseStyle curEase = null;
            if (c != null) {
                config.delay = Math.max(config.delay, c.delay);
                curEase = c.ease;
                if (c.listeners != null && config.listeners != null) {
                    config.listeners.addAll(c.listeners);
                }
                if (c.getObserverLooper() != null) {
                    config.setObserverLooper(c.getObserverLooper());
                }
                config.flags |= c.flags;
                if (c.startImmediately) {
                    config.startImmediately = true;
                }
                config.fromSpeed = AnimConfigUtils.chooseSpeed(config.fromSpeed, c.fromSpeed);
                config.minDuration = Math.max(config.minDuration, c.minDuration);
                config.tintMode = Math.max(config.tintMode, c.tintMode);
                config.addSpecialConfigs(c);
            } else {
                if (LogUtils.isLogMoreEnable()) {
                    LogUtils.debug(String.format("AnimConfigLink addTo config warning!! mConfigList.get(%s) is null!", i));
                }
            }
            config.setEase(curEase != null && curEase != AnimConfig.sDefEase ? curEase : configEase);
        }
    }

    public synchronized void clear() {
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug("AnimConfigLink clear trace:" + LogUtils.getStackTrace(10));
        }
        doClear();
        mConfigList.add(mHeadConfig);
    }

    private void doClear() {
        mConfigList.clear();
        mHeadConfig.clear();
    }

    public AnimConfig getHead() {
        if (mConfigList.isEmpty()) {
            mConfigList.add(mHeadConfig);
        }
        return mConfigList.get(0);
    }

    @Override
    public String toString() {
        return "AnimConfigLink{" +
                "id=" + id +
                ", configList=" + Arrays.toString(mConfigList.toArray()) +
                '}';
    }
}
