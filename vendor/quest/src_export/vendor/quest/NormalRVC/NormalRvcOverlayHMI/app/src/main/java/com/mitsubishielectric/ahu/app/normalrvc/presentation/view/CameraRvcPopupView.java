/**
 * @file        CameraRvcPopupView.java
 * @brief       Implementation of PopupView in NormalRvc.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.presentation.view;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.INVALID_RECEIPT;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.POPUP_CLOSE_BUTTON;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.POPUP_PRIORITY;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.SET_CHAR_SEQ_METHOD_NAME;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.TAG;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_POPUP_VIEW_DISMISS_POPUP_RECEIPT_NUMBER;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_POPUP_VIEW_SHOW_POPUP;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_POPUP_VIEW_SHOW_POPUP_TYPE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_POPUP_VIEW_SHOW_TRAILER_SVC_POPUP;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_POPUP_VIEW_SHOW_TRAILER_SVC_POPUP_RECEIPT;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_ACTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_ACTION_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_ACTION_POPUP_CLOSE_BTN;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_INTENT_NULL;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.normalrvc.R;
import com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraUtils;
import com.mitsubishielectric.ahu.app.normalrvc.common.utilities.NormalRvcPopupHandler;
import com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter.INormalRvcPopupPresenter;
import com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter.NormalRvcPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief Implementation of CameraRvc PopupView.
 */
public class CameraRvcPopupView extends NormalRvcPopupHandler {

    /**
     * Constant for popup request code
     */
    private static final int REQUEST_CODE = 1;
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, CameraRvcPopupView> sReceiptInstanceMap = new HashMap<>();
    /**
     * Integer to hold popup receipt number
     */
    private static int sPopupReceiptNumber = INVALID_RECEIPT;
    /**
     * Instance of Context
     */
    private Context mContext;
    /**
     * Instance of NormalRvcPopupListener
     */
    private NormalRvcPopupListener mNormalRvcPopupListener;
    /**
     * Instance of INormalRvcPopupPresenter
     */
    private INormalRvcPopupPresenter mPopupServicePresenter;

