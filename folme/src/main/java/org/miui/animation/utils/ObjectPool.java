package org.miui.animation.utils;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.Nullable;
import java.lang.reflect.Constructor;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.miui.animation.internal.AndroidEngine;
import org.miui.animation.internal.FolmeEngine;

public class ObjectPool {
    private static final long DELAY = 5000;
    private static final int MAX_POOL_SIZE = 10;
    private final ConcurrentHashMap<Class<?>, Cache> mCacheMap = new ConcurrentHashMap<>();
    private final FolmeEngine mEngine;

    public interface IPoolObject {
        void clear();
    }

    public static class Cache {
        final ConcurrentHashMap<Integer, Boolean> mCacheRecord = new ConcurrentHashMap<>();
        final AtomicBoolean mPendingShrink = new AtomicBoolean(false);
        final AtomicInteger mPoolSize = new AtomicInteger(0);
        final ConcurrentLinkedQueue<Object> pool = new ConcurrentLinkedQueue<>();
        final Runnable shrinkTask = new Runnable() {
            @Override
            public void run() {
                mPendingShrink.set(false);
                shrink();
            }
        };

        private Cache() {
        }

        @SuppressWarnings("unchecked")
        public <T> T acquireObject(Class<T> clz, Object... args) {
            T t = (T) this.pool.poll();
            if (t == null) {
                return clz != null ? (T) ObjectPool.createObject(clz, args) : null;
            }
            this.mPoolSize.decrementAndGet();
            this.mCacheRecord.remove(System.identityHashCode(t));
            return t;
        }

        public void releaseObject(@Nullable Handler handler, Object obj) {
            if (this.mCacheRecord.putIfAbsent(System.identityHashCode(obj), Boolean.TRUE) != null) {
                return;
            }
            this.pool.add(obj);
            int size = this.mPoolSize.incrementAndGet();
            if (size <= MAX_POOL_SIZE) {
                return;
            }
            if (handler != null) {
                if (this.mPendingShrink.compareAndSet(false, true)) {
                    handler.postDelayed(this.shrinkTask, DELAY);
                }
                return;
            }
            this.mPendingShrink.set(false);
            if (Looper.myLooper() != null) {
                Log.w("miuix_anim", "ObjectPool.releaseObject handler is null! looper: " + Looper.myLooper());
            }
            shrink();
        }

        public void shrink() {
            Object polled;
            while (this.mPoolSize.get() > MAX_POOL_SIZE && (polled = this.pool.poll()) != null) {
                this.mPoolSize.decrementAndGet();
                this.mCacheRecord.remove(System.identityHashCode(polled));
            }
        }
    }

    public ObjectPool(FolmeEngine folmeEngine) {
        this.mEngine = folmeEngine;
    }

    @SuppressWarnings("unchecked")
    public static <T> T acquire(@Nullable ObjectPool objectPool, Class<T> cls, Object... args) {
        if (objectPool == null) {
            return cls != null ? (T) createObject(cls, args) : null;
        }
        return getObjectCache(objectPool, cls, true).acquireObject(cls, args);
    }

    public static void release(@Nullable ObjectPool objectPool, Object obj) {
        if (obj == null || objectPool == null) {
            return;
        }
        Class<?> cls = obj.getClass();
        if (obj instanceof IPoolObject) {
            ((IPoolObject) obj).clear();
        } else if (obj instanceof Collection) {
            ((Collection<?>) obj).clear();
        } else if (obj instanceof Map) {
            ((Map<?, ?>) obj).clear();
        }
        Cache objectCache = getObjectCache(objectPool, cls, false);
        if (objectCache != null) {
            FolmeEngine folmeEngine = objectPool.mEngine;
            Handler handler = (folmeEngine instanceof AndroidEngine) ? ((AndroidEngine) folmeEngine).getHandler() : null;
            objectCache.releaseObject(handler, obj);
        }
    }

    private static Cache getObjectCache(ObjectPool objectPool, Class<?> cls, boolean create) {
        Cache cache = objectPool.mCacheMap.get(cls);
        if (cache != null || !create) {
            return cache;
        }
        return objectPool.mCacheMap.computeIfAbsent(cls, k -> new Cache());
    }

    private static Object createObject(Class<?> cls, Object... args) {
        try {
            for (Constructor<?> constructor : cls.getDeclaredConstructors()) {
                if (constructor.getParameterTypes().length == args.length) {
                    constructor.setAccessible(true);
                    return constructor.newInstance(args);
                }
            }
            return null;
        } catch (Exception e) {
            Log.w("miuix_anim", "ObjectPool.createObject failed, clz = " + cls, e);
            return null;
        }
    }
}
