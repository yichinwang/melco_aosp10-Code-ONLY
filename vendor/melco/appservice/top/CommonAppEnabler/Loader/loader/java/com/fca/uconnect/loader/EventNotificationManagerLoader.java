/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.Context;
import android.os.IBinder;

import com.fca.ahu.lib.eventnotificationlib.EventNotificationManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationserviceinterface.IFcaEventNotificationService;

/**
 * <p>
 * The class implements procedures of binding
 * to FcaEventNotificationService and creating an instance of
 * EventNotificationManager.
 */
public final class EventNotificationManagerLoader extends BaseLoader {
    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    EventNotificationManagerLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_EVENT_NOTIFICATION_MANAGER_LOADER_CREATED);
    }

    /**
     * The creation process of EventNotificationManager instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_EVENT_NOTIFICATION_MANAGER_CREATED);
        return new EventNotificationManager((IFcaEventNotificationService)mAidlInterface);
    }

    /**
     * Implementation with IFcaEventNotificationService aidl interface.
     *
     * @return ServiceConnection to FcaEventNotificationService.
     */
    @Override
    ServiceConnection createServiceConnection() {
        ServiceConnection eventNotificationManagerConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_EVENT_NOTIFICATION_MANAGER_CONNECTED);
                mAidlInterface = IFcaEventNotificationService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_EVENT_NOTIFICATION_MANAGER_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };
        return eventNotificationManagerConnection;
    }
}
