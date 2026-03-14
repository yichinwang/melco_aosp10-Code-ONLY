/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.fca.ahu.lib.statusbarmanagerlib.StatusBarManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.android.systemui.service.statusbar.meaastatusbarservice.ISecondPartyAppService;
import com.android.systemui.service.statusbar.meaastatusbarservice.ILinkToDeathObject;

/**
 * Created by artur.menchenko@globallogic.com on 9/16/19.
 */
public final class StatusBarManagerLoader extends BaseLoader {

    private int mConnectionId;

    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    StatusBarManagerLoader(String managerName, String pkgService, String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_STATUSBARMANAGER_LOADER_CREATED);
    }

    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_STATUSBARMANAGER_CREATED);
        return new StatusBarManager((ISecondPartyAppService) mAidlInterface, mConnectionId);
    }

    @Override
    ServiceConnection createServiceConnection() {
        return new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mAidlInterface = ISecondPartyAppService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    MLog.i(ManagerLoaderLog.FUNC_ID,
                            ManagerLoaderLog.LOG_ID_STATUSBARMANAGER_CONNECTION_CONNECTED);
                    sendConnectedCallBack();
                    try {
                        mConnectionId = ((ISecondPartyAppService) mAidlInterface).registerNewClient(
                                new ILinkToDeathObject.Stub() {});
                    } catch (RemoteException e) {}
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_STATUSBARMANAGER_CONNECTION_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };
    }
}
