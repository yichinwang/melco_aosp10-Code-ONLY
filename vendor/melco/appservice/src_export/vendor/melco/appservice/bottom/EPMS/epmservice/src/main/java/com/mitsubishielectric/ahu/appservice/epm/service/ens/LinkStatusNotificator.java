/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LSN_ENS_CONTROL_BINDER_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LSN_NOTIFY_LINK_STATUS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LSN_ON_REGISTER_PLUGIN;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LSN_REGISTER_PLUGIN;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.LSN_REGISTER_PLUGIN_FAILED;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.logException;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.esm.IEfwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class LinkStatusNotificator extends IExtNetworkPlugin.Stub
        implements ILinkStatusNotification, IEfwServiceRestartEventReceiver {
    private final IAvbInterfaceEntityProvider mAvbInterfaceEntityProvider;
    private final IExtNetworkServiceBinder mEns;
    private IExtNetworkControllerBinder mExtNetworkControllerBinder;

    @Override
    public void onRegister(IExtNetworkControllerBinder iExtNetworkControllerBinder)
            throws RemoteException {
        MLog.w(EPMS_FUNCTION_ID, LSN_ON_REGISTER_PLUGIN);
        mExtNetworkControllerBinder = iExtNetworkControllerBinder;
    }

    public LinkStatusNotificator(
            IAvbInterfaceEntityProvider avbInterfaceEntityProvider, IExtNetworkServiceBinder ens) {
        mAvbInterfaceEntityProvider = avbInterfaceEntityProvider;
        mEns = ens;
        registerEnsPlugin();
    }

    private void registerEnsPlugin() {
        try {
            MLog.i(EPMS_FUNCTION_ID, LSN_REGISTER_PLUGIN);
            mEns.registerPlugin(this);
        } catch (RemoteException e) {
            MLog.w(EPMS_FUNCTION_ID, LSN_REGISTER_PLUGIN_FAILED);
        }
    }

    @Override
    public void notifyLinkStatus(boolean status) {
        mAvbInterfaceEntityProvider
                .getEavbEntity()
                .ifPresent(
                        entity -> {
                            notifyLinkStatusToEns(status, entity);
                        });
    }

    private void notifyLinkStatusToEns(boolean status, Entity entity) {
        if (mExtNetworkControllerBinder != null) {
            try {
                mExtNetworkControllerBinder.setAvailable(entity.getId(), status, null);
                MLog.i(EPMS_FUNCTION_ID, LSN_NOTIFY_LINK_STATUS, String.valueOf(status));
            } catch (RemoteException e) {
                logException(EndPointServiceLog.LogID.LSN_REMOTE_EXCEPTION, e);
            }
        } else {
            MLog.w(EPMS_FUNCTION_ID, LSN_ENS_CONTROL_BINDER_NOT_AVAILABLE);
        }
    }

    @Override
    public void onEfwServiceRestarted(String serviceName, IBinder binder) {
        if (Const.EXTNETWORK_SERVICE.equals(serviceName)) {
            registerEnsPlugin();
        }
    }
}
