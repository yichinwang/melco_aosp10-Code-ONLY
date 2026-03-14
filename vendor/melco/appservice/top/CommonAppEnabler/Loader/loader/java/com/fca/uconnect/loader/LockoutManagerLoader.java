/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.Context;
import android.os.IBinder;

import com.fca.ahu.lib.lockoutlib.LockoutManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutService;

/**
 * <p>
 * The class implements procedures of binding
 * to FcaLockoutService and creating an instance of
 * LockoutManager.
 */
public final class LockoutManagerLoader extends BaseLoader {
    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    LockoutManagerLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_LOCKOUTMANAGER_LOADER_CREATED);
    }

    /**
     * The creation process of LockoutManager instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_LOCKOUTMANAGER_CREATED);
        return new LockoutManager((IFcaLockoutService)mAidlInterface);
    }

    /**
     * Implementation with IFcaLockoutService aidl interface.
     *
     * @return ServiceConnection to FcaLockoutService.
     */
    @Override
    ServiceConnection createServiceConnection() {
        ServiceConnection lockoutManagerConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_LOCKOUTMANAGER_CONNECTION_CONNECTED);
                mAidlInterface = IFcaLockoutService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_LOCKOUTMANAGER_CONNECTION_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };
        return lockoutManagerConnection;
    }
}
