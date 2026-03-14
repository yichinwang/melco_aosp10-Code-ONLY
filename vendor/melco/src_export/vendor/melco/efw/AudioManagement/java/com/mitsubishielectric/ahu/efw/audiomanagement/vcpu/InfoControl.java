/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Data layout of INFO1, INFO2 and ALTERNATE control
 */
public final class InfoControl {

    /**
     * Values of Interrupt
     */
    public static final int INTERRUPT_SOUND_IS_NOT_OUTPUT = 0b00;
    public static final int INTERRUPT_SOUND_IS_OUTPUT = 0b01;
    public static final int INTERRUPT_NO_CHANGE = 0b11;

    /**
     * Values of CAN_AMP_OUT
     */
    public static final int CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT = 0x00;
    public static final int CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_ENT = 0x01;
    public static final int CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1 = 0x02;
    public static final int CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2 = 0x03;

    /**
     * Values of Priority
     */
    public static final int PRIORITY_TYPE_ECALL = 0x02;
    public static final int PRIORITY_TYPE_VR = 0x03;
    public static final int PRIORITY_TYPE_HFP_CALL_RCALL = 0x04;
    public static final int PRIORITY_TYPE_NAV = 0x05;
    public static final int PRIORITY_TYPE_APP_TTS = 0x06;
    public static final int PRIORITY_TYPE_ENTERTAINMENT = 0x11;

    /**
     * Bitwise shift
     */
    public static final int DRIVER_REAR_SHIFT = 2;
    public static final int PASSENGER_FRONT_SHIFT = 4;
    public static final int DRIVER_FRONT_SHIFT = 6;

    /**
     * Binary mask for speakers
     */
    public static final int DRIVER_FRONT_MASK = 0b11000000;
    public static final int DRIVER_REAR_MASK = 0b1100;
    public static final int PASSENGER_FRONT_MASK = 0b110000;
    public static final int PASSENGER_REAR_MASK = 0b11;

    /**
     * Values of Volume Group
     */
    public static final int VOLUME_GROUP_ENTERTAINMENT = 0x00;
    public static final int VOLUME_GROUP_NAVIGATION = 0x01;
    public static final int VOLUME_GROUP_TEL = 0x02;
    public static final int VOLUME_GROUP_VR = 0x03;
    public static final int VOLUME_GROUP_RINGTONE = 0x04;

    /**
     * Index of {@link #mDriverFrontInterrupt} in speakerOutputInterrupt from constructor
     *
     * @see #InfoControl(int[], int, int, int, int)
     */
    private static final int DRIVER_FRONT_INTERRUPT_PARAMETER = 0;

    /**
     * Index of {@link #mPassengerFrontInterrupt} in speakerOutputInterrupt from constructor
     *
     * @see #InfoControl(int[], int, int, int, int)
     */
    private static final int PASSENGER_FRONT_INTERRUPT_PARAMETER = 1;

    /**
     * Index of {@link #mDriverRearInterrupt} in speakerOutputInterrupt from constructor
     *
     * @see #InfoControl(int[], int, int, int, int)
     */
    private static final int DRIVER_REAR_INTERRUPT_PARAMETER = 2;

    /**
     * Index of {@link #mPassengerRearInterrupt} in speakerOutputInterrupt from constructor
     *
     * @see #InfoControl(int[], int, int, int, int)
     */
    private static final int PASSENGER_REAR_INTERRUPT_PARAMETER = 3;

    /**
     * Driver Front interrupt
     * see {@link #INTERRUPT_SOUND_IS_NOT_OUTPUT}, {@link #INTERRUPT_SOUND_IS_OUTPUT},
     * {@link #INTERRUPT_NO_CHANGE}
     */
    private int mDriverFrontInterrupt;

    /**
     * Passenger Front Interrupt
     * see {@link #INTERRUPT_SOUND_IS_NOT_OUTPUT}, {@link #INTERRUPT_SOUND_IS_OUTPUT},
     * {@link #INTERRUPT_NO_CHANGE}
     */
    private int mPassengerFrontInterrupt;

