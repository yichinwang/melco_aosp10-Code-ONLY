/**
 * @file        LocalProperties.java
 * @brief       This Class used to save profile set up pop show status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gayathri V
 */

package com.mitsubishielectric.ahu.app.personalaccount.common.constant;

/**
 * @brief This class is for saving profile setup popup status
 */
public class LocalProperties {

    private static LocalProperties sInstance = new LocalProperties();

    private boolean mIsSetupCancelled = false;

    public static LocalProperties getInstance() {
        return sInstance;
    }

    /**
     * @brief This class is for getting profile setup popup status
     */
    public boolean isSetupCancelled() {
        return mIsSetupCancelled;
    }

    /**
     * @brief This class is for setting profile setup popup status
     */
    public void setSetupCancelled(boolean isSetupCancelled) {
        this.mIsSetupCancelled = isSetupCancelled;
    }
}
