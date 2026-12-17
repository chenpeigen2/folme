package org.miui.animation.utils;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.util.Log;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import androidx.annotation.NonNull;

import org.miui.animation.Folme;

public class LogUtils {

    private static final HandlerThread sThread = new HandlerThread("FolmeLogThread");
    private static final Handler sLogHandler;

    private static final Map<Integer, String> sTag = new ConcurrentHashMap<>();

    static {
        sThread.start();
        sLogHandler = new Handler(sThread.getLooper()) {
            @Override
            public void handleMessage(@NonNull Message msg) {
                if (msg.what == 0) {
                    Log.d(sTag.get(msg.arg1), "thread log, " + (String) msg.obj);
                }
                msg.obj = null;
            }
        };
    }
    public static void logThread(String tag, String log) {
        Message msg = sLogHandler.obtainMessage(0);
        msg.obj = log;
        msg.arg1 = tag.hashCode();
        sTag.put(msg.arg1, tag);
        msg.sendToTarget();
    }

    public static void logThread(String tag, String log, Object... objArray) {
        Message msg = sLogHandler.obtainMessage(0);
        if (objArray.length > 0) {
            StringBuilder sb = new StringBuilder(COMMA);
            int initLength = sb.length();
            for (Object obj : objArray) {
                if (sb.length() > initLength) {
                    sb.append(COMMA);
                }
                sb.append(obj);
            }
            log = log + sb;
        }
        msg.obj = log;
        msg.arg1 = tag.hashCode();
        sTag.put(msg.arg1, tag);
        msg.sendToTarget();
    }

    private LogUtils() {}

    private static volatile int sLogLevel = Folme.LOG_OFF;
    public static final boolean MORE_LOG_ENABLE = false;

    private static final String COMMA = ", ";

    public static void getLogEnableInfo() {
        String logLevel = "";
        try {
            logLevel = CommonUtils.readProp("log.tag.folme.level");
            logLevel = logLevel == null ? "" : logLevel;
        } catch (Exception e) {
            Log.i(CommonUtils.TAG, "can not access property log.tag.folme.level, no log", e);
        }
        if (sLogLevel > 0) {
            return;
        }
        if (logLevel.equals("D")) {
            sLogLevel = Folme.LOG_MAIN;
        } else {
            try {
                setLogLevel(Integer.parseInt(logLevel));
            } catch (NumberFormatException e) {
                sLogLevel = Folme.LOG_OFF;
            }
        }
    }

    public static void setLogLevel(int logLevel) {
        if (logLevel < 0) {
            sLogLevel = Folme.LOG_OFF;
            return;
        }
        sLogLevel = logLevel;
    }

    public static boolean isLogLevelEnable(int logLevel) {
        return (sLogLevel & logLevel) > 0;
    }

    public static boolean isLogMainEnabled() {
        return isLogLevelEnable(Folme.LOG_MAIN);
    }

    public static boolean isLogMoreEnable() {
        return isLogLevelEnable(Folme.LOG_MORE);
    }

    public static boolean isLogDetailEnable() {
        return isLogLevelEnable(Folme.LOG_DETAIL);
    }

    public static boolean isLogFrameEnable() {
        return isLogLevelEnable(Folme.LOG_FRAME);
    }

    public static boolean isLogDesignEnable() {
        return isLogLevelEnable(Folme.LOG_DESIGN);
    }

    public static void debug(String message, Object... objArray) {
        if (sLogLevel == 0) {
            return;
        }
        if (objArray.length > 0) {
            StringBuilder sb = new StringBuilder(COMMA);
            int initLength = sb.length();
            for (Object obj : objArray) {
                if (sb.length() > initLength) {
                    sb.append(COMMA);
                }
                sb.append(obj);
            }
            Log.i(CommonUtils.TAG, message + sb);
        } else {
            Log.i(CommonUtils.TAG, message);
        }
    }

    public static String getStackTrace(int length) {
        StackTraceElement[] traces = Thread.currentThread().getStackTrace();
        int count = Math.min(traces.length, 4 + length);
        return Arrays.toString(Arrays.asList(traces).subList(3, count).toArray());
    }
}
