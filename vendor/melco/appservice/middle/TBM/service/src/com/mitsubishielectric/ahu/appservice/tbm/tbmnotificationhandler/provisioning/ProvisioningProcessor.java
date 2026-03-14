/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PP_CONTAINS_THIS_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Signal strength notifications processor implementation. It's responsibility is to provide internal
 * subscription for changes in provisioning notifications from V-Cpu
 */
public final class ProvisioningProcessor implements IProvisioningProcessor {
    private List<IProvisioningProcessorListener> mListenerList = new ArrayList<>();
    private boolean mProvisioning;
    private ECallType mCallType = ECallType.TYPE_CALL_SNA;

    @Override
    public void onProvisioning(boolean provisioningStatus, ECallType callType) {
        if ((provisioningStatus != mProvisioning) || (mCallType != callType)) {
            for (IProvisioningProcessorListener listener : mListenerList) {
                listener.onProvisioningChanged(provisioningStatus, callType);
            }
            mProvisioning = provisioningStatus;
            mCallType = callType;
        }
    }

    /**
     * Subscribe to get notified when provisioning changes
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(IProvisioningProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM." + this.getClass().getSimpleName()
                               + ": callback provided in subscription method is null");
        if (!mListenerList.contains(listener)) {
            mListenerList.add(listener);
            listener.onProvisioningChanged(mProvisioning, mCallType);
        } else {
            MLog.w(TBM_FUNCTION_ID, PP_CONTAINS_THIS_LISTENER);
        }
    }
}