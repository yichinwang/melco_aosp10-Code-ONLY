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
 * CANMute state getting response
 * Information message for notifying a current CANMute state
 */
public final class CanMuteStateGettingResponse extends AbstractCommand {

    /**
     * Mute state values
     */
    public static final int MUTE_STATE_OFF = 0x00;
    public static final int MUTE_STATE_ON = 0x01;

    private static final int COMMAND_SIZE = 3;

    /**
     * Index of {@link #mFleetVehicleMute} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int FLEET_VEHICLE_MUTE_PARAMETER = 0;

    /**
     * Index of {@link #mKeySenseEntertainmentMute} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int KEY_SENSE_ENTERTAINMENT_MUTE_PARAMETER = 1;

    /**
     * Index of {@link #mReverseMute} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int REVERSE_MUTE_PARAMETER = 2;

    /**
     * Mute state of FleetVehicleMute ( $VSIMMuteReq$ )
     * see {@link #MUTE_STATE_OFF} and {@link #MUTE_STATE_ON}
     * {@link #MUTE_STATE_OFF} by default
     */
    private int mFleetVehicleMute;

    /**
     * Mute state of KeySenseEntertainmentMute ( $SBRMuteReq$ )
     * see {@link #MUTE_STATE_OFF} and {@link #MUTE_STATE_ON}
     * {@link #MUTE_STATE_OFF} by default
     */
    private int mKeySenseEntertainmentMute;

    /**
     * Mute state of mReverseMute.
     * Enable only for AtlMi arch, when Reverse_Mute_Enable(PROXI) in Reverse gear
     * see {@link #MUTE_STATE_OFF} and {@link #MUTE_STATE_ON}
     * {@link #MUTE_STATE_OFF} by default
     */
    private int mReverseMute;

    /**
     * Default constructor. Enables to subscribe for this response
     */
    public CanMuteStateGettingResponse() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_CANMUTE_STATE_GETTING_RESPONSE);
    }

    /**
     * Creates new CanMuteStateGettingResponse
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong value of FleetVehicleMute or
     *                                  KeySenseEntertainmentMute
     */
    public CanMuteStateGettingResponse(@NonNull CpuCommand command) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_CANMUTE_STATE_GETTING_RESPONSE);
        // FleetVehicleMute and KeySenseEntertainmentMute only for P-NET
        // ReverseMute only for AtlMi
        switch (command.data.length) {
            case 1:
                setReverseMute(command.data[0] & 0xff);
                break;
            case 2:
                setFleetVehicleMute(command.data[FLEET_VEHICLE_MUTE_PARAMETER] & 0xff);
                setKeySenseEntertainmentMute(
                        command.data[KEY_SENSE_ENTERTAINMENT_MUTE_PARAMETER] & 0xff);
                break;
            case 3:
                setFleetVehicleMute(command.data[FLEET_VEHICLE_MUTE_PARAMETER] & 0xff);
                setKeySenseEntertainmentMute(
                        command.data[KEY_SENSE_ENTERTAINMENT_MUTE_PARAMETER] & 0xff);
                setReverseMute(command.data[REVERSE_MUTE_PARAMETER] & 0xff);
                break;
            default:
                invalidate();
                setErrorMsg(String.format("Invalid CpuCommand size: [%d]", command.data.length));
        }
    }

    /**
     * Get Mute state of FleetVehicleMute
     *
     * @return Mute state of FleetVehicleMute
     */
    @MuteState
    public int getFleetVehicleMute() {
        return mFleetVehicleMute;
    }

    /**
     * Set Mute state of FleetVehicleMute
     *
     * @param fleetVehicleMute Mute state of FleetVehicleMute one of
     *                         {@link #MUTE_STATE_OFF} or {@link #MUTE_STATE_ON}
     * @throws IllegalArgumentException in case of wrong FleetVehicleMute value
     */
    public void setFleetVehicleMute(@MuteState int fleetVehicleMute) {
        if ((fleetVehicleMute != MUTE_STATE_OFF) && (fleetVehicleMute
                != MUTE_STATE_ON)) {
            throw new IllegalArgumentException(
                    String.format("FleetVehicleMute value can not be equal to [%d]",
                            fleetVehicleMute));
        }
        mFleetVehicleMute = fleetVehicleMute;
    }

    /**
     * Get Mute state of ReverseMute
     *
     * @return Mute state of ReverseMute
     */
    @MuteState
    public int getReverseMute() {
        return mReverseMute;
    }

    /**
     * Set Mute state of ReverseMute
     *
     * @param reverseMute Mute state of ReverseMute one of
     *                         {@link #MUTE_STATE_OFF} or {@link #MUTE_STATE_ON}
     * @throws IllegalArgumentException in case of wrong ReverseMute value
     */
    public void setReverseMute(@MuteState int reverseMute) {
        if ((reverseMute != MUTE_STATE_OFF) && (reverseMute
                != MUTE_STATE_ON)) {
            throw new IllegalArgumentException(
                    String.format("ReverseMute value can not be equal to [%d]",
                            reverseMute));
        }
        mReverseMute = reverseMute;
    }

    /**
     * Get Mute state of KeySenseEntertainmentMute
     *
     * @return Mute state of KeySenseEntertainmentMute
     */
    @MuteState
    public int getKeySenseEntertainmentMute() {
        return mKeySenseEntertainmentMute;
    }

    /**
     * Set Mute state of KeySenseEntertainmentMute
     *
     * @param keySenseEntertainmentMute Mute state of KeySenseEntertainmentMute one of
     *                                  {@link #MUTE_STATE_OFF} or {@link #MUTE_STATE_ON}
     * @throws IllegalArgumentException in case of wrong KeySenseEntertainmentMute value
     */
    public void setKeySenseEntertainmentMute(@MuteState int keySenseEntertainmentMute) {
        if ((keySenseEntertainmentMute != MUTE_STATE_OFF) && (keySenseEntertainmentMute
                != MUTE_STATE_ON)) {
            throw new IllegalArgumentException(
                    String.format("KeySenseEntertainmentMute value can not be equal to [%d]",
                            keySenseEntertainmentMute));
        }
        mKeySenseEntertainmentMute = keySenseEntertainmentMute;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MUTE_STATE_ON, MUTE_STATE_OFF})
    public @interface MuteState {
    }
}