    /**
     * Driver Rear interrupt
     * see {@link #INTERRUPT_SOUND_IS_NOT_OUTPUT}, {@link #INTERRUPT_SOUND_IS_OUTPUT},
     * {@link #INTERRUPT_NO_CHANGE}
     */
    private int mDriverRearInterrupt;

    /**
     * Passenger Rear Interrupt
     * see {@link #INTERRUPT_SOUND_IS_NOT_OUTPUT}, {@link #INTERRUPT_SOUND_IS_OUTPUT},
     * {@link #INTERRUPT_NO_CHANGE}
     */
    private int mPassengerRearInterrupt;

    /**
     * CAN_AMP_Out
     * see {@link #CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT}, {@link #CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_ENT},
     * {@link #CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1}, {@link #CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2}
     */
    private int mCanAmpOut;

    /**
     * Priority Type
     * see {@link #PRIORITY_TYPE_ECALL}, {@link #PRIORITY_TYPE_VR},
     * {@link #PRIORITY_TYPE_HFP_CALL_RCALL}, {@link #PRIORITY_TYPE_NAV},
     * {@link #PRIORITY_TYPE_APP_TTS}, {@link #PRIORITY_TYPE_ENTERTAINMENT}
     */
    private int mPriorityType;

    /**
     * AudioSourceID
     */
    private int mAudioSourceId;

    /**
     * Volume group
     * see {@link #VOLUME_GROUP_ENTERTAINMENT}, {@link #VOLUME_GROUP_NAVIGATION},
     * {@link #VOLUME_GROUP_TEL}, {@link #VOLUME_GROUP_VR}, {@link #VOLUME_GROUP_RINGTONE}
     */
    private int mVolumeGroup;

    /**
     * Default constructor.
     */
    public InfoControl() {
    }

    /**
     * Create new info control. With custom interrupts value
     *
     * @param interrupts    interrupts will formatted using masks
     * @param canAmpOut     CAN_AMP_Out
     * @param priorityType  priority type
     * @param audioSourceId AudioSourceId
     * @param volumeGroup   VolumeGroup
     * @throws IllegalArgumentException in case of wrong values of parameters
     */
    public InfoControl(int interrupts, @CanAmpOutSound int canAmpOut,
            @PriorityType int priorityType, int audioSourceId,
            @VolumeGroup int volumeGroup) {
        this(new int[]{(interrupts & DRIVER_FRONT_MASK) >> DRIVER_FRONT_SHIFT,
                        (interrupts & PASSENGER_FRONT_MASK) >> PASSENGER_FRONT_SHIFT,
                        (interrupts & DRIVER_REAR_MASK) >> DRIVER_REAR_SHIFT,
                        interrupts & PASSENGER_REAR_MASK}, canAmpOut, priorityType,
                audioSourceId, volumeGroup);
    }

    /**
     * Create new info control. With interrupts values by default (equals
     * INTERRUPT_SOUND_IS_NOT_OUTPUT)
     *
     * @param canAmpOut     CAN_AMP_Out
     * @param priorityType  priority type
     * @param audioSourceId AudioSourceId
     * @param volumeGroup   VolumeGroup
     * @throws IllegalArgumentException in case of wrong values of parameters
     */
    public InfoControl(@CanAmpOutSound int canAmpOut, @PriorityType int priorityType,
            int audioSourceId, @VolumeGroup int volumeGroup) {
        this(new int[]{INTERRUPT_SOUND_IS_NOT_OUTPUT,
                        INTERRUPT_SOUND_IS_NOT_OUTPUT,
                        INTERRUPT_SOUND_IS_NOT_OUTPUT,
                        INTERRUPT_SOUND_IS_NOT_OUTPUT}, canAmpOut,
                priorityType, audioSourceId, volumeGroup);
    }

