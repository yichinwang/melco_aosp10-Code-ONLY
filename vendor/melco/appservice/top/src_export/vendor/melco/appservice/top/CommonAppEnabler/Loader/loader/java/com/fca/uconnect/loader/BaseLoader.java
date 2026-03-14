/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Oleksandr Nikitin on 26-JUL-2019
 * <p>
 * BaseLoader is a super class which implements common procedures
 * of binding to services and creating instances of the managers.
 */
public abstract class BaseLoader implements ILoader {
    protected final String[] mManagersName;
    private final ServiceConnection mServiceConnection = createServiceConnection();
    private final Map<String, ILoaderCallback> mManagerMappings = new HashMap<>();
    private final String mPkgService;
    private final String mClsService;
    protected Object mAidlInterface;

    /**
     * Constructor
     *
     * @param managerName Some sub classes
     *                    have several managers and one service,
     *                    thus here is an array of Strings values.
     * @param pkgName     String package name of a service
     * @param clsName     String full name of a service
     */
    BaseLoader(String[] managerName, String pkgName, String clsName) {
        mManagersName = managerName;
        mPkgService = pkgName;
        mClsService = clsName;
    }

    /**
     * Provides an interface of requesting manager.
     *
     * @param managerName String name of a requested manager
     * @param callback    ILoaderCallback is used for providing
     *                    the instance of the manager or failure call
     * @param context     Context is needed for binding to a service
     * @return Boolean intermediate result of checking and binding
     */
    @Override
    public boolean getManager(String managerName, ILoaderCallback callback, Context context) {
        if (mAidlInterface == null) {
            synchronized (mManagerMappings) {
                if (!mManagerMappings.containsKey(managerName)) {
                    mManagerMappings.put(managerName, callback);
                    MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_ADD_NODE, managerName);
                }
                    return bindService(context);
            }
        } else {
            callback.onManagerReady(managerName, createManager(managerName));
            return true;
        }
    }

    /**
     * The creation process for each manager should
     * be implemented in sub class.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    abstract Object createManager(String managerName);

    /**
     * ServiceConnection should be implemented
     * with corresponding aidl interface.
     *
     * @return ServiceConnection to corresponding service.
     */
    abstract ServiceConnection createServiceConnection();

    /**
     * Binding with a service.
     *
     * @param context Context is needed for binding
     * @return Boolean absence of an exception
     */
    private boolean bindService(Context context) {
        Intent i = new Intent();
        i.setComponent(new ComponentName(mPkgService, mClsService));
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_BIND_SERVICE, mClsService);
        try {
            context.bindService(i, mServiceConnection, context.BIND_AUTO_CREATE);
        } catch (SecurityException e) {
            sendDisconnectedCallBack();
            MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_BIND_SECURITY_EXCEPTION);
            return false;
        }
        return true;
    }

    /**
     * Checking the name of a manager in the collection.
     *
     * @param managerName String name of a manager
     * @return Boolean presence in the collection
     */
    public final boolean checkName(String managerName) {
        for (String name : mManagersName) {
            if (name.equals(managerName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get the version of a manager.
     *
     * @return return version in MajorVer.MinorVer format
     */
    @Override
    public String getManagerVersion() {
        return version;
    }

    /**
     * Sending manager instances to all subscribers.
     *
     */
    protected void sendConnectedCallBack() {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_TIMER_CANCEL);
        for (Map.Entry<String, ILoaderCallback> entry : mManagerMappings.entrySet()) {
            entry.getValue().onManagerReady(entry.getKey(), createManager(entry.getKey()));
            MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_CALL_CONNECTED_CALLBACK,
                    entry.getKey());
        }

    }

    /**
     * Call onManagerFailure in all callbacks.
     */
    protected void sendDisconnectedCallBack() {
        mAidlInterface = null;
        for (Map.Entry<String, ILoaderCallback> entry : mManagerMappings.entrySet()) {
            entry.getValue().onManagerFailure(entry.getKey());
            MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_CALL_DISCONNECTED_CALLBACK,
                    entry.getKey());
        }
    }

}
