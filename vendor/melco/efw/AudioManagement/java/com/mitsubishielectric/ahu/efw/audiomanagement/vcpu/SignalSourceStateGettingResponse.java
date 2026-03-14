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
 * Signal source state getting response
 * Information message for notifying a current Signal Source state
 */
public final class SignalSourceStateGettingResponse extends AbstractCommand {

    /**
     * Value of Signal Source status
     */
    public static final int SIGNAL_SOURCE_STATUS_DEACTIVE = 0x00;
    public static final int SIGNAL_SOURCE_STATUS_ACTIVE = 0x01;

    /**
     * Index of {@link #mSignalSourceStatus} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int SIGNAL_SOURCE_STATUS_PARAMETER = 0;

    /**
     * Status of Signal Source
     * see {@link #SIGNAL_SOURCE_STATUS_DEACTIVE} and {@link #SIGNAL_SOURCE_STATUS_ACTIVE}
     */
    private int mSignalSourceStatus;

    /**
     * Default constructor. Enables to subscribe for this response
     */
    public SignalSourceStateGettingResponse() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_STATE_GETTING_RESPONSE);
    }

    /**
     * Creates SignalSourceStateGettingResponse
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong value of signal source status
     */
    public SignalSourceStateGettingResponse(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SIGNAL_SOURCE_STATE_GETTING_RESPONSE);
            setSignalSourceStatus(command.data[SIGNAL_SOURCE_STATUS_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Get Signal Source status
     *
     * @return Signal Source status
     */
    @SignalSourceStatus
    public int getSignalSourceStatus() {
        return mSignalSourceStatus;
    }

    /**
     * Set Signal Source status
     *
     * @param signalSourceStatus Signal Source status one of
     *                           {@link #SIGNAL_SOURCE_STATUS_DEACTIVE}
     *                           {@link #SIGNAL_SOURCE_STATUS_ACTIVE}
     * @throws IllegalArgumentException in case of wrong Signal source status value
     */
    public void setSignalSourceStatus(@SignalSourceStatus int signalSourceStatus) {
        if ((signalSourceStatus != SIGNAL_SOURCE_STATUS_ACTIVE) && (signalSourceStatus
                != SIGNAL_SOURCE_STATUS_DEACTIVE)) {
            throw new IllegalArgumentException(
                    String.format("Signal source status value can not be equal to [%d]",
                            signalSourceStatus));
        }
        mSignalSourceStatus = signalSourceStatus;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({SIGNAL_SOURCE_STATUS_ACTIVE, SIGNAL_SOURCE_STATUS_DEACTIVE})
    public @interface SignalSourceStatus {

    }
}
