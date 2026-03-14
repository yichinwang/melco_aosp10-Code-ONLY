/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.unpack;

import android.content.Context;
import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.IUnpackListener;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageUnpacker;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;

import java.io.IOException;

/**
 * Simple adapter class to communicate with PackageUnpacker
 */
public class Unpacker implements Runnable {

    public static final int UNPACK_FAIL_REBOOT_TIMEOUT_MSEC = 10_000;

    private PackageUnpacker mPackageUnpacker;
    private FOTAStateMachine mFOTAStateMachine;
    private int mUnpackTask;

    public Unpacker(IUnpackListener l, Context c) {
        // This ctor doesnt work anymore
        // Keep it for back compatibility if need
    }

    public Unpacker(FOTAStateMachine sm, Context c) {
        mPackageUnpacker = new PackageUnpacker(UAHelper.getPathToTemporaryDwlFile(), UAHelper.getUpdateDir());
        mFOTAStateMachine = sm;
    }

    public void unpack() {
        startUnpackThread(PackageUnpacker.MCPU_VCPU);
    }

    public void unpackMCPU() {
        startUnpackThread(PackageUnpacker.MCPU);
    }

    public void unpackVCPU() {
        startUnpackThread(PackageUnpacker.VCPU);
    }

    private void startUnpackThread(int unpackTask) {
        if (mPackageUnpacker != null) {
            mUnpackTask = unpackTask;
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_UNPACK_STARTED);
            new Thread(this).start();
        }
    }

    public void run() {
        PackageVersionInfo result;
        try {
            switch (mUnpackTask) {
                case PackageUnpacker.MCPU_VCPU:
                case PackageUnpacker.MCPU:
                case PackageUnpacker.VCPU: {
                    result = mPackageUnpacker.unpack(mUnpackTask);
                    break;
                }
                default: {
                    // Unknown task
                    mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_UNPACK_ERROR, Error.ERROR_GENERAL, 0);
                    return;
                }

            }

            if (result.packageError != Error.ERROR_OK) {
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_UNPACK_ERROR, result.packageError, 0);
            } else {
                Message m = Message.obtain();
                Bundle b = new Bundle();
                b.putSerializable("packageInfo", result);
                m.setData(b);
                m.what = SMMessage.SM_MESSAGE_UNPACK_SUCCESS.val;
                mFOTAStateMachine.sendSMMessage(m);
            }

        } catch (IOException e) {
            OtaLog.e(OtaWifiRBUpdateLog.LogID.UnpackerIOException, e.toString());
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_UNPACK_ERROR, Error.ERROR_GENERAL_FILE_IO, 0);
        }
    }
}
