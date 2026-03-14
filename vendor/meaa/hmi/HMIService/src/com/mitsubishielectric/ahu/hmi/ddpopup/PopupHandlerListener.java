/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

/**
 * Interface to notify about popup show completion
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */
public interface PopupHandlerListener {

    /**
     * @param receipt : Receipt number of popup
     * @brief Invoked when popup show method is invoked to popup service
     */
    void onPopupShowComplete(int receipt);
}
