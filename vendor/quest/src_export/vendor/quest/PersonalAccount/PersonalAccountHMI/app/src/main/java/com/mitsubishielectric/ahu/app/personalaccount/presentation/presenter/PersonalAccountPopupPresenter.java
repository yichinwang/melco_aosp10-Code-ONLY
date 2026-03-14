
/**
 * @file        PersonalAccountPopupPresenter.java
 * @brief       PersonalAccountPopupPresenter is used to handle presenter operations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPopupModel;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @brief PersonalAccountPopupPresenter is used to handle presenter operations.
 */
public class PersonalAccountPopupPresenter implements
        IPersonalAccountPopupPresenter {

    /**
     * Instance of PersonalAccountPopupPresenter.
     */
    private static PersonalAccountPopupPresenter sInstance;

    /**
     * Instance of IPersonalAccountPopupModel.
     */
    private PersonalAccountPopupModel mPersonalAccountPopupModel;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief private constructor for PersonalAccountPopupPresenter.
     * @param context : Instance of Context.
     */
    private PersonalAccountPopupPresenter(Context context) {
        mPersonalAccountPopupModel = PersonalAccountPopupModel.getInstance(context);
    }

    /**
     * @brief To get the instance of PersonalAccountPopupPresenter
     * @param context : Instance of Context.
     * @return PersonalAccountPopupPresenter : PersonalAccountPopupPresenter instance
     */
    public static synchronized PersonalAccountPopupPresenter getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new PersonalAccountPopupPresenter(context);
        }
        return sInstance;
    }

    /**
     * @brief Method used to show popup.
     * @param popupType : Type of popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status of current popup.
     */
    @Override
    public int showPopup(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener) {
        mLogUtility.info(LogUtilityConstants.PA_POPUP_PRESENTER_SHOW_POPUP_TYPE, popupType);
        int status = UiConstants.DEFAULT_SHOWING_STATUS;
        if (mPersonalAccountPopupModel != null) {
            status = mPersonalAccountPopupModel.showPopup(popupType, reqInfo,
                    popupNotificationListener);
        }
        mLogUtility.info(LogUtilityConstants.PA_POPUP_PRESENTER_SHOW_POPUP_STATUS, status);
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @return boolean : Status of the current dismissing popup.
     */
    @Override
    public boolean dismissPopup(int mPopUpReceiptNumber) {
        mLogUtility.info(LogUtilityConstants.PA_POPUP_PRESENTER_DISMISS_POPUP_RECEIPT_NUMBER, mPopUpReceiptNumber);
        boolean status = false;
        if (mPersonalAccountPopupModel != null) {
            status = mPersonalAccountPopupModel.dismissPopup(mPopUpReceiptNumber);
        }
        mLogUtility.info(LogUtilityConstants.PA_POPUP_PRESENTER_DISMISS_POPUP_STATUS, status);
        return status;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public void dismissAllPopup() {
        mPersonalAccountPopupModel.dismissAllPopup();
    }

    /**
     * @brief Method used to register id's of related attributes.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        mLogUtility.info(LogUtilityConstants.PA_POPUP_PRESENTER_REGISTER_INTENT_RECEIPT_NUMBER, popupReceiptNumber);
        if (mPersonalAccountPopupModel != null) {
            mPersonalAccountPopupModel.registerIntent(intentList, popupReceiptNumber);
        }
    }

    /**
     * @brief Method is used to dismiss popup with type
     * @param popupType : Type of popup
     * @return boolean : Status of the popup dismiss operation.
     */
    @Override
    public boolean dismissWithType(int popupType) {
        boolean status = false;
        if (mPersonalAccountPopupModel != null) {
            status = mPersonalAccountPopupModel.dismissWithType(popupType);
            mLogUtility.info(LogUtilityConstants.PA_POPUP_PRESENTER_DISMISS_WITH_TYPE_STATUS, status);
        }
        return status;
    }

    /**
     * Method to return popup Service Connection
     * @return service connection status
     */
    @Override
    public boolean isPopupServiceConnected() {
        boolean isPopupServiceConnected = false;
        if (mPersonalAccountPopupModel != null) {
            isPopupServiceConnected = mPersonalAccountPopupModel.isPopupServiceConnected();
        }
        return isPopupServiceConnected;
    }

    /**
     * Method to establish popup Service Connection
     */
    @Override
    public void connectPopupService() {
        if (mPersonalAccountPopupModel != null) {
            mPersonalAccountPopupModel.bindPopupService();
        }
    }

    /**
     * Method for update receipt number to list
     * @param type : value of type
     * @param receiptNumber : value of receipt number
     */
    public void updateReceiptNumber(int type, int receiptNumber) {
        if (mPersonalAccountPopupModel != null) {
            mPersonalAccountPopupModel.updateReceiptNumber(type, receiptNumber);
        }
    }

    /**
     * @brief Method to get popup display status
     * @param popupType : Type of popup
     * @return boolean : Popup display status
     */
    public boolean getPopupDisplayStatus(int popupType) {
        boolean displayStatus = false;
        if (mPersonalAccountPopupModel != null) {
            displayStatus = mPersonalAccountPopupModel.getPopupDisplayStatus(popupType);
        }
        mLogUtility.info(LogUtilityConstants.PA_POPUP_PRESENTER_GET_POPUP_DISPLY_STATUS, displayStatus);
        return displayStatus;
    }

    /**
     * @brief Method used to force remove popup showStatus.
     */
    public void onForceRemovePopupShowStatus(int popupType) {
        if (mPersonalAccountPopupModel != null) {
            mPersonalAccountPopupModel.onForceRemovePopupShowStatus(popupType);
        }

    }
}


