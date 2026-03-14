/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ECU_ONLINE_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.EMPTY_VIN;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

final class StatusReporter implements IStatusReporter {

    private IECUCertManager mEcuCertManager;
    private IHTTPWrapper mHttpWrapper;
    private IVinNumber mVinNumber;

    StatusReporter(IECUCertManager ecuCertManager, IHTTPWrapper httpWrapper, IVinNumber vinNumber) {
        mEcuCertManager = ecuCertManager;
        mHttpWrapper = httpWrapper;
        mVinNumber = vinNumber;
    }

    @Override
    public boolean sendReport(DetailErrorCode errorID) {
        String vin = mVinNumber.getVinNumber();
        boolean result = false;
        if (vin == null) {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, EMPTY_VIN);
        } else {
            result = mHttpWrapper.postRequest(mEcuCertManager.getSerialNumber(), errorID, vin);
        }
        return result;
    }
}