    /**
     * @brief Constructor for CameraRvcPopupView.
     * @param context : Instance of Context.
     */
    public CameraRvcPopupView(Context context) {
        super(context);
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_HMI_FUNCTION_ID);
        mContext = context;
        mPopupServicePresenter = NormalRvcPopupPresenter.getInstance(context);
        mNormalRvcPopupListener = new NormalRvcPopupListener();
    }

    /**
     * @brief Method to show popup
     * @param popupType : popup type
     */
    @Override
    public void showPopup(int popupType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SHOW POPUP" + popupType);
        sLogUtility.info(CAMERA_RVC_POPUP_VIEW_SHOW_POPUP_TYPE, popupType);
        if (popupType == NormalRvcAppServiceConstants.IPopupType.RVC_POPUP) {
            showRvcPopup();
        } else if (popupType == NormalRvcAppServiceConstants.IPopupType.TRAILER_SVC_POPUP) {
            showTrailerSvcPopup();
        } else {
            TraceLog.log(Log.WARN, TAG, "Invalid popup type");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show rvc popup
     */
    public void showRvcPopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "RVC SHOW POPUP");
        sLogUtility.info(CAMERA_RVC_POPUP_VIEW_SHOW_POPUP);
        if (mContext != null) {
            RemoteViews rvcRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                    .layout_rvc_poup);
            rvcRemoteView.setTextViewText(R.id.text_view_caution_msg,
                    CameraUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.camera_textview_not_in_position));
            //Setting Click event for close button.
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, NotificationPopupHandlingReceiver.class);
            closeIntent.setAction(POPUP_CLOSE_BUTTON);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            rvcRemoteView.setOnClickPendingIntent(R.id.button_popup_close, closeButtonPendingIntent);

            List<Intent> intentList = new ArrayList<>();
            intentList.add(closeIntent);
            int[] buttonIds = {R.id.button_popup_close};
            ExtPopupReqInfo reqInfo = setPopupPriority(rvcRemoteView, buttonIds);
            sPopupReceiptNumber = mPopupServicePresenter.showPopup(reqInfo, mNormalRvcPopupListener);
            mPopupServicePresenter.registerIntent(intentList, sPopupReceiptNumber);
            sReceiptInstanceMap.put(sPopupReceiptNumber, this);
            TraceLog.log(Log.INFO, TAG, "POPUP_RECEIPT_NUMBER" + sPopupReceiptNumber);
        } else {
            TraceLog.log(Log.WARN, TAG, "activity is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show trailer rvc popup
     */
    public void showTrailerSvcPopup() {
        TraceLog.entryLog();
        if (mContext != null) {
            TraceLog.log(Log.INFO, TAG, "SHOW POPUP");
            int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
            sLogUtility.info(CAMERA_RVC_POPUP_VIEW_SHOW_TRAILER_SVC_POPUP, screenSize);
            if (screenSize == NormalRvcAppServiceConstants.ScreenSize.EIGHT_POINT_FOUR) {
                RemoteViews trailerSvcRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_three_message);
                trailerSvcRemoteView.setTextViewText(R.id.text_view_title,
                        CameraUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.vf_text_trailer_not_connected_popup_title));
                trailerSvcRemoteView.setCharSequence(R.id.text_view_message1, SET_CHAR_SEQ_METHOD_NAME, EMPTY_STRING);
                trailerSvcRemoteView.setTextViewText(R.id.text_view_message2,
                        CameraUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.vf_text_trailer_not_connected_popup_content));
                trailerSvcRemoteView.setCharSequence(R.id.text_view_message3, SET_CHAR_SEQ_METHOD_NAME, EMPTY_STRING);
                trailerSvcRemoteView.setViewVisibility(R.id.button_one, View.GONE);
                //Setting Click event for close button.
                final Intent closeIntent = PopupManager.getInstance().createIntent();
                closeIntent.setClass(mContext, NotificationPopupHandlingReceiver.class);
                closeIntent.setAction(POPUP_CLOSE_BUTTON);
                final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                        REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
                trailerSvcRemoteView.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);

                List<Intent> intentList = new ArrayList<>();
                intentList.add(closeIntent);
                int[] buttonIds = {R.id.button_one, R.id.image_view_icon_close};
                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setShowPriority(POPUP_PRIORITY)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(CONST_ZERO)
                        .setContent(trailerSvcRemoteView)
                        .setCanceledOnTouchOutside(true)
                        .setUserOperation(true)
                        .setOperationEnabled(true)
                        .setOperationEnabledParts(buttonIds);
                sPopupReceiptNumber = mPopupServicePresenter.showPopup(reqInfo, mNormalRvcPopupListener);
                sLogUtility.info(CAMERA_RVC_POPUP_VIEW_SHOW_TRAILER_SVC_POPUP_RECEIPT, sPopupReceiptNumber);
                TraceLog.log(Log.INFO, TAG, "POPUP_RECEIPT_NUMBER" + sPopupReceiptNumber);
                if (sPopupReceiptNumber != INVALID_RECEIPT) {
                    mPopupServicePresenter.registerIntent(intentList, sPopupReceiptNumber);
                }
                sReceiptInstanceMap.put(sPopupReceiptNumber, this);

            }
        } else {
            TraceLog.log(Log.WARN, TAG, "mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to dismiss popup
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "POPUP_DISMISS_POPUP_RECEIPT_NUMBER" + sPopupReceiptNumber);
        sLogUtility.info(CAMERA_RVC_POPUP_VIEW_DISMISS_POPUP_RECEIPT_NUMBER, sPopupReceiptNumber);
        mPopupServicePresenter.dismissPopup(sPopupReceiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set popup priority.
     * @param cameraRemoteView : Instance of RemoteViews.
     * @param buttonIds : Integer array of button ids.
     * @return reqInfo : Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo setPopupPriority(RemoteViews cameraRemoteView, int[] buttonIds) {
        TraceLog.entryLog();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setContent(cameraRemoteView)
                .setUserOperation(true)
                .setOperationEnabled(true)
                .setCanceledOnTouchOutside(true)
                .setOperationEnabledParts(buttonIds)
                .setDisplayTime(CONST_ZERO)
                .setDisplayPosition(setDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : position.
     */
    private Point setDisplayPosition() {
        TraceLog.entryLog();
        Point point = new Point();
        TraceLog.log(Log.INFO, TAG, "POPUP_DISPLAY_POSITION ");
        TraceLog.exitLog();
        return new Point(point.x, point.y);
    }

    /**
     * @brief NormalRvcPopupListener is used to handle ExtPopupNotificationListener.
     */
    private class NormalRvcPopupListener implements ExtPopupNotificationListener {

        /**
         * Instance of log utility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_HMI_FUNCTION_ID);

        /**
         * @brief Method used to get the list view details.
         * @param position      : Position of the list.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @param resourceId    : resource id denoting the list item.
         * @return PopupListItemViewInfo : Instance of PopupListItemViewInfo.
         */
        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int
                resourceId) {
            TraceLog.entryLog();
            TraceLog.exitLog();
            return null;
        }

        /**
         * @brief Method used to notify when onSeekBarProgressChanged.
         * @param displayStatus : show status
         * @param extInfo       : extInfo value.
         * @param receiptNumber : receipt number.
         */
        @Override
        public void onSeekBarProgressChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onStateChanged: " + displayStatus);
            mLogUtility.info(NORMAL_RVC_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS, displayStatus);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                    || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sPopupReceiptNumber = receiptNumber;
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                sPopupReceiptNumber = INVALID_RECEIPT;
                TraceLog.log(Log.INFO, TAG, "popup disposed");
            } else {
                TraceLog.log(Log.INFO, TAG, "display status not handled");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief NotificationPopupHandlingReceiver is used to handle button events.
     */
    public static class NotificationPopupHandlingReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null) {
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, TAG, "Inside POPUP_ON_RECEIVE");
                sLogUtility.info(NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE, receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    CameraRvcPopupView cameraRvcPopupView = sReceiptInstanceMap.get(receipt);
                    if (intent.getAction() != null) {
                        sLogUtility.info(NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_ACTION, intent.getAction());
                        switch (intent.getAction()) {
                            case POPUP_CLOSE_BUTTON:
                                cameraRvcPopupView.dismissPopup();
                                TraceLog.log(Log.INFO, TAG, "Clicked popup close button");
                                sLogUtility.info(NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_ACTION_POPUP_CLOSE_BTN);
                                break;
                            default:
                                TraceLog.log(Log.INFO, TAG, "default case");
                                break;
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "intent action is null");
                        sLogUtility.info(NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_ACTION_NULL);
                    }
                    TraceLog.exitLog();
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "intent is null");
                sLogUtility.info(NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_INTENT_NULL);
            }
        }
    }
}
