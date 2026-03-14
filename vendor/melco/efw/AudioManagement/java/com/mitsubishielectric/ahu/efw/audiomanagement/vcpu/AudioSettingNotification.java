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
 * AudioSetting notification
 * Information message for notifying a current AudioSetting
 */
public final class AudioSettingNotification extends AbstractCommand {

    public static final int FADE_LEVEL_NONE = -128;
    public static final int BALANCE_LEVEL_NONE = -128;
    public static final int BASS_LEVEL_NONE = -128;
    public static final int MID_LEVEL_NONE = -128;
    public static final int TREBLE_LEVEL_NONE = -128;
    public static final int AUX_ABSENT = -128;

    /**
     * Speed_Control_Level Values
     */
    public static final int SPEED_CONTROL_VOLUME_OFF = 0x00;
    public static final int SPEED_CONTROL_VOLUME_LEVEL1 = 0x01;
    public static final int SPEED_CONTROL_VOLUME_LEVEL2 = 0x02;
    public static final int SPEED_CONTROL_VOLUME_LEVEL3 = 0x03;
    public static final int SPEED_CONTROL_VOLUME_NONE = -1;

    /**
     * Surround_Sound Values
     */
    public static final int SURROUND_SOUND_OFF = 0x00;
    public static final int SURROUND_SOUND_ON = 0x01;
    public static final int SURROUND_SOUND_NONE = 0x02;

    /**
     * Loudness Value
     */
    public static final int LOUDNESS_OFF = 0x00;
    public static final int LOUDNESS_ON = 0x01;
    public static final int LOUDNESS_NONE = 0x02;

    /**
     * Index of {@link #mFaderLevel} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int FADER_LEVEL_PARAMETER = 0;

    /**
     * Index of {@link #mBalanceLevel} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int BALANCE_LEVEL_PARAMETER = 1;

    /**
     * Index of {@link #mBassLevel} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int BASS_LEVEL_PARAMETER = 2;

    /**
     * Index of {@link #mMidLevel} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int MID_LEVEL_PARAMETER = 3;

    /**
     * Index of {@link #mTrebleLevel} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int TREBLE_LEVEL_PARAMETER = 4;

    /**
     * Index of {@link #mSpeedControlVolume} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int SPEED_CONTROL_VOLUME_PARAMETER = 5;

    /**
     * Index of {@link #mSurroundSound} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int SURROUND_SOUND_PARAMETER = 6;

    /**
     * Index of {@link #mLoudness} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int LOUDNESS_PARAMETER = 7;

    /**
     * Index of {@link #mAuxVolumeOffset} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int AUX_VOLUME_OFFSET_PARAMETER = 8;

    /**
     * Min/Max index for Level_Range
     */
    private static final int MIN = 0;
    private static final int MAX = 1;

    /**
     * Min and Max Values of Level Range
     */
    private static final int[] FADER_LEVEL_RANGE = {-9, 9};
    private static final int[] BALANCE_LEVEL_RANGE = {-9, 9};
    private static final int[] BASS_LEVEL_RANGE = {-9, 9};
    private static final int[] MID_LEVEL_RANGE = {-9, 9};
    private static final int[] TREBLE_LEVEL_RANGE = {-9, 9};
    private static final int[] AUX_VOLUME_OFFSET_RANGE = {-3, 3};

    /**
     * Fader_Level
     * F7h ~ 09h: -9 ~ 9 (0 is center)
     */
    private int mFaderLevel;

    /**
     * Balance_Level
     * F7h ~ 09h: -9 ~ 9 (0 is center)
     */
    private int mBalanceLevel;

    /**
     * Bass_Level
     * F7h ~ 09h: -9 ~ 9 (0 is center)
     */
    private int mBassLevel;

    /**
     * Mid_Level
     * F7h ~ 09h: -9 ~ 9 (0 is center)
     */
    private int mMidLevel;

    /**
     * Treble_Level
     * F7h ~ 09h: -9 ~ 9 (0 is center)
     */
    private int mTrebleLevel;

    /**
     * Speed_Control_Level
     * see {@link #SPEED_CONTROL_VOLUME_OFF}, {@link #SPEED_CONTROL_VOLUME_LEVEL1},
     * {@link #SPEED_CONTROL_VOLUME_LEVEL2}, {@link #SPEED_CONTROL_VOLUME_LEVEL3}
     */
    private int mSpeedControlVolume;

    /**
     * Surround_Sound
     * see {@link #SURROUND_SOUND_OFF}, {@link #SURROUND_SOUND_ON}, {@link #SURROUND_SOUND_NONE}
     */
    private int mSurroundSound;

    /**
     * Loudness
     * see {@link #LOUDNESS_OFF}, {@link #LOUDNESS_ON}, {@link #LOUDNESS_NONE}
     */
    private int mLoudness;

    /**
     * AUX_Volume_Offset
     * FDh ~ 03h: -3 ~ 3
     */
    private int mAuxVolumeOffset;

