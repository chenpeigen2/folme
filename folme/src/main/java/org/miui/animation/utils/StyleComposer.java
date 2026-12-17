/**
 * Copyright (C) 2019, Xiaomi Inc. All rights reserved.
 */

package org.miui.animation.utils;

import android.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * @hide
 */
public class StyleComposer {

    public interface IInterceptor<T> {
        boolean shouldIntercept(Method method, Object[] args);
        Object onMethod(Method method, Object[] args, T... styles);
    }

    private static final String TAG = "StyleComposer";

    public static <T> T compose(final Class<T> interfaceClz, T... styles) {
        return compose(interfaceClz, null, styles);
    }

    public static <T> T compose(final Class<T> interfaceClz, final IInterceptor interceptor, final T... styles) {

        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                Object retValue = null;
                if (interceptor != null && interceptor.shouldIntercept(method, args)) {
                    retValue = interceptor.onMethod(method, args, styles);
                } else {
                    for (T style : styles) {
                        try {
                            retValue = method.invoke(style, args);
                        } catch (Exception e) {
                            Log.w(TAG, "failed to invoke " + method + " for " + style, e.getCause());
                        }
                    }
                }
                if (retValue != null && retValue == styles[styles.length - 1]) {
                    return interfaceClz.cast(proxy); // method returns current animObj
                }
                return retValue;
            }
        };
        Object proxy = Proxy.newProxyInstance(interfaceClz.getClassLoader(), new Class[] { interfaceClz }, handler);
        if (interfaceClz.isInstance(proxy)) {
            return interfaceClz.cast(proxy);
        }
        return null;
    }
}
