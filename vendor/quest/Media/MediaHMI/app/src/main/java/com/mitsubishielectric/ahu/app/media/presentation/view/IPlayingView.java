/**
 * @file        IPlayingView.java
 * @brief       This file contains the playing view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;


/**
 * @brief This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.presentation.view.PlayingFragment}
 */
public interface IPlayingView extends IMediaBaseView {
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
     * @brief Method to notify playlist change.
     */
    default void notifyCurrentPlayListChanged() {

    }
}
