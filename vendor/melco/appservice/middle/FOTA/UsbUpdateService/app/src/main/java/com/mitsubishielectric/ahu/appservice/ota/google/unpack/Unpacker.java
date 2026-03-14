/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.unpack;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.IUnpackListener;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageUnpacker;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;

import java.io.IOException;

/**
 * Simple adapter class to communicate with PackageUnpacker
 */
public class Unpacker implements Runnable {
    private IUnpackListener mUnpackListener;
    private PackageUnpacker mPackageUnpacker;
    private int mUnpackTask;

    public Unpacker(IUnpackListener l, Context c) {
        mPackageUnpacker = new PackageUnpacker(UAHelper.getPathToTemporaryDwlFile(), UAHelper.getUpdateDir());
        mUnpackListener = l;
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
        mUnpackTask = unpackTask;
        if (mPackageUnpacker != null) {
            mUnpackTask = unpackTask;
            mUnpackListener.onUnpackStart();
            new Thread(this).start();
        }
    }

    public void run() {
        PackageVersionInfo result;
        String errorPrefix = (mUnpackTask == PackageUnpacker.MCPU_VCPU ? "Unpack error" : (mUnpackTask == PackageUnpacker.MCPU ? "MCPU unpack error" : "VCPU unpack error"));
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
                    mUnpackListener.onUnpackError(errorPrefix + ": Unknown unpack task!", Error.ERROR_GENERAL);
                    return;
                }
            }

            if (result.packageError != Error.ERROR_OK) {
                mUnpackListener.onUnpackError(errorPrefix, result.packageError);
            } else {
                mUnpackListener.onUnpackSuccess(result);
            }
        } catch (IOException e) {
            UsbOtaLog.e(OtaUsbUpdateLog.LogID.UnpackerIOException, e.toString());
            mUnpackListener.onUnpackError(errorPrefix + ": " + e.getMessage(), Error.ERROR_GENERAL_FILE_IO);
        }
    }
}
