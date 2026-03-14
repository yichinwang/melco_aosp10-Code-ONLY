/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.testservice;

import static com.mitsubishielectric.ahu.appservice.epm.testservice.log.TestServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.testservice.log.TestServiceLog.LogID;

import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class UpdateResultCallback extends IUpdateResultCallback.Stub {
    private static final String TAG = "UpdateResultCallback: ";

    @Override
    public void onUpdateFinished(EUpdateStatus success) {
        MLog.i(
                EPMS_FUNCTION_ID,
                LogID.EPMTESTAPP_LOGS,
                TAG + "onUpdateFinished: status=" + success);
    }
}