    /**
     * Create new info control
     *
     * @param speakerOutputInterrupt Driver/Passenger Front/Rear interrupt
     * @param canAmpOut              CAN_AMP_Out
     * @param priorityType           priority type
     * @param audioSourceId          AudioSourceId
     * @param volumeGroup            VolumeGroup
     * @throws IllegalArgumentException in case of wrong values of parameters
     */
    public InfoControl(int[] speakerOutputInterrupt, @CanAmpOutSound int canAmpOut,
            @PriorityType int priorityType, int audioSourceId, @VolumeGroup int volumeGroup) {
        setDriverFrontInterrupt(
                speakerOutputInterrupt[DRIVER_FRONT_INTERRUPT_PARAMETER]);
        setPassengerFrontInterrupt(
                speakerOutputInterrupt[PASSENGER_FRONT_INTERRUPT_PARAMETER]);
        setDriverRearInterrupt(
                speakerOutputInterrupt[DRIVER_REAR_INTERRUPT_PARAMETER]);
        setPassengerRearInterrupt(
                speakerOutputInterrupt[PASSENGER_REAR_INTERRUPT_PARAMETER]);
        setCanAmpOut(canAmpOut);
        setPriorityType(priorityType);
        setAudioSourceId(audioSourceId);
        setVolumeGroup(volumeGroup);
    }

    /**
     * Get Driver Front interrupt
     *
     * @return Driver Front interrupt
     */
    @Interrupt
    public int getDriverFrontInterrupt() {
        return mDriverFrontInterrupt;
    }

    /**
     * Set Driver Front interrupt
     *
     * @param driverFrontInterrupt Driver Front interrupt one of
     *                             {@link #INTERRUPT_SOUND_IS_NOT_OUTPUT},
     *                             {@link #INTERRUPT_SOUND_IS_OUTPUT},
     *                             {@link #INTERRUPT_NO_CHANGE}
     * @throws IllegalArgumentException in case of wrong value of DriverFrontInterrupt
     */
    public void setDriverFrontInterrupt(@Interrupt int driverFrontInterrupt) {
        if ((driverFrontInterrupt != INTERRUPT_SOUND_IS_NOT_OUTPUT) && (driverFrontInterrupt
                != INTERRUPT_SOUND_IS_OUTPUT) && (driverFrontInterrupt
                != INTERRUPT_NO_CHANGE)) {
            throw new IllegalArgumentException(
                    String.format("DriverFrontInterrupt value can not be equal to [%d]",
                            driverFrontInterrupt));
        }
        mDriverFrontInterrupt = driverFrontInterrupt;
    }

    /**
     * Get Passenger Front Interrupt
     *
     * @return Passenger Front Interrupt
     */
    @Interrupt
    public int getPassengerFrontInterrupt() {
        return mPassengerFrontInterrupt;
    }

    /**
     * Set Passenger Front Interrupt
     *
     * @param passengerFrontInterrupt Passenger Front Interrupt one of
     *                                {@link #INTERRUPT_SOUND_IS_NOT_OUTPUT},
     *                                {@link #INTERRUPT_SOUND_IS_OUTPUT},
     *                                {@link #INTERRUPT_NO_CHANGE}
     * @throws IllegalArgumentException in case of wrong value of PassengerFrontInterrupt
     */
    public void setPassengerFrontInterrupt(@Interrupt int passengerFrontInterrupt) {
        if ((passengerFrontInterrupt != INTERRUPT_SOUND_IS_NOT_OUTPUT) && (passengerFrontInterrupt
                != INTERRUPT_SOUND_IS_OUTPUT) && (passengerFrontInterrupt
                != INTERRUPT_NO_CHANGE)) {
            throw new IllegalArgumentException(
                    String.format("PassengerFrontInterrupt value can not be equal to [%d]",
                            passengerFrontInterrupt));
        }
        mPassengerFrontInterrupt = passengerFrontInterrupt;
    }

    /**
     * Get Set Driver Rear Interrupt
     *
     * @return Driver Rear Interrupt
     */
    @Interrupt
    public int getDriverRearInterrupt() {
        return mDriverRearInterrupt;
    }

