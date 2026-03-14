/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.IUnpackListener;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;

public class UnpackProxy implements IUnpackListener {
    private USBAbstractSM mStateMachine;
    private PackageVersionInfo mPackageVersionInfo;

    public UnpackProxy(USBAbstractSM stateMachine) {
        mStateMachine = stateMachine;
    }

    public PackageVersionInfo getPackageVersionInfo() {
        return mPackageVersionInfo;
    }

    @Override
    public void onUnpackStart() {
        mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_PACKAGE_UNPACK_STARTED);
    }

    @Override
    public void onUnpackSuccess(PackageVersionInfo info) {
        mPackageVersionInfo = info;
        mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_PACKAGE_UNPACK_SUCCESS);
    }

    @Override
    public void onUnpackError(String msg, int code) {
        mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_PACKAGE_UNPACK_ERROR, code, 0, msg);
    }
}
