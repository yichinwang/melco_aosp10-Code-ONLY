/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.rearcamera;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;

public class RearCameraStateTracker extends IRearCameraDisplayStateListener.Stub {

    private IRearCameraStateListener mRearCameraListener;
    private ISMAdapter mIsmAdapter;

    public RearCameraStateTracker(ISMAdapter ismAdapter) {
        mIsmAdapter = ismAdapter;
    }

    public ERearCameraDisplayState getRearCameraDisplayState() {
        return mIsmAdapter.getRearCameraDisplayState();
    }

    public void subscribeRearCameraDisplayState(IRearCameraStateListener listener) {
        mRearCameraListener = listener;
        mIsmAdapter.subscribeRearCameraDisplayState(this);
    }

    public void unsubscribeRearCameraDisplayState() {
        mIsmAdapter.unsubscribeRearCameraDisplayState(this);
    }

    @Override
    public void onRearCameraDisplayStateChanged(ERearCameraDisplayState callState) {
        mRearCameraListener.onRearCameraDisplayStateChanged(callState);
    }

    public boolean isRebootAllowed() {
        return getRearCameraDisplayState() != ERearCameraDisplayState.REAR_CAMERA_DISPLAYED;
    }
}
