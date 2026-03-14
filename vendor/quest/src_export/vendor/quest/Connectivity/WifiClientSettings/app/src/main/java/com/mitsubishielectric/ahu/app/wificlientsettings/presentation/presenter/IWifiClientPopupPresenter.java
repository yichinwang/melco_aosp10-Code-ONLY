package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

import java.util.List;

/**
 * @brief Interface class for WifiClientPopupPresenter
 */
public interface IWifiClientPopupPresenter {

    /**
     * @brief Method used to initialize the services.
     * @param context : Instance of Context.
     */
    void initialize(Context context);

    /**
     * @brief Overridden function used to unbind the Popup service connection.
     * @param wifiClientContext : Object of context.
     */
    void unbindPopupService(Context wifiClientContext);

    /**
     * @brief Method used to show popup.
     * @param popupType : Type of the popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status of current popup.
     */
    int showPopup(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener);

    /**
     * @brief Method used to dismiss current showing popup.
     * @param popupType : type of the popup.
     * @return boolean : Status of the current dismissing popup.
     */
    boolean dismissPopup(int popupType);

    /**
     * @brief Method used to dismiss all the currently showing popups.
     */
    void dismissAllPopup();

    /**
     * @brief Method used to dismiss all the popups.
     */
    void removeAllPopup();

    /**
     * @brief Method used to register id's of related attributes.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    void registerIntent(List<Intent> intentList, int popupReceiptNumber);

    /**
     * @brief Method used to dismiss current showing popup.
     * @param popupType : receipt number of current popup.
     * @return boolean : status of current dismissed popup.
     */
    boolean isShowing(int popupType);

    /**
     * @brief Method used to dismiss current showing popup.
     * @param popupType : receipt number of current popup.
     * @return boolean : status of current dismissed popup.
     */
    int getReceiptNumber(int popupType);

    /**
     * @brief Method used to remove receipt number from the list
     * @param popupType : popupType of current popup.
     */
    void removePopupFromList(int popupType);

    /**
     * Method used to clear instance
     */
    void clearPopupInstance();
}