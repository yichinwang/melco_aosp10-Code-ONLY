/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * Information interrupt request
 * Information message for Information interrupt request
 */
public final class InformationInterruptRequest extends AbstractInformationInterruptCommand {

    /**
     * Index of {@link #mDriverFrontMute} in speakerOutputMute from constructor
     *
     * @see #InformationInterruptRequest(int, int[], InfoControl, InfoControl, InfoControl)
     */
    private static final int DRIVER_FRONT_MUTE_PARAMETER = 0;

    /**
     * Index of {@link #mPassengerFrontMute} in speakerOutputMute from constructor
     *
     * @see #InformationInterruptRequest(int, int[], InfoControl, InfoControl, InfoControl)
     */
    private static final int PASSENGER_FRONT_MUTE_PARAMETER = 1;

    /**
     * Index of {@link #mDriverRearMute} in speakerOutputMute from constructor
     *
     * @see #InformationInterruptRequest(int, int[], InfoControl, InfoControl, InfoControl)
     */
    private static final int DRIVER_REAR_MUTE_PARAMETER = 2;

    /**
     * Index of {@link #mPassengerRearMute} in speakerOutputMute from constructor
     *
     * @see #InformationInterruptRequest(int, int[], InfoControl, InfoControl, InfoControl)
     */
    private static final int PASSENGER_REAR_MUTE_PARAMETER = 3;

    /**
     * Create new Information interrupt request command
     *
     * @param speakerOutputMute Driver/Passenger Front/Rear Mute
     * @param naviControl       Navi Control
     * @param telControl        Tel Control
     * @param alternateControl  Alternate Control
     * @throws IllegalArgumentException in case of wrong values of parameters
     */
    public InformationInterruptRequest(int sequenceNumber, int[] speakerOutputMute,
            InfoControl naviControl, InfoControl telControl, InfoControl alternateControl) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_REQUEST);
        setSequenceNumber(sequenceNumber);
        setDriverFrontMute(speakerOutputMute[DRIVER_FRONT_MUTE_PARAMETER]);
        setPassengerFrontMute(speakerOutputMute[PASSENGER_FRONT_MUTE_PARAMETER]);
        setDriverRearMute(speakerOutputMute[DRIVER_REAR_MUTE_PARAMETER]);
        setPassengerRearMute(speakerOutputMute[PASSENGER_REAR_MUTE_PARAMETER]);
        setNaviControl(naviControl);
        setTelControl(telControl);
        setAlternateControl(alternateControl);
        fillData();
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[SEQUENCE_NUM_PARAMETER] = (byte) getSequenceNumber();
        data[OUTPUT_SPEAKER_MUTE_PARAMETER] =
                (byte) (((((((getDriverFrontMute()) << BITWISE_SHIFT_VALUE)
                        | getPassengerFrontMute()) << BITWISE_SHIFT_VALUE)
                        | getDriverRearMute()) << BITWISE_SHIFT_VALUE)
                        | getPassengerRearMute());

        data[NAVI_CONTROL_INTERRUPT_PARAMETER] =
                (byte) (((((((getNaviControl().getDriverFrontInterrupt()) << BITWISE_SHIFT_VALUE)
                        | getNaviControl().getPassengerFrontInterrupt()) << BITWISE_SHIFT_VALUE)
                        | getNaviControl().getDriverRearInterrupt()) << BITWISE_SHIFT_VALUE)
                        | getNaviControl().getPassengerRearInterrupt());
        data[NAVI_CONTROL_CAN_AMP_OUT_PARAMETER] =
                (byte) getNaviControl().getCanAmpOut();
        data[NAVI_CONTROL_PRIORITY_TYPE_PARAMETER] =
                (byte) getNaviControl().getPriorityType();
        data[NAVI_CONTROL_AUDIO_SOURCE_ID_PARAMETER] =
                (byte) getNaviControl().getAudioSourceId();
        data[NAVI_CONTROL_VOLUME_GROUP_PARAMETER] =
                (byte) getNaviControl().getVolumeGroup();

        data[TEL_CONTROL_INTERRUPT_PARAMETER] =
                (byte) (((((((getTelControl().getDriverFrontInterrupt()) << BITWISE_SHIFT_VALUE)
                        | getTelControl().getPassengerFrontInterrupt()) << BITWISE_SHIFT_VALUE)
                        | getTelControl().getDriverRearInterrupt()) << BITWISE_SHIFT_VALUE)
                        | getTelControl().getPassengerRearInterrupt());
        data[TEL_CONTROL_CAN_AMP_OUT_PARAMETER] =
                (byte) getTelControl().getCanAmpOut();
        data[TEL_CONTROL_PRIORITY_TYPE_PARAMETER] =
                (byte) getTelControl().getPriorityType();
        data[TEL_CONTROL_AUDIO_SOURCE_ID_PARAMETER] =
                (byte) getTelControl().getAudioSourceId();
        data[TEL_CONTROL_VOLUME_GROUP_PARAMETER] =
                (byte) getTelControl().getVolumeGroup();

        data[ALTERNATE_CONTROL_INTERRUPT_PARAMETER] =
                (byte) (((((((getAlternateControl().getDriverFrontInterrupt())
                        << BITWISE_SHIFT_VALUE)
                        | getAlternateControl().getPassengerFrontInterrupt())
                        << BITWISE_SHIFT_VALUE)
                        | getAlternateControl().getDriverRearInterrupt())
                        << BITWISE_SHIFT_VALUE)
                        | getAlternateControl().getPassengerRearInterrupt());
        data[ALTERNATE_CONTROL_CAN_AMP_OUT_PARAMETER] =
                (byte) getAlternateControl().getCanAmpOut();
        data[ALTERNATE_CONTROL_PRIORITY_TYPE_PARAMETER] =
                (byte) getAlternateControl().getPriorityType();
        data[ALTERNATE_CONTROL_AUDIO_SOURCE_ID_PARAMETER] =
                (byte) getAlternateControl().getAudioSourceId();
        data[ALTERNATE_CONTROL_VOLUME_GROUP_PARAMETER] =
                (byte) getAlternateControl().getVolumeGroup();
    }

    /**
     * Format Information Interrupt Request fields to String
     *
     * @return String with Information Interrupt Request log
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

    public String getEntertainmentOutputs() {
        return "" + entertainmentOutToChar(getDriverFrontMute())
                + entertainmentOutToChar(getPassengerFrontMute())
                + entertainmentOutToChar(getDriverRearMute())
                + entertainmentOutToChar(getPassengerRearMute());
    }

   /**
     * Format state of output speaker to char
     *
     * @param output state of output speaker
     * @return state of speaker like char
     */
    static char entertainmentOutToChar(int output) {
        char returnChar;
        switch (output) {
            case MUTE:
                returnChar = 'M';
                break;
            case UNMUTE:
                returnChar = 'U';
                break;
            case ATTENUATE:
                returnChar = 'A';
                break;
            case NO_CHANGE:
                returnChar = '-';
                break;
            default:
                returnChar = '?';
                break;
        }
        return returnChar;
    }
}
