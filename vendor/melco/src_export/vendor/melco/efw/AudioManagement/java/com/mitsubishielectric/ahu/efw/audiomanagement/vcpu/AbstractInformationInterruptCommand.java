/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;
import android.support.annotation.NonNull;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Abstract class for information interrupt request/response methods
 */
public abstract class AbstractInformationInterruptCommand extends AbstractSequenceNumberCommand {

    /**
     * Mute state for output speaker
     */
    public static final int UNMUTE = 0b00;
    public static final int MUTE = 0b01;
    public static final int ATTENUATE = 0b10;
    public static final int NO_CHANGE = 0b11;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    protected static final int DATA_SIZE = 17;

    /**
     * Index of {@link #mSequenceNumber} in data field from CpuCommand
     *
     * @see #data
     */
    protected static final int SEQUENCE_NUM_PARAMETER = 0;

    /**
     * Index of Speakers Output Mute in data field from CpuCommand
     *
     * @see #data
     *
     * Is formed using {@link #mDriverFrontMute}, {@link #mPassengerFrontMute},
     * {@link #mDriverRearMute}, {@link #mPassengerRearMute}
     */
    protected static final int OUTPUT_SPEAKER_MUTE_PARAMETER = 1;

    /**
     * Index of Speakers Output Interrupt for {@link #mNaviControl}
     * in data field from CpuCommand {@see #data}
     *
     * Is formed using {@link InfoControl#mDriverFrontInterrupt},
     * {@link InfoControl#mPassengerFrontInterrupt},
     * {@link InfoControl#mDriverRearInterrupt,
     * {@link InfoControl#mPassengerRearInterrupt}
     *
     * Set an output information of an interrupt sound is output from Navi control(INFO1)
     */
    protected static final int NAVI_CONTROL_INTERRUPT_PARAMETER = 2;

    /**
     * Index of {@link InfoControl#mCanAmpOut} for {@link #mNaviControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int NAVI_CONTROL_CAN_AMP_OUT_PARAMETER = 3;

    /**
     * Index of {@link InfoControl#mPriorityType} for {@link #mNaviControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int NAVI_CONTROL_PRIORITY_TYPE_PARAMETER = 4;

    /**
     * Index of {@link InfoControl#mAudioSourceId} for {@link #mNaviControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int NAVI_CONTROL_AUDIO_SOURCE_ID_PARAMETER = 5;

    /**
     * Index of {@link InfoControl#mVolumeGroup} for {@link #mNaviControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int NAVI_CONTROL_VOLUME_GROUP_PARAMETER = 6;

    /**
     * Index of Speakers Output Interrupt for {@link #mTelControl}
     * in data field from CpuCommand {@see #data}
     *
     * Is formed using {@link InfoControl#mDriverFrontInterrupt},
     * {@link InfoControl#mPassengerFrontInterrupt},
     * {@link InfoControl#mDriverRearInterrupt,
     * {@link InfoControl#mPassengerRearInterrupt}
     *
     * Set an output information of an interrupt sound is output from Tel control(INFO2)
     */
    protected static final int TEL_CONTROL_INTERRUPT_PARAMETER = 7;

    /**
     * Index of {@link InfoControl#mCanAmpOut} for {@link #mTelControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int TEL_CONTROL_CAN_AMP_OUT_PARAMETER = 8;

    /**
     * Index of {@link InfoControl#mPriorityType} for {@link #mTelControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int TEL_CONTROL_PRIORITY_TYPE_PARAMETER = 9;

    /**
     * Index of {@link InfoControl#mAudioSourceId} for {@link #mTelControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int TEL_CONTROL_AUDIO_SOURCE_ID_PARAMETER = 10;

    /**
     * Index of {@link InfoControl#mVolumeGroup} for {@link #mTelControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int TEL_CONTROL_VOLUME_GROUP_PARAMETER = 11;


    /**
     * Index of Speakers Output Interrupt for {@link #mAlternateControl}
     * in data field from CpuCommand {@see #data}
     *
     * Is formed using {@link InfoControl#mDriverFrontInterrupt},
     * {@link InfoControl#mPassengerFrontInterrupt},
     * {@link InfoControl#mDriverRearInterrupt,
     * {@link InfoControl#mPassengerRearInterrupt}
     *
     * Set an output information of an interrupt sound is output from Alternate control
     */
    protected static final int ALTERNATE_CONTROL_INTERRUPT_PARAMETER = 12;

