/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx;

import com.mitsubishielectric.ahu.appservice.tbm.EDataTXStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHDTR_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is intended to convert V-CPU command parameters DataTx into TBM
 * Service's internal format. This class is for Atlantis High CAN architecture.
 */
public final class AtlHiDataTxReceiver implements ICpuNotificationReceiver {
    private static final int HI_DATA_TX_POSITION = 5;
    private final ICpuCommandValidator mValidator;
    private final IDataTxProcessor mListener;

    public AtlHiDataTxReceiver(IDataTxProcessor listener, ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM.AtlHiDataTxReceiver " +
                "IDataTxProcessor argument is null");
        mValidator = Objects.requireNonNull(validator, "TBM.AtlHiDataTxReceiver " +
                "ICpuCommandValidator argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            EDataTXStatus eDataTXStatus = dxDataFromBinary(command.data[HI_DATA_TX_POSITION]);
            mListener.onDataTx(eDataTXStatus);
        } else {
            MLog.w(TBM_FUNCTION_ID, AHDTR_INVALID_COMMAND);
        }
    }

    private EDataTXStatus dxDataFromBinary(byte in) {
        EDataTXStatus eDataTXStatus;
        switch (in) {
            case 0x0:
                eDataTXStatus = EDataTXStatus.DATATX_STATUS_IDLE;
                break;
            case 0x1:
                eDataTXStatus = EDataTXStatus.DATATX_STATUS_ONGOING;
                break;
            case 0x2:
                eDataTXStatus = EDataTXStatus.DATATX_STATUS_FAIL;
                break;
            case 0x3:
                eDataTXStatus = EDataTXStatus.DATATX_STATUS_SNA;
                break;
            default:
                throw new IllegalArgumentException("TBM.AtlHiDataTxReceiver: Illegal DataTx " +
                        "status: " + in);
        }
        return eDataTXStatus;
    }
}
