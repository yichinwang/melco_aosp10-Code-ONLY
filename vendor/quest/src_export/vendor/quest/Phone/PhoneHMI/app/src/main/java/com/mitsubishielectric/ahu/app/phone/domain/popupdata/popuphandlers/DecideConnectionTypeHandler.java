/**
 * @file        DecideConnectionTypeHandler.java
 * @brief       Class used to handle DecideConnectionType screen.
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * @brief Class used to handle DecideConnectionType screen.
 */
public class DecideConnectionTypeHandler extends PopupBaseHandler implements
        ExtPopupNotificationListener, PopupHandlerListener, IDriverDistractionView,
        ProjectionSwitchConnectionPopupHandler.ProjectionSwitchInterface {

    /**
     * String constant for repeating log params
     */
    private static final String LOG_SIZE = "size=";

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, DecideConnectionTypeHandler> sReceiptInstanceMap = new
            HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.PAIRING_POPUP_PRIORITY;

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * String constant to hold button action OK.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action Not Now.
     */
    private static final String ACTION_NOT_NOW = "com.mitsubishielectric.ahu.app.phone.notnow";

    /**
     * String constant to hold button action back.
     */
    private static final String ACTION_BACK = "com.mitsubishielectric.ahu.app.phone.back";

    /**
     * Names of action OK
     */
    private static final String NAME_OK = "button_ok";

    /**
     * Names of action Not Now
     */
    private static final String NAME_NOT_NOW = "button_notnow";

    /**
     * Names of action BACK
     */
    private static final String NAME_BACK = "button_back";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Names of action close
     */
    private static final String NAME_CLOSE = "ic_close";

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event Ok
     */
    private Intent mIntentOk;

    /**
     * Intent corresponding to popup click event Not now
     */
    private Intent mIntentNotNow;

    /**
     * Intent corresponding to popup click event Back
     */
    private Intent mIntentBack;

    /**
     * Intent corresponding to popup click event close
     */
    private Intent mIntentClose;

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
     * Instance of DeviceData
     */
    private DeviceData mDeviceData;

    /**
     * Instance of IDeviceSettingsPresenter
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Singleton instance of IProjectionDetailsModel.
     */
    private IProjectionDetailsPresenter mProjectionDetailsPresenter;

    /**
     * Variable used to store projection profile type.
     */
    private int mProjectionProfileType = PhoneHmiConstants.KEY_PROJECTION_INVALID;

    /**
     * String variable to denote connection type.
     */
    private String mConnectionType;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * integer Instance to store judgementState
     */
    private int mDdJudgementState;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus;

    /**
     * Stores user interaction details.
     */
    private boolean mIsInteraction;

    /**
     * Stores user interaction of OK button
     */
    private boolean mIsOkPressed;


    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public DecideConnectionTypeHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mProjectionDetailsPresenter = ProjectionDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        setPopupAction();
        initialiseData(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Cancel all active instances of this popup
     */
    public static void cancelAllInstances() {
        if (!sReceiptInstanceMap.isEmpty()) {
            sLogUtility.info(PhoneHmiLogIds.DCTH_CANCEL_ALL_INSTANCES, LOG_SIZE + sReceiptInstanceMap.size());
            Set<Integer> receiptKeySet = sReceiptInstanceMap.keySet();
            for (Integer receipt : receiptKeySet) {
                if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
                    DecideConnectionTypeHandler decideConnectionTypeHandler = sReceiptInstanceMap.get(receipt);
                    if (decideConnectionTypeHandler != null) {
                        // Set isOkPress and isUserAction to true so that closing of popup will not be judged as reject
                        // action
                        decideConnectionTypeHandler.setOkPress(true);
                        decideConnectionTypeHandler.setPopupUserAction(true);
                        decideConnectionTypeHandler.cancelPopup(receipt);
                    }
                } else {
                    // Ignore if invalid
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DCTH_CANCEL_ALL_INSTANCES, "no instances");
        }
    }

    /**
     * @brief Setter method for mIsOkPressed
     * @param isOkPress : status of mIsOkPressed
     */
    private void setOkPress(boolean isOkPress) {
        mIsOkPressed = isOkPress;
    }

    /**
     * @brief Method used to set popup action.
     */
    private void setPopupAction() {
        TraceLog.entryLog();
        setPopupUserAction(false);
        setOkPress(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to initialise data before showing the popup.
     * @param context : Instance of Context.
     */
    private void initialiseData(Context context) {
        TraceLog.entryLog();
        mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(context);
        mDeviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
        if (mDeviceData != null) {
            String deviceId = mDeviceData.getDeviceId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mDeviceData.getDeviceId() :" + deviceId);
            sLogUtility.info(PhoneHmiLogIds.PH_DCTH_DEVICE_ID, deviceId);
            mDeviceDetailsPresenter.userConnectedDevices(deviceId, true);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
        }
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
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_SHOW_POPUP);
        mPopupType = bundle.getInt(PhoneHmiConstants.KEY_POPUP_TYPE);
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {
            RemoteViews views;
            int[] buttonIds;
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize is 10.1p");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .two_button_popup);
                mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_one, ACTION_OK, views);
                mIntentNotNow = setRemoteViewButton(NAME_NOT_NOW, R.id.button_two,
                        ACTION_NOT_NOW, views);
                mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.image_view_icon_close, ACTION_CLOSE,
                        views);
                buttonIds = new int[]{R.id.btn_yes, R.id.button_two, R.id.image_view_icon_close};

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize is not 10.1p");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .fragment_decide_connection_type);
                mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_ok, ACTION_OK, views);
                mIntentNotNow = setRemoteViewButton(NAME_NOT_NOW, R.id.button_not_now,
                        ACTION_NOT_NOW, views);
                mIntentBack = setRemoteViewButton(NAME_BACK, R.id.relative_layout_back_button, ACTION_BACK,
                        views);
                mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.relative_layout_back, ACTION_CLOSE,
                        views);
                buttonIds = new int[]{R.id.button_ok, R.id.button_not_now, R.id.relative_layout_back_button};
            }
            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true);
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setCanceledOnTouchOutside(true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projection type" + mConnectionType);
            mDriverDistractionPresenter.addDdStateChangeListener(this);
            mDdJudgementState = mDriverDistractionPresenter.getDdState();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState OnCreate"
                    + mDdJudgementState);

            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this, mPopupType,
                    true));
            if (mDeviceData != null && mDeviceData.getDeviceId() != null) {
                mDeviceSettingsPresenter.setProjectionStartPopupShowStatus(mDeviceData.getDeviceId(),
                        true);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            sLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL, "pairing sequence popup",
                    "context null");
        }
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_SHOW_POPUP_RECEIPT, receipt);
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief Method to stop pairing process on the basis of driver distraction status .
     * @param state : state of Driver Distraction is zero/one
     */
    private void stopPairingStatus(int state) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_STOP_PAIRING_STATUS, state);
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED
                && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)
                && mPhoneFragmentPresenter != null
                && mPhoneFragmentPresenter.getPhoneModuleActiveStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + state);
            checkIfPopupCurrentlyShowing();
            //used to change screen.
            if (mDeviceDetailsPresenter != null) {
                mDeviceDetailsPresenter.changeScreen(
                        PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DriverDistractionLockPopupHandler showPopup");
            sLogUtility.info(PhoneHmiLogIds.DECIDE_CONNECTION_HANDLER_DD_POPUP_SHOW, state);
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
            sLogUtility.info(PhoneHmiLogIds.PH_DCTH_POP_CHECK_POP_UP_SHOWING, mDisplayStatus);
            mPopupPresenter.cancelAllPairingPopups();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup not showing");
            sLogUtility.info(PhoneHmiLogIds.PH_DCTH_POP_NOT_SHOWING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check and set the projection type.
     * @param deviceData : Contains the device details
     */
    private void checkAvailableProjection(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        List<Integer> supportingProjectionList =
                mProjectionDetailsPresenter.getSupportingProjection(deviceData);
        if (supportingProjectionList.size() == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            // The device supports the only one projection profile(i.e, AA or CP or CL)
            setProjectionProfileType(supportingProjectionList.get(PhoneHmiConstants.DEFAULT_INDEX_ZERO));
        } else if (supportingProjectionList.size() > PhoneHmiConstants.DEFAULT_INDEX_ONE) {
            // The device supports the multiple projection profiles(i.e, (AA and CL) or (CP and CL))
            // The priority of profile connection is AA or CP.
            if (supportingProjectionList.contains(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE)) {
                setProjectionProfileType(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
            } else if (supportingProjectionList.contains(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE)) {
                setProjectionProfileType(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "The carPlay and android auto "
                        + "projection not available");
                sLogUtility.warn(PhoneHmiLogIds.PH_DCTH_PROJECTION_NOT_AVAILABLE);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "supportingProjectionList.size() : "
                    + supportingProjectionList.size());
            sLogUtility.info(PhoneHmiLogIds.PH_DCTH_PROJECTION_LIST_SIZE, supportingProjectionList.size());
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getProjectionProfileType() : "
                + getProjectionProfileType());

        setProjectionText();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the projection button text.
     */
    private void setProjectionText() {
        TraceLog.entryLog();
        String projectionText;
        switch (getProjectionProfileType()) {
            case PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE:
                projectionText = PhoneStringConstants.DecideConnectionType.ENABLE_ANDROID_AUTO;
                break;

            case PhoneHmiConstants.KEY_CAR_PLAY_PROFILE:
                projectionText = PhoneStringConstants.DecideConnectionType.ENABLE_CARPLAY;
                break;

            default:
                projectionText = PhoneHmiConstants.STRING_EMPTY;
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Default case handled : "
                        + getProjectionProfileType());
                sLogUtility.warn(PhoneHmiLogIds
                                .DECIDE_CONNECTION_TYPE_FRAGMENT_SET_PROJECTION_TEXT_DEFAULT_CASE,
                        "Default case handled ",
                        "getProjectionProfileType():" + getProjectionProfileType());
                break;
        }
        mConnectionType = PhoneUtilities.getResourceString(mContext, projectionText);
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_CONNECTION_TYPE, mConnectionType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to get the projection type of corresponding list item.
     * @return int : Returns the projection profile type.
     *              If Android Auto, then return 4
     *              If Apple CarPlay, then return 5
     *              If Baidu CarLife, then return 6
     */
    public int getProjectionProfileType() {
        return mProjectionProfileType;
    }

    /**
     * @brief Method is used to set the projection type of corresponding list item.
     * @param projectionProfileType : Contains the projection profile type.
     */
    public void setProjectionProfileType(int projectionProfileType) {
        mProjectionProfileType = projectionProfileType;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        String messagePart2;
        mConnectionType = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .DecideConnectionType.ENABLE_ANDROID_AUTO);
        String ok = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .DecideConnectionType.BUTTON_OK);

        if (mDeviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, mDeviceData.toString());
            checkAvailableProjection(mDeviceData);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.DCTH_SRVT_MDVC_DATA_NULL);
        }


        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            messagePart2 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .DecideConnectionType.SETTINGS_TEXT);
        } else {
            messagePart2 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .DecideConnectionType.DM_SETTINGS_TEXT);
        }

        String notNow = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .DecideConnectionType.BUTTON_NOT_NOW);
        String heading = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .DecideConnectionType.PAIRING_TITLE);

        if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is TenPointOneP");
            remoteViews.setTextViewText(R.id.text_view_title, heading);
            remoteViews.setTextViewText(R.id.text_view_message1, mConnectionType);
            remoteViews.setTextViewText(R.id.text_view_message2, messagePart2);
            remoteViews.setTextViewText(R.id.button_two, notNow);
            remoteViews.setTextViewText(R.id.button_one, ok);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is not TenPointOneP");
            remoteViews.setTextViewText(R.id.text_view_setting_change_details, messagePart2);
            remoteViews.setTextViewText(R.id.button_not_now, notNow);
            remoteViews.setTextViewText(R.id.button_ok, ok);
            remoteViews.setTextViewText(R.id.text_view_title_text, heading);
            remoteViews.setTextViewText(R.id.text_view_decide_connection_type, mConnectionType);
            TraceLog.exitLog();
        }
    }

    /**
     * @breif Method to set remote view button
     * @param name : Button name.
     * @param resId : Button resource id.
     * @param action : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     */
    private Intent setRemoteViewButton(String name, int resId, String action, @NonNull RemoteViews
            remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), DecideConnectionReceiver.class);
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
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_ON_POPUP_SHOW_COMPLETE_RECEIPT, receipt);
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
    public void setReceiptNumber(int receipt, DecideConnectionTypeHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_SET_RECEIPT_NUMBER, receipt);
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentBack, receipt);
        PopupManager.getInstance().registerIntent(mIntentNotNow, receipt);
        PopupManager.getInstance().registerIntent(mIntentOk, receipt);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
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
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_ON_LIST_VIEW_GET_VIEW,
                new Integer[]{position, receiptNumber, resourceId});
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
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_SEEK_BAR_PROGRESS_CHANGED,
                new Integer[]{i, i1, i2});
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
        sLogUtility.info(PhoneHmiLogIds.ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus,extInfo,sReceiptNumber");
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {

            if (!isUserInteracted()) {
                decideConnectionProgress(false);
            }
            //CACAQ-16796 : stop AA after pairing complete, on user interaction
            if (!mIsOkPressed) {
                mDeviceDetailsPresenter.stopProjectionOnPairingComplete();
            }
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            mPopupPresenter.clearPairingPopupId(mPopupType, receiptNumber);
            mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW || mDisplayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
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
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_ON_DD_STATE_CHANGED,
                new Integer[]{judgementType, state});
        mDdJudgementState = state;
        stopPairingStatus(mDdJudgementState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + mDdJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the user interaction event.
     * @param status : Status of yes press.
     *
     */
    public void setPopupUserAction(boolean status) {
        TraceLog.entryLog();
        mIsInteraction = status;
        sLogUtility.info(PhoneHmiLogIds.PH_MAKE_FAV_HANDLER_SET_USER_ACTION, mIsInteraction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsInteraction = " + mIsInteraction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if user interacted or not.
     * @return boolean : Status for user interaction.
     */
    private boolean isUserInteracted() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_MAKE_FAV_HANDLER_IS_USER_INTRACTED, mIsInteraction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsInteraction = " + mIsInteraction);
        TraceLog.exitLog();
        return mIsInteraction;
    }

    /**
     * @brief Method used to decide connection progress.
     * @param isUserInteracted : Contains the user interacted details.
     */
    private void decideConnectionProgress(boolean isUserInteracted) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_DECIDE_CONNECTION_PROGRESS_TRIGGERED);
        if (mDeviceDetailsPresenter != null) {
            DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
            if (deviceData != null) {
                mDeviceDetailsPresenter.decideConnectionProcess(deviceData, true,
                        PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE, isUserInteracted);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                sLogUtility.warn(PhoneHmiLogIds.DCTH_DCP_DVC_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.DCTH_DCP_MDVC_DETAILS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for DecideConnection Popup.
     */
    public static class DecideConnectionReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                String action = intent.getAction();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + action);
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt discovery = " + receipt);
                sLogUtility.info(PhoneHmiLogIds.PH_DCTH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_ACTION, action);
                sLogUtility.info(PhoneHmiLogIds.PH_DCTH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_RECEIPT, receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    DecideConnectionTypeHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    switch (action) {
                        case ACTION_BACK:
                        case ACTION_NOT_NOW:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.handleSuccess();
                            popupHandler.cancelPopup(receipt);
                            break;

                        case ACTION_OK:
                            popupHandler.checkActiveProjection();
                            popupHandler.setOkPress(true);
                            popupHandler.setPopupUserAction(true);
                            popupHandler.cancelPopup(receipt);
                            break;

                        case ACTION_CLOSE:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.handleSuccess();
                            popupHandler.cancelPopup(receipt);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                    "DecideConnectionReceiver:Invalid action : " + action);
                            break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain " + receipt);
                    sLogUtility.info(PhoneHmiLogIds.PH_DCTH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_NO_RECEIPT, receipt);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to handle sucess screen.
     */
    private void handleSuccess() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_HANDLE_SUCCESS);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DCTH handleSuccess");
        mDeviceDetailsPresenter.handleMakeFavouriteScreen(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle the projection profile click.
     */
    private void onClickOk() {
        TraceLog.entryLog();
        if (mDeviceData != null) {
            if (getProjectionProfileType() != PhoneHmiConstants.KEY_PROJECTION_INVALID) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DCTH onClickOk");
                sLogUtility.info(PhoneHmiLogIds
                                .DCTH_ON_CLICK_PROJECTION);
                //CACDF-156581 : Request projection after disabling Charge Only
                // Mode (COM) without showing "COM disable popup".
                boolean chargeOnlyMode = mDeviceData.getChargeOnlyMode();
                sLogUtility.info(PhoneHmiLogIds.PHONE_DCTH_CHARGE_ONLY_MODE_STATUS, chargeOnlyMode);
                if (chargeOnlyMode) {
                    mDeviceSettingsPresenter.changeChargeOnlyMode(mDeviceData.getDeviceId(), false, false);
                }
                mDeviceDetailsPresenter.handleMakeFavouriteScreen(true);
                mDeviceSettingsPresenter.changeProfileEnableStatus(mDeviceData.getDeviceId(),
                        getProjectionProfileType(), true, false);
                mProjectionDetailsPresenter.startProjection(mDeviceData,
                        getProjectionProfileType());
                mDeviceDetailsPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PROJECTION_INVALID");
                sLogUtility.info(PhoneHmiLogIds
                                .DECIDE_CONNECTION_TYPE_FRAGMENT_ON_CLICK_PROJECTION_INVALID,
                        "PROJECTION_INVALID");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.DCTH_OCO_DVC_DATA_NULL);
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
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_CANCEL_POPUP, receipt);
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        sLogUtility.info(PhoneHmiLogIds.DECIDE_CONNECTIONTYPE_CANCEL_RETURN, cancelReturn);
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
        return cancelReturn;
    }

    /**
     * @brief Method used to check active projection profile.
     */
    private void checkActiveProjection() {
        TraceLog.entryLog();
        //CACAQ-16796 : stop AA after pairing complete, on user interaction
        mDeviceDetailsPresenter.stopProjectionOnPairingComplete();
        // CACAQ-9090 : If active projection profile is CarLife show Switch connection pop up
        if (mProjectionDetailsPresenter.getActiveProjectionProfile() == DeviceConstants.PROFILE_CAR_LIFE) {
            ProjectionSwitchConnectionPopupHandler mProjectionSwitchConnectionHandler
                    = new ProjectionSwitchConnectionPopupHandler(mContext, this);
            mProjectionSwitchConnectionHandler.setOkEventStatus(PhoneHmiConstants
                    .ProjectionSwitchStatus.ENABLE_CAR_PLAY_CLICK);
            Bundle bundle = new Bundle();
            bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants.PhonePopupIds
                    .PROJECTION_SWITCH_CONNECTION_POPUP);
            String profile = mDeviceDetailsPresenter.checkActiveProjectionProfile(mContext);
            sLogUtility.info(PhoneHmiLogIds.DECIDE_CONNECTIONTYPE_HANDLER_ACTIVE_PROJECTION_PROFILE, profile);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "checkActiveProjection Profile : " + profile);
            if (!profile.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)
                    && !mDeviceDetailsPresenter.isProjectionSwitchPopupShowing()) {
                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
                mProjectionSwitchConnectionHandler.showPopup(bundle);
            }
        } else {
            onClickOk();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param status : status where the popup event need to be handled.
     */
    @Override
    public void onProjectionPopupOkEventTriggered(int status) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DECIDE_CONNECTIONTYPE_HANDLER_PROJECTION_POPUP_OK_EVENT_TRIGGERED, status);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onProjectionPopupOkEventTriggered " + status);
        if (status == PhoneHmiConstants.ProjectionSwitchStatus.ENABLE_CAR_PLAY_CLICK) {
            onClickOk();
        }
        TraceLog.exitLog();
    }

    @Override
    public void onProjectionPopupNoEventTriggered(int status) {
            //Do nothing
    }


}


