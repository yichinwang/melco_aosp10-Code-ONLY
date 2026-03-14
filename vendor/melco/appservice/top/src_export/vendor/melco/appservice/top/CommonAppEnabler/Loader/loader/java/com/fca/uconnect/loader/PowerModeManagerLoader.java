/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.fca.ahu.lib.powermodemanagerlib.PowerModeManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFcaPowerModeService;

/**
 * <p>
 * The class implements procedures of binding
 * to FcaPowerModeService and creating an instance of
 * PowerModeManager.
 */

public final class PowerModeManagerLoader extends BaseLoader {

    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService  String package name of a service
     * @param clsService  String full name of a service
     */

    PowerModeManagerLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_POWERMODEMANAGER_LOADER_CREATED);
    }

    /**
    * The creation process of PowerModeManager instance.
    *
    * @param managerName String name of the manager
    * @return Object which will be casted to the manager
    */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_POWERMODEMANAGER_CREATED);
        return new PowerModeManager((IFcaPowerModeService)mAidlInterface);
    }

    /**
    * Implementation with IFcaProfileService aidl interface.
    *
    * @return ServiceConnection to FcaProfileService.
    */
    @Override
    ServiceConnection createServiceConnection() {

        ServiceConnection serviceConnection = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mAidlInterface = IFcaPowerModeService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    MLog.i(ManagerLoaderLog.FUNC_ID,
                            ManagerLoaderLog.LOG_ID_POWERMODEMANAGERCONNECTION_CONNECTED);
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_POWERMODEMANAGERCONNECTION_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };

        return serviceConnection;
    }
}
