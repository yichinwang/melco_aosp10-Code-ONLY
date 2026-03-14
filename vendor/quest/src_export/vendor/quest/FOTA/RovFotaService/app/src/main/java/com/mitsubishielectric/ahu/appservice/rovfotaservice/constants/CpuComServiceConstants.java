/**
 * @file CpuComServiceConstants.java
 * @brief This class provides constants for cpu com service.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.constants;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @breif This class contains constants requires for the cpu com service interface.
 */
public class CpuComServiceConstants {

    /**
     * Constants to define Rov update status
     */
    @IntDef({
            RovFotaUpdateStatus.NO_FOTA_EVENT,
            RovFotaUpdateStatus.DOWNLOAD_PACKAGES_FROM_BACKEND,
            RovFotaUpdateStatus.PASSING_IMAGES_TO_ECUS,
            RovFotaUpdateStatus.WAITING_FOR_HMI_ACCEPTANCE,
            RovFotaUpdateStatus.INSTALLING_FOTA_UPDATE,
            RovFotaUpdateStatus.SUCCESSFUL_FOTA_UPDATE,
            RovFotaUpdateStatus.SUCCESSFUL_FOTA_FAILURE_ROLLBACK,
            RovFotaUpdateStatus.FOTA_FAILURE_COMPLETE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RovFotaUpdateStatus {
        byte NO_FOTA_EVENT = 0x00;
        byte DOWNLOAD_PACKAGES_FROM_BACKEND = 0x01;
        byte PASSING_IMAGES_TO_ECUS = 0x02;
        byte WAITING_FOR_HMI_ACCEPTANCE = 0x03;
        byte INSTALLING_FOTA_UPDATE = 0x04;
        byte SUCCESSFUL_FOTA_UPDATE = 0x05;
        byte SUCCESSFUL_FOTA_FAILURE_ROLLBACK = 0x06;
        byte FOTA_FAILURE_COMPLETE = 0x07;

    }

    /**
     * Constants to define Rov update delay prohibited
     */
    @IntDef({
            RovFotaDelayProhibited.DELAY_NOT_PROHIBITED,
            RovFotaDelayProhibited.DELAY_PROHIBITED,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RovFotaDelayProhibited {
        byte DELAY_NOT_PROHIBITED = 0x00;
        byte DELAY_PROHIBITED = 0x01;

    }

    /**
     * Constants to define Rov door status
     */
    @IntDef({
            RovDoorStatus.CLOSED,
            RovDoorStatus.OPEN,
            RovDoorStatus.DEFAULT,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RovDoorStatus {
        byte CLOSED = 0x00;
        byte OPEN = 0x01;
        byte DEFAULT = (byte) 0xFF;

    }

    /**
     * Constants to define Rov install acceptance action.
     */
    @IntDef({
            RovInstallAcceptanceAction.NOTHING_TO_REPORT,
            RovInstallAcceptanceAction.ACCEPTED,
            RovInstallAcceptanceAction.NOT_ACCEPTED,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RovInstallAcceptanceAction {
        byte NOTHING_TO_REPORT = 0x00;
        byte ACCEPTED = 0x01;
        byte NOT_ACCEPTED = 0x02;

    }

    /**
     * Constants to define TBM LTE status.
     */
    @IntDef({
            TbmLteStatus.LTE_NO_NETWORK,
            TbmLteStatus.LTE_2G,
            TbmLteStatus.LTE_3G,
            TbmLteStatus.LTE_4G,
            TbmLteStatus.LTE_E,
            TbmLteStatus.LTE_HPLUS,
            TbmLteStatus.LTE_UNKNOWN,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TbmLteStatus {
        byte LTE_NO_NETWORK = 0;
        byte LTE_2G = 1;
        byte LTE_3G = 2;
        byte LTE_4G = 3;
        byte LTE_E = 4;
        byte LTE_HPLUS = 5;
        byte LTE_UNKNOWN = 6;
    }

    /**
     * Constants to define TBM signal status.
     */
    @IntDef({
            TbmSignalStregnth.SIGNAL_0,
            TbmSignalStregnth.SIGNAL_1,
            TbmSignalStregnth.SIGNAL_2,
            TbmSignalStregnth.SIGNAL_3,
            TbmSignalStregnth.SIGNAL_4,
            TbmSignalStregnth.SIGNAL_5,
            TbmSignalStregnth.SIGNAL_NA,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TbmSignalStregnth {
        byte SIGNAL_0 = 0;
        byte SIGNAL_1 = 1;
        byte SIGNAL_2 = 2;
        byte SIGNAL_3 = 3;
        byte SIGNAL_4 = 4;
        byte SIGNAL_5 = 5;
        byte SIGNAL_NA = 7;
    }
}
