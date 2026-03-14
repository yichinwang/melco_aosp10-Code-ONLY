/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.fca.ahu.lib.fcahardkeylib.HardKeyManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFcaHardKeyService;

/**
 * Created by by Dmytro Shevchenko on 30-AUG-2019
 * <p>
 * The class implements procedures of binding
 * to FcaHardKeyService and creating an instance of
 * HardKeyManager.
 */
public final class HardKeyManagerLoader extends BaseLoader {

    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    HardKeyManagerLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_HARDKEY_LOADER_CREATED);
    }

    /**
     * The creation process of HardKeyManager instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_HARDKEY_CREATED);
        return new HardKeyManager((IFcaHardKeyService)mAidlInterface);
    }

    /**
     * Implementation with IFcaHardKeyService aidl interface.
     *
     * @return ServiceConnection to FcaHardKeyService.
     */
    @Override
    ServiceConnection createServiceConnection() {

        ServiceConnection serviceConnection = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mAidlInterface = IFcaHardKeyService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    MLog.i(ManagerLoaderLog.FUNC_ID,
                            ManagerLoaderLog.LOG_ID_HARDKEYCONNECTION_CONNECTED);
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_HARDKEYCONNECTION_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };

        return serviceConnection;
    }
}
