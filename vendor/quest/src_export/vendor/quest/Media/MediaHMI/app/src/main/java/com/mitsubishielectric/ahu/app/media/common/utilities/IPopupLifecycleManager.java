/**
 * @file        IPopupLifecycleManager.java
 * @brief       Interface class to handle the life cycle methods where onPause() and onResume() dosen't work..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      sanal
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;


public interface IPopupLifecycleManager {

    /**
     * @brief Method to notify view is loaded.
     */
    void onViewLoaded();

    /**
     * @brief Method to notify view is moved to background.
     */
    void onViewPaused();


}
