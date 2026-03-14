/**
 * Copyright (c) 2018-2019
 * All Rights Reserved by Thunder Software Technology Co., Ltd and its affiliates.
 * You may not use, copy, distribute, modify, transmit in any form this file
 * except in compliance with THUNDERSOFT in writing by applicable law.
 *
 */

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.data.PopupWindowData;

/**
 * PopupWindowCallback is used to do operation of popup window.
 */
public interface PopupWindowCallback {

    /**
     * Reconnect the link device.
     */
    public void reconnect();

    /**
     * Request the projection application of the phone go foreground.
     */
    public void reqGoToForeground();

    /**
     * Call linkservice to show projection.
     */
    public void showProjection();

    /**
     * Pair the BT phone.
     */
    public void pairBtPhone(PopupWindowData data);

}
