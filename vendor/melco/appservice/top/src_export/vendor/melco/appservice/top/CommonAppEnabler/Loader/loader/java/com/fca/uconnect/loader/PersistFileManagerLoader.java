/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.Context;
import android.os.IBinder;

import com.fca.ahu.lib.persistfilelib.PersistFileManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcapersistfileserviceinterface.IFcaPersistFileService;

/**
 * <p>
 * The class implements procedures of binding
 * to FcaPersistFileService and creating an instance of
 * PersistFileManager.
 */
public final class PersistFileManagerLoader extends BaseLoader {

    private Context mContext;

    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    PersistFileManagerLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_PERSISTFILEMANAGER_LOADER_CREATED);
    }

    /**
     * The creation process of PersistFileManager instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_PERSISTFILEMANAGER_CREATED);
        return new PersistFileManager((IFcaPersistFileService)mAidlInterface, mContext);
    }

    /**
     * Implementation with IFcaPersistFileService aidl interface.
     *
     * @return ServiceConnection to FcaPersistFileService.
     */
    @Override
    ServiceConnection createServiceConnection() {
        ServiceConnection persistFileManagerConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mAidlInterface = IFcaPersistFileService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    MLog.i(ManagerLoaderLog.FUNC_ID,
                            ManagerLoaderLog.LOG_ID_PERSISTFILEMANAGER_CONNECTION_CONNECTED);
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_PERSISTFILEMANAGER_CONNECTION_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };
        return persistFileManagerConnection;
    }

    @Override
    public boolean getManager(String managerName, ILoaderCallback callback, Context context) {
        mContext = context;
        return super.getManager(managerName, callback, context);
    }
}
