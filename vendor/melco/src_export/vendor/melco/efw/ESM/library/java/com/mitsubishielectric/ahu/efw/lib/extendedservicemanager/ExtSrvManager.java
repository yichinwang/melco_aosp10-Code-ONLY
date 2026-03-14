/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extendedservicemanager;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * IBinder Wrapper class of ExtSrvManagerService. Extended Service Manager is used by apps and
 * services via this class.
 */
public final class ExtSrvManager {
    private static IBinder sBinder = null;
    private static ExtSrvManager sInstance = null;
    private IExtSrvMngService mInterface = null;

    /**
     * Private constructor. Instance of this class can be obtained using only singleton pattern.
     *
     * @param iBinder IBinder instance of the ExtSrvMngService
     */
    private ExtSrvManager(IBinder iBinder) {
        setInterface(iBinder);
        ExtSrvManagerLog.initializeLogFormat();
    }

    /**
     * Creates interface instance
     *
     * @param iBinder IBinder instance of the ExtSrvMngService
     */
    private void setInterface(IBinder iBinder) {
        mInterface = IExtSrvMngService.Stub.asInterface(iBinder);
    }

    /**
     * Static method. Saves IBinder instance for later use.
     *
     * @param iBinder IBinder instance of the ExtSrvMngService
     */
    public static void setBinder(IBinder iBinder) {
        sBinder = iBinder;

        // Special case: sInstance is already created, but the service restarts
        // with the new IBinder and so interface must be updated too.
        // Better put this code here instead of calling it every getInstance().
        synchronized (ExtSrvManager.class) {
            if (sInstance != null) {
                sInstance.setInterface(iBinder);
            }
        }
    }

    /**
     * Static method. Returns manager instance using singleton pattern.
     *
     * @return ExtSrvManager instance
     */
    public static ExtSrvManager getInstance() {
        synchronized (ExtSrvManager.class) {
            if (sInstance == null) {
                if (sBinder == null) {
                    throw new IllegalStateException("Null Binder. Call setBinder() first.");
                }
                sInstance = new ExtSrvManager(sBinder);
            }
        }
        return sInstance;
    }

    /**
     * Registers a service.
     *
     * @param name service name to register
     * @param iBinder IBinder instance to register
     * @throws IllegalArgumentException if the name is null
     */
    public void addService(String name, IBinder iBinder) {
        if (name == null) {
            MLog.e(ExtSrvManagerLog.FUNC_ID, ExtSrvManagerLog.LOG_ID_ADD_SERVICE_NULL_NAME);
            throw new IllegalArgumentException("name can't be null");
        } else if (!name.startsWith(Const.FW_SERVICE_PREFIX)) {
            MLog.e(ExtSrvManagerLog.FUNC_ID, ExtSrvManagerLog.LOG_ID_ADD_SERVICE_REJECTED, name);
            throw new IllegalArgumentException("name should start with " + Const.FW_SERVICE_PREFIX);
        }
        try {
            MLog.i(ExtSrvManagerLog.FUNC_ID, ExtSrvManagerLog.LOG_ID_ADD_SERVICE_OK, name);
            mInterface.addService(name, iBinder);
        } catch (RemoteException e) {
            MLog.e(ExtSrvManagerLog.FUNC_ID, ExtSrvManagerLog.LOG_ID_ADD_SERVICE_REMOTE_EXCEPTION);
        }
    }

    /**
     * Returns IBinder instance of the already registered Melco service.
     *
     * @param name service name to find
     * @return IBinder instance for the specified service
     * @throws IllegalArgumentException if the name is null
     */
    public IBinder getService(String name) {
        if (name == null) {
            MLog.e(ExtSrvManagerLog.FUNC_ID, ExtSrvManagerLog.LOG_ID_GET_SERVICE_NULL_NAME);
            throw new IllegalArgumentException("name can't be null");
        }
        try {
            MLog.i(ExtSrvManagerLog.FUNC_ID, ExtSrvManagerLog.LOG_ID_GET_SERVICE_OK, name);
            return mInterface.getService(name);
        } catch (RemoteException e) {
            MLog.e(ExtSrvManagerLog.FUNC_ID, ExtSrvManagerLog.LOG_ID_GET_SERVICE_REMOTE_EXCEPTION);
        }

        return null;
    }
}
