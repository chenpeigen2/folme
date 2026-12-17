package org.miui.animation.utils;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.miui.animation.Folme;

public class ObjectPool {

    public interface IPoolObject {
        void clear();
    }

    private static final int MAX_POOL_SIZE = 10;
    private static final long DELAY = 5000;
    private volatile static Handler sMainHandler;

    static {
        createMainHandler(Folme.getLooper());
    }

    public static Handler getMainHandler() {
        return sMainHandler;
    }

    public static void createMainHandler(Looper looper) {
        if (looper == null) {
            return;
        }
        sMainHandler = new Handler(looper);
    }


    private static class Cache {
        final ConcurrentLinkedQueue<Object> pool = new ConcurrentLinkedQueue<>();
        final ConcurrentHashMap<Object, Boolean> mCacheRecord = new ConcurrentHashMap<>();
        final Runnable shrinkTask = new Runnable() {
            @Override
            public void run() {
                shrink();
            }
        };

        <T> T acquireObject(Class<T> clz, Object... args) {
            Object obj = pool.poll();
            if (obj != null) {
                mCacheRecord.remove(System.identityHashCode(obj));
            } else if (clz != null) {
                obj = createObject(clz, args);
            }
            return (T) obj;
        }

        void releaseObject(Object obj) {
            if (mCacheRecord.putIfAbsent(System.identityHashCode(obj), true) != null) {
                return;
            }
            pool.add(obj);
            Handler handler = getMainHandler();
            if (handler != null) {
                handler.removeCallbacks(shrinkTask);
                if (pool.size() > MAX_POOL_SIZE) {
                    handler.postDelayed(shrinkTask, DELAY);
                }
            } else {
                Log.w(CommonUtils.TAG, "ObjectPool.releaseObject handler is null! looper: " + Looper.myLooper());
                shrinkTask.run();
            }
        }

        void shrink() {
            while (pool.size() > MAX_POOL_SIZE) {
                Object obj = pool.poll();
                if (obj == null) {
                    break;
                }
                mCacheRecord.remove(System.identityHashCode(obj));
            }
        }
    }

    private static final ConcurrentHashMap<Class<?>, Cache> sCacheMap
            = new ConcurrentHashMap<>();

    private ObjectPool() {}

    public static <T> T acquire(final Class<T> clz, Object... args) {
        Cache cache = getObjectCache(clz, true);
        return cache.acquireObject(clz, args);
    }

    public static void release(Object obj) {
        if (obj == null) {
            return;
        }
        Class<?> clz = obj.getClass();
        if (obj instanceof IPoolObject) {
            ((IPoolObject) obj).clear();
        } else if (obj instanceof Collection) {
            ((Collection) obj).clear();
        } else if (obj instanceof Map) {
            ((Map) obj).clear();
        }
        Cache cache = getObjectCache(clz, false);
        if (cache != null) {
            cache.releaseObject(obj);
        }
    }

    private static Cache getObjectCache(Class<?> clz, boolean create) {
        Cache cache = sCacheMap.get(clz);
        if (cache == null && create) {
            cache = new Cache();
            Cache prev = sCacheMap.putIfAbsent(clz, cache);
            cache = prev != null ? prev : cache;
        }
        return cache;
    }

    private static Object createObject(Class<?> clz, Object... args) {
        try {
            Constructor<?>[] ctrs = clz.getDeclaredConstructors();
            for (Constructor<?> ctr : ctrs) {
                if (ctr.getParameterTypes().length != args.length) {
                    continue;
                }
                ctr.setAccessible(true);
                return ctr.newInstance(args);
            }
        } catch (Exception e) {
            Log.w(CommonUtils.TAG, "ObjectPool.createObject failed, clz = " + clz, e);
        }
        return null;
    }
}