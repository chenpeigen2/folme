package org.miui.animation.internal;

import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.miui.animation.IAnimTarget;
import org.miui.animation.listener.UpdateInfo;
import org.miui.animation.utils.LogUtils;

/**
 * @hide
 */
public final class TargetHandler extends Handler {

    public static final int ANIM_MSG_START = 0;
    public static final int ANIM_MSG_UPDATE = 1;
    public static final int ANIM_MSG_END = 2;
    public static final int ANIM_MSG_REMOVE_WAIT = 3;
    public static final int ANIM_MSG_REPLACE_LISTENER = 4;
    public static final int ANIM_MSG_REPLACED = 5;

    private final IAnimTarget mTarget;

    public TargetHandler(@NonNull Looper looper, IAnimTarget target) {
        super(looper);
        mTarget = target;
    }

    @Override
    public void handleMessage(@NonNull Message msg) {
        switch (msg.what) {
            case ANIM_MSG_START: {
                TransitionInfo info = mTarget.animManager.mTempTransMap.remove(msg.arg1);
                if (LogUtils.isLogMoreEnable()) {
                    LogUtils.debug("<<< receive msg=ANIM_MSG_START"
                            + ", info=" + info
                            + ", info.id=" + msg.arg1
                            + ", obj =" + msg.obj
                            + ", target=" + mTarget
                    );
                }
                if (info != null) {
                    if (!info.hasOnStart) {
                        onStart(info, msg.obj == null? null : (List<UpdateInfo>) msg.obj, msg.arg2 == 1);
                    }
                }
            }
                break;
            case ANIM_MSG_UPDATE: {
                TransitionInfo info = mTarget.animManager.mTempTransForUpdateMap.remove(msg.arg1);
                if (LogUtils.isLogMoreEnable()) {
                    LogUtils.debug("<<< receive msg=ANIM_MSG_UPDATE"
                            + ", info=" + info
                            + ", info.id=" + msg.arg1
                            + ", obj =" + msg.obj
                            + ", target=" + mTarget
                    );
                }
                if (info != null) {
                    onUpdate(info, msg.obj == null? null : (List<UpdateInfo>) msg.obj);
                }
            }
                break;
            case ANIM_MSG_END: {
                TransitionInfo info = mTarget.animManager.mTempTransMap.remove(msg.arg1);
                if (LogUtils.isLogMoreEnable()) {
                    LogUtils.debug("<<< receive msg=ANIM_MSG_END"
                            + ", info=" + info
                            + ", info.id=" + msg.arg1
                            + ", obj =" + msg.obj
                            + ", target=" + mTarget
                    );
                }
                if (info != null) {
                    onEnd(info, msg.arg2);
                }
            }
            // 历史代码，一直遗漏了break，需要核实后同步到1.2分支
                break;
            case ANIM_MSG_REPLACED: {
                TransitionInfo info = mTarget.animManager.mTempTransMap.remove(msg.arg1);
                if (LogUtils.isLogMoreEnable()) {
                    LogUtils.debug("<<< receive msg=ANIM_MSG_REPLACED"
                            + ", info=" + info
                            + ", info.id=" + msg.arg1
                            + ", obj =" + msg.obj
                            + ", target=" + mTarget
                    );
                }
                if (info != null) {
                    onReplaced(info);
                }
            }
                break;
            case ANIM_MSG_REPLACE_LISTENER: {
                TransitionInfo info = mTarget.animManager.mTempTransMap.remove(msg.arg1);
                if (LogUtils.isLogMoreEnable()) {
                    LogUtils.debug("<<< receive msg=ANIM_MSG_REPLACE_LISTENER"
                            + ", info=" + info
                            + ", info.id=" + msg.arg1
                            + ", obj =" + msg.obj
                            + ", target=" + mTarget
                    );
                }
                if (info != null) {
                    onReplaceListeners(info);
                }
            }
                break;
            case ANIM_MSG_REMOVE_WAIT:
                if (LogUtils.isLogMoreEnable()) {
                    LogUtils.debug("<<< receive msg=ANIM_MSG_REMOVE_WAIT"
                            + ", target=" + mTarget
                    );
                }
                onRemoveWait();
                break;
        }
    }

