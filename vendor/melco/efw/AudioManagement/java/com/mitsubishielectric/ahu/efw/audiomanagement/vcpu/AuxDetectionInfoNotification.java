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
 * AUX detection info notification
 * This message is notified if AUX Jack is connected or disconnected.
 */
public final class AuxDetectionInfoNotification extends AbstractCommand {

    /**
     * AUX detection info values
     */
    public static final int AUX_DISCONNECTED = 0x00;
    public static final int AUX_CONNECTED = 0x01;

    /**
     * Index of {@link #mAuxDetectionInfo} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int AUX_DETECTION_INFO_PARAMETER = 0;

    /**
     * AUX detection info
     * see {@link #AUX_DISCONNECTED}, {@link #AUX_CONNECTED}
     */
    private int mAuxDetectionInfo;

    /**
     * Default constructor. Enables to subscribe for this notification
     */
    public AuxDetectionInfoNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_AUX_DETECTION_INFO_NOTIFICATION);
    }

    /**
     * Creates new AuxDetectionInfoNotification
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong AUX detection info value
     */
    public AuxDetectionInfoNotification(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_AUX_DETECTION_INFO_NOTIFICATION);
            setAuxDetectionInfo(command.data[AUX_DETECTION_INFO_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Get AUX detection info
     *
     * @return AUX detection info
     */
    @AuxDetection
    public int getAuxDetectionInfo() {
        return mAuxDetectionInfo;
    }

    /**
     * Set AUX detection info
     *
     * @param auxDetectionInfo AUX detection info
     *                         one of {@link #AUX_DISCONNECTED}, {@link #AUX_CONNECTED}
     * @throws IllegalArgumentException in case of wrong AUX detection info value
     */
    public void setAuxDetectionInfo(@AuxDetection int auxDetectionInfo) {
        if ((auxDetectionInfo != AUX_CONNECTED) && (auxDetectionInfo != AUX_DISCONNECTED)) {
            throw new IllegalArgumentException(
                    String.format("AUX detection info value can not be equal to [%d]",
                            auxDetectionInfo));
        }
        mAuxDetectionInfo = auxDetectionInfo;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AUX_DISCONNECTED, AUX_CONNECTED})
    public @interface AuxDetection {
    }
}
