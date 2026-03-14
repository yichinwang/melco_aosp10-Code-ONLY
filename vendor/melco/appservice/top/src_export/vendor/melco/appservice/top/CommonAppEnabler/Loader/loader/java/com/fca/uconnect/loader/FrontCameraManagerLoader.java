/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.fca.ahu.lib.fcafrontcameralib.FrontCameraManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface.IFcaFrontCameraService;

/**
 * Created by by Kyrylo Kravtsov on 03-Jan-2021
 * <p>
 * The class implements procedures of binding
 * to FcaFrontCameraService and creating an instance of
 * FrontCameraManager.
 */
public final class FrontCameraManagerLoader extends BaseLoader {

    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    FrontCameraManagerLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_FRONTCAMERAMANAGER_LOADER_CREATED);
    }

    /**
     * The creation process of FrontCameraManager instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_FRONTCAMERAMANAGER_CREATED);
        return new FrontCameraManager((IFcaFrontCameraService)mAidlInterface);
    }

    /**
     * Implementation with IFcaFrontCameraService aidl interface.
     *
     * @return ServiceConnection to FcaFrontCameraService.
     */
    @Override
    ServiceConnection createServiceConnection() {

        ServiceConnection serviceConnection = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mAidlInterface = IFcaFrontCameraService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    MLog.i(ManagerLoaderLog.FUNC_ID,
                            ManagerLoaderLog.LOG_ID_FRONTCAMERAMANAGER_CONNECTION_CONNECTED);
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_FRONTCAMERAMANAGER_CONNECTION_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };

        return serviceConnection;
    }
}
