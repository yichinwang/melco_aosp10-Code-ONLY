package com.mitsubishielectric.ahu.app.ismtest;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class IsmReceiver extends BroadcastReceiver {
    private static final String TAG = "ISM. IsmTester";
    private IInfotainmentStateManagerService mIsmService;
    private String mMethod;
    private String mBoolParam;
    private int mIntParam;
    private int mEnumIndex;
    private SubscriptionHandler mSubscriptionHandler;

    public void setIsmService(IInfotainmentStateManagerService ismService) {
        mIsmService = ismService;
    }

    public void setSubscriptionHandler(SubscriptionHandler subscriptionHandler) {
        mSubscriptionHandler = subscriptionHandler;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.i(TAG, "Received intent");
        mMethod = intent.getStringExtra("method");
        mBoolParam = intent.getStringExtra("boolean_param");
        mIntParam = intent.getIntExtra("int_param", 0);
        mEnumIndex = intent.getIntExtra("param", -1);

        Log.i(TAG, "method is: " + mMethod);
        if (mEnumIndex != -1) {
            Log.i(TAG, "param is: " + mEnumIndex);
        }
        if (mBoolParam != null) {
            Log.i(TAG, "boolean param is: " + mBoolParam);
        }
        Log.i(TAG, "int param is: " + mIntParam);

        if (mMethod.equals("subscribeAll")) {
            mSubscriptionHandler.subscribeAll();
        } else if (mMethod.equals("unsubscribeAll")) {
            mSubscriptionHandler.unsubscribeAll();
        } else {
            processReceivedMethod();
        }
    }

    private void processReceivedMethod() {
        try {
            final Method m = findRequestedMethod();

            if (m == null) {
                Log.w(TAG, "No such method: '" + mMethod + "'");
                return;
            }

            Object result = executeRequestedMethod(m);

            if (!(m.getReturnType().getName().equals("void"))) {
                Log.d(TAG, mMethod + " returned '" + result + "'");
            }
        } catch (Exception e) {
            Log.e(TAG, "Caught an exception in receiver: " + e.toString());
            e.printStackTrace();
        }
    }

    private Method findRequestedMethod() {
        final Method[] methods = mIsmService.getClass().getDeclaredMethods();

        for (Method method : methods) {
            if (method.getName().equals(mMethod)) {
                return method;
            }
        }
        return null;
    }

    private Object executeRequestedMethod(Method method) {
        final Class<?>[] types = method.getParameterTypes();
        Object result = null;
        switch (types.length) {
            case 1:
                result = callMethodWithOneParam(types);
                break;
            case 0:
                result = callMethodWithoutParams();
                break;
            default:
                Log.i(TAG, "Handling methods with two or more arguments currently not supported!");
        }
        return result;
    }

    private Object callMethodWithoutParams() {
        try {
            final Method ismServiceMethod = mIsmService.getClass().getDeclaredMethod(mMethod);
            return ismServiceMethod.invoke(mIsmService);
        } catch (NoSuchMethodException
                | InvocationTargetException
                | IllegalAccessException
                | NullPointerException e) {
            Log.w(TAG, e.toString());
            e.printStackTrace();
            return null;
        }
    }

    private Object callMethodWithOneParam(Class<?>[] types) {
        try {
            if (types[0].getSimpleName().equals("boolean")) {
                Method ismServiceMethod =
                        mIsmService.getClass().getDeclaredMethod(mMethod, boolean.class);
                final boolean value = Boolean.valueOf(mBoolParam);
                Log.d(TAG, "Bool param from string is: " + value);
                return ismServiceMethod.invoke(mIsmService, value);
            } else if (types[0].getSimpleName().equals("int")) {
                Method ismServiceMethod =
                        mIsmService.getClass().getDeclaredMethod(mMethod, int.class);
                return ismServiceMethod.invoke(mIsmService, mIntParam);
            } else {
                final Method ismServiceMethod =
                        mIsmService.getClass().getDeclaredMethod(mMethod, types);
                final Object[] objects = types[0].getEnumConstants();
                return ismServiceMethod.invoke(mIsmService, objects[mEnumIndex]);
            }
        } catch (Exception e) {
            Log.w(TAG, e.toString());
            e.printStackTrace();
            return null;
        }
    }
}
