/**
 * @file        ConnectedSecondHandler.java
 * @brief       Class used to handle ConnectedSecond screen.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Class used to handle ConnectedSecond screen.
 */
public class ConnectedSecondHandler  extends PopupBaseHandler
        implements ExtPopupNotificationListener, PopupHandlerListener, IDriverDistractionView {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, ConnectedSecondHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.PAIRING_POPUP_PRIORITY;

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, ConnectedSecondHandler> sReceiptCancelMap = new HashMap<>();

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action continue.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action back.
     */
    private static final String ACTION_BACK = "com.mitsubishielectric.ahu.app.phone.back";

    /**
     * Names of action continue
     */
    private static final String NAME_OK = "button_ok";

    /**
     * Names of action back
     */
    private static final String NAME_BACK = "button_back";

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event continue.
     */
    private Intent mIntentContinue;

    /**
     * Intent corresponding to popup click event back.
     */
    private Intent mIntentBack;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Integer value to denote popup type.
     */
    private int mPopupType = PhoneHmiConstants.INVALID_TYPE;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * integer Instance to store judgementState
     */
    private int mDdJudgementState;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public ConnectedSecondHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : status of showing popup.
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        mPopupType = bundle.getInt(PhoneHmiConstants.KEY_POPUP_TYPE);
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {

            RemoteViews views;
            int[] buttonIds;


            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_three_message);
                views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
                views.setViewVisibility(R.id.text_view_title, View.INVISIBLE);
                views.setViewVisibility(R.id.text_view_message3, View.GONE);
                mIntentContinue = setRemoteViewButton(NAME_OK, R.id.button_one, ACTION_OK, views);
                mIntentBack = setRemoteViewButton(NAME_BACK, R.id.image_view_icon_close,
                        ACTION_BACK, views);
                buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .fragment_device_connected_second);

                mIntentContinue = setRemoteViewButton(NAME_OK, R.id.button_ok, ACTION_OK, views);
                mIntentBack = setRemoteViewButton(NAME_BACK, R.id.relative_layout_back_button,
                        ACTION_BACK, views);
                buttonIds = new int[]{R.id.button_ok, R.id.relative_layout_back_button};

            }
            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);

            mDriverDistractionPresenter.addDdStateChangeListener(this);
            mDdJudgementState = mDriverDistractionPresenter.getDdState();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState OnCreate"
                    + mDdJudgementState);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this, mPopupType,
                    true));

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            mLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL, "pairing sequence popup",
                    "context null");
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief Method to stop pairing process on the basis of driver distraction status .
     * @param state : state of Driver Distraction is zero/one
     */
    private void stopPairingStatus(int state) {
        TraceLog.entryLog();
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED
                && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)
                && mPhoneFragmentPresenter != null
                && mPhoneFragmentPresenter.getPhoneModuleActiveStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + state);
            checkIfPopupCurrentlyShowing();
            if (mDeviceDetailsPresenter != null) {
                mDeviceDetailsPresenter.changeScreen(
                        PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DriverDistractionLockPopupHandler showPopup");
            mLogUtility.info(PhoneHmiLogIds.CONNECTED_SECOND_HANDLER_DD_POPUP_SHOW, state);
            DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
            handler.showPopup(null);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: not showing " + state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to check if currently popup is showing or not.
     */
    private void checkIfPopupCurrentlyShowing() {
        TraceLog.entryLog();
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
            mPopupPresenter.cancelAllPairingPopups();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup not showing");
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
    private Intent setRemoteViewButton(String name, int resId, String action, @NonNull
            RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), ConnectedSecondReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
        return onClickIntent;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        int screenSize = PhoneUtilities.getScreenSize(mContext);
        if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            String heading = PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SecondPhoneScreen.PHONE_TEXT_TITLE);
            String messagePart1 = PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SecondPhoneScreen.PHONE_TEXT_SETTINGS);
            String ok = PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SecondPhoneScreen.PHONE_BUTTON_OK);
            remoteViews.setTextViewText(R.id.text_view_status, heading);
            remoteViews.setTextViewText(R.id.text_view_supporting_profile, messagePart1);
            remoteViews.setTextViewText(R.id.button_ok, ok);
        } else {
            String heading = PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SecondPhoneScreen.PHONE_TEXT_TITLE);
            String messagePart1 = PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SecondPhoneScreen.PHONE_TEXT_SETTINGS_TEXT);
            String ok = PhoneUtilities.getResourceString(
                    mContext, PhoneStringConstants.SecondPhoneScreen.PHONE_BUTTON_OK);
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of 10.1P");
                remoteViews.setTextViewText(R.id.text_view_message, heading);
                remoteViews.setTextViewText(R.id.text_view_message2, messagePart1);
                remoteViews.setTextViewText(R.id.button_one, ok);
            } else {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of other variants");
                remoteViews.setTextViewText(R.id.text_view_status, heading);
                remoteViews.setTextViewText(R.id.text_view_supporting_profile, messagePart1);
                remoteViews.setTextViewText(R.id.button_ok, ok);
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
    public void setReceiptNumber(int receipt, ConnectedSecondHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentBack, receipt);
        PopupManager.getInstance().registerIntent(mIntentContinue, receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked to collect data for list view in popups
     * @param position : List item position
     * @param receiptNumber : Receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Invoked on interaction of  seek bar in popup
     * @param i i denotes initial state.
     * @param i1 i1 denotes first state.
     * @param i2 i2 denotes second state.
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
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
        mDisplayStatus = displayStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + mDisplayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        mLogUtility.info(PhoneHmiLogIds.ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus,extInfo,sReceiptNumber");
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW || mDisplayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            mPopupPresenter.clearPairingPopupId(mPopupType, receiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 4
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "judgementType: " + judgementType);
        mDdJudgementState = state;
        stopPairingStatus(mDdJudgementState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + mDdJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for ConnectedSecond Popup.
     */
    public static class ConnectedSecondReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                boolean cancelPopupStatus;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + intent.getAction());
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt discovery = " + receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    ConnectedSecondHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    String action = intent.getAction();
                    switch (action) {
                        case ACTION_BACK:
                        case ACTION_OK:
                            popupHandler.changeScreen();
                            cancelPopupStatus = popupHandler.cancelPopup(receipt);
                            if (!cancelPopupStatus) {
                                sReceiptCancelMap.put(receipt, popupHandler);
                            } else {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelReturn true");
                            }
                            popupHandler.showDownloadPopUp();
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain " + receipt);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to change screen.
     */
    private void changeScreen() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.changeScreen(mDeviceDetailsPresenter
                    .getConnectionRequestedScreenId());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel current popup.
     * @param receipt : Receipt of popup.
     * @return boolean : Return the cancel popup status.
     */
    private boolean cancelPopup(int receipt) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPopupPresenter.cancelPopup(receipt);
    }

    /**
     * @brief Function used to show Download PopUp.
     */
    private void showDownloadPopUp() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null
                && mDeviceDetailsPresenter.getMarketArea() == PhoneHmiConstants.MARKET_TYPE_EMEA) {
            DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
            mDeviceDetailsPresenter.showConfirmationPopup(mContext,
                    PhoneHmiConstants.SCREEN_ID_DOWNLOAD_DATA, deviceData);
        }
        TraceLog.exitLog();
    }
}


