/**
 * @file        IBrowseView.java
 * @brief       This file contains the browse view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.presentation.view.BrowseFragment}
 */
public interface IBrowseView extends IMediaBaseView {

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : Source state info.
     */
    default void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.log(Log.INFO, TAG, "Default method invoked");
    }
}