/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection;

import com.mitsubishielectric.ahu.appservice.tbm.ENetConnectionStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHNCR_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is intended to convert V-CPU command parameters NetConnection into TBM
 * Service's internal format. This class is for Atlantis High CAN architecture.
 */
public final class AtlHiNetConnectionReceiver implements ICpuNotificationReceiver {
    private static final int HI_NET_CONNECTION_POSITION = 22;
    private final ICpuCommandValidator mValidator;
    private final INetConnectionProcessor mListener;

    public AtlHiNetConnectionReceiver(INetConnectionProcessor listener,
                                      ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM.AtlHiNetConnectionReceiver " +
                "INetConnectionProcessor argument is null");
        mValidator = Objects.requireNonNull(validator, "TBM.AtlHiNetConnectionReceiver " +
                "ICpuCommandValidator argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            ENetConnectionStatus eNetConnectionStatus =
                    netConnectionFromBinary(command.data[HI_NET_CONNECTION_POSITION]);
            mListener.onNetConnection(eNetConnectionStatus);
        } else {
            MLog.w(TBM_FUNCTION_ID, AHNCR_INVALID_COMMAND);
        }
    }

    private ENetConnectionStatus netConnectionFromBinary(byte in) {
        ENetConnectionStatus eNetConnectionStatus;
        switch (in) {
            case 0x0:
                eNetConnectionStatus = ENetConnectionStatus.NETCONN_STATUS_NOT_CONNECTED;
                break;
            case 0x1:
                eNetConnectionStatus = ENetConnectionStatus.NETCONN_STATUS_CONNECTED;
                break;
            case 0x2:
                eNetConnectionStatus = ENetConnectionStatus.NETCONN_STATUS_CONNECTION_ONGOING;
                break;
            case 0x3:
                eNetConnectionStatus = ENetConnectionStatus.NETCONN_STATUS_CONNECTION_FAILED;
                break;
            case -1:
                eNetConnectionStatus = ENetConnectionStatus.NETCONN_STATUS_DEFAULT;
                break;
            default:
                throw new IllegalArgumentException("TBM.AtlHiNetConnectionReceiver: Illegal " +
                        "NetConnection status: " + in);
        }
        return eNetConnectionStatus;
    }
}
