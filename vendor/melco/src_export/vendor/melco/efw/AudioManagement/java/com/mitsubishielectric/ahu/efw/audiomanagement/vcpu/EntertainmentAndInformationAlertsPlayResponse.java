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
 * Entertainment and Information Alerts play response
 * Information message for notifying completion of Entertainment and Information Alerts playback
 */
public final class EntertainmentAndInformationAlertsPlayResponse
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
     * Values of result
     */
    public static final int RESULT_OK = 0x00;
    public static final int RESULT_NG = 0x01;
    public static final int RESULT_ACCEPT = 0x02;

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
     * Index of {@link #mResult} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int ALERT_RESULT_PARAMETER = 2;


    /**
     * Type of Entertainment and Information Alerts
     * see {@link #ALERT_TYPE_ALERT1}, {@link #ALERT_TYPE_ALERT2}, {@link #ALERT_TYPE_ALERT3},
     * {@link #ALERT_TYPE_ALERT4}, {@link #ALERT_TYPE_ALERT5}, {@link #ALERT_TYPE_ALERT6},
     * {@link #ALERT_TYPE_ALERT7}, {@link #ALERT_TYPE_ALERT8}, {@link #ALERT_TYPE_ALERT9},
     */
    private int mAlertType;

    /**
     * Result
     * see {@link #RESULT_OK}
     * and {@link #RESULT_NG} (Confirmation tones cannot play during playback of Signal Source)
     * {@link #RESULT_ACCEPT}
     */
    private int mResult;

    /**
     * Default constructor. Enables to subscribe for this response
     */
    public EntertainmentAndInformationAlertsPlayResponse() {
        setSubCmdValue(
                VCpuCommands.SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_RESPONSE);
    }

    /**
     * Creates new EntertainmentAndInformationAlertsPlayResponse
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong value of sequence number, alert type or
     *                                  result
     */
    public EntertainmentAndInformationAlertsPlayResponse(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(
                    VCpuCommands.SUBCMD_AUDIO_ENTERTAINMENT_AND_INFORMATION_ALERTS_PLAY_RESPONSE);
            setSequenceNumber(command.data[SEQUENCE_NUM_PARAMETER] & 0xff);
            setAlertType(command.data[ALERT_TYPE_PARAMETER] & 0xff);
            setResult(command.data[ALERT_RESULT_PARAMETER] & 0xff);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * @return Type of Entertainment and Information Alerts
     */
    @AlertType
    public int getAlertType() {
        return mAlertType;
    }

    /**
     * Set Type of Alert
     *
     * @param alertType Type Alerts comes from V-CPU one of
     *                  {@link #ALERT_TYPE_ALERT1}, {@link #ALERT_TYPE_ALERT2},
     *                  {@link #ALERT_TYPE_ALERT3}, {@link #ALERT_TYPE_ALERT4},
     *                  {@link #ALERT_TYPE_ALERT5}, {@link #ALERT_TYPE_ALERT6},
     *                  {@link #ALERT_TYPE_ALERT7}, {@link #ALERT_TYPE_ALERT8},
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
     * Get Response result
     *
     * @return Response result
     */
    @Result
    public int getResult() {
        return mResult;
    }

    /**
     * Set Result
     *
     * @param result comes from V-CPU one of {@link #RESULT_OK}
     *               and {@link #RESULT_NG}, {@link #RESULT_ACCEPT}
     * @throws IllegalArgumentException in case of wrong Result value
     */
    public void setResult(@Result int result) {
        if ((result != RESULT_NG) && (result
                != RESULT_OK) && (result != RESULT_ACCEPT)) {
            throw new IllegalArgumentException(
                    String.format("Result value can not be equal to [%d]",
                            result));
        }
        mResult = result;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({ALERT_TYPE_ALERT1, ALERT_TYPE_ALERT2,
            ALERT_TYPE_ALERT3, ALERT_TYPE_ALERT4, ALERT_TYPE_ALERT5, ALERT_TYPE_ALERT6,
            ALERT_TYPE_ALERT7, ALERT_TYPE_ALERT8, ALERT_TYPE_ALERT9})
    public @interface AlertType {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({RESULT_NG, RESULT_OK, RESULT_ACCEPT})
    public @interface Result {
    }
}
