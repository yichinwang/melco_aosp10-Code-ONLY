/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * AudioSetting control request
 * Information message for Audio setting control
 */
public final class AudioSettingControlRequest extends AbstractCommand {

    /**
     * Values of request parameters
     */
    public static final int REQUEST_FADER_LEVEL = 0x00;
    public static final int REQUEST_BALANCE_LEVEL = 0x01;
    public static final int REQUEST_BASS_LEVEL = 0x02;
    public static final int REQUEST_MID_LEVEL = 0x03;
    public static final int REQUEST_TREBLE_LEVEL = 0x04;
    public static final int REQUEST_SPEED_CONTROL = 0x05;
    public static final int REQUEST_SURROUND_SOUND = 0x06;
    public static final int REQUEST_LOUDNESS = 0x07;
    public static final int REQUEST_AUX_VOLUME_OFFSET = 0x08;

    /**
     * Values of min/max index for access to {@link #AUD_SETTINGS_PERMISSIVE_RANGE}
     */
    private static final int REQUEST_MIN = 0;
    private static final int REQUEST_MAX = 1;

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 2;

    /**
     * Index of {@link #mRequestParameter} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int REQUEST_PARAMETER = 0;

    /**
     * Index of {@link #mValue} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int VALUE_REQUEST_PARAMETER = 1;

    /**
     * Specify minimum and maximum acceptible values for all audio setting
     */
    private static final int[][] AUD_SETTINGS_PERMISSIVE_RANGE = {
            {-9, 9},
            {-9, 9},
            {-9, 9},
            {-9, 9},
            {-9, 9},
            {0, 3},
            {0, 1},
            {0, 1},
            {-3, 3}
    };

    /**
     * Request parameter
     * see {@link #REQUEST_FADER_LEVEL}, {@link #REQUEST_BALANCE_LEVEL},
     * {@link #REQUEST_BASS_LEVEL}, {@link #REQUEST_MID_LEVEL}, {@link #REQUEST_TREBLE_LEVEL}
     * {@link #REQUEST_SPEED_CONTROL}, {@link #REQUEST_SURROUND_SOUND},
     * {@link #REQUEST_LOUDNESS}, {@link #REQUEST_AUX_VOLUME_OFFSET}
     */
    private int mRequestParameter;

    /**
     * Value of request parameters
     */
    private int mValue;

    /**
     * Create new AudioSetting control request command
     *
     * @param requestParameter one of {@link #REQUEST_FADER_LEVEL}, {@link #REQUEST_BALANCE_LEVEL},
     *                         {@link #REQUEST_BASS_LEVEL}, {@link #REQUEST_MID_LEVEL},
     *                         {@link #REQUEST_TREBLE_LEVEL} {@link #REQUEST_SPEED_CONTROL},
     *                         {@link #REQUEST_SURROUND_SOUND},{@link #REQUEST_LOUDNESS},
     *                         {@link #REQUEST_AUX_VOLUME_OFFSET}
     * @param value            value of parameter
     * @throws IllegalArgumentException in case of wrong value of requestParameter
     */
    public AudioSettingControlRequest(@RequestParameter int requestParameter, int value) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SETTING_CONTROL_REQUEST);
        setRequestParameter(requestParameter, value);
        fillData();
    }


    /**
     * Get Request Parameter
     *
     * @return Request parameter
     */
    @RequestParameter
    public int getRequestParameter() {
        return mRequestParameter;
    }

    /**
     * Set Request Parameter and value
     *
     * @param requestParameter one of {@link #REQUEST_FADER_LEVEL}, {@link #REQUEST_BALANCE_LEVEL},
     *                         {@link #REQUEST_BASS_LEVEL}, {@link #REQUEST_MID_LEVEL},
     *                         {@link #REQUEST_TREBLE_LEVEL} {@link #REQUEST_SPEED_CONTROL},
     *                         {@link #REQUEST_SURROUND_SOUND},{@link #REQUEST_LOUDNESS},
     *                         {@link #REQUEST_AUX_VOLUME_OFFSET}
     * @param value            {@link #AUD_SETTINGS_PERMISSIVE_RANGE}
     * @throws IllegalArgumentException in case of wrong Request parameter or out of range value
     */
    public void setRequestParameter(@RequestParameter int requestParameter, int value) {
        setRequestParameter(requestParameter);
        setValue(value);
    }

    /**
     * Set Request Parameter
     *
     * @param requestParameter one of {@link #REQUEST_FADER_LEVEL}, {@link #REQUEST_BALANCE_LEVEL},
     *                         {@link #REQUEST_BASS_LEVEL}, {@link #REQUEST_MID_LEVEL},
     *                         {@link #REQUEST_TREBLE_LEVEL} {@link #REQUEST_SPEED_CONTROL},
     *                         {@link #REQUEST_SURROUND_SOUND},{@link #REQUEST_LOUDNESS},
     *                         {@link #REQUEST_AUX_VOLUME_OFFSET}
     * @throws IllegalArgumentException in case of wrong Request parameter
     */
    private void setRequestParameter(@RequestParameter int requestParameter) {
        switch (requestParameter) {
            case REQUEST_FADER_LEVEL:
            case REQUEST_BALANCE_LEVEL:
            case REQUEST_BASS_LEVEL:
            case REQUEST_MID_LEVEL:
            case REQUEST_TREBLE_LEVEL:
            case REQUEST_SPEED_CONTROL:
            case REQUEST_SURROUND_SOUND:
            case REQUEST_LOUDNESS:
            case REQUEST_AUX_VOLUME_OFFSET:
                mRequestParameter = requestParameter;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("Request parameter value can not be equal to [%d]",
                                requestParameter));
        }
    }

    /**
     * @return Value for request parameter
     */
    public int getValue() {
        return mValue;
    }

    /**
     * Set Value for request parameter
     *
     * @param value {@link #AUD_SETTINGS_PERMISSIVE_RANGE}
     * @throws IllegalArgumentException in case of wrong value for Request parameter
     */
    public void setValue(int value) {
        if (!isValueInRange(mRequestParameter, value)) {
            throw new IllegalArgumentException(
                    String.format("Bad value [%d] for request parameter [%d]",
                            value, mRequestParameter));
        }
        mValue = value;
    }

    private static boolean isValueInRange(int requestParameter, int current) {
        return !(current > AUD_SETTINGS_PERMISSIVE_RANGE[requestParameter][REQUEST_MAX] ||
                current < AUD_SETTINGS_PERMISSIVE_RANGE[requestParameter][REQUEST_MIN]);
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[REQUEST_PARAMETER] = (byte) mRequestParameter;
        data[VALUE_REQUEST_PARAMETER] = (byte) mValue;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({REQUEST_FADER_LEVEL, REQUEST_BALANCE_LEVEL, REQUEST_BASS_LEVEL, REQUEST_MID_LEVEL,
            REQUEST_TREBLE_LEVEL, REQUEST_SPEED_CONTROL, REQUEST_SURROUND_SOUND, REQUEST_LOUDNESS,
            REQUEST_AUX_VOLUME_OFFSET})
    public @interface RequestParameter {
    }
}
