/**
 * @file       RefreshPresetListListener.java.
 * @brief      This file contains RefreshPresetListListener Callback
 *             interface methods.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener;

import android.os.Parcelable;

/**
 * @brief This interface is for MixerPresetFragment class.
 */
public interface RefreshPresetListListener extends Parcelable {

    /**
     * @brief Method to do refresh PresetInfo List adapter.
     * @param currentPresetIndex : Currently playing preset index.
     */
    void refreshPresetInfoItemHighlightion(int currentPresetIndex);

    /**
     * @brief Method to update status when all preset popup dialog is closed.
     */
    void presetPopupDialogClose();

    /**
     * @brief Method to remove secondary station highlight in preset.
     */
    void removeSecondaryPresetHighlight();
}
