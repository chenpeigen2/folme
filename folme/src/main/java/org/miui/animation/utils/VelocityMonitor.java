package org.miui.animation.utils;

import android.os.SystemClock;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

public class VelocityMonitor {

    private static final int MAX_RECORD_COUNT = 10;
    private static final long MIN_DELTA = 30;
    private static final long MAX_DELTA = 100;
    private static final long TIME_THRESHOLD = 50;

    private Long mMinDeltaTime = MIN_DELTA;
    private Long mMaxDeltaTime = MAX_DELTA;

    private static class MoveRecord {
        double[] values;
        long timeStamp;
    }

    private final List<MoveRecord> mHistory = new ArrayList<>(MAX_RECORD_COUNT + 1);

    private float[] mVelocity;

    public void setMinFeedbackTime(long minDelta) {
        mMinDeltaTime = minDelta;
    }

    public void setMaxFeedbackTime(long maxDelta) {
        mMaxDeltaTime = maxDelta;
    }

    public void update(float... value) {
        if (value == null || value.length == 0) {
            return;
        }
        MoveRecord record = getMoveRecord();
        record.values = new double[value.length];
        for (int i = 0; i < value.length; i++) {
            record.values[i] = value[i];
        }
        addAndUpdate(record);
    }

    public void update(double... value) {
        if (value == null || value.length == 0) {
            return;
        }
        MoveRecord record = getMoveRecord();
        record.values = value;
        addAndUpdate(record);
    }

    private MoveRecord getMoveRecord() {
        MoveRecord record = new MoveRecord();
        record.timeStamp = SystemClock.uptimeMillis();
        return record;
    }

    private void addAndUpdate(MoveRecord record) {
        mHistory.add(record);
        if (mHistory.size() > MAX_RECORD_COUNT) {
            mHistory.remove(0);
        }
        updateVelocity();
    }

    public float getVelocity(int idx) {
        long now = SystemClock.uptimeMillis();
        if (!mHistory.isEmpty() && Math.abs(now - mHistory.get(mHistory.size() - 1).timeStamp) > TIME_THRESHOLD) {
            return 0f;
        } else if (mVelocity != null && mVelocity.length > idx) {
            return mVelocity[idx];
        }
        return 0f;
    }

    public void clear() {
        mHistory.clear();
        clearVelocity();
    }

    private void clearVelocity() {
        if (mVelocity != null) {
            Arrays.fill(mVelocity, 0f);
        }
    }

    private void updateVelocity() {
        int size = mHistory.size();
        if (size >= 2) {
            MoveRecord lastRecord = mHistory.get(size - 1);
            MoveRecord lastRecord1 = mHistory.get(size - 2);

            if (mVelocity == null || mVelocity.length < lastRecord.values.length) {
                mVelocity = new float[lastRecord.values.length];
            }
            for (int i = 0; i < lastRecord.values.length; i++) {
                mVelocity[i] = calVelocity(i, lastRecord, lastRecord1);
            }
        } else {
            clearVelocity();
        }
    }

    private float calVelocity(int idx, MoveRecord lastRecord, MoveRecord lastRecord1) {
        if (idx >= lastRecord.values.length || idx >= lastRecord1.values.length) {
            return 0f;
        }
        double lastValue = lastRecord.values[idx];
        long lastTime = lastRecord.timeStamp;
        double lastValue1 = lastRecord1.values[idx];
        long lastTime1 = lastRecord1.timeStamp;
        double v1 = getVelocity(lastValue, lastValue1, lastTime - lastTime1);
        float velocity = Float.MAX_VALUE;
        long deltaT;
        MoveRecord record = null;
        for (int i = mHistory.size() - 2; i >= 0; i--) {
            MoveRecord candidate = mHistory.get(i);
            if (idx >= candidate.values.length) {
                continue;
            }
            record = candidate;
            deltaT = lastTime - record.timeStamp;
            if (deltaT > mMinDeltaTime && deltaT < mMaxDeltaTime) {
                float v2 = getVelocity(lastValue, record.values[idx], deltaT);
                if (v1 * v2 > 0) {
                    velocity = (float) (v2 > 0 ? Math.max(v1, v2) : Math.min(v1, v2));
                } else {
                    velocity = v2;
                }
                break;
            }
        }
        if (velocity == Float.MAX_VALUE && record != null) {
            deltaT = lastTime - record.timeStamp;
            if (deltaT > mMinDeltaTime && deltaT < mMaxDeltaTime) {
                velocity = getVelocity(lastValue, record.values[idx], deltaT);
            }
        }
        if (velocity == Float.MAX_VALUE) velocity = 0;
        return velocity;
    }

    private float getVelocity(double value1, double value2, long deltaT) {
        return (float) (deltaT == 0 ? 0f
                : (value1 - value2) / ((float) deltaT / CommonUtils.UNIT_SECOND));
    }

}
