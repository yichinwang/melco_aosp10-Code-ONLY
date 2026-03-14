/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Entertainment and Information Alerts play request
 * Information message for requesting Entertainment and Information Alerts playback
 */
public final class EntertainmentAndInformationAlertsPlayRequest
        extends AbstractSequenceNumberCommand {

    /**
     * Values types of Alert
     */
    public static final int ALERT_TYPE_ALERT1 = 0x00;
    public static final int ALERT_TYPE_ALERT2 = 0x01;
    public static final int ALERT_TYPE_ALERT3 = 0x02;
    public static final int ALERT_TYPE_ALERT4 = 0x03;
    public static final int ALERT_TYPE_ALERT5 = 0x04;
    public static final int ALERT_TYPE_ALERT6 = 0x05;
    public static final int ALERT_TYPE_ALERT7 = 0x06;
    public static final int ALERT_TYPE_ALERT8 = 0x07;
    public static final int ALERT_TYPE_ALERT9 = 0x08;

    /**
     * Alert subtype, which means that tone is played by V-CPU
     */
    public static final int ALERT_SUBTYPE_EXTERNAL = 0x00;

    /**
     * Alert subtype, which means that tone is played by M-CPU
     */
    public static final int ALERT_SUBTYPE_PRE_RECORDED = 0x01;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 3;

    /**
     * Index of {@link #mSequenceNumber} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int SEQUENCE_NUM_PARAMETER = 0;

    /**
     * Index of {@link #mAlertType} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int ALERT_TYPE_PARAMETER = 1;

    /**
     * Index of subtype of EntertainmentAndInformation Alert in data field from CpuCommand
     *
     * @see #data
     */
    private static final int ALERT_SUBTYPE_PARAMETER = 2;

    /**
     * Type of Entertainment and Information Alerts
     * see {@link #ALERT_TYPE_ALERT1}, {@link #ALERT_TYPE_ALERT2}, {@link #ALERT_TYPE_ALERT3},
     * {@link #ALERT_TYPE_ALERT4}, {@link #ALERT_TYPE_ALERT5}, {@link #ALERT_TYPE_ALERT6},
     * {@link #ALERT_TYPE_ALERT7}, {@link #ALERT_TYPE_ALERT8}, {@link #ALERT_TYPE_ALERT9},
     */
    private int mAlertType;

    /**
     * Create new Entertainment and Information Alerts play request command
     *
     * @param sequenceNumber sequence number
     * @param alertType      alert type
     * @throws IllegalArgumentException in case of wrong value of sequence number or alert type
     */
    public EntertainmentAndInformationAlertsPlayRequest(int sequenceNumber,
            @AlertType int alertType) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_REQUEST);
        setSequenceNumber(sequenceNumber);
        setAlertType(alertType);
        fillData();
    }

    /**
     * Get Type of Alert
     *
     * @return Type of Entertainment and Information Alerts
     */
    @AlertType
    public int getAlertType() {
        return mAlertType;
    }

    /**
     * Set Type of Alert
     *
     * @param alertType Type of Entertainment and Information Alerts one of
     *                  {@link #ALERT_TYPE_ALERT1}, {@link #ALERT_TYPE_ALERT2},
     *                  {@link #ALERT_TYPE_ALERT3}, {@link #ALERT_TYPE_ALERT4},
     *                  {@link #ALERT_TYPE_ALERT5}, {@link #ALERT_TYPE_ALERT6},
     *                  {@link #ALERT_TYPE_ALERT7}, {@link #ALERT_TYPE_ALERT8},
     *                  {@link #ALERT_TYPE_ALERT9},
     * @throws IllegalArgumentException in case of wrong Alert type value
     */
    public void setAlertType(@AlertType int alertType) {

        switch (alertType) {
            case ALERT_TYPE_ALERT1:
            case ALERT_TYPE_ALERT2:
            case ALERT_TYPE_ALERT3:
            case ALERT_TYPE_ALERT4:
            case ALERT_TYPE_ALERT5:
            case ALERT_TYPE_ALERT6:
            case ALERT_TYPE_ALERT7:
            case ALERT_TYPE_ALERT8:
            case ALERT_TYPE_ALERT9:
                mAlertType = alertType;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("Alert type value can not be equal to [%d]",
                                alertType));
        }
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[SEQUENCE_NUM_PARAMETER] = (byte) getSequenceNumber();
        data[ALERT_TYPE_PARAMETER] = (byte) mAlertType;
        data[ALERT_SUBTYPE_PARAMETER] = (byte) ALERT_SUBTYPE_PRE_RECORDED;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({ALERT_TYPE_ALERT1, ALERT_TYPE_ALERT2,
            ALERT_TYPE_ALERT3, ALERT_TYPE_ALERT4, ALERT_TYPE_ALERT5, ALERT_TYPE_ALERT6,
            ALERT_TYPE_ALERT7, ALERT_TYPE_ALERT8, ALERT_TYPE_ALERT9})
    public @interface AlertType {
    }
}
