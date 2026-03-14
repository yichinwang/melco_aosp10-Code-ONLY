/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static com.mitsubishielectric.ahu.appservice.epm.service.ens.Const.AVB_LINK_QUERY;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ESC_ENS_REGISTER_LISTENER;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ESC_ENS_REGISTER_LISTENER_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ESC_ENS_UNREGISTER_LISTENER;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ESC_ENS_UNREGISTER_LISTENER_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.TAG_EPMS_ENSSUBSCRIPTIONCONTROL;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.logException;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.esm.IEfwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** EnsSubscriptionControl class that serve to control subscription to ENS */
public final class EnsSubscriptionControl
        implements IEnsSubscriptionControl, IEfwServiceRestartEventReceiver {
    private final IExtNetworkServiceBinder mExtNetworkManager;
    private final ILinkEventListener mLinkEventListener;
    private boolean mIsSubscribed = false;

    public EnsSubscriptionControl(
            IExtNetworkServiceBinder extNetworkManager, ILinkEventListener linkEventListener) {
        mExtNetworkManager =
                Objects.requireNonNull(
                        extNetworkManager,
                        TAG_EPMS_ENSSUBSCRIPTIONCONTROL + "ExtNetworkManager is NULL.");
        mLinkEventListener =
                Objects.requireNonNull(
                        linkEventListener,
                        TAG_EPMS_ENSSUBSCRIPTIONCONTROL + "LinkEventHandler is NULL.");
    }

    @Override
    public synchronized boolean subscribeEnsListener() {
        int errorCode = ResultCode.RC_ERROR.getCode();

        try {
            errorCode =
                    mExtNetworkManager.registerLinkEventListener(
                            mLinkEventListener, AVB_LINK_QUERY);
            MLog.i(
                    EPMS_FUNCTION_ID,
                    ESC_ENS_REGISTER_LISTENER,
                    ResultCode.getStringRepresentationFor(errorCode));
            mIsSubscribed = true;
        } catch (RemoteException e) {
            logException(ESC_ENS_REGISTER_LISTENER_REMOTE_EXCEPTION, e);
        }

        return ResultCode.RC_OK.getCode() == errorCode;
    }

    @Override
    public synchronized void unsubscribeEnsListener() {
        try {
            final int errorCode =
                    mExtNetworkManager.unregisterLinkEventListener(mLinkEventListener);
            MLog.i(
                    EPMS_FUNCTION_ID,
                    ESC_ENS_UNREGISTER_LISTENER,
                    ResultCode.getStringRepresentationFor(errorCode));
            mIsSubscribed = false;
        } catch (RemoteException e) {
            logException(ESC_ENS_UNREGISTER_LISTENER_REMOTE_EXCEPTION, e);
        }
    }

    @Override
    public synchronized void onEfwServiceRestarted(String serviceName, IBinder binder) {
        MLog.w(
                EPMS_FUNCTION_ID,
                EndPointServiceLog.LogID.EPMS_DEBUG,
                "EPMS. EnsSubscriptionControl.onEfwServiceRestarted('" + serviceName + "')");
        if (mIsSubscribed && Const.EXTNETWORK_SERVICE.equals(serviceName)) {
            subscribeEnsListener();
        }
    }
}
