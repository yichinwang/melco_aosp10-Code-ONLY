/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IRearCameraStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IsmACallStatusHelper;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PSC_PROVISIONING_CHANGED_DURING_RVC;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

public final class ProvisioningSubscriptionControl implements IRearCameraStatusProcessorListener,
                                                              IProvisioningProcessorListener {
    private final IProvisioningSubscriptionControlListener mProvisioningSubscription;
    private ECallType mCallType = ECallType.TYPE_CALL_SNA;
    private boolean mProvisioning;
    private ECallType mCallTypeLast;
    private boolean mProvisioningLast;
    private boolean mRearCameraIsActive;

    public ProvisioningSubscriptionControl(IProvisioningSubscriptionControlListener subscription) {
        mProvisioningSubscription = Objects.requireNonNull(subscription, "TBM. "
                + "ProvisioningSubscriptionControl. ProvisioningSubscription is null");
        mCallTypeLast = mCallType;
    }

    @Override
    public synchronized void onProvisioningChanged(boolean provisioning, ECallType callType) {
        mProvisioning = provisioning;
        mCallType = callType;
        if (IsmACallStatusHelper.isACallOff()
                && mRearCameraIsActive
                && callType.isAssistCall()) {
            MLog.i(TBM_FUNCTION_ID, PSC_PROVISIONING_CHANGED_DURING_RVC, "CallType = "
                    + callType.name() + "; Provisioning = " + Boolean.toString(provisioning));
        } else if (mCallTypeLast != mCallType || mProvisioningLast != mProvisioning) {
            notifyProvisioning(provisioning, callType);
        }
    }

    @Override
    public synchronized void onRearCameraStatusChanged(ERearCameraDisplayState state) {
        mRearCameraIsActive = state == ERearCameraDisplayState.REAR_CAMERA_DISPLAYED;
        if (!mRearCameraIsActive &&
                (mCallTypeLast != mCallType || mProvisioningLast != mProvisioning)) {
            notifyProvisioning(mProvisioning, mCallType);
        }
    }

    private void notifyProvisioning(boolean provisioning, ECallType callType) {
        mProvisioningSubscription.onProvisioningChanged(provisioning, callType);
        mProvisioningLast = provisioning;
        mCallTypeLast = callType;
    }
}
