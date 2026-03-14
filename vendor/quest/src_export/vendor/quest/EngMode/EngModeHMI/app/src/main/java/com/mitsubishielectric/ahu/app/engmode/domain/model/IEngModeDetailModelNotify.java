/**
 * @file       IEngModeDetailModelNotify.java
 * @brief      IEngModeDetailModelNotify class provides notify interface definitions of
 *             EngModeDetailModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import java.util.List;

/**
 * @brief IEngModeDetailModelNotify class provides notify interface definitions of
 *        EngModeDetailModel class.
 */
public interface IEngModeDetailModelNotify {

    /**
     * @brief Interface to notify when view is changed.
     * @param engModeDetailListItems : Array List - engMode detail List
     */
    void onEngModePropertyChanged(List<EngModeListItem> engModeDetailListItems);

    /**
     * @brief Interface to dismiss progress bar.
     */
    void dismissDialog();

    /**
     * @brief Interface to notify broadcastCount.
     * @param broadcastCount : count of Items
     */
    void sendCountToProgress(int broadcastCount);

    /**
     * @brief Interface to display Toast message.
     */
    void displayToast(String displaymessage);

    /**
     * @brief Interface to update progress.
     */
    void updateProgress();

    void notifyBaselineResetComplete(boolean status);

    void notifyResetIvsm(boolean status);

    /**
     * @brief Interface to notify ExternalInputKey event to presenter.
     * @param externalInputKeyValue : external Input Key Value
     */
    void onExternalInputKeyObserved(int externalInputKeyValue);
}
