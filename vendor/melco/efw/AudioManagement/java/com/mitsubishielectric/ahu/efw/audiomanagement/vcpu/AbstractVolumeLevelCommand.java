/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * Abstract class for get/set methods:
 * Volume Level of Entertainment
 * Volume Level of Navi
 * Volume Level of Tel
 * Volume Level of VR
 * Volume Level of Ringtone
 */
public abstract class AbstractVolumeLevelCommand extends AbstractVolumeGroupCommand {

    /**
     * Volume Level range bottom:0x00 - top:0x26
     */
    public static final int VOLUME_LEVEL_TOP_RANGE = 0x26;
    public static final int VOLUME_LEVEL_BOTTOM_RANGE = 0x00;

    /**
     * Current Volume Level of Entertainment, range 00h - 26h
     */
    private int mVolumeLevelEntertainment;

    /**
     * Current Volume Level of Navi, range 00h - 26h
     */
    private int mVolumeLevelNavi;

    /**
     * Current Volume Level of Tel, range 00h - 26h
     */
    private int mVolumeLevelTel;

    /**
     * Current Volume Level of VR, range 00h - 26h
     */
    private int mVolumeLevelVR;

    /**
     * Current Volume Level of Ringtone, range 00h - 26h
     */
    private int mVolumeLevelRingtone;

    /**
     * Get Current Volume Level of Entertainment
     *
     * @return Current Volume Level of Entertainment
     */
    public int getVolumeLevelEntertainment() {
        return mVolumeLevelEntertainment;
    }

    /**
     * Set Current Volume Level of Entertainment
     *
     * @param volumeLevelEntertainment Entertainment Volume Level, range 00h - 26h
     * @throws IllegalArgumentException in case of wrong Entertainment volume level value
     */
    public void setVolumeLevelEntertainment(int volumeLevelEntertainment) {
        if ((volumeLevelEntertainment < VOLUME_LEVEL_BOTTOM_RANGE)
                || (volumeLevelEntertainment > VOLUME_LEVEL_TOP_RANGE)) {
            throw new IllegalArgumentException(
                    String.format("Entertainment volume level value can not be equal to [%d]",
                            volumeLevelEntertainment));
        }
        mVolumeLevelEntertainment = volumeLevelEntertainment;
    }

    /**
     * Get Current Volume Level of Navi
     *
     * @return Current Volume Level of Navi
     */
    public int getVolumeLevelNavi() {
        return mVolumeLevelNavi;
    }

    /**
     * Set Current Volume Level of Navi
     *
     * @param volumeLevelNavi Navi Volume Level, range 00h - 26h
     * @throws IllegalArgumentException in case of wrong Navi volume level value
     */
    public void setVolumeLevelNavi(int volumeLevelNavi) {
        if ((volumeLevelNavi < VOLUME_LEVEL_BOTTOM_RANGE)
                || (volumeLevelNavi > VOLUME_LEVEL_TOP_RANGE)) {
            throw new IllegalArgumentException(
                    String.format("Navi volume level value can not be equal to [%d]",
                            volumeLevelNavi));
        }
        mVolumeLevelNavi = volumeLevelNavi;
    }

    /**
     * Get Current Volume Level of Tel
     *
     * @return Current Volume Level of Tel
     */
    public int getVolumeLevelTel() {
        return mVolumeLevelTel;
    }

    /**
     * Set Current Volume Level of Tel
     *
     * @param volumeLevelTel Tel Volume Level, range 00h - 26h
     * @throws IllegalArgumentException in case of wrong Tel volume level value
     */
    public void setVolumeLevelTel(int volumeLevelTel) {
        if ((volumeLevelTel < VOLUME_LEVEL_BOTTOM_RANGE)
                || (volumeLevelTel > VOLUME_LEVEL_TOP_RANGE)) {
            throw new IllegalArgumentException(
                    String.format("Tel volume level value can not be equal to [%d]",
                            volumeLevelTel));
        }
        mVolumeLevelTel = volumeLevelTel;
    }

    /**
     * Get Current Volume Level of VR
     *
     * @return Current Volume Level of VR
     */
    public int getVolumeLevelVR() {
        return mVolumeLevelVR;
    }

    /**
     * Set Current Volume Level of VR
     *
     * @param volumeLevelVR VR Volume Level, range 00h - 26h
     * @throws IllegalArgumentException in case of wrong VR volume level value
     */
    public void setVolumeLevelVR(int volumeLevelVR) {
        if ((volumeLevelVR < VOLUME_LEVEL_BOTTOM_RANGE)
                || (volumeLevelVR > VOLUME_LEVEL_TOP_RANGE)) {
            throw new IllegalArgumentException(
                    String.format("VR volume level value can not be equal to [%d]",
                            volumeLevelVR));
        }
        mVolumeLevelVR = volumeLevelVR;
    }

    /**
     * Get Current Volume Level of Ringtone
     *
     * @return Current Volume Level of Ringtone
     */
    public int getVolumeLevelRingtone() {
        return mVolumeLevelRingtone;
    }

    /**
     * Set Current Volume Level of Ringtone
     *
     * @param volumeLevelRingtone Ringtone Volume Level, range 00h - 26h
     * @throws IllegalArgumentException in case of wrong Ringtone volume level value
     */
    public void setVolumeLevelRingtone(int volumeLevelRingtone) {
        if ((volumeLevelRingtone < VOLUME_LEVEL_BOTTOM_RANGE)
                || (volumeLevelRingtone > VOLUME_LEVEL_TOP_RANGE)) {
            throw new IllegalArgumentException(
                    String.format("Ringtone volume level value can not be equal to [%d]",
                            volumeLevelRingtone));
        }
        mVolumeLevelRingtone = volumeLevelRingtone;
    }
}

