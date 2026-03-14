/**
 * @file        ISiriusxmProgressBarView.java
 * @brief       This file contains the siriusxm progress bar view interface methods
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;

/**
 * @brief This interface is for
 *        {@link SiriusxmProgressBarFragment}.
 */
public interface ISiriusxmProgressBarView extends IMediaBaseView {

    /**
     * @brief Method to update siriusxm progress bar timestamp text
     * @param timeStamp : Timestamp value to be displayed.
     */
    void updateTimeStamp(String timeStamp);

    /**
     * @brief Method to handle the percent that is played.
     * @param playPercent : Percentage played of the total buffer.
     */
    void playPercentOfFilledBuffer(int playPercent);

    /**
     * @brief Method to handle the total buffer size.
     * @param bufferPercent : Percentage buffer filled.
     */
    void totalBufferPercent(int bufferPercent);

    /**
     * @brief Method to update siriusxm progress bar livetimeStamp text
     */
    void updateLiveTimeStamp();
}
