/**
 * @file        ISourceView.java
 * @brief       This file contains the source view methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

/**
 * @brief   This interface is for
 *          {@link SourceSinglePaneSmallSizeFragment}
 *          & {@link SourceSinglePaneLargeSizeFragment}
 */
public interface ISourceView extends IMediaBaseView {
    /**
     * Method to switch tab view
     */
    void switchTab(int position);
}
