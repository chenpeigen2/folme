package org.miui.animation.listener;

import android.util.Log;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.miui.animation.FolmeFactory;
import org.miui.animation.IAnimTarget;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.internal.FolmeEngine;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.ObjectPool;

/* loaded from: classes2.dex */
public class ListenerNotifier {
    final Map<Object, List<TransitionListener>> mListenerMap = new ConcurrentHashMap();
    final IAnimTarget mTarget;
    static final BeginNotifier sBegin = new BeginNotifier();
    static final UpdateNotifier sUpdate = new UpdateNotifier();
    static final CancelNotifier sCancelAll = new CancelNotifier();
    static final EndNotifier sEndAll = new EndNotifier();

    public interface INotifier {
        void doNotify(Object tag, TransitionListener transitionListener, Collection<UpdateInfo> collection, UpdateInfo updateInfo);
    }

    public static class BeginNotifier implements INotifier {
        @Override // org.miui.animation.listener.ListenerNotifier.INotifier
        public void doNotify(Object tag, TransitionListener transitionListener, Collection<UpdateInfo> collection, UpdateInfo updateInfo) {
            transitionListener.onBegin(tag);
            if (collection != null) {
                transitionListener.onBegin(tag, collection);
            }
        }
    }

    public static class PropertyBeginNotifier implements INotifier {
        @Override // org.miui.animation.listener.ListenerNotifier.INotifier
        public void doNotify(Object tag, TransitionListener transitionListener, Collection<UpdateInfo> collection, UpdateInfo updateInfo) {
            transitionListener.onBegin(tag, collection);
        }
    }

    public static class MassUpdateNotifier implements INotifier {
        static final List<UpdateInfo> sEmptyList = new ArrayList();

        @Override // org.miui.animation.listener.ListenerNotifier.INotifier
        public void doNotify(Object tag, TransitionListener transitionListener, Collection<UpdateInfo> collection, UpdateInfo updateInfo) {
            transitionListener.onUpdate(tag, sEmptyList);
        }
    }

    public static class UpdateNotifier implements INotifier {
        @Override // org.miui.animation.listener.ListenerNotifier.INotifier
        public void doNotify(Object tag, TransitionListener transitionListener, Collection<UpdateInfo> collection, UpdateInfo updateInfo) {
            transitionListener.onUpdate(tag, collection);
        }
    }

    public static class CancelNotifier implements INotifier {
        @Override // org.miui.animation.listener.ListenerNotifier.INotifier
        public void doNotify(Object tag, TransitionListener transitionListener, Collection<UpdateInfo> collection, UpdateInfo updateInfo) {
            transitionListener.onCancel(tag);
        }
    }

    public static class EndNotifier implements INotifier {
        @Override // org.miui.animation.listener.ListenerNotifier.INotifier
        public void doNotify(Object tag, TransitionListener transitionListener, Collection<UpdateInfo> collection, UpdateInfo updateInfo) {
            transitionListener.onComplete(tag);
        }
    }

    public ListenerNotifier(IAnimTarget iAnimTarget) {
        this.mTarget = iAnimTarget;
    }

    public boolean addListeners(Object key, AnimConfig animConfig) {
        if (animConfig.listeners.isEmpty()) {
            return false;
        }
        CommonUtils.addTo(animConfig.listeners, getListenerSet(key));
        return true;
    }

    public void removeListeners(Object key) {
        List<TransitionListener> listRemove = this.mListenerMap.remove(key);
        FolmeEngine engine = FolmeFactory.getEngine();
        if (engine != null) {
            ObjectPool.release(engine.getObjPool(), listRemove);
        }
    }

    public void removeListeners() {
        FolmeEngine engine = FolmeFactory.getEngine();
        if (engine != null) {
            ObjectPool pool = engine.getObjPool();
            for (List<TransitionListener> list : this.mListenerMap.values()) {
                ObjectPool.release(pool, list);
            }
        }
        this.mListenerMap.clear();
    }

    @SuppressWarnings("unchecked")
    private List<TransitionListener> getListenerSet(Object key) {
        List<TransitionListener> existing = this.mListenerMap.get(key);
        if (existing != null) {
            return existing;
        }
        FolmeEngine engine = FolmeFactory.getEngine();
        List<TransitionListener> created = engine != null
                ? (List<TransitionListener>) ObjectPool.acquire(engine.getObjPool(), ArrayList.class)
                : new ArrayList<>();
        List<TransitionListener> prev = this.mListenerMap.putIfAbsent(key, created);
        if (prev != null) {
            if (engine != null) {
                ObjectPool.release(engine.getObjPool(), created);
            }
            return prev;
        }
        return created;
    }

    public void notifyBegin(Object obj, Object obj2, Collection<UpdateInfo> collection, Set<TransitionListener> set) {
        notify(obj, obj2, sBegin, collection, null, set);
    }

    public void notifyUpdate(Object obj, Object obj2, Collection<UpdateInfo> collection, Set<TransitionListener> set) {
        notify(obj, obj2, sUpdate, collection, null, set);
    }

    public void notifyCancelAll(Object obj, Object obj2, Set<TransitionListener> set) {
        notify(obj, obj2, sCancelAll, null, null, set);
    }

    public void notifyEndAll(Object obj, Object obj2, Set<TransitionListener> set) {
        notify(obj, obj2, sEndAll, null, null, set);
    }

    private void notify(Object obj, Object obj2, INotifier iNotifier, Collection<UpdateInfo> collection, UpdateInfo updateInfo, Set<TransitionListener> set) {
        List<TransitionListener> list = this.mListenerMap.get(obj);
        if (list == null || list.isEmpty()) {
            return;
        }
        notifyListenerSet(obj2, list, iNotifier, collection, updateInfo, set);
    }

    private static void notifyListenerSet(Object obj, List<TransitionListener> list, INotifier iNotifier, Collection<UpdateInfo> collection, UpdateInfo updateInfo, Set<TransitionListener> set) {
        set.addAll(list);
        for (TransitionListener transitionListener : set) {
            if (transitionListener == null) {
                Log.e("miuix_anim", "listener null tag=" + obj);
            } else {
                iNotifier.doNotify(obj, transitionListener, collection, updateInfo);
            }
        }
        set.clear();
    }
}
