/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IUSBListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.ISystemUpdateListener;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.sm.ArbiterStateMachine;

public class ArbiterServiceImpl extends IArbiterService.Stub {
    private static final String TAG = "IUpdateArbiterImpl";

    private ArbiterStateMachine mArbiterStateMachine;

    public void initialize(Context context) {
        mArbiterStateMachine = new ArbiterStateMachine("ArbiterStateMachine", context);
        mArbiterStateMachine.start();
    }

    public void deinitialize() {}

    public void setUSBListener(UPDATE_TYPE type, IUSBListener listener) {
        mArbiterStateMachine.addUSBListener(type, listener);
    }

    public boolean installationRequest(UPDATE_TYPE type, IInstallationRequestApprovalListener listener) {
        return mArbiterStateMachine.installationRequest(type, listener);
    }

    public void installationFinished(UPDATE_TYPE type) {
        mArbiterStateMachine.installationFinished(type);
    }

    public void startSystemUpdate(UPDATE_TYPE type) {
        mArbiterStateMachine.startSystemUpdate(type);
    }

    public void finishSystemUpdate(UPDATE_TYPE type) {
        mArbiterStateMachine.finishSystemUpdate(type);
    }

    public void addSystemUpdateListener(ISystemUpdateListener listener) {
        mArbiterStateMachine.addSystemUpdateListener(listener);
    }

    public void onESMConnectionStateChanged(boolean bConnected) {
        mArbiterStateMachine.onESMConnectionStateChanged(bConnected);
    }
}
