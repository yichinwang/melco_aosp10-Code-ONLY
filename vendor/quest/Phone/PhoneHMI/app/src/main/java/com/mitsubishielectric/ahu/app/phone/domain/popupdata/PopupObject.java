/**
 * @file        PopupObject.java
 * @brief       This file used to hold Popup details.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Joshua Gomez
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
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
     * Used to store the popup id.
     */
    private int mPopupId = PhoneHmiConstants.INVALID_TYPE;

    /**
     * Boolean to denote pairing sequence popup.
     */
    private boolean mPairingSequencePopupStatus = false;

    /**
     * @brief Constructor of PopupObject
     * @param extPopupReqInfo : Instance of ExtPopupReqInfo
     * @param popupHandlerLister : Instance of {@link PopupHandlerListener}
     */
    public PopupObject(ExtPopupReqInfo extPopupReqInfo, ExtPopupNotificationListener extPopupNotificationListener,
                       PopupHandlerListener popupHandlerLister, int popupId) {
        mExtPopupReqInfo = extPopupReqInfo;
        mExtPopupNotificationListener = extPopupNotificationListener;
        mPopupHandlerLister = popupHandlerLister;
        setPopupId(popupId);
    }

    /**
     * @brief Constructor of PopupObject
     * @param extPopupReqInfo : Instance of ExtPopupReqInfo
     * @param extPopupNotificationListener : ExtPopupNotificationListener;
     * @param popupHandlerLister : Instance of {@link PopupHandlerListener}
     * @param popupId : Popup id.
     */
    public PopupObject(ExtPopupReqInfo extPopupReqInfo, ExtPopupNotificationListener extPopupNotificationListener,
                       PopupHandlerListener popupHandlerLister, int popupId, boolean isPairingPopup) {
        mExtPopupReqInfo = extPopupReqInfo;
        mExtPopupNotificationListener = extPopupNotificationListener;
        mPopupHandlerLister = popupHandlerLister;
        setPopupId(popupId);
        setPairingSequencePopup(isPairingPopup);
    }

    /**
     * @brief Method used to get status of pairing sequence popup.
     * @return boolean : Status of pairing sequence popup.
     */
    public boolean getPairingSequencePopupStatus() {
        return mPairingSequencePopupStatus;
    }

    /**
     * @brief Method used to set pairing sequence popup status.
     * @param pairingSequencePopupStatus : Status of pairing sequence popup.
     */
    private void setPairingSequencePopup(boolean pairingSequencePopupStatus) {
        this.mPairingSequencePopupStatus = pairingSequencePopupStatus;
    }

    /**
     * @brief Method for set ExtPopupReqInfo
     * @param mExtPopupReqInfo : Instance of ExtPopupReqInfo
     */
    public void setExtPopupReqInfo(ExtPopupReqInfo mExtPopupReqInfo) {
        this.mExtPopupReqInfo = mExtPopupReqInfo;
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
     * @param mExtPopupNotificationListener : Instance of ExtPopupNotificationListener.
     */
    public void setExtPopupNotificationListener(ExtPopupNotificationListener
                                                         mExtPopupNotificationListener) {
        this.mExtPopupNotificationListener = mExtPopupNotificationListener;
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
     * @param mPopupHandlerLister : Instance of PopupHandlerListener
     */
    public void setPopupHandlerLister(PopupHandlerListener mPopupHandlerLister) {
        this.mPopupHandlerLister = mPopupHandlerLister;
    }

    /**
     * @brief Method to set PopupHandlerListener
     * @return PopupHandlerListener : Instance of PopupHandlerListener.
     */
    public PopupHandlerListener getPopupHandlerLister() {
        return mPopupHandlerLister;
    }

    /**
     * @breif Method for set Popup Id
     * @param popupId : Contains the popup Id
     */
    private void setPopupId(int popupId) {
        this.mPopupId = popupId;
    }

    /**
     * @brief Method to get Popup Id
     * @return int : Return the Popup Id
     */
    public int getPopupId() {
        return mPopupId;
    }
}