    public boolean isInTargetThread() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return getLooper().isCurrentThread();
        } else {
            return getLooper().getThread().getId() == Thread.currentThread().getId();
        }
    }

    void onReplaceListeners(TransitionInfo info) {
        if (LogUtils.isLogMoreEnable()) {
            LogUtils.debug(">>> onReplaceListeners info.id=" + info.id
                    + ", info.key=" + info.key
            );
        }
        mTarget.getNotifier().removeListeners(info.id);
        mTarget.getNotifier().addListeners(info.id, info.config);
    }

    void onStart(TransitionInfo info, @Nullable List<UpdateInfo> infoUpdateList, boolean notifyUpdate) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (info.hasOnStart) {
            if (enableLogMain) {
                LogUtils.debug(">>> onStart warning!! this transition has notified start: info.id=" + info.id
                        + ", info.key=" + info.key);
            }
            return;
        }
        if (enableLogMain) {
            LogUtils.debug(">>> onStart info.id=" + info.id
                    + ", info.key=" + info.key
                    + ", info.startTime=" + info.startTime
                    + ", mRunningInfo.contains=" + info.target.animManager.mRunningInfo.contains(info)
                    + ", target=" + mTarget
            );
        }
        info.hasOnStart = true;
        info.updateListForNotify.clear();
        // 直接遍历 info.updateList 会影响性能
        if (infoUpdateList == null) {
            infoUpdateList = new ArrayList<>(info.updateList);
        }
        mTarget.getNotifier().notifyBegin(info.id, info.tag, infoUpdateList);
        if (notifyUpdate) {
            onUpdate(info, infoUpdateList);
        }
    }

    void onUpdate(TransitionInfo info,@Nullable List<UpdateInfo> infoUpdateList) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            LogUtils.debug(">>> onUpdate info.id=" + info.id,
                    "info.key=" + info.key,
                    "update.size=" + info.updateList.size(),
                    "target="+mTarget
            );
        }
        if (infoUpdateList == null) {
            infoUpdateList = new ArrayList<>(info.updateList);
            if (enableLogMain) {
                LogUtils.debug(">>> onUpdate warning!! infoUpdateList is null!!" +
                        "info.id=" + info.id);
            }
        }
        doNotifyUpdate(info.target, info.id, info.tag, infoUpdateList);
    }

    private static void doNotifyUpdate(IAnimTarget target,
                                       Object key, Object tag,
                                       List<UpdateInfo> updateList) {
        target.getNotifier().notifyUpdate(key, tag, updateList);
    }

    public void onRemoveWait() {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug(">>> onRemoveWaits",
                    "mWaitState.size = " + mTarget.animManager.mWaitState.size()
            );
        }
        mTarget.animManager.mWaitState.clear();
    }

    void onEnd(TransitionInfo info, int reason) {
        boolean enableLogMain = LogUtils.isLogMainEnabled();
        if (enableLogMain) {
            String stateString = reason == AnimTask.OP_CANCEL? "onCancel":"onEnd";
            LogUtils.debug(">>> " + stateString+ " info.id=" + info.id,
                    "info.key=" + info.key + "@" + info.key.hashCode(),
                    "info.startTime=" + info.startTime
            );
        }
        if (enableLogMain) {
            String stateString = reason == AnimTask.OP_CANCEL? "onCancel":"onEnd";
            LogUtils.debug(">>> " + stateString + " finish notify info.id=" + info.id,
                    "info.key=" + info.key + "@" + info.key.hashCode()
            );
        }
        if (reason == AnimTask.OP_CANCEL) {
            info.target.getNotifier().notifyCancelAll(info.id, info.tag);
        } else {
            info.target.getNotifier().notifyEndAll(info.id, info.tag);
        }
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                mTarget.getNotifier().removeListeners(info.id);
            }
        });
        info.state = TransitionInfo.END;
        info.hasSendNotifyStart = false;
        info.hasOnStart = false;
    }

    void onReplaced(TransitionInfo info) {
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug(">>> onReplaced info.id=" + info.id
                    + ", info.key=" + info.key + "@" + info.key.hashCode()
                    + ", info.startTime=" + info.startTime
            );
        }
        mTarget.getNotifier().notifyCancelAll(info.id, info.tag);
        mTarget.post(new Runnable() {
            @Override
            public void run() {
                mTarget.getNotifier().removeListeners(info.id);
            }
        });
        info.state = TransitionInfo.CANCEL;
        info.hasSendNotifyStart = false;
        info.hasOnStart = false;
    }

}
