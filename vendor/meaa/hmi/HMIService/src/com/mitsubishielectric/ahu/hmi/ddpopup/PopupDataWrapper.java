/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

/**
 * @brief Class used to hold Popup details.
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */
public class PopupDataWrapper {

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
     * Used to store the popup id.
     */
    private int mPopupId = -1;

    /**
     * Boolean to denote pairing sequence popup.
     */
    private boolean mPairingSequencePopupStatus = false;

    /**
     * @param extPopupReqInfo    : Instance of ExtPopupReqInfo
     * @param popupHandlerLister : Instance of {@link PopupHandlerListener}
     * @brief Constructor of PopupObject
     */
    public PopupDataWrapper(ExtPopupReqInfo extPopupReqInfo,
                            ExtPopupNotificationListener extPopupNotificationListener,
                            PopupHandlerListener popupHandlerLister, int popupId) {
        mExtPopupReqInfo = extPopupReqInfo;
        mExtPopupNotificationListener = extPopupNotificationListener;
        mPopupHandlerLister = popupHandlerLister;
        setPopupId(popupId);
    }

    /**
     * @param mExtPopupReqInfo : Instance of ExtPopupReqInfo
     * @brief Method for set ExtPopupReqInfo
     */
    public void setExtPopupReqInfo(ExtPopupReqInfo extPopupReqInfo) {
        mExtPopupReqInfo = extPopupReqInfo;
    }

    /**
     * @return ExtPopupReqInfo : Instance of ExtPopupReqInfo.
     * @brief Method to get ExtPopupReqInfo
     */
    public ExtPopupReqInfo getExtPopupReqInfo() {
        return mExtPopupReqInfo;
    }

    /**
     * @param mExtPopupNotificationListener : Instance of ExtPopupNotificationListener.
     * @breif Method for set ExtPopupNotificationListener
     */
    public void setExtPopupNotificationListener(ExtPopupNotificationListener
                                                        extPopupNotificationListener) {
        mExtPopupNotificationListener = extPopupNotificationListener;
    }

    /**
     * @return ExtPopupNotificationListener : Instance of ExtPopupNotificationListener
     * @brief Method to get ExtPopupNotificationListener
     */
    public ExtPopupNotificationListener getExtPopupNotificationListener() {
        return mExtPopupNotificationListener;
    }

    /**
     * @param mPopupHandlerLister : Instance of PopupHandlerListener
     * @breif Method for set PopupHandlerListener
     */
    public void setPopupHandlerLister(PopupHandlerListener popupHandlerLister) {
        mPopupHandlerLister = popupHandlerLister;
    }

    /**
     * @return PopupHandlerListener : Instance of PopupHandlerListener.
     * @brief Method to set PopupHandlerListener
     */
    public PopupHandlerListener getPopupHandlerLister() {
        return mPopupHandlerLister;
    }

    /**
     * @param popupId : Contains the popup Id
     * @breif Method for set Popup Id
     */
    private void setPopupId(int popupId) {
        mPopupId = popupId;
    }

    /**
     * @return int : Return the Popup Id
     * @brief Method to get Popup Id
     */
    public int getPopupId() {
        return mPopupId;
    }
}

