/**
 * @file       PopupOnDismiss.java.
 * @brief      This file contains Siriusxm PopupOnDismiss
 *             interface methods.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Anisha.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener;

/**
 * @brief This interface is for PopupOnDismiss class.
 */
public interface PopupOnDismiss {

    /**
     * @brief This method will be invoked when the popup is dismissed.
     */
    void onPopupDismiss();

    /**
     * @brief This method will be called when the popup is dismissed when parent is opened from widget.
     * @param shouldNavigateToWidget : Variable which specify the app should navigate to Widget
     *                                 screen or not.
     */
    default void onPopupDismiss(boolean shouldNavigateToWidget) {
        // override this method only when shouldNavigateToWidget is needed.
    }

}
