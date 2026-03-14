/**
 * @file      PhoneBookDownloadCompleteHandler.java
 * @brief     This Dialog class used to show pop up for phonebook download completes notification,
 *            SID:Phonebook_Downloaded.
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
import android.widget.RemoteViews;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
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
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This Dialog class used to show pop up for phonebook download complete notification.
 */
public class PhoneBookDownloadCompleteHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener {

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Popup ReceiptNumber.
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Represents the popup instance.
     */
    private static PopupManager sPopupInstance;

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
     * Instance of ScreenResolution
     */
    private ScreenResolution mScreenResolution;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * @brief Constructor of PhoneBookDownloadCompleteHandler.
     * @param context : Instance of Context.
     */
    public PhoneBookDownloadCompleteHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mScreenResolution = ScreenResolution.getInstance(context);
        sPopupInstance = PopupManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(@Nullable Bundle bundle) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PBDCH_SHOW_POPUP);
        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.notification_popup);
            setRemoteViewText(views);
            setRemoteImageBackground(views);
            setRemoteViewButton(PhoneHmiConstants.KEY_POPUP_BUTTON_CLOSE,
                    R.id.relative_layout_close, ACTION_CLOSE, views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.PhonebookDownloadComplete.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DeletePhoneConstants.DISPLAY_TIME).setContent(views)
                    .setUserOperation(true)
                    .setMinimumDisplayTime(PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                    .setCanceledOnTouchOutside(true);

            int[] buttonIds = {R.id.relative_layout_close};

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.PHONE_BOOK_DOWNLOAD_COMPLETE_POPUP));
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBDCH_SP_MPOPUP_PRSNTR_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.PHONE_BOOK_POPUP_RECEIPT_NO, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBDCH_SP_MCONTEXT_NULL);
        }

        TraceLog.exitLog();
        return sReceiptNumber;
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
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize :" + screenSize);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_DOWNLOAD_COMPLETE_SCREEN_RESOLUTION_NULL);
        }
        TraceLog.exitLog();
        return new Point(x, y);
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
            remoteViews.setTextViewText(R.id.tv_header, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PHONE_PHONEBOOK_DOWNLOAD_COMPLETE_TEXTVIEW_TITLE));
            remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PHONE_PHONEBOOK_DOWNLOAD_COMPLETE_TEXTVIEW_MESSAGE));
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBDCH_SRVT_REMOTE_VIEWS_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set popup view images.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void setRemoteImageBackground(RemoteViews remoteViews) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PBDCH_SET_REMOTE_IMAGE_BG);
        if (remoteViews != null) {
            remoteViews.setImageViewResource(R.id.ic_notification,
                    PhoneDrawableConstants.IC_POPUP_NOTIFICATION_DOWNLOAD);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBDCH_SRIB_REMOTE_VIEW_OR_DRAWABLE_NULL);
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
        sLogUtility.info(PhoneHmiLogIds.PH_PBDCH_SET_REMOTE_VIEW_BUTTON, action);
        if (sPopupInstance != null) {
            if (remoteViews != null && mContext != null) {
                final Intent onClickIntent = sPopupInstance.createIntent();
                onClickIntent.setClass(mContext.getApplicationContext(), PhoneBookDownloadCompletePopupReceiver.class);
                onClickIntent.setAction(action);
                onClickIntent.putExtra(name, resId);
                final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                        mPendingIntentReqId, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
                mPendingIntentReqId++;
                remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PBDCH_SRVB_REMOTE_VIEWS_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PBDCH_SRVB_POPUP_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener invoked to collect data for list view in popups
     * @param position : position
     * @param receiptNumber : receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo : return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PBDCH_LIST_VIEW_GET_VIEW,
                new Integer[]{position, receiptNumber, resourceId});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener invoked on interaction of  seek bar in popup.
     * @param i : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        // Do nothing
    }

    /**
     * @brief Method will be triggered onStateChanged of popup
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.PH_PBDCH_ON_STATE_CHANGED,
                new Integer[]{displayStatus, extInfo, receiptNumber});
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.PHONE_BOOK_DOWNLOAD_COMPLETE_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.PHONE_BOOK_DOWNLOAD_COMPLETE_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneConstants.TAG, "invalid status");
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                dismissPopup();
            }
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                dismissPopup();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for phone book download completes
     */
    public static class PhoneBookDownloadCompletePopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                String actionReceived = intent.getAction();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent action = " + actionReceived);
                sLogUtility.info(PhoneHmiLogIds.PH_PBDCH_RECEVIER_ACTION, actionReceived);
                if (actionReceived.equals(ACTION_CLOSE)) {
                    dismissPopup();
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled action");
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "intent is null");
            }
            TraceLog.exitLog();
        }


    }

    /**
     * @brief Method to dismiss popup
     */
    private static void dismissPopup() {
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            TraceLog.entryLog();
            try {
                sLogUtility.info(PhoneHmiLogIds.PH_PBDCH_DISMISS_POPUP, sReceiptNumber);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + sReceiptNumber + "]");
                if (sPopupInstance != null) {
                    boolean cancelReturn = sPopupInstance.cancel(sReceiptNumber, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
                    sLogUtility.info(PhoneHmiLogIds.PH_PBDCH_DISMISS_POPUP_CANCEL_RETURN, cancelReturn);
                    if (!cancelReturn) {
                        sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("Exception in phonebook popup_", exception);
                sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_POPUP_EXCEPTION, exception.getMessage(),
                        " " + exception);
            }
            TraceLog.exitLog();
        }
    }
}
