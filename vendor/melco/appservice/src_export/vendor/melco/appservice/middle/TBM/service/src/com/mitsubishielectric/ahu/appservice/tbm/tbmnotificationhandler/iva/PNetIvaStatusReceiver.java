/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PNET_IVA_STS_VALIDATION_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public class PNetIvaStatusReceiver implements ICpuNotificationReceiver {

    private static final byte IVA_INACTIVE = 0;
    private static final byte IVA_ACTIVE = 1;
    private static final int IVA_DATA_INDEX = 1;

    private final IIvaStatusProcessor mIvaStatusProcessor;
    private final ICpuCommandValidator mValidator;

    public PNetIvaStatusReceiver(IIvaStatusProcessor listener, ICpuCommandValidator validator) {
        mIvaStatusProcessor = listener;
        mValidator = validator;
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            byte ivaStatusValue = command.data[IVA_DATA_INDEX];
            switch (ivaStatusValue) {
                case IVA_INACTIVE:
                    mIvaStatusProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_NO_CALL);
                    break;
                case IVA_ACTIVE:
                    mIvaStatusProcessor.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);
                    break;
                default:
                    break;
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, PNET_IVA_STS_VALIDATION_ERROR);
        }
    }
}
