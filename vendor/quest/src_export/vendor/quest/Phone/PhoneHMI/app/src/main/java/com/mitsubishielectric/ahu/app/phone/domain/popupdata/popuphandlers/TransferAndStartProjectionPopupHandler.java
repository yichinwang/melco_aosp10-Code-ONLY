/**
 * @file        TransferAndStartProjectionPopupHandler.java
 * @brief       Popup Handler class for Start Projection.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Joshua Gomez
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for Start Projection.
 */
public class TransferAndStartProjectionPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, TransferAndStartProjectionPopupHandler> sReceiptInstanceMap = new
            HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = 3;
    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = 0;
    /**
     * String constant to hold button action Yes.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";
    /**
     * String constant to hold button action No.
     */
    private static final String ACTION_NO = "com.mitsubishielectric.ahu.app.phone.no";
    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";
    /**
     * Names of action YES
     */
    private static final String NAME_YES = "button_yes";
    /**
     * Names of action CANCEL
     */
    private static final String NAME_CANCEL = "button_cancel";
    /**
     * Names of action CLOSE
     */
    private static final String NAME_CLOSE = "button_close";

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Instance of Context.
     */
    private Context mContext;
    /**
     * Bundle sent with the broadcast
     */
    private Bundle mBundle;
    /**
     * Intent corresponding to popup click event YES
     */
    private Intent mIntentYes;

    /**
     * Instance of ScreenResolution
     */
    private ScreenResolution mScreenResolution;
    /**
     * Boolean to denote userInteraction.
     */
    private boolean mUserInteraction = false;

    /**
     * Intent corresponding to popup click event Close
     */
    private Intent mIntentClose;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentId = 0;

    /**
     * Presenter instance of ICallDetailsPresenter
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * @brief Constructor of StartProjectionPopupHandler.
     * @param context : Instance of Context.
     */
    public TransferAndStartProjectionPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mScreenResolution = ScreenResolution.getInstance(context);
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and TransferAndStartProjectionPopupHandler
     */
    public static HashMap<Integer, TransferAndStartProjectionPopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }

    /**
     * @brief Overridden method to show popup.
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        mBundle = bundle;
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {
            RemoteViews views;

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is "
                    + PhoneUtilities.getScreenSize(mContext));
            views = new RemoteViews(mContext.getPackageName(), R.layout.call_tranfer_start_projection_notification);
            mIntentYes = setRemoteViewButton(NAME_YES, R.id.btn_yes, ACTION_YES, views);
            mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.ic_close, ACTION_CLOSE, views);

            setRemoteViewText(views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.PopupTimeoutnotification
                            .TRANFER_AND_START_PROJECTION_NOTIFICATION_POPUP)
                    .setContent(views)
                    .setUserOperation(true)
                    .setMinimumDisplayTime(PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                    .setCanceledOnTouchOutside(true);


            int[] buttonIds = {R.id.btn_yes, R.id.ic_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                    PhoneHmiConstants.PhonePopupIds.TRANSFER_AND_START_PROJECTION_POPUP));
            //CACDF-57934-Close End and dial popup if its showing
            if (mCallDetailsPresenter != null && mCallDetailsPresenter.getEndCallPopupIsShowing()) {
                mCallDetailsPresenter.dismissEndAndDialPopup();
            }
            TraceLog.exitLog();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.TASPPH_SP_MCONTEXT_NULL);
        }
        return receipt;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (mBundle != null && remoteViews != null) {
            int profile = mBundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
            String message = null;
            if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                message = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.TransferPopupnotification.LAUNCH_AA);
            } else if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                message = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.TransferPopupnotification.LAUNCH_CP);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Unhandled profile = " + profile);
                sLogUtility.warn(PhoneHmiLogIds.TRANSFER_POPUP_PROFILE, profile,
                        "Unhandled profile = " + profile);
            }

            if (message != null) {
                String yes = PhoneUtilities.getResourceString(
                        mContext, PhoneStringConstants.TransferPopup.BUTTON_YES);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Set Remote view text:"
                        + "Screen size is Not TenPointOnePortrait"
                        + PhoneUtilities.getScreenSize(mContext));
                remoteViews.setTextViewText(R.id.tv_message, message);
                remoteViews.setTextViewText(R.id.btn_yes, yes);


            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "message is null");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "bundle is null");
            sLogUtility.warn(PhoneHmiLogIds.TASPPH_SRVT_BUNDLE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set remote view button
     * @param name : Button name.
     * @param resId : Button resource id.
     * @param action : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     */
    private Intent setRemoteViewButton(String name, int resId, String action, RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), TransferPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
        return onClickIntent;
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link SwitchProjectionPopupHandler}
     */
    public void setReceiptNumber(int receipt, TransferAndStartProjectionPopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_RECEIPT_NO, receipt,
                "receipt = [" + receipt + "], popupHandler = [" + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentYes, receipt);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief closes the popup and starts projection
     * @param receipt : receipt number
     */
    public void cancelPopupAndStartProjection(Integer receipt) {
        TraceLog.entryLog();
        cancelPopup(receipt);
        int profile = mBundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
        int deviceId = mBundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID,
                PhoneHmiConstants.INVALID_TYPE);
        ProjectionDetailsPresenter.getInstance().startProjectionWithId(deviceId, profile);
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked to collect data for list view in popups
     * @param position : List item position
     * @param receiptNumber : Receipt number
     * @param resourceId : recource id
     * @return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_LISTVIEW_GETVIEW,
                new Integer[]{position, receiptNumber, resourceId},
                "position = [" + position + "], sReceiptNumber = ["
                        + receiptNumber + "], resourceId = [" + resourceId + "]");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Invoked on interaction of  seek bar in popup
     * @param i i
     * @param i1 i1
     * @param i2 i2
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
        sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_SEEKBAR_PROGRESS, new Integer[]{i, i1, i2},
                "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup state changes
     * @param displayStatus : Display status of popup
     * @param extInfo : extInfo sent to popup
     * @param receiptNumber : receipt number of popup
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.TRANSFER_AND_START_PROJECTION_POPUP, receiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            CallData callData = mBundle.getParcelable(DeviceConstants.BUNDLE_CALL_DATA);

            // [CACDF-109902] timeout case, projection should start once the active call ends.
            if (!isUserInteracted() && callData != null) {
                int profile = mBundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
                int deviceId = mBundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID,
                        PhoneHmiConstants.INVALID_TYPE);
                //If no user interaction then request
                ProjectionDetailsPresenter.getInstance().onCallTransferPopupWaitPressed(deviceId, profile);

            }
            sReceiptInstanceMap.remove(receiptNumber);
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.TRANSFER_AND_START_PROJECTION_POPUP, receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus : " + displayStatus);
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
     * @brief Invoked when popup show method is executed after binding to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_RECEIPT, receipt,
                "receipt = [" + receipt + "]");
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
            setUserInteraction(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set display position of popup
     * @return  Point : Coordinate points of display positions will be returned
     */
    public Point setDisplayPosition() {
        TraceLog.entryLog();
        int x = PhoneHmiConstants.X_POSITION;
        int y = PhoneHmiConstants.Y_POSITION;
        if (mScreenResolution != null) {
            int screenSize = mScreenResolution.getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize : SEVEN_INCH");
                Point p = new Point();
                x = p.x;
                y = p.y;
            } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize : TEN_POINT_TWO_FIVE_INCH");
                x = mContext.getResources().getInteger(R.integer.popup_xpos);
                y = mContext.getResources().getInteger(R.integer.popup_ypos);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize is not 7 or 10.25");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_DOWNLOAD_COMPLETE_SCREEN_RESOLUTION_NULL);
        }
        TraceLog.exitLog();
        return new Point(x, y);
    }

    /**
     * @brief Method used set user interaction.
     * @param status : Status for user interaction.
     */
    public void setUserInteraction(boolean status) {
        TraceLog.entryLog();
        mUserInteraction = status;
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to check if user interacted or not.
     * @return boolean : Status for user interaction.
     */
    private boolean isUserInteracted() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        sLogUtility.info(PhoneHmiLogIds.TRANSFER_AND_START_PROJECTION_NOTIFICATION_USER_INTERACTION,
                mUserInteraction);
        return mUserInteraction;
    }

    /**
     * @brief Returns bundle of this popup
     * @return Instance of {@link Bundle}
     */
    public Bundle getBundle() {
        return mBundle;
    }

    /**
     * @brief BroadcastReceiver class for Start Projection Popup.
     */
    public static class TransferPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + intent.getAction());
                sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                String action = intent.getAction();
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = " + receipt);
                sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_ON_RECEIVE_RECEIPT, receipt,
                        "receipt = " + receipt);
                TransferAndStartProjectionPopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
                if (popupHandler != null) {
                    switch (action) {
                        case ACTION_CLOSE:
                            //As per CACDF-43467 Action of Wait and close button are same
                            popupHandler.handleClickClose(receipt);
                            break;
                        case ACTION_YES:
                            popupHandler.handleClickYes(receipt);
                            break;
                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                            sLogUtility.warn(PhoneHmiLogIds.TRANSFER_POPUP_ON_RECEIVE_INVALID, action,
                                    "Invalid action : " + action);
                            break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupHandler is null");
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Handles popup no click/close click
     * @param receipt : receipt number of popup
     */
    private void handleClickClose(int receipt) {
        setUserInteraction(true);
        TraceLog.entryLog();
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT && mBundle != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
            int deviceId = mBundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID,
                    PhoneHmiConstants.INVALID_TYPE);
            CallData callData = mBundle.getParcelable(DeviceConstants.BUNDLE_CALL_DATA);
            if (deviceId != PhoneHmiConstants.INVALID_TYPE && callData != null) {
                int profile = mBundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
                ProjectionDetailsPresenter.getInstance().onCallTransferPopupWaitPressed(deviceId, profile);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                sLogUtility.warn(PhoneHmiLogIds.TASPPH_HCW_CALL_DATA_NULL);
            }
            cancelPopup(receipt);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "receipt = " + receipt);
            sLogUtility.warn(PhoneHmiLogIds.TRANSFER_POPUP_CLOSE_RECEIPT, receipt,
                    "receipt = " + receipt);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handles popup yes click
     * @param receipt : receipt number of popup
     */
    private void handleClickYes(int receipt) {
        setUserInteraction(true);
        TraceLog.entryLog();
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT && mBundle != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
            int deviceId = mBundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID,
                    PhoneHmiConstants.INVALID_TYPE);
            CallData callData = mBundle.getParcelable(DeviceConstants.BUNDLE_CALL_DATA);
            if (deviceId != PhoneHmiConstants.INVALID_TYPE && callData != null) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "transferring call "
                        + callData.getCallNumber());
                sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_HANDLE_YES, callData.getCallNumber(),
                        "transferring call " + callData.getCallNumber());
                int profile = mBundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
                CallDetailsPresenter.getInstance().disconnectAudio(callData.getDeviceId());
                ProjectionDetailsPresenter.getInstance().startProjectionWithId(deviceId, profile);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Starting projection for " + deviceId);
                sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_HANDLE_YES_ID, deviceId,
                        "Starting projection for " + deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                sLogUtility.warn(PhoneHmiLogIds.TASPPH_HCY_CALL_DATA_NULL);
            }
            cancelPopup(receipt);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "receipt = " + receipt);
            sLogUtility.warn(PhoneHmiLogIds.TRANSFER_POPUP_YES_RECEIPT, receipt,
                    "receipt = " + receipt);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Cancels the popup sent from this class
     */
    private void cancelPopup(int receipt) {
        TraceLog.entryLog();
        try {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelPopup = [" + receipt + "]");
            sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_CANCEL_POPUP_RECEIPT, receipt,
                    "cancelPopup = [" + receipt + "]");
            boolean cancelReturn = PopupManager.getInstance().cancel(receipt, true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.TRANSFER_POPUP_CANCEL_RETURN, cancelReturn,
                    "cancel() return value = [" + cancelReturn + "]");
            if (!cancelReturn) {
                sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("cancel exception", e);
            sLogUtility.warn(PhoneHmiLogIds.TRANSFER_POPUP_EXCEPTION, e.getMessage(),
                    "cancel exception");
        }
        TraceLog.exitLog();
    }
}
