/**
 * @file        IWiFiDetailsView.java
 * @brief       Interface for Hard key implementation classes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Krishnendhu
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

/**
 * @brief Interface for Hard key implementation classes.
 */
public interface IExternalInputKeyView {

    /**
     * @brief Callback for listening to back button event
     */
    void onHkBackBtnPressed();

    /**
     * @brief Callback for view change notification
     */
    void onNotifyViewChange(int status);
}