    /**
     * Index of {@link InfoControl#mCanAmpOut} for {@link #mAlternateControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int ALTERNATE_CONTROL_CAN_AMP_OUT_PARAMETER = 13;

    /**
     * Index of {@link InfoControl#mPriorityType} for {@link #mAlternateControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int ALTERNATE_CONTROL_PRIORITY_TYPE_PARAMETER = 14;

    /**
     * Index of {@link InfoControl#mAudioSourceId} for {@link #mAlternateControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int ALTERNATE_CONTROL_AUDIO_SOURCE_ID_PARAMETER = 15;

    /**
     * Index of {@link InfoControl#mVolumeGroup} for {@link #mAlternateControl}
     * in data field from CpuCommand {@see #data}
     */
    protected static final int ALTERNATE_CONTROL_VOLUME_GROUP_PARAMETER = 16;

    /**
     * Bitwise shift value for formatting of Speaker mute state value and interrupt values
     */
    protected static final int BITWISE_SHIFT_VALUE = 2;

    /**
     * Set Mute/Attenaute of Background sound is output to Driver Front
     * see {@link #UNMUTE}, {@link #MUTE}, {@link #ATTENUATE}, {@link #NO_CHANGE}
     */
    private int mDriverFrontMute;

    /**
     * Set Mute/Attenaute of Background sound is output to Passanger Front
     * see {@link #UNMUTE}, {@link #MUTE}, {@link #ATTENUATE}, {@link #NO_CHANGE}
     */
    private int mPassengerFrontMute;

    /**
     * Set Mute/Attenaute of Background sound is output to Driver Rear
     * see {@link #UNMUTE}, {@link #MUTE}, {@link #ATTENUATE}, {@link #NO_CHANGE}
     */
    private int mDriverRearMute;

    /**
     * Set Mute/Attenaute of Background sound is output to Passenger Rear
     * see {@link #UNMUTE}, {@link #MUTE}, {@link #ATTENUATE}, {@link #NO_CHANGE}
     */
    private int mPassengerRearMute;

    /**
     * INFO1(NAVI)_Control
     */
    private InfoControl mNaviControl = new InfoControl();

    /**
     * INFO2(TEL)_Control
     */
    private InfoControl mTelControl = new InfoControl();

    /**
     * ALTERNATE_CONTROL
     */
    private InfoControl mAlternateControl = new InfoControl();

    /**
     * Get Driver Front Mute State
     *
     * @return Driver Front Mute State
     */
    @MuteState
    public int getDriverFrontMute() {
        return mDriverFrontMute;
    }

