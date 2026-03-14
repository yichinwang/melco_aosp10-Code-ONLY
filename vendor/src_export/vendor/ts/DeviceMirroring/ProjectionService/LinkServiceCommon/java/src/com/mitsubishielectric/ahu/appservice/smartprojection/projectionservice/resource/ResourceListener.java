///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    ResourceListener.java
/// @brief   The interface of ResourceListener.
/// @details The interface is used to callback LinkController.
/// @version 1.0
/// @author  fengdening
/// @date    2018-08-02
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-08-02                 fengdening                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource;


import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

import java.util.List;

/**
 * The interface of ResourceListener.
 */
public interface ResourceListener {

    /**
     * Returns the linkMode of current connecting device.
     *
     * @return The linkMode of current connecting device.
     */
    public int getCurrLinkMode();

    /**
     * Called to request video focus.
     *
     * @param requestType  0 mean show projection video; 1 mean show native screen.
     *
     */
    public void onVideoFocusStatusChanged(int requestType);

    /**
     * Notify LinkService phone call status changed.
     *
     * @param state  state of phone call.
     *
     */
    public void onPhoneCallStateChanged(int state);

    /**
     * Callback of popup button.
     *
     * @param popupType  type of popup window.
     * @param btnId  button id of popup window.
     * @param popupData  data of popup window..
     */
    public void onPopupButtonClick(int popupType, int btnId,PopupData popupData);

    public void resetTagReturnNative();
}
