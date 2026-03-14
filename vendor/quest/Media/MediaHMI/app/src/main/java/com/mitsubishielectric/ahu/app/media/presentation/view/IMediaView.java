/**
 * @file        IMediaView.java
 * @brief       This file contains the media view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

/**
 * This interface is for {@link
 * com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment}
 * notification.
 * @version 1.0
 */

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;

/**
 * @brief  Implementation for Subject class.
 */
public interface IMediaView extends IMediaBaseView {
    /**
     * Method to switch tab view
     */
    default void switchTab(int position) {
    }

    /**
     * Method to update view pager
     */
    default void updateViewPager() {
    }

    /**
     * Method to notify media initialize
     */
    default void onMediaInitialize(boolean status) {
    }

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : Source state info.
     */
    default void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    default void sxmScreenNavigationEvent(String screen) {
    }

    /**
     * @brief Method to notify ui mode change
     */
    default void onNotifyConfigurationChanged() {
    }

}
