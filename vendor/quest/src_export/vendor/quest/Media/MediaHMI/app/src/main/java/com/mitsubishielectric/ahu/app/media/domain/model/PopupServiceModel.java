/**
 * @file        PopupServiceModel.java
 * @brief       Popup model class used to bind service and show Popup
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Arjun M R
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This model class used to bind Popup service and Show popup.
 */
public class PopupServiceModel extends MediaBaseModelImpl implements IPopupServiceModel {

    /**
     * Instance of IPopupServiceModel
     */
    private static IPopupServiceModel sPopupModel;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PopupServiceModel.
     */
    private PopupServiceModel() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of IPopupServiceModel
     * @return IPopupServiceModel : Instnce of IPopupServiceModel.
     */
    public static synchronized IPopupServiceModel getInstance() {
        TraceLog.entryLog();
        if (sPopupModel == null) {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "sPopupModel is null");
            sPopupModel = new PopupServiceModel();
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "sPopupModel is null");
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "sPopupModel is not null");
        }
        TraceLog.exitLog();
        return sPopupModel;
    }

    /**
     * @brief Overridden method to show popup.
     * @param popupObject : Instance of PopupObject
     * @return int : Receipt number of Popup.
     */
    @Override
    public int showPopup(PopupObject popupObject) {
        TraceLog.entryLog();
        int receiptNumber = MediaConstants.RADIO_ANNOUNCEMENT_INVALID_RECEIPT;

        TraceLog.log(Log.INFO, MediaConstants.TAG, "BindStatus = "
                + ServiceInterfaceManager.getInstance().getPopupBindStatus()
                + " popupObject: " + popupObject.getExtPopupReqInfo()
                + " PopupNotification : " + popupObject.getExtPopupNotificationListener());

        if (ServiceInterfaceManager.getInstance().getPopupBindStatus()) {
            try {
                receiptNumber = PopupManager.getInstance().show(popupObject.getExtPopupReqInfo(),
                        popupObject.getExtPopupNotificationListener());
                popupObject.getPopupHandlerLister().onPopupShowComplete(receiptNumber);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "receiptNumber = " + receiptNumber);
                sLogUtility.info(MediaHmiLogIds.POPUP_SERVICE_MODEL_POPUP_RECEIPT_NUMBER, receiptNumber);
            } catch (IllegalArgumentException exception) {
                TraceLog.exceptionLog("IllegalArgumentException ", exception);
                sLogUtility.warn(MediaHmiLogIds.POPUP_SERVICE_MODEL_POPUP_ILLEGAL_ARGUMENT_EXCEPTION,
                        exception.getMessage());
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("RemoteException ", exception);
                sLogUtility.warn(MediaHmiLogIds.POPUP_SERVICE_REMOTE_EXCEPTION, exception.getMessage());
            }
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "showPopup mPopupManager is null");
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "showPopup.mPopupManager");
        }
        TraceLog.exitLog();
        return receiptNumber;
    }

    /**
     * @brief Overridden method to show popup.
     * @param receiptNo : receipt no of the popup that needs to be canceled
     * @return boolean : Cancel status
     */
    @Override
    public boolean cancelPopup(int receiptNo) {
        boolean cancelStatus = false;
        if (ServiceInterfaceManager.getInstance().getPopupBindStatus()) {
            try {
                cancelStatus = PopupManager.getInstance().cancel(receiptNo, true);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "cancel status = " + cancelStatus);
                sLogUtility.info(MediaHmiLogIds.POPUP_SERVICE_MODEL_POPUP_CANCEL_STATUS, cancelStatus);
            } catch (IllegalArgumentException | RemoteException exception) {
                TraceLog.exceptionLog("exception in cancelPopUp ", exception);
                sLogUtility.warn(MediaHmiLogIds.POPUP_SERVICE_MODEL_POPUP_CANCEL_STATUS_EXCEPTION,
                        exception.getMessage(), "exception in cancelPopUp ");
            }
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "mPopupManager is null, ");
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "cancelPopup mPopupManager is null");
        }
        return cancelStatus;
    }

    /**
     * @brief Method to update popup
     * @param receiptNo : receiptNo of the popup that need to be updated
     * @param popupUpdateInfo : ExtPopupUpdateInfo object
     * @return boolean : update status
     */
    @Override
    public boolean updatePopup(int receiptNo, ExtPopupUpdateInfo popupUpdateInfo) {
        boolean updateStatus = false;
        if (ServiceInterfaceManager.getInstance().getPopupBindStatus()) {
            try {
                updateStatus = PopupManager.getInstance().update(receiptNo, popupUpdateInfo);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "update status = " + updateStatus);
                sLogUtility.info(MediaHmiLogIds.POPUP_SERVICE_MODEL_POPUP_UPDATE_STATUS, updateStatus);
            } catch (IllegalArgumentException | RemoteException exception) {
                TraceLog.exceptionLog("exception in updatePopUp ", exception);
                sLogUtility.warn(MediaHmiLogIds.POPUP_SERVICE_MODEL_POPUP_UPDATE_STATUS_EXCEPTION,
                        exception.getMessage());
            }
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "mPopupManager is null, ");
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "updatePopup mPopupManager is null");
        }
        return updateStatus;
    }
}