    /**
     * Set Driver Front Mute State
     *
     * @param driverFrontMute one of {@link #UNMUTE}, {@link #MUTE},
     *                        {@link #ATTENUATE}, {@link #NO_CHANGE}
     * @throws IllegalArgumentException in case of wrong value of DriverFrontMute
     */
    public void setDriverFrontMute(@MuteState int driverFrontMute) {
        switch (driverFrontMute) {
            case UNMUTE:
            case MUTE:
            case ATTENUATE:
            case NO_CHANGE:
                mDriverFrontMute = driverFrontMute;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("DriverFrontMute value can not be equal to [%d]",
                                driverFrontMute));
        }
    }

    /**
     * Get Passenger Front Mute State
     *
     * @return Passenger Front Mute State
     */
    @MuteState
    public int getPassengerFrontMute() {
        return mPassengerFrontMute;
    }

    /**
     * Set Passenger Front Mute State
     *
     * @param passengerFrontMute one of {@link #UNMUTE}, {@link #MUTE},
     *                           {@link #ATTENUATE},{@link #NO_CHANGE}
     * @throws IllegalArgumentException in case of wrong value of PassengerFrontMute
     */
    public void setPassengerFrontMute(@MuteState int passengerFrontMute) {
        switch (passengerFrontMute) {
            case UNMUTE:
            case MUTE:
            case ATTENUATE:
            case NO_CHANGE:
                mPassengerFrontMute = passengerFrontMute;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("PassengerFrontMute value can not be equal to [%d]",
                                passengerFrontMute));
        }
    }

    /**
     * Get Driver Rear Mute State
     *
     * @return Driver Rear Mute State
     */
    @MuteState
    public int getDriverRearMute() {
        return mDriverRearMute;
    }

    /**
     * Set Driver Rear Mute State
     *
     * @param driverRearMute one of {@link #UNMUTE}, {@link #MUTE},
     *                       {@link #ATTENUATE},{@link #NO_CHANGE}
     * @throws IllegalArgumentException in case of wrong value of DriverRearMute
     */
    public void setDriverRearMute(int driverRearMute) {
        switch (driverRearMute) {
            case UNMUTE:
            case MUTE:
            case ATTENUATE:
            case NO_CHANGE:
                mDriverRearMute = driverRearMute;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("DriverRearMute value can not be equal to [%d]",
                                driverRearMute));
        }
    }

    /**
     * Get Passenger Rear Mute
     *
     * @return Driver Rear Mute State
     */
    @MuteState
    public int getPassengerRearMute() {
        return mPassengerRearMute;
    }

    /**
     * Set Passenger Rear Mute
     *
     * @param passengerRearMute one of {@link #UNMUTE}, {@link #MUTE},
     *                          {@link #ATTENUATE},{@link #NO_CHANGE}
     * @throws IllegalArgumentException in case of wrong value of PassengerRearMute
     */
    public void setPassengerRearMute(int passengerRearMute) {
        switch (passengerRearMute) {
            case UNMUTE:
            case MUTE:
            case ATTENUATE:
            case NO_CHANGE:
                mPassengerRearMute = passengerRearMute;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("PassengerRearMute value can not be equal to [%d]",
                                passengerRearMute));
        }
    }

    /**
     * Get Navi Control object
     *
     * @return Navi Control object
     */
    public InfoControl getNaviControl() {
        return mNaviControl;
    }

    /**
     * Set Navi Control object
     *
     * @param naviControl Non Null InfoControl object (Navi control object)
     * @throws IllegalArgumentException in case of null Navi control object
     */
    public void setNaviControl(InfoControl naviControl) {
        if (naviControl == null) {
            throw new IllegalArgumentException("Navi control object can not be null");
        }
        mNaviControl = naviControl;
    }

    /**
     * Get Tel control object
     *
     * @return Tel control object
     */
    public InfoControl getTelControl() {
        return mTelControl;
    }

    /**
     * Set Tel control object
     *
     * @param telControl Non Null InfoControl object (Tel control object)
     * @throws IllegalArgumentException in case of null Tel control object
     */
    public void setTelControl(InfoControl telControl) {
        if (telControl == null) {
            throw new IllegalArgumentException("Tel control object can not be null");
        }
        mTelControl = telControl;
    }

    /**
     * Get Alternate control object
     *
     * @return Alternate control object
     */
    public InfoControl getAlternateControl() {
        return mAlternateControl;
    }

    /**
     * Set Alternate control object
     *
     * @param alternateControl Non Null InfoControl object (Alternate control object)
     * @throws IllegalArgumentException in case of null Alternate control object
     */
    public void setAlternateControl(InfoControl alternateControl) {
        if (alternateControl == null) {
            throw new IllegalArgumentException("Alternate control object can not be null");
        }
        mAlternateControl = alternateControl;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({UNMUTE, MUTE, ATTENUATE, NO_CHANGE})
    public @interface MuteState {
    }
}
