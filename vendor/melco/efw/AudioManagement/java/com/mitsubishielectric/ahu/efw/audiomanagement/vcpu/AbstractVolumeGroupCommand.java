/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

import android.support.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Abstract class for Volume Group get/set methods
 */
public abstract class AbstractVolumeGroupCommand extends AbstractCommand {

    /**
     * Parameters values of Volume Group
     */
    public static final int VOLUME_GROUP_ENTERTAINMENT = 0x00;
    public static final int VOLUME_GROUP_NAVIGATION = 0x01;
    public static final int VOLUME_GROUP_TEL = 0x02;
    public static final int VOLUME_GROUP_VR = 0x03;
    public static final int VOLUME_GROUP_RINGTONE = 0x04;

    /**
     * Volume Group changed volume
     * see {@link #VOLUME_GROUP_ENTERTAINMENT},{@link #VOLUME_GROUP_NAVIGATION},
     * {@link #VOLUME_GROUP_TEL},{@link #VOLUME_GROUP_VR}, {@link #VOLUME_GROUP_RINGTONE}
     */
    private int mVolumeGroup;

    /**
     * Get Volume Group value
     *
     * @return Volume group value
     */
    @VolumeGroup
    public int getVolumeGroup() {
        return mVolumeGroup;
    }

    /**
     * Set Volume Group value
     *
     * @param volumeGroup Volume Group value one of:
     *                    {@link #VOLUME_GROUP_ENTERTAINMENT},
     *                    {@link #VOLUME_GROUP_NAVIGATION},
     *                    {@link #VOLUME_GROUP_TEL},
     *                    {@link #VOLUME_GROUP_VR},
     *                    {@link #VOLUME_GROUP_RINGTONE}
     * @throws IllegalArgumentException in case of wrong Current volume group value
     */
    public void setVolumeGroup(@VolumeGroup int volumeGroup) {
        switch (volumeGroup) {
            case VOLUME_GROUP_ENTERTAINMENT:
            case VOLUME_GROUP_NAVIGATION:
            case VOLUME_GROUP_TEL:
            case VOLUME_GROUP_VR:
            case VOLUME_GROUP_RINGTONE:
                mVolumeGroup = volumeGroup;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("Current volume group value can not be equal to [%d]",
                                volumeGroup));
        }
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({VOLUME_GROUP_ENTERTAINMENT, VOLUME_GROUP_NAVIGATION, VOLUME_GROUP_TEL,
            VOLUME_GROUP_VR, VOLUME_GROUP_RINGTONE})
    public @interface VolumeGroup {
    }
}
