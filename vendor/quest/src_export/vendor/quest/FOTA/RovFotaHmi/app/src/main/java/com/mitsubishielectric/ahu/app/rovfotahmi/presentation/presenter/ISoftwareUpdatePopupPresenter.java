/**
 * @file ISoftwareUpdatePopupPresenter.java
 * @brief Interface class for SoftwareUpdatePopupPresenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.IRoVServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;

import java.util.List;

/**
 * @brief Interface class for SoftwareUpdatePopupPresenter
 */
public interface ISoftwareUpdatePopupPresenter {

    /**
     * @brief Method used to initialize the services.
     * @param context : Instance of Context.
     */
    void initialize(Context context);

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
     * Method used to update the contents of a popup
     * @param popupReceiptNumber : receipt number of the popup.
     * @param updateInfo : Instance of ExtPopupUpdateInfo which contains the details to be updated.
     * @return boolean : The result of operation true/false.
     */
    boolean updatePopup(int popupReceiptNumber, ExtPopupUpdateInfo updateInfo);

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
     * @brief Method used to set Ibinder.
     */
    void setPopUpBinder(IBinder iBinder);

    /**
     * @brief Method used to set IRoVServiceCallback.
     * @param serviceCallback : Instance of IRoVServiceCallback.
     */
    void setServiceCallback(IRoVServiceCallback serviceCallback);

    /**
     * Method for saving system state.
     * @param state boolean
     */
    void setSystemState(boolean state);

    /**
     * Method for saving electric vehicle state.
     * @param state boolean
     */
    void setEvState(boolean state);

    /**
     * @brief Method used to start user interaction thread when popup displayed.
     */
    void startUserInteractionThread();

    /**
     * @brief Method used to reschedule user interaction thread when user touches the popup.
     */
    void rescheduleUserInteractionThread();

    /**
     * @brief Method used to cancel user interaction thread when popup dismissed.
     */
    void cancelUserInteractionThread();

    /**
     * @brief Method used to remove popup type from the map
     * @param popupType : Defines the popup type/ map key
     */
    void removePopupFromMap(int popupType);
}
