/**
 * @file        ProjectionConnectionErrorPopupHandler.java
 * @brief       Popup Handler class for show projection connection error Popup
 *              , SID:Phone_PU0816,Phone_PU0075
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Sabu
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

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Popup Handler class for show projection connection error Popup.
 */
public class ProjectionConnectionErrorPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, ProjectionConnectionErrorPopupHandler> sReceiptInstanceMap = new
            HashMap<>();

    /**
     * Popup ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = 3;
    /**
     * Popup display time
     */
    private static int sPopupDisplayTime = PhoneHmiConstants.PROJECTION_CONN_ERROR_DISPLAY_TIME;

    /**
     * String constant to hold button action OK.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of Context.
     */
    private Context mContext;
    /**
     * Bundle sent with the broadcast
     */
    private Bundle mBundle;
    /**
     * Intent corresponding to popup click event CANCEL
     */
    private Intent mIntentCancel;
    /**
     * Intent corresponding to popup click event NO
     */
    private Intent mIntentOk;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentId = 0;

    /**
     * @param context : Instance of Context.
     * @brief Constructor of PopupBaseHandler.
     */
    public ProjectionConnectionErrorPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and ProjectionConnectionErrorPopupHandler
     */
    public static HashMap<Integer, ProjectionConnectionErrorPopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(Bundle bundle) {
        TraceLog.entryLog();
        mBundle = bundle;
        if (mContext != null) {
            RemoteViews views;
            views = new RemoteViews(mContext.getPackageName(), R.layout
                    .one_button_popup);
            mIntentOk = setRemoteViewButton(PhoneHmiConstants.ProjectionConnectionErrorPopup.OK_TEXT,
                    R.id.button_one, ACTION_OK, views);
            mIntentCancel = setRemoteViewButton(PhoneHmiConstants.ProjectionConnectionErrorPopup.CLOSE_TEXT,
                    R.id.image_view_icon_close, ACTION_CLOSE, views);
            // If Profile type is Projection profile then timeout is not applicable
            // and PU0816 (Projection unavailable) popup will show.
            // If Profile Type is HFP then 5 Sec timeout is applicable
            // and PU0075 (Device unavailable) popup will show.
            if (mBundle != null) {
                int profileType = mBundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
                if (profileType == DeviceConstants.PROFILE_ANDROID_AUTO
                        || profileType == DeviceConstants.PROFILE_CAR_PLAY) {
                    sPopupDisplayTime = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;
                } else {
                    sPopupDisplayTime = PhoneHmiConstants.PROJECTION_CONN_ERROR_DISPLAY_TIME;
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PCEPH profileType : " + profileType
                        + " DisplayTime " + sPopupDisplayTime);
                sLogUtility.info(PhoneHmiLogIds.PCEPH_PROFILE_TYPE,
                        new Integer[]{profileType, sPopupDisplayTime});
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "bundle is null");
                sLogUtility.warn(PhoneHmiLogIds.PCEPH_BUNDLE_IS_NULL);
            }
            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(sPopupDisplayTime).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);
            int[] buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                    PhoneHmiConstants.PhonePopupIds.PROJECTION_CONNECTION_ERROR_POPUP));
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.PCEPH_SP_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : represents the position.
     */
    private Point setDisplayPosition() {
        return new Point(PhoneHmiConstants.POPUP_WIDTH, PhoneHmiConstants.POPUP_HEIGHT);
    }

    /**
     * @brief Invoked when popup show method is executed after binding to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link StartProjectionPopupHandler}
     */
    public void setReceiptNumber(int receipt, ProjectionConnectionErrorPopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentOk, receipt);
        PopupManager.getInstance().registerIntent(mIntentCancel, receipt);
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
        //do nothing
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
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.PROJECTION_CONNECTION_ERROR_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
            sReceiptInstanceMap.remove(receiptNumber);
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.PROJECTION_CONNECTION_ERROR_POPUP, sReceiptNumber);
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
                cancelPopup();
            }
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sReceiptNumber = receiptNumber;
                cancelPopup();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Returns bundle of this popup
     * @return Instance of {@link Bundle}
     */
    public Bundle getBundle() {
        return mBundle;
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
            String title = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ProjectionConnectionErrorPopup
                            .MESSAGE_TITLE);
            if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                message = PhoneUtilities.getResourceString(mContext, PhoneStringConstants.ProjectionConnectionErrorPopup
                        .POPUP_ANDROID_AUTO);
            } else if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                message = PhoneUtilities.getResourceString(mContext, PhoneStringConstants.ProjectionConnectionErrorPopup
                        .POPUP_CARPLAY);
            } else if (profile == DeviceConstants.PROFILE_HFP) {
                message = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DeviceUnAvailable.MESSAGE);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Unhandled profile = " + profile);
            }
            if (message != null) {
                remoteViews.setTextViewText(R.id.text_view_title, title);
                remoteViews.setTextViewText(R.id.text_view_message, message);
                remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ProjectionConnectionErrorPopup.OK));

            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "message is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "bundle is null");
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
        onClickIntent.setClass(mContext.getApplicationContext(), ProjectionConnectionErrorPopupReceiver.class);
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
     * @brief Cancels the popup sent from this class
     */
    public static void cancelPopup() {
        TraceLog.entryLog();
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            try {
                boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = ["
                        + sReceiptNumber + "]" + "cancel() return value = [" + cancelReturn + "]");
                sLogUtility.info(PhoneHmiLogIds.PROJECTION_CONNECTION_ERROR_CANCEL_RETURN, cancelReturn);
                if (!cancelReturn) {
                    sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("cancel exception", exception);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.warn(PhoneHmiLogIds.PROJECTION_CONNECTION_ERROR_CANCEL_INVALID_RECEIPT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Checks if there is active instance of popup
     * @return boolean : true if there is active instance
     */
    public static boolean isShowing() {
        boolean isShowing = sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT;
        sLogUtility.info(PhoneHmiLogIds.PCEPH_IS_SHOWING, isShowing);
        return isShowing;
    }

    /**
     * @brief BroadcastReceiver class for Projection Connection error Popup.
     */
    public static class ProjectionConnectionErrorPopupReceiver extends BroadcastReceiver {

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
                String action = intent.getAction();
                if (action.equals(ACTION_OK) || action.equals(ACTION_CLOSE)) {
                    cancelPopup();
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid action");
                }
            }
            TraceLog.exitLog();
        }
    }
}
