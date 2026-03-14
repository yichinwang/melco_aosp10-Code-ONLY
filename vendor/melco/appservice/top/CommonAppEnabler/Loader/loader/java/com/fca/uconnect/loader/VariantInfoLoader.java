/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.fca.ahu.lib.variantinfolib.VariantInfo;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaVariantInfoService;

/**
 * Created by by Andriy Khulap on 27-SEP-2019
 * <p>
 * The class implements procedures of binding
 * to FcaVariantInfoService and creating an instance of
 * the VariantInfo manager.
 */
public final class VariantInfoLoader extends BaseLoader {

    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    VariantInfoLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_VARIANTINFO_LOADER_CREATED);
    }

    /**
     * The creation process of FcaSecureTimeManager instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_VARIANTINFO_CREATED);
        return new VariantInfo((IFcaVariantInfoService)mAidlInterface);
    }

    /**
     * Implementation with IFcaSecureTimeService aidl interface.
     *
     * @return ServiceConnection to FcaSecureTimeService.
     */
    @Override
    ServiceConnection createServiceConnection() {

        ServiceConnection serviceConnection = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mAidlInterface = IFcaVariantInfoService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    MLog.i(ManagerLoaderLog.FUNC_ID,
                            ManagerLoaderLog.LOG_ID_VARIANTINFO_CONNECTION_CONNECTED);
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_VARIANTINFO_CONNECTION_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };

        return serviceConnection;
    }
}
