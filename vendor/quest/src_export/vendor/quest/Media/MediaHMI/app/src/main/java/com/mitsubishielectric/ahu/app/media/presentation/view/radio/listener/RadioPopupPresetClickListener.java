/**
 * @file       RadioPopupPresetClickListener.java.
 * @brief      This file contains methods to be implemented in
 *             RadioPopupPresetPlayingFragment class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener;

import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPopupPresetPlayingFragment;

/**
 * @brief This interface is for {@link RadioPopupPresetPlayingFragment}
 */
public interface RadioPopupPresetClickListener {

    /**
     * @brief Method for on clicking item on adapter row.
     * @param pos : Clicked item position.
     */
    void onItemClick(int pos);

    /**
     * @brief Method for onTouch listener on adapter row.
     * @param highlightPosition : Position of highlight item.
     */
    void onTouch(int highlightPosition);

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    boolean getPresetFallbackStatus();

    /**
     * @brief Method to indicate item long press.
     * @param position : Clicked item position.
     */
    void onItemLongPress(int position);
}
