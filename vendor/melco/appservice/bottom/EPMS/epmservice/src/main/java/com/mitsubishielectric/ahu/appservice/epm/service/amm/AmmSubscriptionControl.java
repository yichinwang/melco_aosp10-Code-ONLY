/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ASC_SUBSCRUBE_AMM_LISTENER;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ASC_SUBSCRUBE_AMM_LISTENER_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ASC_UNSUBSCRUBE_AMM_LISTENER;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ASC_UNSUBSCRUBE_AMM_LISTENER_ENDS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ASC_UNSUBSCRUBE_AMM_LISTENER_SUCCESS;

import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.epm.service.esm.IEfwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.OnEndPointStreamChangeListener;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** AmmSubscriptionControl class to control subscription to AMM */
public final class AmmSubscriptionControl
        implements IAmmSubscriptionControl, IEfwServiceRestartEventReceiver {

    private final AudioModeManager mAudioModeManager;
    private final OnEndPointStreamChangeListener mOnEndPointStreamChangeListener;
    private boolean mIsSubscribed = false;

    public AmmSubscriptionControl(
            AudioModeManager audioModeManager,
            OnEndPointStreamChangeListener onEndPointStreamChangeListener) {
        mAudioModeManager =
                Objects.requireNonNull(
                        audioModeManager,
                        "EPMS. AmmSubscriptionControl: audioModeManager should not be null");
        mOnEndPointStreamChangeListener =
                Objects.requireNonNull(
                        onEndPointStreamChangeListener,
                        "EPMS. AmmSubscriptionControl: "
                                + "onEndPointStreamChangeListener should not be null");
    }

    @Override
    public synchronized boolean subscribeAmmListener() {
        MLog.i(EPMS_FUNCTION_ID, ASC_SUBSCRUBE_AMM_LISTENER);
        mAudioModeManager.registerOnEndPointStreamChangeListener(mOnEndPointStreamChangeListener);
        MLog.i(EPMS_FUNCTION_ID, ASC_SUBSCRUBE_AMM_LISTENER_SUCCESS);
        mIsSubscribed = true;
        return true;
    }

    public synchronized void unsubscribeAmmListener() {
        MLog.i(EPMS_FUNCTION_ID, ASC_UNSUBSCRUBE_AMM_LISTENER);
        if (mIsSubscribed) {
            mAudioModeManager.unregisterOnEndPointStreamChangeListener(
                    mOnEndPointStreamChangeListener);
            MLog.i(EPMS_FUNCTION_ID, ASC_UNSUBSCRUBE_AMM_LISTENER_SUCCESS);
        }
        mIsSubscribed = false;
        MLog.i(EPMS_FUNCTION_ID, ASC_UNSUBSCRUBE_AMM_LISTENER_ENDS);
    }

    @Override
    public synchronized void onEfwServiceRestarted(String serviceName, IBinder binder) {
        MLog.w(
                EPMS_FUNCTION_ID,
                EndPointServiceLog.LogID.EPMS_DEBUG,
                "EPMS. AmmSubscriptionControl.onEfwServiceRestarted('" + serviceName + "')");
        if (mIsSubscribed && Const.AUDIO_MODE_SERVICE.equals(serviceName)) {
            subscribeAmmListener();
        }
    }
}
