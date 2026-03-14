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
 * Source change start notification
 */
public final class SourceChangeStartNotification extends AbstractSequenceNumberCommand {

    /**
     * Values of type of notification
     */
    public static final int NOTIFY_START_SOURCE_CHANGE = 0x00;
    public static final int NOTIFY_END_PATH_CHANGE = 0x01;

    /**
     * Index of {@link #mSequenceNumber} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int SEQUENCE_NUM_PARAMETER = 0;

    /**
     * Index of {@link #mNotifyType} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int NOTIFY_TYPE_PARAMETER = 1;

    /**
     * Type of this notification
     * see {@link #NOTIFY_START_SOURCE_CHANGE} and {@link #NOTIFY_END_PATH_CHANGE}
     */
    private int mNotifyType;

    /**
     * Default constructor. Enables to subscribe for this response
     */
    public SourceChangeStartNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION);
    }

    /**
     * @throws IllegalArgumentException in case of wrong Sequence number or Notify type values
     */
    public SourceChangeStartNotification(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION);
            setSequenceNumber(command.data[SEQUENCE_NUM_PARAMETER] & 0xff);
            setNotifyType(command.data[NOTIFY_TYPE_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Get Type of notification
     *
     * @return Notify type
     */
    @NotifyType
    public int getNotifyType() {
        return mNotifyType;
    }

    /**
     * Set Type of notification
     *
     * @param notifyType notify type one of {@link #NOTIFY_START_SOURCE_CHANGE},
     *                   {@link #NOTIFY_END_PATH_CHANGE}
     * @throws IllegalArgumentException in case of wrong Notify type value
     */
    public void setNotifyType(@NotifyType int notifyType) {
        if ((notifyType < NOTIFY_START_SOURCE_CHANGE) || (notifyType > NOTIFY_END_PATH_CHANGE)) {
            throw new IllegalArgumentException(
                    String.format("Notify type value can not be equal to [%d]",
                            notifyType));
        }
        mNotifyType = notifyType;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({NOTIFY_END_PATH_CHANGE, NOTIFY_START_SOURCE_CHANGE})
    public @interface NotifyType {

    }
}
