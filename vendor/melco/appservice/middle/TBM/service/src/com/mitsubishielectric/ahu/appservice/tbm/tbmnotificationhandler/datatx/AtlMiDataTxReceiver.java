/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * This class is intended to convert V-CPU command parameters DataTx into TBM
 * Service's internal format. This class is for Atlantis Mid CAN architecture.
 */
public final class AtlMiDataTxReceiver implements ICpuNotificationReceiver {

    @Override
    public void onCpuCommand(CpuCommand command) {
        throw new IllegalStateException("No implementation for current architecture");
    }
}
