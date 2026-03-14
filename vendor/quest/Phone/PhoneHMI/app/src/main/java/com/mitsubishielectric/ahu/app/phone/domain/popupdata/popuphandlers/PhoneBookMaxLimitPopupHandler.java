/**
 * @file      PhoneBookMaxLimitPopupHandler.java
 * @brief     Popup Handler class for phonebook limit reached alert
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aju P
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
import android.view.View;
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
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for phonebook limit reached alert.
 */
public class PhoneBookMaxLimitPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener {

    /**
     * String constant to hold button action Ok.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action cancel.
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
     * Variable to store ReceiptNumber of popup
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Represents the popup instance.
     */
    private static PopupManager sPopupInstance;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Variable to store Screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * @brief Constructor of PhoneBookMaxLimitPopupHandler.
     * @param context : Instance of Context.
     */
    public PhoneBookMaxLimitPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        this.mContext = context;
        sPopupInstance = PopupManager.getInstance();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(Bundle bundle) {
        TraceLog.entryLog();
        if (mContext != null) {
            RemoteViews views;
            int[] buttonIds;

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_three_message);
                views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
                views.setViewVisibility(R.id.text_view_message3, View.INVISIBLE);
                setRemoteViewButton(PhoneHmiConstants.Phonebook.CLOSE_TEXT,
                        R.id.image_view_icon_close, ACTION_CLOSE, views);
                setRemoteViewButton(PhoneHmiConstants.Phonebook.OK_TEXT, R.id.button_one, ACTION_OK, views);
                buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");

                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .popup_one_button_with_title);
                setRemoteViewButton(PhoneHmiConstants.Phonebook.CLOSE_TEXT,
                        R.id.relative_layout_close, ACTION_CLOSE, views);
                setRemoteViewButton(PhoneHmiConstants.Phonebook.OK_TEXT, R.id.btn_ok, ACTION_OK, views);
                buttonIds = new int[]{ R.id.btn_ok, R.id.relative_layout_close};

            }
            setRemoteViewText(views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.PhonebookLimitPopup.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.PhonebookLimitPopup.LIST_SIZE_ZERO)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);


            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.PHONE_BOOK_MAX_LIMIT_POPUP));
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBMLPH_SP_MPOPUP_PRSNTR_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_LIMIT_POPUP_RECEIPT_NO, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBMLPH_SP_MCONTEXT_NULL);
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
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of 10.1P");

                remoteViews.setTextViewText(R.id.text_view_message, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.Phonebook.MESSAGE));
                remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.Phonebook.OK));
                remoteViews.setTextViewText(R.id.text_view_title, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.Phonebook.TITLE));

            } else {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of other variants");

                remoteViews.setTextViewText(R.id.txt_message, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.Phonebook.MESSAGE));
                remoteViews.setTextViewText(R.id.btn_ok, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.Phonebook.OK));
                remoteViews.setTextViewText(R.id.tv_title, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.Phonebook.TITLE));

            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBMLPH_SRVT_REMOTE_VIEWS_NULL);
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
    private void setRemoteViewButton(String name, int resId, String action, RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = sPopupInstance.createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(),
                PhoneBookMaxLimitPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        if (remoteViews != null) {
            remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBMLPH_SRVB_REMOTE_VIEWS_NULL);
        }
        TraceLog.exitLog();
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_LIMIT_POPUP_SEEKBAR_PROGRESS,
                new Integer[]{i, i1, i2}, "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_LIMIT_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.PHONE_BOOK_MAX_LIMIT_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.PHONE_BOOK_MAX_LIMIT_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_LIMIT_POPUP_INVALID_ID, displayStatus,
                    "Invalid display status");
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
                cancelPopup();
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Cancels the popup sent from this class
     */
    private static void cancelPopup() {
        TraceLog.entryLog();
        try {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + sReceiptNumber + "]");
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_LIMIT_POPUP_CANCEL_POPUP, sReceiptNumber,
                    "cancelling popup = [" + sReceiptNumber + "]");
            boolean cancelReturn = sPopupInstance.cancel(sReceiptNumber, true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_LIMIT_POPUP_CANCEL_RETURN, cancelReturn,
                    "cancel() return value = [" + cancelReturn + "]");
            if (!cancelReturn) {
                sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("Phonebook popup exception_", exception);
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_LIMIT_POPUP_EXCEPTION, exception.getMessage(),
                    " " + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Phonebook maximum limit popup.
     */
    public static class PhoneBookMaxLimitPopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_LIMIT_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                String action = intent.getAction();
                switch (action) {
                    case ACTION_OK:
                    case ACTION_CLOSE:
                        handlePopupCancel();
                        break;
                    default:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid action : " + action);
                        sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_LIMIT_POPUP_ON_RECEIVE_INVALID, action,
                                "Invalid action : " + action);
                        break;
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is cancelled
         */
        private void handlePopupCancel() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                cancelPopup();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_LIMIT_CANCEL_POPUP, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }
    }
}