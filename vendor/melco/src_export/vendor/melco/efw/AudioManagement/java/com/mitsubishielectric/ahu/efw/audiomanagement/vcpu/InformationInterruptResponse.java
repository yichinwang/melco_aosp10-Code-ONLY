/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import static com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InformationInterruptRequest.entertainmentOutToChar;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * Information interrupt response
 * Information message for notifying completion of Information interrupt request
 */
public final class InformationInterruptResponse extends AbstractInformationInterruptCommand {

    /**
     * Default constructor. Enables to subscribe for this response
     */
    public InformationInterruptResponse() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_RESPONSE);
    }

    /**
     * Creates InformationInterruptResponse
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong parameters
     */
    public InformationInterruptResponse(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_RESPONSE);
            setSequenceNumber(command.data[SEQUENCE_NUM_PARAMETER] & 0xff);
            setPassengerRearMute((command.data[OUTPUT_SPEAKER_MUTE_PARAMETER] & 0xff)
                    & InfoControl.PASSENGER_REAR_MASK);
            setDriverRearMute(((command.data[OUTPUT_SPEAKER_MUTE_PARAMETER] & 0xff)
                    & InfoControl.DRIVER_REAR_MASK) >> InfoControl.DRIVER_REAR_SHIFT);
            setPassengerFrontMute(((command.data[OUTPUT_SPEAKER_MUTE_PARAMETER] & 0xff)
                    & InfoControl.PASSENGER_FRONT_MASK) >> InfoControl.PASSENGER_FRONT_SHIFT);
            setDriverFrontMute(((command.data[OUTPUT_SPEAKER_MUTE_PARAMETER] & 0xff)
                    & InfoControl.DRIVER_FRONT_MASK) >> InfoControl.DRIVER_FRONT_SHIFT);

            setNaviControl(new InfoControl(
                    command.data[NAVI_CONTROL_INTERRUPT_PARAMETER] & 0xff,
                    command.data[NAVI_CONTROL_CAN_AMP_OUT_PARAMETER] & 0xff,
                    command.data[NAVI_CONTROL_PRIORITY_TYPE_PARAMETER] & 0xff,
                    command.data[NAVI_CONTROL_AUDIO_SOURCE_ID_PARAMETER] & 0xff,
                    command.data[NAVI_CONTROL_VOLUME_GROUP_PARAMETER] & 0xff));

            setTelControl(new InfoControl(
                    command.data[TEL_CONTROL_INTERRUPT_PARAMETER] & 0xff,
                    command.data[TEL_CONTROL_CAN_AMP_OUT_PARAMETER] & 0xff,
                    command.data[TEL_CONTROL_PRIORITY_TYPE_PARAMETER] & 0xff,
                    command.data[TEL_CONTROL_AUDIO_SOURCE_ID_PARAMETER] & 0xff,
                    command.data[TEL_CONTROL_VOLUME_GROUP_PARAMETER] & 0xff));

            setAlternateControl(new InfoControl(
                    command.data[ALTERNATE_CONTROL_INTERRUPT_PARAMETER] & 0xff,
                    command.data[ALTERNATE_CONTROL_CAN_AMP_OUT_PARAMETER] & 0xff,
                    command.data[ALTERNATE_CONTROL_PRIORITY_TYPE_PARAMETER] & 0xff,
                    command.data[ALTERNATE_CONTROL_AUDIO_SOURCE_ID_PARAMETER] & 0xff,
                    command.data[ALTERNATE_CONTROL_VOLUME_GROUP_PARAMETER] & 0xff));
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Format Information Interrupt Response fields to String
     *
     * @return String with Information Interrupt Response log
     */
    @Override
    public String toString() {
        return "SN: " + getSequenceNumber() + " Ent: "
                + entertainmentOutToChar(getDriverFrontMute())
                + entertainmentOutToChar(getPassengerFrontMute())
                + entertainmentOutToChar(getDriverRearMute())
                + entertainmentOutToChar(getPassengerRearMute())
                + " INFO1(Navi): " + getNaviControl().toString()
                + " INFO2(Tel): " + getTelControl().toString()
                + " Alternate: " + getAlternateControl().toString();
    }
}
