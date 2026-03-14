/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cpucomservice;

import android.os.IBinder;

import java.util.List;

public class CpuComManager {
    private static CpuComManager mInstance = new CpuComManager();
    private static boolean mToReturnStaticInstance = false;

    public static CpuComManager getInstance() {
        if (mToReturnStaticInstance) {
            mToReturnStaticInstance = false;
            return mInstance;
        }
        return new CpuComManager();
    }

    public static void setInstance(CpuComManager mock) {
        mInstance = mock;
        mToReturnStaticInstance = true;
    }

    public static void setBinder(IBinder cpuComService) {

    }

    public void subscribeListCB(List<CpuCommand> cpuCommands,
                                ICpuComServiceListener cpuComServiceListener) {

    }

    public void subscribeErrorCB(ICpuComServiceErrorListener cpuComServiceListener) {

    }

    public void sendCmd(CpuCommand request) {
    }

    public void subscribeCB(CpuCommand notification, ICpuComServiceListener mCpuComServiceListener) {
    }
}
