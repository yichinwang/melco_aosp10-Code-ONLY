/**
 * @file        PowerModePopupHandler.java
 * @brief       Popup handler class for power mode functionality.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Raneesh Ahmed
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.IProjectionScreenShowingObserver;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPowerModePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PowerModePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICallDetailsView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup handler class for power mode functionality
 */
public class PowerModePopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, ICallDetailsView, IProjectionScreenShowingObserver {

    /**
     * @brief Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of IDeviceSettingsPresenter.
     */
    private static IDeviceSettingsPresenter sDeviceSettingsPresenter;

    /**
     * Instance to keep switch projection status
     */
    private static boolean sSwitchToProjectionScreen = false;

    /**
     * String constant to hold button action Ok.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * String constant to hold button action yes.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Hashmap holding receipt number of displayed popup
     */
    private static ConcurrentHashMap<Integer, String> sReceiptShowMap = new ConcurrentHashMap<>();

    /**
     * String constant to hold button action no.
     */
    private static final String ACTION_NO = "com.mitsubishielectric.ahu.app.phone.no";

    /**
     * Variable to store ReceiptNumber of popup
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * @breif Presenter to handle power mode actions
     */
    private static IPowerModePresenter sPowerModePresenter;

    /**
     * Variable to keep static instance of PowerModePopupHandler
     */
    private static PowerModePopupHandler sInstance;

    /**
     * Instance of context
     */
    private Context mContext;

