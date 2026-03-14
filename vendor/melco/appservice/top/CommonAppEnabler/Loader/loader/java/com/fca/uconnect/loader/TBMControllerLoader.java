/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.fca.ahu.lib.tbmcontrollerlib.TBMController;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;

/**
 * Created by Oleksandr Nikitin on 2-AUG-2019
 * <p>
 * The class implements procedures of binding
 * to FcaTBMControlService and creating an instance of
 * TBMController.
 */
public final class TBMControllerLoader extends BaseLoader {

    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    TBMControllerLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_TBMCONTROLLER_LOADER_CREATED);
    }

    /**
     * The creation process of TBMController instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_TBMCONTROLLER_CREATED);
        return new TBMController((IFcaTbmControlService) mAidlInterface);
    }

    /**
     * Implementation with IFcaCarServiceInterface aidl interface.
     *
     * @return ServiceConnection to FcaTbmControlService.
     */
    @Override
    ServiceConnection createServiceConnection() {
        ServiceConnection fcaTbmControlConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mAidlInterface = IFcaTbmControlService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    MLog.i(ManagerLoaderLog.FUNC_ID,
                            ManagerLoaderLog.LOG_ID_FCATBMCONTROLCONNECTION_CONNECTED);
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_FCATBMCONTROLCONNECTION_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };
        return fcaTbmControlConnection;
    }
}