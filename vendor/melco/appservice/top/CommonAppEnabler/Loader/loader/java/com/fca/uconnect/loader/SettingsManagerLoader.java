/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.Context;
import android.os.IBinder;

import com.fca.ahu.lib.settingslib.SettingsManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface.IFcaSettingsService;

/**
 * <p>
 * The class implements procedures of binding
 * to FcaSettingsService and creating an instance of
 * SettingsManager.
 */
public final class SettingsManagerLoader extends BaseLoader {
    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    SettingsManagerLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_SETTINGS_MANAGER_LOADER_CREATED);
    }

    /**
     * The creation process of SettingsManager instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_SETTINGS_MANAGER_CREATED);
        return new SettingsManager((IFcaSettingsService)mAidlInterface);
    }

    /**
     * Implementation with IFcaSettingsService aidl interface.
     *
     * @return ServiceConnection to FcaSettingsService.
     */
    @Override
    ServiceConnection createServiceConnection() {
        ServiceConnection settingsManagerConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_SETTINGS_MANAGER_CONNECTED);
                mAidlInterface = IFcaSettingsService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_SETTINGS_MANAGER_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };
        return settingsManagerConnection;
    }
}
