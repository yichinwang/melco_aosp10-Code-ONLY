/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_ERROR_INVALID_CMD;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public final class WifiErrorReceiver implements ICpuNotificationReceiver {

    private final IWifiErrorProcessor mErrorProcessor;
    private final ICpuCommandValidator mValidator;

    public WifiErrorReceiver(IWifiErrorProcessor processor, ICpuCommandValidator validator) {
        mErrorProcessor = processor;
        mValidator = validator;
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            mErrorProcessor.onWifiError(EWifiErrorReason.fromByte(command.data[0]));
        } else {
            MLog.w(TBM_FUNCTION_ID, WF_ERROR_INVALID_CMD);
        }
    }
}
