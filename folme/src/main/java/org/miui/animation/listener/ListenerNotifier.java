package org.miui.animation.listener;

import android.util.Log;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.miui.animation.IAnimTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.ObjectPool;

public class ListenerNotifier {

    interface INotifier {
        void doNotify(Object tag, TransitionListener listener,
                Collection<UpdateInfo> updateList, UpdateInfo update);
    }

    static class BeginNotifier implements INotifier {

        @Override
        public void doNotify(Object tag, TransitionListener listener,
                Collection<UpdateInfo> updateList, UpdateInfo update) {
            listener.onBegin(tag);
            if (updateList != null) {
                listener.onBegin(tag, updateList);
            }
        }
    }
    static final BeginNotifier sBegin = new BeginNotifier();

    static class PropertyBeginNotifier implements INotifier {

        @Override
        public void doNotify(Object tag, TransitionListener listener,
                Collection<UpdateInfo> updateList, UpdateInfo update) {
            listener.onBegin(tag, updateList);
        }
    }

    static class MassUpdateNotifier implements INotifier {

        static final List<UpdateInfo> sEmptyList = new ArrayList<>();

        @Override
        public void doNotify(Object tag, TransitionListener listener,
                Collection<UpdateInfo> updateList, UpdateInfo update) {
            listener.onUpdate(tag, sEmptyList);
        }
    }

    static class UpdateNotifier implements INotifier {

        @Override
        public void doNotify(Object tag, TransitionListener listener,
                Collection<UpdateInfo> updateList, UpdateInfo update) {
            listener.onUpdate(tag, updateList);
        }
    }
    static final UpdateNotifier sUpdate = new UpdateNotifier();

    static class CancelNotifier implements INotifier {

        @Override
        public void doNotify(Object tag, TransitionListener listener,
                Collection<UpdateInfo> updateList, UpdateInfo update) {
            listener.onCancel(tag);
        }
    }
    static final CancelNotifier sCancelAll = new CancelNotifier();

    static class EndNotifier implements INotifier {

        @Override
        public void doNotify(Object tag, TransitionListener listener,
                Collection<UpdateInfo> updateList, UpdateInfo update) {
            listener.onComplete(tag);
        }
    }
    static final EndNotifier sEndAll = new EndNotifier();

    final Map<Object, List<TransitionListener>> mListenerMap = new ConcurrentHashMap<>();

    final IAnimTarget mTarget;

    public ListenerNotifier(IAnimTarget target) {
        mTarget = target;
    }

    public boolean addListeners(Object key, AnimConfig config) {
        if (config.listeners.isEmpty()) {
            return false;
        }
        List<TransitionListener> listeners = getListenerSet(key);
        CommonUtils.addTo(config.listeners, listeners);
        return true;
    }

    public void removeListeners(Object key) {
        List<TransitionListener> listeners = mListenerMap.remove(key);
        ObjectPool.release(listeners);
    }

    public void removeListeners() {
        ObjectPool.release(mListenerMap.values());
        mListenerMap.clear();
    }

    private List<TransitionListener> getListenerSet(Object key) {
        List<TransitionListener> list = mListenerMap.get(key);
        if (list == null) {
            list = ObjectPool.acquire(ArrayList.class);
            mListenerMap.put(key, list);
        }
        return list;
    }

    public void notifyBegin(Object key, Object tag, Collection<UpdateInfo> updateList) {
        notify(key, tag, sBegin, updateList, null);
    }

    public void notifyUpdate(Object key, Object tag, Collection<UpdateInfo> updateList) {
        notify(key, tag, sUpdate, updateList, null);
    }

    public void notifyCancelAll(Object key, Object tag) {
        notify(key, tag, sCancelAll, null, null);
    }

    public void notifyEndAll(Object key, Object tag) {
        notify(key, tag, sEndAll, null, null);
    }

    private void notify(Object key, Object tag, INotifier notifier, Collection<UpdateInfo> updateList, UpdateInfo update) {
        List<TransitionListener> list = mListenerMap.get(key);
        if (list != null && !list.isEmpty()) {
            notifyListenerSet(tag, list, notifier, updateList, update);
        }
    }

    private static void notifyListenerSet(Object tag, List<TransitionListener> listeners,
            INotifier notifier, Collection<UpdateInfo> updateList, UpdateInfo update) {
        Set<TransitionListener> listenerSet = ObjectPool.acquire(HashSet.class);
        listenerSet.addAll(listeners);
        for (TransitionListener listener : listenerSet) {
            if (listener == null) {
                Log.e(CommonUtils.TAG, "listener null tag=" + tag);
            } else {
                notifier.doNotify(tag, listener, updateList, update);
            }
        }
        ObjectPool.release(listenerSet);
    }
}