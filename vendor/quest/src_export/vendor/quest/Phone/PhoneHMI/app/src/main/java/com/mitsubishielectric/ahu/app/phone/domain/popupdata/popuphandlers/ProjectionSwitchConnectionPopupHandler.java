
/**
 * @file ProjectionSwitchConnectionPopupHandler.java
 * @brief Class used to notify user when current projection is about to switch.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to notify user when current projection is about to switch.
 */
public class ProjectionSwitchConnectionPopupHandler extends PopupBaseHandler
        implements PopupHandlerListener, ExtPopupNotificationListener, IDriverDistractionView {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static ConcurrentHashMap<Integer, ProjectionSwitchConnectionPopupHandler> sReceiptInstanceMap =
            new ConcurrentHashMap<>();

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action Cancel.
     */
    private static final String ACTION_CANCEL = "com.mitsubishielectric.ahu.app.phone.cancel";

    /**
     * String constant to hold button action ok.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action ok.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Names of action CANCEL
     */
    private static final String NAME_CANCEL = "button_cancel";

    /**
     * Names of action OK
     */
    private static final String NAME_OK = "button_ok";


    /**
     * Names of action CLOSE
     */
    private static final String NAME_CLOSE = "button_close";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility;

    /**
     * Represents the popup instance.
     */
    private static PopupManager sPopupInstance;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event CANCEL
     */
    private Intent mIntentCancel;

    /**
     * Intent corresponding to popup click event OK
     */
    private Intent mIntentOk;

    /**
     * Intent corresponding to popup click event Close
     */
    private Intent mIntentClose;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Instance of ProjectionSwitchConnectionPopupInterface.
     */
    private ProjectionSwitchInterface mProjectionSwitchInterface;

    /**
     * Variable to denote the status where the ok event needs to be handled.
     */
    private int mOkEventStatus;

    /**
     * Contains all data for showing the popup
     */
    private Bundle mBundle;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public ProjectionSwitchConnectionPopupHandler(Context context, ProjectionSwitchInterface listener) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mProjectionSwitchInterface = listener;
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        sPopupInstance = PopupManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Display popup
     * @param bundle : Bundle to pass to the popup
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        mBundle = bundle;
        sLogUtility.info(PhoneHmiLogIds.PSCPH_SHOW_POPUP);
        Set<Integer> receiptList = sReceiptInstanceMap.keySet();
        for (Integer receipts : receiptList) {
            cancelPopup(receipts);
        }
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.two_button_popup_with_one_message);
            mIntentCancel = setRemoteViewButton(NAME_CANCEL, R.id.button_two, ACTION_CANCEL, views);
            mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_one, ACTION_OK, views);
            mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.image_view_icon_close, ACTION_CLOSE, views);
            setRemoteViewText(views, bundle);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.POPUP_CATEGORY_TWO_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);

            int[] buttonIds = new int[] {R.id.button_one, R.id.image_view_icon_close, R.id.button_two};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);

            mDriverDistractionPresenter.addDdStateChangeListener(this);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "ProjectionSwitchPopup mOkEventStatus : " + mOkEventStatus);
            int popupType = bundle.getInt(PhoneHmiConstants.KEY_POPUP_TYPE);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                        this, this, popupType));
            sLogUtility.info(PhoneHmiLogIds.PSCPH_SHOW_POPUP_RECEIPT, receipt);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            sLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "pairing sequence popup",
                    "context null");
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief : Method used to set the status for the OK event.
     * @param status : Status for the same.
     */
    public void setOkEventStatus(int status) {
        mOkEventStatus = status;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     * @param bundle : Bundle which contains the data.
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews, Bundle bundle) {
        TraceLog.entryLog();
        String projectionType = bundle.getString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE);
        String ok = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SecondPhoneScreen.PHONE_BUTTON_OK);
        String cancel = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .AddDeviceScreen.CANCEL);

        remoteViews.setTextViewText(R.id.text_view_message1, projectionType);
        remoteViews.setTextViewText(R.id.button_one, ok);
        remoteViews.setTextViewText(R.id.button_two, cancel);

        TraceLog.exitLog();
    }


    /**
     * @breif Method to set remote view button
     * @param name : Button name.
     * @param resId : Button resource id.
     * @param action : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     */
    private Intent setRemoteViewButton(String name, int resId, String action, @NonNull
            RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext,
                ProjectionSwitchConnectionPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                mPendingIntentReqId, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
        return onClickIntent;
    }

    /**
     * @brief Invoked when popup show method is executed after binding to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        sLogUtility.info(PhoneHmiLogIds.PSCPH_CANCEL_POPUP, receipt);
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link ProjectionSwitchConnectionPopupHandler}
     */
    public void setReceiptNumber(int receipt, ProjectionSwitchConnectionPopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        if (sPopupInstance != null) {
            sPopupInstance.registerIntent(mIntentOk, receipt);
            sPopupInstance.registerIntent(mIntentCancel, receipt);
            sPopupInstance.registerIntent(mIntentClose, receipt);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to cancel current popup.
     * @param receipt : Receipt of popup.
     * @return boolean : Return the cancel popup status.
     */
    public boolean cancelPopup(int receipt) {
        TraceLog.entryLog();
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        sLogUtility.info(PhoneHmiLogIds.PSCPH_CANCEL_POPUP, new Integer[]{receipt, cancelReturn ? 1 : 0});
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
        return cancelReturn;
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
        sLogUtility.info(PhoneHmiLogIds.PSCPH_ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber});
        mDisplayStatus = displayStatus;
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            mDriverDistractionPresenter.removeDdStateChangeListener(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Returns instance of bundle
     * @return Bundle instance
     */
    public Bundle getBundle() {
        return mBundle;
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 4
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        //CACDF-68117: Fix for DD popup not shown.
        sLogUtility.info(PhoneHmiLogIds.PSCPH_DD_STATE, state);
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED
                && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)) {
            Set<Integer> receiptList = sReceiptInstanceMap.keySet();
            if (!receiptList.isEmpty()) {
                Iterator iterator = receiptList.iterator();
                Integer receipt = (Integer) iterator.next();
                if (receipt != null) {
                    cancelPopup(receipt);
                    sLogUtility.info(PhoneHmiLogIds.PSCPH_DD_SWITCH_POPUP_CLOSED);
                }
            }
            DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
            handler.showPopup(null);
        }
    }

    /**
     * @brief BroadcastReceiver class for ProjectionSwitchConnection Popup.
     */
    public static class ProjectionSwitchConnectionPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + intent.getAction());
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt discovery = " + receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    ProjectionSwitchConnectionPopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    String action = intent.getAction();
                    sLogUtility.info(PhoneHmiLogIds.PSCPH_ONRECEIVE_ACTION, action);
                    switch (action) {
                        case ACTION_CANCEL:
                        case ACTION_CLOSE:
                            popupHandler.cancelPopup(receipt);
                            popupHandler.notifyClickNo();
                            break;

                        case ACTION_OK:
                            popupHandler.cancelPopup(receipt);
                            popupHandler.notifyClickOk();
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                            break;
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain " + receipt);
                }
            }
            TraceLog.exitLog();
        }
    }


    /**
     * @brief Method used to notify all observers when pressed on ok button
     */
    private void notifyClickOk() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PSCPH_NOTIFY_OK_PRESS);
        if (mProjectionSwitchInterface != null) {
            mProjectionSwitchInterface.onProjectionPopupOkEventTriggered(mOkEventStatus);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mProjectionSwitchInterface is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify all observers when pressed on ok button
     */
    private void notifyClickNo() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PSCPH_NOTIFY_NO_PRESS);
        if (mProjectionSwitchInterface != null) {
            mProjectionSwitchInterface.onProjectionPopupNoEventTriggered(mOkEventStatus);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mProjectionSwitchInterface is null");
        }
        TraceLog.exitLog();
    }

    public interface ProjectionSwitchInterface {

        /**
         * @brief Invoked when popup show method is invoked to popup service
         * @param status : status where the popup event need to be handled.
         */
        void onProjectionPopupOkEventTriggered(int status);

        /**
         * @brief Notifies rejection in popup to listeners
         * @param status : Info about next action
         */
        void onProjectionPopupNoEventTriggered(int status);
    }

    /**
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and ProjectionSwitchConnectionPopupHandler
     */
    public static HashMap<Integer, ProjectionSwitchConnectionPopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }
}


