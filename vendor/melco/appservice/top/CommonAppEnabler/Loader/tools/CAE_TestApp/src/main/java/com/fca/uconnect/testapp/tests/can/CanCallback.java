/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests.can;

import android.annotation.NonNull;
import android.annotation.Nullable;

import com.fca.uconnect.testapp.FcaCallback;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;

/**
 * This class provides functionality for handling CAN callbacks without manually overriding
 * each method defined within the callback's interface.
 * The default behavior is to print general information about the callback invocation
 * to the logcat.
 * Additionally, this behavior can be customized for a concrete callback.
 */
public class CanCallback extends FcaCallback {

    private final Object mCallback;

    private final Class<?> mCallbackInterfaceClass;

    private final String mManagerName;

    private final String mCallbackName;

    public static interface CallbackHandler {
        Object handle(Object[] args);
    }

    /**
     * Created object will handle each callback invocation by simply printing the following:
     * "managerName:callbackName:callbackMethodName. value = "
     * The value part will be printed only if the invoked method expects arguments.
     * Only the firs argument will be printed despite the actual parameters count.
     */
    public CanCallback(@NonNull Class<?> cbIface) {
        mCallbackInterfaceClass = cbIface;
        mManagerName = resolveManagerName();
        mCallbackName = mCallbackInterfaceClass.getSimpleName();

        mCallback = Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] {mCallbackInterfaceClass},
                (proxy, method, args) -> {
                    return handleDefault(method, args);
                });
    }

    /**
     * Created object will handle each callback invocation either
     * - similar to {@link #CanCallback(Class)};
     * - according to the behaviour defined within the given map of handlers.
     * @param handlers Map of handlers.
     * Key is a method name handling of which shall be customized.
     * Value is a CanCallbackHandler to run instead of the default printing functionality.
     */
    public CanCallback(@NonNull Class<?> cbIface, @NonNull Map<String, CallbackHandler> handlers) {
        mCallbackInterfaceClass = cbIface;
        mManagerName = resolveManagerName();
        mCallbackName = mCallbackInterfaceClass.getSimpleName();

        mCallback = Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] {mCallbackInterfaceClass},
                (proxy, method, args) -> {
                    if (handlers.containsKey(method.getName())) {
                        return handlers.get(method.getName()).handle(args);
                    } else {
                        return handleDefault(method, args);
                    }
                });
    }

    @NonNull
    public Object get() {
        return mCallback;
    }

    private String resolveManagerName() {
        // get name of the interface implemented by manager using manager's callback class
        String managerIfaceName = mCallbackInterfaceClass.getDeclaringClass().getSimpleName();
        // get interface name without leading "I"
        return managerIfaceName.substring(1, managerIfaceName.length());
    }

    @Nullable
    private Object handleDefault(Method method, Object[] args) {
        String output = mManagerName + ":" + mCallbackName + ":" + method.getName();
        if (args != null) {
            output += ". value = " + args[0];
        }
        printCallbackResult(output);
        return null;
    }

}
