/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * CANMute change notification
 * Information message for notifying Mute state change by CAN signal
 */
public final class CanMuteChangeNotification extends AbstractCommand {

    /**
     * Values of CAN signal type
     */
    public static final int CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE = 0x00;
    public static final int CAN_SIGNAL_TYPE_KEY_SENSE_ENTERTAINMENT_MUTE = 0x01;
    public static final int CAN_SIGNAL_TYPE_REVERSE_MUTE = 0x02;

    /**
     * Mute state values
     */
    public static final int MUTE_STATE_OFF = 0x00;
    public static final int MUTE_STATE_ON = 0x01;

    /**
     * Index of {@link #mCanSignalType} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int CAN_SIGNAL_TYPE_PARAMETER = 0;

    /**
     * Index of {@link #mMuteStatus} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int MUTE_STATUS_PARAMETER = 1;

    /**
     * Type of CAN signal
     * see {@link #CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE} and
     * {@link #CAN_SIGNAL_TYPE_KEY_SENSE_ENTERTAINMENT_MUTE}
     */
    private int mCanSignalType;

    /**
     * Mute status
     * see {@link #MUTE_STATE_OFF} and {@link #MUTE_STATE_ON}
     */
    private int mMuteStatus;

    /**
     * Default constructor. Enables to subscribe for this notification
     */
    public CanMuteChangeNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION);
    }

    /**
     * Creates new CanMuteChangeNotification
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException n case of wrong CAN signal type or Mute status value
     */
    public CanMuteChangeNotification(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_CANMUTE_CHANGE_NOTIFICATION);
            setCanSignalType(command.data[CAN_SIGNAL_TYPE_PARAMETER] & 0xff);
            setMuteStatus(command.data[MUTE_STATUS_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Get Type of CAN signal
     *
     * @return Type of CAN signal
     */
    @CanSignalType
    public int getCanSignalType() {
        return mCanSignalType;
    }

    /**
     * Set Type of CAN signal
     *
     * @param canSignalType Type of CAN signal one of {@link #CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE},
     *                      {@link #CAN_SIGNAL_TYPE_KEY_SENSE_ENTERTAINMENT_MUTE}
     *                      {@link #CAN_SIGNAL_TYPE_REVERSE_MUTE}
     * @throws IllegalArgumentException in case of wrong CAN signal type value
     */
    public void setCanSignalType(@CanSignalType int canSignalType) {
        if ((canSignalType < CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE) || (canSignalType
                > CAN_SIGNAL_TYPE_REVERSE_MUTE)) {
            throw new IllegalArgumentException(
                    String.format("CAN signal type value can not be equal to [%d]",
                            canSignalType));
        }
        mCanSignalType = canSignalType;
    }

    /**
     * Get Mute status
     *
     * @return Mute status value
     */
    @MuteState
    public int getMuteStatus() {
        return mMuteStatus;
    }

    /**
     * Set Mute status
     *
     * @param muteStatus Mute status one of {@link #MUTE_STATE_OFF} or {@link #MUTE_STATE_ON}
     * @throws IllegalArgumentException in case of wrong Mute status value
     */
    public void setMuteStatus(@MuteState int muteStatus) {
        if ((muteStatus != MUTE_STATE_OFF) && (muteStatus != MUTE_STATE_ON)) {
            throw new IllegalArgumentException(
                    String.format("Mute status value can not be equal to [%d]",
                            muteStatus));
        }
        mMuteStatus = muteStatus;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({CAN_SIGNAL_TYPE_KEY_SENSE_ENTERTAINMENT_MUTE, CAN_SIGNAL_TYPE_FLEET_VEHICLE_MUTE,
            CAN_SIGNAL_TYPE_REVERSE_MUTE})
    public @interface CanSignalType {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MUTE_STATE_ON, MUTE_STATE_OFF})
    public @interface MuteState {
    }
}
