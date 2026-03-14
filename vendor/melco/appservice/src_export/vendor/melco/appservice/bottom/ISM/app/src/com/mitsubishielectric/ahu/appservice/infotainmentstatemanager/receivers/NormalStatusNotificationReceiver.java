/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.ABNORMAL_STATUS_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.DISPLAY_TEMPERATURE1;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.DISPLAY_TEMPERATURE2;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.HU_TEMPERATURE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.LOAD_SHED_MODE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.OVER_VOLTAGE1;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.OVER_VOLTAGE2;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.UNDER_VOLTAGE1;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.UNDER_VOLTAGE2;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAbnormalStatusNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;

/**
 * NormalStatusNotificationReceiver class serve to trigger IAbnormalStatusNotificationProcessor and
 * give to it Abnormal off status of corresponding state in case of triggering this class by class
 * that use it as ICpuNotificationReceiver
 *
 * @see CpuCommandHandler#registerReceiver(int, int, ICpuNotificationReceiver).
 */
public class NormalStatusNotificationReceiver implements ICpuNotificationReceiver {
    private final IAbnormalStatusNotificationProcessor mProcessor;

    public NormalStatusNotificationReceiver(IAbnormalStatusNotificationProcessor processor) {
        mProcessor = processor;
    }

    @Override
    public void notify(CpuCommand cpuCommand) throws InvalidObjectException {
        validateCpuCommand(cpuCommand);

        int reasonValue = cpuCommand.data[0];

        EAbnormalStatusReason reason;

        switch (reasonValue) {
            case UNDER_VOLTAGE1:
                reason = EAbnormalStatusReason.UnderVoltage1;
                break;
            case UNDER_VOLTAGE2:
                reason = EAbnormalStatusReason.UnderVoltage2;
                break;
            case OVER_VOLTAGE1:
                reason = EAbnormalStatusReason.OverVoltage1;
                break;
            case OVER_VOLTAGE2:
                reason = EAbnormalStatusReason.OverVoltage2;
                break;
            case HU_TEMPERATURE:
                reason = EAbnormalStatusReason.HUTemperature;
                break;
            case DISPLAY_TEMPERATURE1:
                reason = EAbnormalStatusReason.DisplayTemperature1;
                break;
            case DISPLAY_TEMPERATURE2:
                // DOESN’T SUPPORT FOR 0x8585 COMMAND
                reason = EAbnormalStatusReason.Unknown;
                break;
            case LOAD_SHED_MODE:
                reason = EAbnormalStatusReason.LoadShedMode;
                break;
            default:
                throw new InvalidObjectException(
                        "ISM. AbnormalStatusNotificationReceiver. "
                                + "Incorrect CPU command data "
                                + reasonValue);
        }

        mProcessor.onAbnormalStatus(ABNORMAL_STATUS_OFF, reason);
    }

    private void validateCpuCommand(CpuCommand cpuCommand) throws InvalidObjectException {
        if (cpuCommand.data == null) {
            throw new InvalidObjectException(
                    "ISM. AbnormalStatusNotificationReceiver. " + "CPU command data is null");
        }

        if (cpuCommand.data.length != 1) {
            throw new InvalidObjectException(
                    "ISM. AbnormalStatusNotificationReceiver. "
                            + "CPU command has invalid length: "
                            + cpuCommand.data.length);
        }
    }
}
