/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.fca.ahu.lib.fcasecurekeylib.SecureKeyManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcasecurekeyserviceinterface.IFcaSecureKeyService;

/**
 * Created by Dmytro Levytskyi on 25-NOV-2019
 * <p>
 * The class implements procedures of binding
 * to SecureKeyService and creating an instance of
 * SecureKeyManager.
 */
public final class SecureKeyManagerLoader extends BaseLoader {

    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    SecureKeyManagerLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_SECUREKEYMANAGER_LOADER_CREATED);
    }

    /**
     * The creation process of SecureKeyManager instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_SECUREKEYMANAGER_CREATED);
        return new SecureKeyManager((IFcaSecureKeyService) mAidlInterface);
    }

    /**
     * Implementation with IFcaCarServiceInterface aidl interface.
     *
     * @return ServiceConnection to FcaSecureKeyService.
     */
    @Override
    ServiceConnection createServiceConnection() {
        ServiceConnection fcaSecureKeyConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mAidlInterface = IFcaSecureKeyService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    MLog.i(ManagerLoaderLog.FUNC_ID,
                            ManagerLoaderLog.LOG_ID_SECUREKEYMANAGER_CONNECTION_CONNECTED);
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_SECUREKEYMANAGER_CONNECTION_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };
        return fcaSecureKeyConnection;
    }
}