    /**
     * Set Driver Rear Interrupt
     *
     * @param driverRearInterrupt Driver Rear Interrupt one of
     *                            {@link #INTERRUPT_SOUND_IS_NOT_OUTPUT},
     *                            {@link #INTERRUPT_SOUND_IS_OUTPUT},
     *                            {@link #INTERRUPT_NO_CHANGE}
     * @throws IllegalArgumentException in case of wrong value of DriverRearInterrupt
     */
    public void setDriverRearInterrupt(@Interrupt int driverRearInterrupt) {
        if ((driverRearInterrupt != INTERRUPT_SOUND_IS_NOT_OUTPUT) && (driverRearInterrupt
                != INTERRUPT_SOUND_IS_OUTPUT) && (driverRearInterrupt
                != INTERRUPT_NO_CHANGE)) {
            throw new IllegalArgumentException(
                    String.format("DriverRearInterrupt value can not be equal to [%d]",
                            driverRearInterrupt));
        }
        mDriverRearInterrupt = driverRearInterrupt;
    }

    /**
     * Get Passenger Rear Interrupt
     *
     * @return Passenger Rear Interrupt
     */
    @Interrupt
    public int getPassengerRearInterrupt() {
        return mPassengerRearInterrupt;
    }

    /**
     * Set Passenger Rear Interrupt
     *
     * @param passengerRearInterrupt Passenger Rear Interrupt one of
     *                               {@link #INTERRUPT_SOUND_IS_NOT_OUTPUT},
     *                               {@link #INTERRUPT_SOUND_IS_OUTPUT},
     *                               {@link #INTERRUPT_NO_CHANGE}
     * @throws IllegalArgumentException in case of wrong value of PassengerRearInterrupt
     */
    public void setPassengerRearInterrupt(@Interrupt int passengerRearInterrupt) {
        if ((passengerRearInterrupt != INTERRUPT_SOUND_IS_NOT_OUTPUT) && (passengerRearInterrupt
                != INTERRUPT_SOUND_IS_OUTPUT) && (passengerRearInterrupt
                != INTERRUPT_NO_CHANGE)) {
            throw new IllegalArgumentException(
                    String.format("PassengerRearInterrupt value can not be equal to [%d]",
                            passengerRearInterrupt));
        }
        mPassengerRearInterrupt = passengerRearInterrupt;
    }

    /**
     * Get Can Amp Out
     *
     * @return Can Amp Out
     */
    @CanAmpOutSound
    public int getCanAmpOut() {
        return mCanAmpOut;
    }

