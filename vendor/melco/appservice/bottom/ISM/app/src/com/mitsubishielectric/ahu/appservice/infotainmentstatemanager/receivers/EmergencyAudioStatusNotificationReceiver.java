/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EASNR_NOTIFY_CMD;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.DATA_LENGTH_EA_CHANGE_REPLY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.DATA_TYPE_A_CALL_INFO;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.DATA_TYPE_E_CALL_INFO;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IEmergencyAudioStatusNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * This class is responsible for process external notifications from V-CPU about E-Call/A-Call
 * status.
 */
public final class EmergencyAudioStatusNotificationReceiver implements ICpuNotificationReceiver {
    private final IEmergencyAudioStatusNotificationProcessor mProcessor;

    public EmergencyAudioStatusNotificationReceiver(
            IEmergencyAudioStatusNotificationProcessor processor) {
        mProcessor =
                Objects.requireNonNull(
                        processor,
                        "ISM. " + "EmergencyAudioStatusNotificationReceiver(): processor is NULL");
    }

    @Override
    public void notify(CpuCommand cpuCommand) throws InvalidObjectException {
        validateCommand(cpuCommand);
        MLog.i(ISM_FUNCTION_ID, EASNR_NOTIFY_CMD, cpuCommand.cmd, cpuCommand.subCmd);

        final byte dataType = cpuCommand.data[0];
        int dataValue;

        if (dataType == DATA_TYPE_E_CALL_INFO) {
            dataValue = mergeTwoBytes(cpuCommand.data[1], cpuCommand.data[2]);

            mProcessor.onECallStatusNotification(convertCommandDataToEECallStatus(dataValue));
        } else if (dataType == DATA_TYPE_A_CALL_INFO) {
            dataValue = mergeTwoBytes(cpuCommand.data[1], cpuCommand.data[2]);

            mProcessor.onACallStatusNotification(convertCommandDataToEACallStatus(dataValue));
        }
    }

    private EECallStatus convertCommandDataToEECallStatus(int value) throws InvalidObjectException {
        EECallStatus eCallStatus;

        switch (value) {
            case 0:
                eCallStatus = EECallStatus.OFF;
                break;
            case 1:
                eCallStatus = EECallStatus.LEGISLATIVE_ON;
                break;
            case 2:
                eCallStatus = EECallStatus.PRIVATE_ON;
                break;
            default:
                throw new InvalidObjectException(
                        "ISM. EmergencyAudioStatusNotificationReceiver. "
                                + "Incorrect CPU command data for E-Call Status: "
                                + value);
        }

        return eCallStatus;
    }

    private static int mergeTwoBytes(byte higherByte, byte lowerByte) {
        return (higherByte & 0xFF) << 8 | (lowerByte & 0xFF);
    }

    private EACallStatus convertCommandDataToEACallStatus(int value) throws InvalidObjectException {
        EACallStatus aCallStatus;

        switch (value) {
            case 0:
                aCallStatus = EACallStatus.OFF;
                break;
            case 1:
                aCallStatus = EACallStatus.ON;
                break;
            default:
                throw new InvalidObjectException(
                        "ISM. EmergencyAudioStatusNotificationReceiver. "
                                + "Incorrect CPU command data for A-Call Status: "
                                + value);
        }

        return aCallStatus;
    }

    private void validateCommand(CpuCommand command) throws InvalidObjectException {
        if (command == null) {
            throw new InvalidObjectException(
                    "ISM. EmergencyAudioStatusNotificationReceiver. " + "cpuCommand is null");
        }

        if (command.data == null || command.data.length == 0) {
            throw new InvalidObjectException(
                    "ISM. EmergencyAudioStatusNotificationReceiver. " + "cpuCommand has no data");
        }

        if (command.data.length != DATA_LENGTH_EA_CHANGE_REPLY) {
            throw new InvalidObjectException(
                    "ISM. EmergencyAudioStatusNotificationReceiver. "
                            + "cpuCommand has invalid data length: "
                            + command.data.length);
        }
    }
}
