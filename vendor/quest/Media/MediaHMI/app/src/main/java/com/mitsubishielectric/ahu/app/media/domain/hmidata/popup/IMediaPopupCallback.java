/**
 * @file        IMediaPopupCallback.java
 * @brief       Interface for defining media popup callback methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jimmy Venattu
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

/**
 * @brief Interface for HMI to Service popup API calls.
 */
public interface IMediaPopupCallback {
    /**
     * @brief Notify popup timeout
     */
    void onPopupTimeout(int popupId);

    /**
     * @brief Notify popup button selected
     */
    void onButtonSelected(int popupId, int buttonId);

    /**
     * @brief Notify popup visible.
     */
    default void isVisiblePopup(boolean isVisible) {
    }

    /**
     * @brief source popup button selected.
     */
    default void onSourcePopupButtonSelected(int popupId, int buttonId, int sourceType) {
    }
}