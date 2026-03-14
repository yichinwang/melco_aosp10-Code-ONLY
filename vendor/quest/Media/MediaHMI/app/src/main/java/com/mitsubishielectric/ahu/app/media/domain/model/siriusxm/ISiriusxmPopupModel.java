/**
 * @file        ISiriusxmPopupModel.java
 * @brief       Interface denoting for ISiriusxmPopupModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;

import java.util.List;

/**
 * @brief Interface denoting for ISiriusxmPopupModel.
 */
public interface ISiriusxmPopupModel {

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
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @return boolean : Status of the current dismissing popup.
     */
    boolean dismissPopup(int mPopUpReceiptNumber);

    /**
     * @brief Method used to register id's of related attributes.
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @param isShowingDistractionPopup : driver distraction popup visibility.
     */
    boolean dismissPopup(int mPopUpReceiptNumber, boolean isShowingDistractionPopup);

    /**
     * @brief This method is called to play confirmation tone.
     * @param toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    void playSoundEffect(int toneType);

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    void playAlert(int toneType);

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    int getKeySenseValue();

    /**
     * @brief Method used to dismiss All showing popup.
     */
    void dismissAllPopup();

    /**
     * @brief Method used to register id's of related attributes.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    void registerIntent(List<Intent> intentList, int popupReceiptNumber);

    /**
     * @brief Method used to get the radioid.
     * @param context : Instance of context.
     * @param status : It represent the popup type is in app or out of app.
     * @param popupReceiptNumber : Variable to store popup receipt number.
     */
    String getRadioId(Context context, boolean status, int popupReceiptNumber);

    /**
     * @brief Method used to set message event feed back.
     * @param notificationAction : Variable to store notification action.
     * @param queueId : Variable to store the queue id.
     */
    void setUserMessageEventFeedback(int notificationAction, int popupReceiptNumber, int queueId);

    /**
     * @brief This method is used to handle the dynamic user button action in the notification.
     * @param notificationAction : The notification action performed.
     * @param popupReceiptNumber : Variable to store popup receipt number.
     * @param guId : Variable to store the guid.
     */
    void setUserMessageEventFeedbackWithGuId(int notificationAction, int popupReceiptNumber, String guId);

    /**
     * @brief Method to call setCurrentMessageEventVisible Api after displaying the popup.
     * @param queueId : Variable to store the queue id.
     * @return int : Status of setCurrentMessageEventVisible Api call.
     */
    int setCurrentMessageEventVisible(int queueId);

    /**
     * @brief Method to set the siriusxm manage notification coaching popup status.
     * @param status : Value to be set when pop up is visible or not.
     */
    void setManageNotificationPopupStatus(boolean status);

    /**
     * @brief  Method for get Active Phone.
     * @return String : Device Address.
     */
    String getActivePhone();

    /**
     * @brief To start dialing a number.
     * @param number :  Number to be dialed.
     * @param deviceId :  Device address à deviceData.getDeviceId().
     */
    void dial(String number, String deviceId);

    /**
     * @brief Method to set siriusxm up sell popup status.
     * @param status : Status of siriusxm up sell popup.
     */
    void setUpsellPopupStatus(boolean status);

    /**
     * @brief Method to set siriusxm subscription popup status.
     * @param status : Status of siriusxm subscription popup.
     */
    void setSubscriptionPopupStatus(boolean status);

    /**
     * @brief Method to set active sxm popup receipt number.
     * @param activePopupReceiptNumber : Receipt number.
     */
    void setActivePopupReceiptNumber(int activePopupReceiptNumber);

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    boolean isActiveCallAvailable();

    /**
     * @brief Method to set siriusxm no data popup status.
     * @param status : Status of siriusxm no data modal popup.
     */
    void setNoDataModalStatus(boolean status);

    /**
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    boolean getNoDataModalStatus();

    /**
     * @brief Method to set siriusxm block explicit popup status.
     * @param status : Status of siriusxm block explicit popup.
     */
    void setBlockExplicitPopupStatus(boolean status);

    /**
     * @brief Method to switch to sxm settings from vehicle preset.
     * @param receiptNumber : Pop up receipt number.
     * @param context : Instance of Context.
     */
    void switchToSettingsFromPreset(int receiptNumber, Context context);

    /**
     * @brief Method used to update the contents of a popup
     * @param popupReceiptNumber : receipt number of the popup.
     * @param updateInfo : Instance of ExtPopupUpdateInfo which contains the details to be updated.
     * @return boolean : The result of operation true/false.
     */
    boolean updatePopup(int popupReceiptNumber, ExtPopupUpdateInfo updateInfo);

    /**
     * @brief This method is used to remove inbox messages.
     * @param guid : Variable to store the guid.
     */
    void removeInboxMessage(String guid);

    /**
     * @brief  Method to get current source.
     * @return int : currentSource.
     */
    int getCurrentSource();

    /**
     * @brief Method to switch source to sxm.
     */
    void switchSourceToSxm();

    /**
     * @brief :Method to increment counter.
     */
    void incrementCounter();

    /**
     * @brief Method to get the counter.
     * @return int : Counter length.
     */
    int getCounter();

    /**
     * @brief Method to set driver distraction popup visible status.
     * @param popupVisibility : Set the driver distraction popup visibility.
     */
    void setDistractionPopupVisibleStatus(boolean popupVisibility);

    /**
     * @brief Method to get driver distraction popup visible status.
     * @return boolean : popup visibility status.
     */
    boolean getDistractionPopupVisibleStatus();
}
