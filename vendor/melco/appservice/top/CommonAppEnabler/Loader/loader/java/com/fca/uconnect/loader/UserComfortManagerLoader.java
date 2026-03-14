/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.loader;

import com.fca.ahu.lib.usercomfortmanagerlib.UserComfortManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;

import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFcaUserComfortService;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.Context;
import android.os.IBinder;

/**
 * The class implements procedures of binding
 * to FcaUserComfortService and creating an instance of
 * UserComfortManager.
 */
public class UserComfortManagerLoader extends BaseLoader {
    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService  String package name of a service
     * @param clsService  String full name of a service
     */
    UserComfortManagerLoader(String managerName, String pkgService,
            String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID,
                ManagerLoaderLog.LOG_ID_USER_COMFORT_MANAGER_LOADER_CREATED);
    }

    /**
     * The creation process of UserComfortManager instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID,
                ManagerLoaderLog.LOG_ID_USER_COMFORT_MANAGER_CREATED);
        return new UserComfortManager((IFcaUserComfortService)mAidlInterface);
    }

    /**
     * Implementation with IFcaUserComfortService aidl interface.
     *
     * @return ServiceConnection to FcaUserComfortService.
     */
    @Override
    ServiceConnection createServiceConnection() {
        ServiceConnection userComfortManagerConnection =
                new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name,
                    IBinder service) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_USER_COMFORT_MANAGER_CONNECTED);
                mAidlInterface =
                        IFcaUserComfortService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_USER_COMFORT_MANAGER_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };
        return userComfortManagerConnection;
    }
}
