/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public enum EVcpuUpdatePhase {
    PHASE_1(VCPUUpdater.UPDATE_COMPLETE_PHASE_1),
    PHASE_2(VCPUUpdater.UPDATE_COMPLETE_PHASE_2),
    PHASE_3(VCPUUpdater.UPDATE_COMPLETE_PHASE_3);
    // Todo: resolve VCPUUpdater.UPDATE_PHASE_FINAL

    private final int mPhase;
    private final String mFileName;

    EVcpuUpdatePhase(int phase) {
        mPhase =  phase;
        mFileName = "DlVC_UC" + phase + ".bin";
    }

    public int getValue() {
        return mPhase;
    }

    public String getFileName() {
        return mFileName;
    }

    public String getFilePath() {
        // File that should be available at OTA directory to apply VCPU update
        return new File(UAHelper.getUpdateDir(), getFileName()).getAbsolutePath();
    }

    public static List<EVcpuUpdatePhase> getAllPhasesList(){
        return Arrays.asList(EVcpuUpdatePhase.values());
    }
}
