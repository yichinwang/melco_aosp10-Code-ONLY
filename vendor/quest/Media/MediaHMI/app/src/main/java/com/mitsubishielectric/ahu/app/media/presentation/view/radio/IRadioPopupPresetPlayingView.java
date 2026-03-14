/**
 * @file        IRadioPopupPresetPlayingView.java
 * @brief       This file contains the {@link RadioPopupPresetPlayingFragment}view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;

import java.util.ArrayList;

/**
 * @brief This Interface is for
 * {@link RadioPopupPresetPlayingFragment}.
 */

public interface IRadioPopupPresetPlayingView extends IMediaBaseView {

    /**
     * @brief Method to be invoked after getting preset info List successfully.
     * @param presetInfos : PresetInfo List.
     */
    void onNotifyGetPresetInfoListSuccess(ArrayList<PresetInfo> presetInfos);

    /**
     * @brief Method to be invoked after getting PresetInfo List, on failed case.
     * @param errorMsg : Error message during failed getting PresetInfo list.
     */
    void onNotifyGetPresetListFailure(String errorMsg);

    /**
     * @brief Method to notify status after tune presetInfo initiated successfully..
     * @param status : PresetInfo Tuning Status.
     */
    void onSuccessTuningPresetInfo(int status);

    /**
     * @brief Method to notify status after tune PresetInfo initiated - Failed.
     * @param status : PresetInfo Tuning Status.
     */
    void onFailedTuningPresetInfo(int status);

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    boolean getPresetFallbackStatus();

    /**
     * @brief Method to notify preset is changed.
     * @param presetStatus : preset status.
     */
    default void onPresetChanged(int presetStatus) {

    }

    /**
     * @brief This method will notify SXM tune request event.
     */
    default void notifyTuneRequest() {

    }
}
