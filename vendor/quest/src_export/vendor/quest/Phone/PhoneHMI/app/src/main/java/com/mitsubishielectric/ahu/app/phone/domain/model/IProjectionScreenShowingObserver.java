
/**
 * @file        IProjectionScreenShowingObserver.java
 * @brief       This interface will trigger when the projection screen showing.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief This interface will trigger when the projection screen showing.
 */
public interface IProjectionScreenShowingObserver extends IPhoneBaseObserver {

    /**
     * @Brief Method used to trigger when ever projection screen showing.
     * @param isShowing : true if projection screen is in foreground
     */
    void onProjectionScreenShowing(boolean isShowing);

    /**
     * @Brief Method used to trigger when ever carlife connecting screen showing.
     * @param isShowing : true if projection screen is in foreground
     */
    default void onCarLifeConnectingScreenShowing(boolean isShowing) {
        // Do Nothing
    }

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    void packageNameOnTopActivityChanged(String packageName);

}


