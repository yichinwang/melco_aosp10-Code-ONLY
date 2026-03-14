/**
 * @file        ISourceSelectionView.java
 * @brief       This file contains the source selection view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;

/**
 * @brief   This interface is for
 *          {@link SourceSelectionSinglePaneSmallSizeFragment}
 *          & {@link SourceSelectionSinglePaneLargeSizeFragment}
 */
public interface ISourceSelectionView extends IMediaBaseView {
    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);
}