    /**
     * Set Can Amp Out
     *
     * @param canAmpOut Can Amp Out one of {@link #CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT},
     *                  {@link #CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_ENT},
     *                  {@link #CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1},
     *                  {@link #CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2}
     * @throws IllegalArgumentException in case of wrong value of CanAmpOut
     */
    public void setCanAmpOut(@CanAmpOutSound int canAmpOut) {
        switch (canAmpOut) {
            case CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT:
            case CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_ENT:
            case CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1:
            case CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2:
                mCanAmpOut = canAmpOut;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("CanAmpOut value can not be equal to [%d]",
                                canAmpOut));
        }
    }

    /**
     * Get Priority Type
     *
     * @return Priority Type
     */
    @PriorityType
    public int getPriorityType() {
        return mPriorityType;
    }

    /**
     * Set Priority Type
     *
     * @param priorityType Priority Type one of
     *                     {@link #PRIORITY_TYPE_ECALL}, {@link #PRIORITY_TYPE_VR},
     *                     {@link #PRIORITY_TYPE_HFP_CALL_RCALL}, {@link #PRIORITY_TYPE_NAV},
     *                     {@link #PRIORITY_TYPE_APP_TTS}, {@link #PRIORITY_TYPE_ENTERTAINMENT}
     * @throws IllegalArgumentException in case of wrong value of Priority type
     */
    public void setPriorityType(@PriorityType int priorityType) {
        switch (priorityType) {
            case PRIORITY_TYPE_ECALL:
            case PRIORITY_TYPE_VR:
            case PRIORITY_TYPE_HFP_CALL_RCALL:
            case PRIORITY_TYPE_NAV:
            case PRIORITY_TYPE_APP_TTS:
            case PRIORITY_TYPE_ENTERTAINMENT:
                mPriorityType = priorityType;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("Priority type value can not be equal to [%d]",
                                priorityType));
        }
    }

    /**
     * Get Audio Source ID
     *
     * @return AudioSourceID
     */
    public int getAudioSourceId() {
        return mAudioSourceId;
    }

    /**
     * Set Audio Source ID
     *
     * @param audioSourceId AudioSourceID
     */
    public void setAudioSourceId(int audioSourceId) {
        mAudioSourceId = audioSourceId;
    }

    /**
     * Get Volume Group
     *
     * @return Volume Group
     */
    @VolumeGroup
    public int getVolumeGroup() {
        return mVolumeGroup;
    }

    /**
     * Set Volume Group
     *
     * @param volumeGroup volume group one of  {@link #VOLUME_GROUP_ENTERTAINMENT},
     *                    {@link #VOLUME_GROUP_NAVIGATION},{@link #VOLUME_GROUP_TEL},
     *                    {@link #VOLUME_GROUP_VR}, {@link #VOLUME_GROUP_RINGTONE}
     * @throws IllegalArgumentException in case of wrong value of Volume group
     */
    public void setVolumeGroup(@VolumeGroup int volumeGroup) {
        switch (volumeGroup) {
            case VOLUME_GROUP_ENTERTAINMENT:
            case VOLUME_GROUP_NAVIGATION:
            case VOLUME_GROUP_TEL:
            case VOLUME_GROUP_VR:
            case VOLUME_GROUP_RINGTONE:
                mVolumeGroup = volumeGroup;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("Volume group value can not be equal to [%d]",
                                volumeGroup));
        }
    }

    @Override
    public String toString() {
        return "" + interruptOutToChar(mDriverFrontInterrupt)
                + interruptOutToChar(mPassengerFrontInterrupt)
                + interruptOutToChar(mDriverRearInterrupt)
                + interruptOutToChar(mPassengerRearInterrupt)
                + " CAN:" + outputCANToChar(mCanAmpOut)
                + " Pr:" + mPriorityType
                + " Id:" + mAudioSourceId
                + " VG:" + mVolumeGroup;
    }

    private static char interruptOutToChar(int output) {
        char returnChar;
        switch (output) {
            case INTERRUPT_SOUND_IS_NOT_OUTPUT:
                returnChar = 'M';
                break;
            case INTERRUPT_SOUND_IS_OUTPUT:
                returnChar = 'U';
                break;
            case INTERRUPT_NO_CHANGE:
                returnChar = '-';
                break;
            default:
                returnChar = '?';
                break;
        }
        return returnChar;
    }

    private static String outputCANToChar(int canAmpOut) {
        String returnString;
        switch (canAmpOut) {
            case CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT:
                returnString = "MUTE ";
                break;
            case CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_ENT:
                returnString = "ENT  ";
                break;
            case CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1:
                returnString = "INFO1";
                break;
            case CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2:
                returnString = "INFO2";
                break;
            default:
                returnString = "?    ";
                break;
        }
        return returnString;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({INTERRUPT_NO_CHANGE, INTERRUPT_SOUND_IS_OUTPUT, INTERRUPT_SOUND_IS_NOT_OUTPUT})
    public @interface Interrupt {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT, CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_ENT,
            CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO1, CAN_AMP_OUT_SOUND_IS_OUTPUT_TO_INFO2})
    public @interface CanAmpOutSound {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({PRIORITY_TYPE_ECALL, PRIORITY_TYPE_VR, PRIORITY_TYPE_HFP_CALL_RCALL, PRIORITY_TYPE_NAV,
            PRIORITY_TYPE_APP_TTS, PRIORITY_TYPE_ENTERTAINMENT})
    public @interface PriorityType {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({VOLUME_GROUP_ENTERTAINMENT, VOLUME_GROUP_NAVIGATION, VOLUME_GROUP_TEL,
            VOLUME_GROUP_VR, VOLUME_GROUP_RINGTONE})
    public @interface VolumeGroup {
    }
}
