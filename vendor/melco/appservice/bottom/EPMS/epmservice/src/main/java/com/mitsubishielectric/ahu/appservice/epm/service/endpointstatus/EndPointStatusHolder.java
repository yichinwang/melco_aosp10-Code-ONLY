/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog;
import com.mitsubishielectric.ahu.appservice.lib.epm.EEndPointStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/** The class is responsible for storing the EndPoint Status */
public final class EndPointStatusHolder implements IEndPointStatusHolder {
    private EEndPointStatus mEndPointStatus = EEndPointStatus.UNCONFIRMED;

    @Override
    public synchronized void setEndPointStatus(EStartupResult result) {
        EEndPointStatus status = EEndPointStatus.UNCONFIRMED;
        switch (result) {
            case NO_ERROR_NORMAL_OPERATION:
            case NO_ERROR_UNDER_UPDATE:
                status = EEndPointStatus.NO_ERROR;
                break;
            case FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED:
                status = EEndPointStatus.FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED;
                break;
            case BOOTLOADER_IS_CORRUPTED:
                status = EEndPointStatus.BOOTLOADER_IS_CORRUPTED;
                break;
            default:
                // Already set to UNCONFIRMED
        }
        MLog.i(
                EPMS_FUNCTION_ID,
                EndPointServiceLog.LogID.EPMS_STATUS_HOLDER_SET_STATUS,
                status.toString());
        mEndPointStatus = status;
    }

    @Override
    public synchronized EEndPointStatus getEndPointStatus() {
        return mEndPointStatus;
    }
}
