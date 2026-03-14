/**
 * @file        PopupObject.java
 * @brief       This file used to hold Popup details.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Arjun M R
 */

package com.mitsubishielectric.ahu.app.media.domain.popupdata;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

/**
 * @brief Class used to hold Popup details.
 */
public class PopupObject {

    /**
     * Instance of ExtPopupReqInfo
     */
    private ExtPopupReqInfo mExtPopupReqInfo;

    /**
     * Instance of ExtPopupNotificationListener
     */
    private ExtPopupNotificationListener mExtPopupNotificationListener;

    /**
     * Instance of {@link PopupHandlerListener}
     */
    private PopupHandlerListener mPopupHandlerLister;

    /**
     * @brief Constructor of PopupObject
     * @param extPopupReqInfo : Instance of ExtPopupReqInfo
     * @param popupHandlerLister : Instance of {@link PopupHandlerListener}
     */
    public PopupObject(ExtPopupReqInfo extPopupReqInfo, ExtPopupNotificationListener extPopupNotificationListener,
                       PopupHandlerListener popupHandlerLister) {
        mExtPopupReqInfo = extPopupReqInfo;
        mExtPopupNotificationListener = extPopupNotificationListener;
        mPopupHandlerLister = popupHandlerLister;
    }

    /**
     * @brief Method for set ExtPopupReqInfo
     * @param extPopupReqInfo : Instance of ExtPopupReqInfo
     */
    public void setExtPopupReqInfo(ExtPopupReqInfo extPopupReqInfo) {
        mExtPopupReqInfo = extPopupReqInfo;
    }

    /**
     * @brief Method to get ExtPopupReqInfo
     * @return ExtPopupReqInfo : Instance of ExtPopupReqInfo.
     */
    public ExtPopupReqInfo getExtPopupReqInfo() {
        return mExtPopupReqInfo;
    }

    /**
     * @breif Method for set ExtPopupNotificationListener
     * @param extPopupNotificationListener : Instance of ExtPopupNotificationListener.
     */
    public void setExtPopupNotificationListener(ExtPopupNotificationListener
                                                         extPopupNotificationListener) {
        mExtPopupNotificationListener = extPopupNotificationListener;
    }

    /**
     * @brief Method to get ExtPopupNotificationListener
     * @return ExtPopupNotificationListener : Instance of ExtPopupNotificationListener
     */
    public ExtPopupNotificationListener getExtPopupNotificationListener() {
        return mExtPopupNotificationListener;
    }

    /**
     * @breif Method for set PopupHandlerListener
     * @param popupHandlerLister : Instance of PopupHandlerListener
     */
    public void setPopupHandlerLister(PopupHandlerListener popupHandlerLister) {
        mPopupHandlerLister = popupHandlerLister;
    }

    /**
     * @brief Method to set PopupHandlerListener
     * @return PopupHandlerListener : Instance of PopupHandlerListener.
     */
    public PopupHandlerListener getPopupHandlerLister() {
        return mPopupHandlerLister;
    }
}
