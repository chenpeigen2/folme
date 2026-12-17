package org.miui.animation.utils;

import android.animation.ArgbEvaluator;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.RectF;
import android.text.TextUtils;
import java.util.concurrent.ConcurrentHashMap;
import android.util.Log;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;
import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import org.miui.animation.IAnimTarget;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.property.ViewProperty;

/* loaded from: classes2.dex */
public class CommonUtils {
    private static final Class<?>[] BUILT_IN;
    public static final String D_TAG = "folme_design";
    public static final String TAG = "miuix_anim";
    public static final int UNIT_MILLIS_SECOND = 1000000000;
    public static final int UNIT_SECOND = 1000;
    public static final ArgbEvaluator sArgbEvaluator = new ArgbEvaluator();
    private static Method sGetPropMethod;
    private static final ConcurrentHashMap<String, Long> sTimeStatArray = new ConcurrentHashMap<>();
    private static float sTouchSlop;

    public static boolean hasFlags(long flags, long mask) {
        return (flags & mask) != 0;
    }

    static {
        try {
            sGetPropMethod = Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class);
        } catch (Exception unused) {
        }
        BUILT_IN = new Class[]{String.class, Integer.TYPE, Integer.class, Long.TYPE, Long.class, Short.TYPE, Short.class, Float.TYPE, Float.class, Double.TYPE, Double.class};
    }

    private CommonUtils() {
    }

    public static class OnPreDrawTask implements ViewTreeObserver.OnPreDrawListener {
        Runnable mTask;
        WeakReference<View> mView;

        public OnPreDrawTask(Runnable runnable) {
            this.mTask = runnable;
        }

        public void start(View view) {
            ViewTreeObserver viewTreeObserver = view.getViewTreeObserver();
            this.mView = new WeakReference<>(view);
            viewTreeObserver.addOnPreDrawListener(this);
        }

        @Override // android.view.ViewTreeObserver.OnPreDrawListener
        public boolean onPreDraw() {
            View view = this.mView.get();
            if (view != null) {
                Runnable runnable = this.mTask;
                if (runnable != null) {
                    runnable.run();
                }
                view.getViewTreeObserver().removeOnPreDrawListener(this);
            }
            this.mTask = null;
            return true;
        }
    }

    public static void runOnPreDraw(View view, Runnable runnable) {
        if (view == null) {
            return;
        }
        new OnPreDrawTask(runnable).start(view);
    }

    public static int[] toIntArray(float[] floatArray) {
        int[] iArr = new int[floatArray.length];
        for (int i = 0; i < floatArray.length; i++) {
            iArr[i] = (int) floatArray[i];
        }
        return iArr;
    }

    public static StringBuilder setToString(Set set) {
        StringBuilder sb = new StringBuilder();
        if (set == null) {
            sb.append("null");
            return sb;
        }
        sb.append('{');
        Object[] array = set.toArray();
        for (int i = 0; i < set.size(); i++) {
            sb.append('\n');
            sb.append(i);
            sb.append('.');
            sb.append(array[i]);
        }
        sb.append('\n');
        sb.append('}');
        return sb;
    }

    public static String mapsToString(Map[] mapArr) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < mapArr.length; i++) {
            sb.append('\n');
            sb.append(i);
            sb.append('.');
            sb.append((CharSequence) mapToString(mapArr[i], "    "));
        }
        sb.append('\n');
        sb.append(']');
        return sb.toString();
    }

    public static <K, V> StringBuilder mapToString(Map<K, V> map, String prefix) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        if (map != null && map.size() > 0) {
            for (Map.Entry<K, V> entry : map.entrySet()) {
                sb.append('\n');
                sb.append(prefix);
                sb.append(entry.getKey());
                sb.append('=');
                sb.append(entry.getValue());
            }
            sb.append('\n');
        }
        sb.append('\t');
        sb.append('}');
        return sb;
    }

    @SafeVarargs
    public static <T> T[] mergeArray(T[] tArr, T... tArr2) throws NegativeArraySizeException {
        if (tArr == null) {
            return tArr2;
        }
        if (tArr2 == null) {
            return tArr;
        }
        Object objNewInstance = Array.newInstance(tArr.getClass().getComponentType(), tArr.length + tArr2.length);
        System.arraycopy(tArr, 0, objNewInstance, 0, tArr.length);
        System.arraycopy(tArr2, 0, objNewInstance, tArr.length, tArr2.length);
        return (T[]) ((Object[]) objNewInstance);
    }

    public static int toIntValue(Object tag) {
        if (tag instanceof Integer) {
            return ((Integer) tag).intValue();
        }
        if (tag instanceof Float) {
            return ((Float) tag).intValue();
        }
        throw new IllegalArgumentException("toFloat failed, value is " + tag);
    }

    public static float toFloatValue(Object tag) {
        if (tag instanceof Integer) {
            return ((Integer) tag).floatValue();
        }
        if (tag instanceof Float) {
            return ((Float) tag).floatValue();
        }
        throw new IllegalArgumentException("toFloat failed, value is " + tag);
    }

    public static <T> boolean isArrayEmpty(T[] tArr) {
        return tArr == null || tArr.length == 0;
    }

    public static <T> boolean inArray(T[] tArr, T t) {
        if (t != null && tArr != null && tArr.length > 0) {
            for (T t2 : tArr) {
                if (t2.equals(t)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static float getTouchSlop(View target) {
        if (sTouchSlop == 0.0f && target != null) {
            sTouchSlop = ViewConfiguration.get(target.getContext()).getScaledTouchSlop();
        }
        return sTouchSlop;
    }

    public static double getDistance(float x1, float y1, float x2, float y2) {
        return Math.sqrt(Math.pow(x2 - x1, 2.0d) + Math.pow(y2 - y1, 2.0d));
    }

    public static void getRect(IAnimTarget iAnimTarget, RectF rectF) {
        rectF.left = iAnimTarget.getValue(ViewProperty.X);
        rectF.top = iAnimTarget.getValue(ViewProperty.Y);
        rectF.right = rectF.left + iAnimTarget.getValue(ViewProperty.WIDTH);
        rectF.bottom = rectF.top + iAnimTarget.getValue(ViewProperty.HEIGHT);
    }

    public static float getSize(IAnimTarget iAnimTarget, FloatProperty floatProperty) {
        if (floatProperty == ViewProperty.X) {
            floatProperty = ViewProperty.WIDTH;
        } else if (floatProperty == ViewProperty.Y) {
            floatProperty = ViewProperty.HEIGHT;
        } else if (floatProperty != ViewProperty.WIDTH && floatProperty != ViewProperty.HEIGHT) {
            floatProperty = null;
        }
        if (floatProperty == null) {
            return 0.0f;
        }
        return iAnimTarget.getValue(floatProperty);
    }

    public static boolean isBuiltInClass(Class<?> clz) {
        return inArray(BUILT_IN, clz);
    }

    public static <T> void addTo(Collection<T> collection, Collection<T> collection2) {
        for (T t : collection) {
            if (!collection2.contains(t)) {
                collection2.add(t);
            }
        }
    }

    public static String readProp(String prop) {
        Method method = sGetPropMethod;
        if (method == null) {
            return "";
        }
        try {
            return (String) method.invoke(null, prop, "");
        } catch (Exception e) {
            Log.i("miuix_anim", "readProp failed", e);
            return "";
        }
    }

    private static void closeQuietly(Closeable closeable) throws IOException {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception e) {
                Log.w("miuix_anim", "close " + closeable + " failed", e);
            }
        }
    }

    public static <T> T getLocal(ObjectPool objectPool, ThreadLocal<T> threadLocal, Class cls) {
        T t = threadLocal.get();
        if (t != null || cls == null) {
            return t;
        }
        T t2 = (T) ObjectPool.acquire(objectPool, cls, new Object[0]);
        threadLocal.set(t2);
        return t2;
    }

    public static Bitmap compressImage(@NonNull Bitmap bitmap, @IntRange int value, @IntRange int value2) throws IOException {
        StringBuilder sb;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Bitmap bitmapDecodeStream = null;
        try {
            try {
                bitmap.compress(Bitmap.CompressFormat.JPEG, value, byteArrayOutputStream);
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = value2;
                bitmapDecodeStream = BitmapFactory.decodeStream(parseToInputStream(byteArrayOutputStream), null, options);
            } catch (Throwable th) {
                try {
                    byteArrayOutputStream.close();
                } catch (IOException e) {
                    Log.i("miuix_anim", "IO close fail, " + e);
                }
                throw th;
            }
        } catch (Exception e2) {
            Log.w("miuix_anim", "TintDrawable.compressImage failed, " + e2);
            try {
                byteArrayOutputStream.close();
            } catch (IOException e3) {
                Log.i("miuix_anim", "IO close fail, " + e3);
                return bitmapDecodeStream;
            }
        }
        try {
            byteArrayOutputStream.close();
        } catch (IOException e4) {
            Log.i("miuix_anim", "IO close fail, " + e4);
            return bitmapDecodeStream;
        }
        return bitmapDecodeStream;
    }

    public static ByteArrayInputStream parseToInputStream(ByteArrayOutputStream byteArrayOutputStream) throws Exception {
        return new ByteArrayInputStream(byteArrayOutputStream.toByteArray());
    }

    public static void timeStatBegin(String... tags) {
        if (tags == null || tags.length == 0) {
            return;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        for (String str : tags) {
            if (TextUtils.isEmpty(str)) {
                sTimeStatArray.put(str, Long.valueOf(jCurrentTimeMillis));
            }
        }
    }

    public static long timeStatEnd(String tag) {
        long now = System.currentTimeMillis();
        Long start = sTimeStatArray.remove(tag);
        long cost = start != null ? now - start : 0L;
        if (LogUtils.isLogMainEnabled()) {
            LogUtils.debug("打印当前用时： TAG=" + tag + " 用时为 " + cost, new Object[0]);
        }
        return cost;
    }

    public static void timeStatClear() {
        sTimeStatArray.clear();
    }
}