    /**
     * Default constructor. Enables to subscribe for this notification
     */
    public AudioSettingNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION);
    }

    /**
     * Creates AudioSettingNotification from
     *
     * @param command existing command, comes from V-CPU
     * @throws IllegalArgumentException in case of wrong values of parameters
     */
    public AudioSettingNotification(@NonNull CpuCommand command) {
        try {
            setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SETTING_NOTIFICATION);
            setFaderLevel(command.data[FADER_LEVEL_PARAMETER]);
            setBalanceLevel(command.data[BALANCE_LEVEL_PARAMETER]);
            setBassLevel(command.data[BASS_LEVEL_PARAMETER]);
            setMidLevel(command.data[MID_LEVEL_PARAMETER]);
            setTrebleLevel(command.data[TREBLE_LEVEL_PARAMETER]);
            setSpeedControlVolume(command.data[SPEED_CONTROL_VOLUME_PARAMETER]);
            setSurroundSound(command.data[SURROUND_SOUND_PARAMETER]);
            setLoudness(command.data[LOUDNESS_PARAMETER]);
            setAuxVolumeOffset(command.data[AUX_VOLUME_OFFSET_PARAMETER]);
        } catch (IllegalArgumentException e) {
            invalidate();
            setErrorMsg(e.getMessage());
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            invalidate();
            setErrorMsg(e.toString());
        }
    }

    /**
     * Get Fader Level
     *
     * @return Fader Level
     */
    public int getFaderLevel() {
        return mFaderLevel;
    }

    /**
     * Set Fader Level
     *
     * @param faderLevel Fader_Level
     *                   F7h ~ 09h: -9 ~ 9 (0 is center)
     *                   80h:none(no Fader)
     * @throws IllegalArgumentException in case of wrong Fader level value
     */
    public void setFaderLevel(int faderLevel) {
        if (((faderLevel < FADER_LEVEL_RANGE[MIN])
                || (faderLevel > FADER_LEVEL_RANGE[MAX]))
                && (faderLevel != FADE_LEVEL_NONE)) {
            throw new IllegalArgumentException(
                    String.format("Fader level value can not be equal to [%d]",
                            faderLevel));
        }
        mFaderLevel = faderLevel;
    }

    /**
     * Get Balance Level
     *
     * @return Balance Level
     */
    public int getBalanceLevel() {
        return mBalanceLevel;
    }

    /**
     * Set Balance Level
     *
     * @param balanceLevel Balance Level
     *                     F7h ~ 09h: -9 ~ 9 (0 is center)
     *                     80h:none(no Balance)
     * @throws IllegalArgumentException in case of wrong Balance level value
     */
    public void setBalanceLevel(int balanceLevel) {
        if (((balanceLevel < BALANCE_LEVEL_RANGE[MIN])
                || (balanceLevel > BALANCE_LEVEL_RANGE[MAX]))
                && (balanceLevel != BALANCE_LEVEL_NONE)) {
            throw new IllegalArgumentException(
                    String.format("Balance level value can not be equal to [%d]",
                            balanceLevel));
        }
        mBalanceLevel = balanceLevel;
    }

    /**
     * Get Bass Level
     *
     * @return Bass Level
     */
    public int getBassLevel() {
        return mBassLevel;
    }

    /**
     * Set Bass Level
     *
     * @param bassLevel Bass Level
     *                  F7h ~ 09h: -9 ~ 9 (0 is center)
     *                  80h:none(no EQ)
     * @throws IllegalArgumentException in case of wrong Bass level value
     */
    public void setBassLevel(int bassLevel) {
        if (((bassLevel < BASS_LEVEL_RANGE[MIN])
                || (bassLevel > BASS_LEVEL_RANGE[MAX]))
                && (bassLevel != BASS_LEVEL_NONE)) {
            throw new IllegalArgumentException(
                    String.format("Bass level value can not be equal to [%d]",
                            bassLevel));
        }
        mBassLevel = bassLevel;
    }

    /**
     * Get Mid Level
     *
     * @return Mid Level
     */
    public int getMidLevel() {
        return mMidLevel;
    }

    /**
     * Set Mid Level
     *
     * @param midLevel MidLevel
     *                 F7h ~ 09h: -9 ~ 9 (0 is center)
     *                 80h:none(no EQ)
     * @throws IllegalArgumentException in case of wrong Mid level value
     */
    public void setMidLevel(int midLevel) {
        if (((midLevel < MID_LEVEL_RANGE[MIN])
                || (midLevel > MID_LEVEL_RANGE[MAX]))
                && (midLevel != MID_LEVEL_NONE)) {
            throw new IllegalArgumentException(
                    String.format("Mid level value can not be equal to [%d]",
                            midLevel));
        }
        mMidLevel = midLevel;
    }

    /**
     * Get Treble Level
     *
     * @return Treble Level
     */
    public int getTrebleLevel() {
        return mTrebleLevel;
    }

    /**
     * Set Treble Level
     *
     * @param trebleLevel Treble Level
     *                    F7h ~ 09h: -9 ~ 9 (0 is center)
     *                    80h:none(no EQ)
     * @throws IllegalArgumentException in case of wrong Treble level value
     */
    public void setTrebleLevel(int trebleLevel) {
        if (((trebleLevel < TREBLE_LEVEL_RANGE[MIN])
                || (trebleLevel > TREBLE_LEVEL_RANGE[MAX]))
                && (trebleLevel != TREBLE_LEVEL_NONE)) {
            throw new IllegalArgumentException(
                    String.format("Treble level value can not be equal to [%d]",
                            trebleLevel));
        }
        mTrebleLevel = trebleLevel;
    }

    /**
     * Get Speed Control Volume
     *
     * @return Speed Control Volume
     */
    @SpeedControlVolume
    public int getSpeedControlVolume() {
        return mSpeedControlVolume;
    }

    /**
     * Set Speed Control Volume
     *
     * @param speedControlVolume one of {@link #SPEED_CONTROL_VOLUME_OFF},
     *                           {@link #SPEED_CONTROL_VOLUME_LEVEL1},
     *                           {@link #SPEED_CONTROL_VOLUME_LEVEL2},
     *                           {@link #SPEED_CONTROL_VOLUME_LEVEL3},
     *                           {@link #SPEED_CONTROL_VOLUME_NONE}
     * @throws IllegalArgumentException in case of wrong Speed control volume value
     */
    public void setSpeedControlVolume(@SpeedControlVolume int speedControlVolume) {
        switch (speedControlVolume) {
            case SPEED_CONTROL_VOLUME_OFF:
            case SPEED_CONTROL_VOLUME_LEVEL1:
            case SPEED_CONTROL_VOLUME_LEVEL2:
            case SPEED_CONTROL_VOLUME_LEVEL3:
            case SPEED_CONTROL_VOLUME_NONE:
                mSpeedControlVolume = speedControlVolume;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("Speed control volume value can not be equal to [%d]",
                                speedControlVolume));
        }
    }

    /**
     * Get Surround Sound
     *
     * @return Surround Sound
     */
    @SurroundSound
    public int getSurroundSound() {
        return mSurroundSound;
    }

    /**
     * Set Surround Sound
     *
     * @param surroundSound one of {@link #SURROUND_SOUND_OFF}, {@link #SURROUND_SOUND_ON},
     *                      {@link #SURROUND_SOUND_NONE}
     * @throws IllegalArgumentException in case of wrong Surround sound value
     */
    public void setSurroundSound(@SurroundSound int surroundSound) {
        if ((surroundSound != SURROUND_SOUND_ON) && (surroundSound != SURROUND_SOUND_OFF) && (
                surroundSound != SURROUND_SOUND_NONE)) {
            throw new IllegalArgumentException(
                    String.format("Surround sound value can not be equal to [%d]",
                            surroundSound));
        }
        mSurroundSound = surroundSound;
    }

    /**
     * Get Loudness value
     *
     * @return Loudness value
     */
    @Loudness
    public int getLoudness() {
        return mLoudness;
    }

    /**
     * Set Loudness value
     *
     * @param loudness one of {@link #LOUDNESS_OFF}, {@link #LOUDNESS_ON}, {@link #LOUDNESS_NONE}
     * @throws IllegalArgumentException in case of wrong Loudness value
     */
    public void setLoudness(@Loudness int loudness) {
        if ((loudness != LOUDNESS_ON) && (loudness != LOUDNESS_OFF) && (loudness
                != LOUDNESS_NONE)) {
            throw new IllegalArgumentException(
                    String.format("Loudness value can not be equal to [%d]",
                            loudness));
        }
        mLoudness = loudness;
    }

    /**
     * Get AUX Volume Offset
     *
     * @return AUX Volume Offset
     */
    public int getAuxVolumeOffset() {
        return mAuxVolumeOffset;
    }

    /**
     * Set AUX Volume Offset
     *
     * @param auxVolumeOffset AUX Volume Offset
     *                        FDh ~ 03h: -3 ~ 3
     * @throws IllegalArgumentException in case of wrong AUX volume offset level value
     */
    public void setAuxVolumeOffset(int auxVolumeOffset) {
        if (((auxVolumeOffset < AUX_VOLUME_OFFSET_RANGE[MIN])
                || (auxVolumeOffset > AUX_VOLUME_OFFSET_RANGE[MAX]))
                && (auxVolumeOffset != AUX_ABSENT)) {
            throw new IllegalArgumentException(
                    String.format("AUX volume offset level value can not be equal to [%d]",
                            auxVolumeOffset));
        }
        mAuxVolumeOffset = auxVolumeOffset;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({SPEED_CONTROL_VOLUME_OFF, SPEED_CONTROL_VOLUME_LEVEL1, SPEED_CONTROL_VOLUME_LEVEL2,
            SPEED_CONTROL_VOLUME_LEVEL3, SPEED_CONTROL_VOLUME_NONE})
    public @interface SpeedControlVolume {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({SURROUND_SOUND_OFF, SURROUND_SOUND_ON, SURROUND_SOUND_NONE})
    public @interface SurroundSound {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({LOUDNESS_OFF, LOUDNESS_ON, LOUDNESS_NONE})
    public @interface Loudness {
    }
}