    /**
     * Presenter instance of call details
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     *  Instance of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * @brief Constructor of PowerModePopupHandler.
     * @param context : Instance of Context.
     */
    private PowerModePopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        registerObserver();
        sPowerModePresenter = PowerModePresenter.getInstance();
        sDeviceSettingsPresenter = DeviceSettingsPresenter
                .getInstance(mContext);
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        TraceLog.exitLog();

    }

    /**
     * @brief Method used to set Observer.
     */
    private void registerObserver() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_PROJECTION_SCREEN_SHOWING,
                this);
        TraceLog.exitLog();
    }

    /**
     * Method to get singleton instance of PowerModePopupHandler
     * @param context : Instance of Context
     * @return PowerModePopupHandler : Instance of PowerModePopupHandler
     */
    public static synchronized PowerModePopupHandler getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new PowerModePopupHandler(context);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.S_INSTANCE_IS_NOT_NULL);
        }
        TraceLog.exitLog();
        return  sInstance;
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null) {
            if (sDeviceSettingsPresenter.isProjectionScreenShown()) {
                sSwitchToProjectionScreen = true;
                // hide projection screen
                sDeviceSettingsPresenter.showOrHideProjectionScreen(false);
                sLogUtility.info(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_SHOW_POPUP_HIDE_PROJ_SCREEN);
            } else {
                sSwitchToProjectionScreen = false;
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "Projection screen is not on top");
                sLogUtility.info(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_SHOW_POPUP_NOT_PROJ_SCREEN);
            }

            int eventType = bundle.getInt(PhoneConstants.KEY_POWER_MODE_EVENT_TYPE,
                    PhoneConstants.PowerModePopupType.UNKNOWN);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mEventType = " + eventType);
            sLogUtility.info(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_POPUP_EVENT_TYPE, eventType);

            ExtPopupReqInfo extPopupReqInfo = null;
            if (eventType == PhoneConstants.PowerModePopupType.POWER_OFF) {
                extPopupReqInfo = preparePowerOffPopupReqInfo();
            } else if (eventType == PhoneConstants.PowerModePopupType.CANT_POWER_OFF) {
                extPopupReqInfo = prepareCantPowerOffPopupReqInfo();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_POPUP_INVALID_EVENT_TYPE, eventType);
            }

            if (extPopupReqInfo != null) {
                if (mPopupPresenter != null) {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "powermodeOpen");
                    if (sReceiptShowMap != null && sReceiptShowMap.size() > PhoneHmiConstants.MAP_SIZE_ZERO) {
                        Iterator iterator = sReceiptShowMap.keySet().iterator();
                        while (iterator.hasNext()) {
                            int recieptNumber = (int) iterator.next();
                            if (recieptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "powermodeOpen recieptNumber :"
                                        + recieptNumber);
                                cancelPopup(recieptNumber);
                            }
                        }
                    }
                    sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(extPopupReqInfo,
                            this, this,
                            PhoneHmiConstants.PhonePopupIds.POWER_MODE_POPUP));
                    mCallDetailsPresenter.addView(this);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                    sLogUtility.warn(PhoneHmiLogIds.PMPH_SP_MPOPUP_PRSNTR_NULL);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_POPUP_RECEIPT_NUMBER, sReceiptNumber);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PMPH_SP_EXT_POPUP_REQINFO_NULL);
            }
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param position : position
     * @param receiptNumber : receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo : return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param i : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener for handling sReceiptNumber
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        sLogUtility.info(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_POPUP_DISPLAY_STATUS, displayStatus,
                "display status = " + displayStatus);
        sLogUtility.info(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_POPUP_EXT_INFO, extInfo,
                "extInfo = " + extInfo);
        sLogUtility.info(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_POPUP_RECEIPT_NUMBER, sReceiptNumber,
                "sReceiptNumber = " + sReceiptNumber);

        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            sReceiptShowMap.put(sReceiptNumber, PhoneHmiConstants.SHOW_POPUP);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            if (sSwitchToProjectionScreen) {
                sDeviceSettingsPresenter.showOrHideProjectionScreen(true);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "onPopupCancelled - switching to projection");
                sLogUtility.info(PhoneHmiLogIds.POWER_MODE_POPUP_HANDLER_ON_CANCEL_SWITCH_TO_PROJ_SCREEN);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "onPopupCancelled - no need to switch to projection");
                sLogUtility.info(PhoneHmiLogIds.POWER_MODE_POPUP_HANDLER_ON_CANCEL_NOT_PROJ_SCREEN);
            }
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.POWER_MODE_POPUP, sReceiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            sReceiptShowMap.remove(receiptNumber);
            mCallDetailsPresenter.removeView(this);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "Invalid display status");
            sLogUtility.warn(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_INVALID_DISPLAY_STATUS,  "Invalid display status");
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Cancels the popup with the respective receipt number
     * @param receiptNumber : receiptNumber value
     */
    private static void cancelPopup(int receiptNumber) {
        TraceLog.entryLog();
        try {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + receiptNumber + "]");
            sLogUtility.info(PhoneHmiLogIds.POWER_MODE_POPUP_HANDLER_CANCEL_POPUP, receiptNumber,
                    "cancelling popup = [" + receiptNumber + "]");
            boolean cancelReturn = PopupManager.getInstance().cancel(receiptNumber, true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.POWER_MODE_POPUP_HANDLER_CANCEL_RETURN_VALUE, cancelReturn,
                    "cancel() return value = [" + cancelReturn + "]");
            if (!cancelReturn) {
                sReceiptCancelMap.put(receiptNumber, PhoneHmiConstants.CANCEL_POPUP);
            }
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Powermode popup exception_", exception);
            sLogUtility.warn(PhoneHmiLogIds.POWER_MODE_POPUP_HANDLER_CANCEL_POPUP_EXCEPTION,
                    exception.getLocalizedMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if the popup is already shown or not
     * @return boolean : true if popup is shown
     */
    public boolean isAlreadyShown() {
        TraceLog.entryLog();
        boolean status = false;
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            status = true;
        }
        sLogUtility.info(PhoneHmiLogIds.POWER_MODE_POPUP_HANDLER_IS_ALREADY_SHOWN, status);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAlreadyShown : " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief This method prepare ExtPopupReqInfo for PhoneConstants.PowerModeEvent.CANT_POWER_OFF Popup
     * @return Instance of ExtPopupReqInfo
     */
    private ExtPopupReqInfo prepareCantPowerOffPopupReqInfo() {
        TraceLog.entryLog();
        ExtPopupReqInfo reqInfo = null;
        if (mContext != null) {
            RemoteViews remoteViews;
            int[] buttonIds;
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);
                remoteViews.setTextViewText(R.id.text_view_message, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.CANT_POWER_OFF_MESSAGE));

                remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.OK));

                setRemoteViewButton(PhoneUtilities.getResourceString(mContext,
                        PhoneHmiConstants.PowerModePopup.CLOSE_TEXT), R.id.image_view_icon_close, ACTION_CLOSE,
                        remoteViews);
                setRemoteViewButton(PhoneHmiConstants.PowerModePopup.OK_TEXT, R.id.button_one, ACTION_OK,
                        remoteViews);
                buttonIds = new int[] {R.id.button_one, R.id.image_view_icon_close};

            } else {
                remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.popup_one_button);
                remoteViews.setTextViewText(R.id.txt_message, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.CANT_POWER_OFF_MESSAGE));
                remoteViews.setTextViewText(R.id.btn_ok, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.OK));

                setRemoteViewButton(PhoneUtilities.getResourceString(mContext,
                        PhoneHmiConstants.PowerModePopup.CLOSE_TEXT), R.id.relative_layout_close, ACTION_CLOSE,
                        remoteViews);
                setRemoteViewButton(PhoneHmiConstants.PowerModePopup.OK_TEXT, R.id.btn_ok, ACTION_OK,
                        remoteViews);
                buttonIds = new int[] {R.id.btn_ok, R.id.relative_layout_close};
            }

            reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.PowerModePopup.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setContent(remoteViews)
                    .setUserOperation(true).setCanceledOnTouchOutside(true)
                    .setDisplayTime(PhoneHmiConstants.PowerModePopup.DISPLAY_TIME);

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            TraceLog.exitLog();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "prepareCantPowerOffPopupReqInfo mContext  is null");
            sLogUtility.warn(PhoneHmiLogIds.PMPH_PCPOPRI_MCONTEXT_NULL);
        }
        return reqInfo;
    }

    /**
     * @brief This method prepare ExtPopupReqInfo for PhoneConstants.PowerModeEvent.POWER_OFF Popup
     * @return Instance of ExtPopupReqInfo
     */
    private ExtPopupReqInfo preparePowerOffPopupReqInfo() {
        TraceLog.entryLog();
        ExtPopupReqInfo reqInfo = null;
        if (mContext != null) {
            RemoteViews remoteViews;
            int[] buttonIds;
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.two_button_popup_with_one_message);
                remoteViews.setTextViewText(R.id.text_view_title, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.POWER_OFF_TITLE));
                remoteViews.setTextViewText(R.id.text_view_message1, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.POWER_OFF_MESSAGE));
                remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.YES));
                remoteViews.setTextViewText(R.id.button_two, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.NO));
                setRemoteViewButton(PhoneHmiConstants.PowerModePopup.YES_TEXT,
                        R.id.button_one, ACTION_YES, remoteViews);
                setRemoteViewButton(PhoneHmiConstants.PowerModePopup.NO_TEXT,
                        R.id.button_two, ACTION_NO, remoteViews);
                setRemoteViewButton(PhoneHmiConstants.PowerModePopup.CLOSE_TEXT,
                        R.id.image_view_icon_close, ACTION_CLOSE, remoteViews);
                buttonIds = new int[] {R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {
                remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.popup_two_button_with_title);
                remoteViews.setTextViewText(R.id.tv_title, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.POWER_OFF_TITLE));
                remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.POWER_OFF_MESSAGE));
                remoteViews.setTextViewText(R.id.btn_yes, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.YES));
                remoteViews.setTextViewText(R.id.btn_cancel, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PowerModePopup.NO));
                setRemoteViewButton(PhoneHmiConstants.PowerModePopup.YES_TEXT, R.id.btn_yes,
                        ACTION_YES, remoteViews);
                setRemoteViewButton(PhoneHmiConstants.PowerModePopup.NO_TEXT, R.id.btn_cancel,
                        ACTION_NO, remoteViews);
                setRemoteViewButton(PhoneHmiConstants.PowerModePopup.CLOSE_TEXT,
                        R.id.relative_layout_close, ACTION_CLOSE, remoteViews);
                buttonIds = new int[] {R.id.btn_yes, R.id.btn_cancel, R.id.relative_layout_close};
            }
            reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.PowerModePopup.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setContent(remoteViews)
                    .setUserOperation(true).setCanceledOnTouchOutside(true)
                    .setDisplayTime(PhoneHmiConstants.DEFAULT_ZERO);
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            TraceLog.exitLog();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "prepareCantPowerOffPopupReqInfo reqInfo is null");
            sLogUtility.warn(PhoneHmiLogIds.PMPH_PPOPRI_MCONTEXT_NULL);
        }
        return reqInfo;
    }

    /**
     * @brief Method to set remote view button
     * @param name : Button name.
     * @param resId : Button resource id.
     * @param action : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void setRemoteViewButton(String name, int resId, String action, RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (mContext != null && PopupManager.getInstance() != null) {
            final Intent onClickIntent = PopupManager.getInstance().createIntent();
            onClickIntent.setClass(mContext.getApplicationContext(),
                    PowerModePopupReceiver.class);
            onClickIntent.setAction(action);
            onClickIntent.putExtra(name, resId);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, 1,
                    onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            if (remoteViews != null) {
                remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
                sLogUtility.warn(PhoneHmiLogIds.PMPH_SRVB_REMOTE_VIEWS_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "setRemoteViewButton mContext or PopupManager is null");
            sLogUtility.warn(PhoneHmiLogIds.PMPH_SRVB_MCONTEXT_OR_POPUP_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when call status is changed
     * @param callDataList : Contains call data list
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null && !callDataList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "allCallsList  : "
                    + callDataList.toString());
            sLogUtility.info(PhoneHmiLogIds.PHONE_POWER_MODE_POPUP_HANDLER_CALL_STATUS_CHANGED,
                    callDataList.toString());
            boolean isAnyActiveCallsAvailable = false;
            for (CallData callData : callDataList) {
                if (callData != null) {
                    if (callData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                        isAnyActiveCallsAvailable = true;
                    }
                }
            }
            if (!isAnyActiveCallsAvailable) {
                // no active calls, so cancel the popup
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "no active calls -> handlePopupCancel");
                sLogUtility.info(PhoneHmiLogIds.POWER_MODE_POPUP_HANDLER_NO_ACTIVE_CALL_CLOSE_POPUP);
                handlePopupCancel();
            }
        } else {
            // call list is empty or null, close the popup
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList is null or empty");
            sLogUtility.warn(PhoneHmiLogIds.POWER_MODE_POPUP_HANDLER_CALL_STATUS_CALLDATALIST_EMPTY);
            handlePopupCancel();
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update call duration.
     * @param callId  : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        // Do nothing
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        // Do Nothing
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        //do nothing.
    }

    /**
     * @brief Overridden function used to remove the multi call screen.
     * @param callDataList : Contains the call detail list
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        // Do Nothing
    }

    /**
     * @brief Function used to notify PU0047 popup for close.
     */
    @Override
    public void closePU0047Popup() {
        // Do Nothing
    }

    /**
     * @brief Overridden function used to end call and dial Popup
     */
    @Override
    public void closeEndCallAndDialPopup() {
        //Do nothing
    }

    /**
     * @brief Function used to notify to close end call and dial popup.
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //Do Nothing
    }

    /**
     * @brief Invoked when popup is cancelled
     */
    private static void handlePopupCancel() {
        TraceLog.entryLog();
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            cancelPopup(sReceiptNumber);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.POWER_MODE_POPUP_HANDLER_POPUP_INVALID_RECEIPT_NUMBER, sReceiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @Brief Method used to trigger when ever projection screen showing.
     */
    @Override
    public void onProjectionScreenShowing(boolean isShowing) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.POWER_MODE_POPUP_HANDLER_ON_PROJ_SCREEN_SHOWING, isShowing);
        if (isShowing) {
            handlePopupCancel();
        } else {
            // Ignore event
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify package name while top activity changed.
     * @param packageName : package name.
     */
    @Override
    public void packageNameOnTopActivityChanged(String packageName) {
        //Do nothing
    }

    /**
     * @brief BroadcastReceiver class to receive button actions from Power Mode popups
     */
    public static class PowerModePopupReceiver extends BroadcastReceiver {

        /**
         * @brief Callback method when a broadcast is received
         * @param context : Instance of Context
         * @param intent : Instance of Intent
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                String action = intent.getAction();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + action);
                sLogUtility.info(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_RECEIVER_ACTION,
                        "PowerModePopupHandler PowerModePopupReceiver action", "intent.action =  " + action);

                switch (action) {
                    case ACTION_OK:
                    case ACTION_CLOSE:
                        handlePopupCancel();
                        break;
                    case ACTION_YES:
                        handlePopupYesPressed();
                        break;
                    case ACTION_NO:
                        handlePopupNoPressed();
                        break;
                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                        sLogUtility.warn(PhoneHmiLogIds.PWR_MODE_POPUP_HANDLER_RECEIVER_INVALID_ACTION,
                                "PowerModePopupHandler PowerModePopupReceiver action", "Invalid action : " + action);
                        break;
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle when No button is pressed
         */
        private void handlePopupNoPressed() {
            TraceLog.entryLog();
            if (sPowerModePresenter != null) {
                sPowerModePresenter.onPowerOffPopupNoPressed();
                handlePopupCancel();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PMPH_HPNP_SPWR_MODE_PRSNTR_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle when Yes button is pressed
         */
        private void handlePopupYesPressed() {
            TraceLog.entryLog();
            if (sPowerModePresenter != null) {
                sPowerModePresenter.onPowerOffPopupYesPressed();
                handlePopupCancel();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PMPH_HPYP_SPWR_MODE_PRSNTR_NULL);
            }
            TraceLog.exitLog();
        }
    }
}
