/**
 * @file LocalProperties.java
 * @brief This Class used to save profile set up pop show status.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 * ALL RIGHTS RESERVED.
 * @author Gayathri V
 */

package com.mitsubishielectric.ahu.app.personalaccount.common.constant;

/**
 * @brief This class is for saving valet mode deactivation entry status
 */
public class ValetDeactivationEntry {

    private static ValetDeactivationEntry sInstance = new ValetDeactivationEntry();

    private int mIsDeactivateStatus = 0;

    public static ValetDeactivationEntry getInstance() {
        return sInstance;
    }

    /**
     * @brief This class is for getting valet mode deactivation entry status
     */
    public int getDeactivationEntryStatus() {
        return mIsDeactivateStatus;
    }

    /**
     * @brief This class is for setting valet mode deactivation entry status
     */
    public void setDeactivationEntryStatus(int mIsDeactivateStatus) {
        this.mIsDeactivateStatus = mIsDeactivateStatus;
    }
}
