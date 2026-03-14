/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.VCPU_ACTIVATION_TYPE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.VCPU_ACTIVATION_TYPE_COMMAND_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.VCPU_ACTIVATION_TYPE_OFFICIAL_SW;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.VCPU_ACTIVATION_TYPE_PBL;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IVcpuActivationTypeProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import java.util.Objects;

public final class VcpuActivationTypeReceiver implements ICpuNotificationReceiver {
    private final IVcpuActivationTypeProcessor mProcessor;

    public VcpuActivationTypeReceiver(IVcpuActivationTypeProcessor replyProcessor) {
        mProcessor =
                Objects.requireNonNull(
                        replyProcessor,
                        "ISM."
                                + " VcpuActivationTypeReceiver: IVcpuActivationTypeProcessor parameter is null");
    }

    @Override
    public void notify(CpuCommand cpuCommand) throws InvalidObjectException {
        validateCommand(cpuCommand);

        int engModeId = readEngineeringModeId(cpuCommand);
        int value = cpuCommand.data[2];

        if (engModeId == VCPU_ACTIVATION_TYPE) {
            EVcpuActivationType type;
            switch (value) {
                case VCPU_ACTIVATION_TYPE_OFFICIAL_SW:
                    type = EVcpuActivationType.OFFICIAL_SW;
                    break;
                case VCPU_ACTIVATION_TYPE_PBL:
                    type = EVcpuActivationType.PBL;
                    break;
                default:
                    throw new InvalidObjectException(
                            "ISM. VcpuActivationTypeReceiver. "
                                    + "Incorrect CPU command data: "
                                    + value);
            }

            mProcessor.onVcpuActivationTypeNotification(type);
        }
    }

    private int readEngineeringModeId(CpuCommand cpuCommand) {
        return ((cpuCommand.data[0] & 0xFF) << 8) | (cpuCommand.data[1] & 0xFF);
    }

    private void validateCommand(CpuCommand command) throws InvalidObjectException {
        if (command == null) {
            throw new InvalidObjectException("ISM. VcpuActivationTypeReceiver. cpuCommand is null");
        }

        if (command.data == null || command.data.length == 0) {
            throw new InvalidObjectException(
                    "ISM. VcpuActivationTypeReceiver. cpuCommand has no data");
        }

        if (command.data.length < VCPU_ACTIVATION_TYPE_COMMAND_SIZE) {
            throw new InvalidObjectException(
                    "ISM. VcpuActivationTypeReceiver. "
                            + "cpuCommand has invalid data length: "
                            + command.data.length);
        }

        if (readEngineeringModeId(command) == VCPU_ACTIVATION_TYPE
                && command.data.length != VCPU_ACTIVATION_TYPE_COMMAND_SIZE) {
            throw new InvalidObjectException(
                    "ISM. VcpuActivationTypeReceiver. "
                            + "Incorrect CPU command data size: "
                            + command.data.length);
        }
    }
}
