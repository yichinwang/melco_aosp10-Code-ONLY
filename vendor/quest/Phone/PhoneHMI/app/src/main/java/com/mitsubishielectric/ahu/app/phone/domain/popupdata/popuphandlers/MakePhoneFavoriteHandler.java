/**
 * @file        MakePhoneFavoriteHandler.java
 * @brief       Class used to handle MakePhoneFavorite screen , SID:PU0630.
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
 * @brief Class used to handle MakePhoneFavorite screen.
 */
public class MakePhoneFavoriteHandler extends PopupBaseHandler implements
        ExtPopupNotificationListener, PopupHandlerListener, IDriverDistractionView {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, MakePhoneFavoriteHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.PAIRING_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action favorite 1.
     */
    private static final String ACTION_FAV_1 = "com.mitsubishielectric.ahu.app.phone.fav1";

    /**
     * String constant to hold button action favorite 2.
     */
    private static final String ACTION_FAV_2 = "com.mitsubishielectric.ahu.app.phone.fav2";

    /**
     * String constant to hold button action back.
     */
    private static final String ACTION_BACK = "com.mitsubishielectric.ahu.app.phone.back";

    /**
     * String constant to hold button action do not make favorite.
     */
    private static final String ACTION_DO_NOT_MAKE_FAV = "com.mitsubishielectric.ahu.app.phone"
            + ".donotmakefav";

    /**
     * Names of action favorite 1.
     */
    private static final String NAME_MAKE_FAV_1 = "button_fav1";

    /**
     * Names of action favorite 2.
     */
    private static final String NAME_MAKE_FAV_2 = "button_fav2";

    /**
     * Names of action do not make favorite.
     */
    private static final String NAME_DO_NOT_MAKE_FAV = "button_not_fav";

    /**
     * Names of action CLOSE
     */
    private static final String NAME_BACK = "button_back";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event favorite 1.
     */
    private Intent mIntentFav1;

    /**
     * Intent corresponding to popup click event favorite 2.
     */
    private Intent mIntentFav2;

    /**
     * Intent corresponding to popup click event do not make favorite.
     */
    private Intent mIntentDonotMakeFav;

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
     * Instance of DeviceData
     */
    private DeviceData mDeviceData;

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
     * Stores user interaction details.
     */
    private boolean mIsInteraction;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public MakePhoneFavoriteHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        setPopupAction();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set popup action.
     */
    private void setPopupAction() {
        TraceLog.entryLog();
        setPopupUserAction(false);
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
                        .three_button_popup);
                views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);

                mIntentFav1 = setRemoteViewButton(NAME_MAKE_FAV_1, R.id.button_one,
                        ACTION_FAV_1, views);
                mIntentFav2 = setRemoteViewButton(NAME_MAKE_FAV_2, R.id.button_two,
                        ACTION_FAV_2, views);
                mIntentDonotMakeFav = setRemoteViewButton(NAME_DO_NOT_MAKE_FAV, R.id
                        .button_three, ACTION_DO_NOT_MAKE_FAV, views);
                mIntentBack = setRemoteViewButton(NAME_BACK, R.id.image_view_icon_close,
                        ACTION_BACK, views);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id
                        .button_three, R.id.image_view_icon_close};
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .fragment_make_phone_favorite);
                mIntentFav1 = setRemoteViewButton(NAME_MAKE_FAV_1, R.id.button_make_favorite_1,
                        ACTION_FAV_1, views);
                mIntentFav2 = setRemoteViewButton(NAME_MAKE_FAV_2, R.id.button_make_favorite_2,
                        ACTION_FAV_2, views);
                mIntentDonotMakeFav = setRemoteViewButton(NAME_DO_NOT_MAKE_FAV, R.id
                        .button_do_not_make_favorite, ACTION_DO_NOT_MAKE_FAV, views);
                mIntentBack = setRemoteViewButton(NAME_BACK, R.id.relative_layout_back_button,
                        ACTION_BACK, views);
                buttonIds = new int[]{R.id.button_make_favorite_1, R.id.button_make_favorite_2, R.id
                        .button_do_not_make_favorite, R.id.relative_layout_back_button};
            }
            setRemoteViewText(views);
            mDeviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
            if (mDeviceData != null) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData.getDeviceId() in Make "
                        + "favourite");
                mDeviceDetailsPresenter.userConnectedDevices(mDeviceData.getDeviceId(), true);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
            }

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);

            mDriverDistractionPresenter.addDdStateChangeListener(this);
            mDdJudgementState = mDriverDistractionPresenter.getDdState();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState OnCreate" + mDdJudgementState);
            if (mDdJudgementState != PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
                receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        mPopupType, true));
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            mLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "pairing sequence popup",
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
            mLogUtility.info(PhoneHmiLogIds.MAKE_PHONE_FAV_HANDLER_DD_POPUP_SHOW, state);
            DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
            handler.showPopup(null);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: not showing" + state);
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
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        String heading = PhoneUtilities.getResourceString(
                mContext, PhoneStringConstants.FavoriteScreen.BLUETOOTH_PAIRING_TITLE);
        String messagePart1 = PhoneUtilities.getResourceString(
                mContext, PhoneStringConstants.FavoriteScreen.BLUETOOTH_PAIRING_SUCCESS);
        DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
        String deviceName = PhoneHmiConstants.STRING_EMPTY;
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.toString());
            deviceName = PhoneUtilities.checkDeviceName(mContext, deviceData.getDeviceName());
            mLogUtility.info(PhoneHmiLogIds.MAKE_FAVORITE_POPUP_DEVICE_NAME, deviceName);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
        }

        String makeFav2 = PhoneUtilities.getResourceString(
                mContext, PhoneStringConstants.FavoriteScreen.BLUETOOTH_MAKE_FAVORITE_TWO);
        String makeFav1 = PhoneUtilities.getResourceString(
                mContext, PhoneStringConstants.FavoriteScreen.BLUETOOTH_MAKE_FAVORITE_ONE);
        String dontMakeFav = PhoneUtilities.getResourceString(
                mContext, PhoneStringConstants.FavoriteScreen.BLUETOOTH_DO_NOT_MAKE_FAVORITE);
        String messagePart4 = PhoneUtilities.getResourceString(
                mContext, PhoneStringConstants.FavoriteScreen.BLUETOOTH_SUPPORT_FAVORITE);
        String messagePart5 = PhoneUtilities.getResourceString(
                mContext, PhoneStringConstants.FavoriteScreen.BLUETOOTH_CONNECT_PRIORITY);
        if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of 10.1P");
            remoteViews.setTextViewText(R.id.text_view_title, heading);
            remoteViews.setTextViewText(R.id.text_view_message1, messagePart1 + "\n" + deviceName);
            remoteViews.setTextViewText(R.id.text_view_message2, messagePart5);
            remoteViews.setTextViewText(R.id.text_view_message3, messagePart4);
            remoteViews.setTextViewText(R.id.button_one, makeFav1);
            remoteViews.setTextViewText(R.id.button_two, makeFav2);
            remoteViews.setTextViewText(R.id.button_three, dontMakeFav);

        } else {

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of other variants");
            remoteViews.setTextViewText(R.id.text_view_title_text, heading);
            remoteViews.setTextViewText(R.id.text_view_status, messagePart1);
            remoteViews.setTextViewText(R.id.text_view_phone_name, deviceName);
            remoteViews.setTextViewText(R.id.text_view_make_favorite, messagePart4);
            remoteViews.setTextViewText(R.id.text_view_supporting_profile, messagePart5);
            remoteViews.setTextViewText(R.id.button_make_favorite_1, makeFav1);
            remoteViews.setTextViewText(R.id.button_make_favorite_2, makeFav2);
            remoteViews.setTextViewText(R.id.button_do_not_make_favorite, dontMakeFav);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets the text for button
     * @param deviceData : Instance of {@link DeviceData}
     */
    private String setPhoneButtonText(DeviceData deviceData) {
        TraceLog.entryLog();

        boolean hfpStatus = mDeviceDetailsPresenter.getProfileSupportingStatus(
                deviceData, PhoneHmiConstants.KEY_HFP_PROFILE);
        boolean btsaStatus = mDeviceDetailsPresenter.getProfileSupportingStatus(
                deviceData, PhoneHmiConstants.KEY_A2DP_PROFILE);
        int btsaDevicesCount = mDeviceDetailsPresenter.getDevicesCountExcludeDeviceData(
                PhoneHmiConstants.KEY_A2DP_PROFILE, deviceData);

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "btsaDevicesCount : "
                + btsaDevicesCount);

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hfpStatus : " + hfpStatus
                + " btsaStatus : " + btsaStatus);
        mLogUtility.info(PhoneHmiLogIds.MAKE_PHONE_FAVOURITE_FRAGMENT_SET_PHONE_BUTTON_TEXT_HFP_STATUS,
                hfpStatus, "hfpStatus : " + hfpStatus);
        mLogUtility.info(PhoneHmiLogIds.MAKE_PHONE_FAVOURITE_FRAGMENT_SET_PHONE_BUTTON_TEXT_BTSA_STATUS,
                btsaStatus, "btsaStatus : " + btsaStatus);
        String phoneText;
        if (hfpStatus && btsaStatus) {
            phoneText = PhoneStringConstants.FavoriteScreen.BLUETOOTH_SUPPORT_PHONE_AND_AUDIO;
        } else if (hfpStatus) {
            phoneText = PhoneStringConstants.FavoriteScreen.BLUETOOTH_SUPPORT_PHONE;
        } else if (btsaStatus) {
            phoneText = PhoneStringConstants.FavoriteScreen.BLUETOOTH_SUPPORT_AUDIO;
        } else {
            phoneText = PhoneHmiConstants.STRING_EMPTY;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "phoneText = " + phoneText);
        String output = PhoneUtilities.getResourceString(mContext, phoneText);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "phoneText output= " + output);
        TraceLog.exitLog();
        return output;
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
        onClickIntent.setClass(mContext.getApplicationContext(), MakePhoneFavoriteReceiver.class);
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
    public void setReceiptNumber(int receipt, MakePhoneFavoriteHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentBack, receipt);
        PopupManager.getInstance().registerIntent(mIntentDonotMakeFav, receipt);
        PopupManager.getInstance().registerIntent(mIntentFav1, receipt);
        PopupManager.getInstance().registerIntent(mIntentFav2, receipt);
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
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            //CACAQ-16796 : stop AA after pairing complete, on user interaction
            mDeviceDetailsPresenter.stopProjectionOnPairingComplete();
            if (!isUserInteracted()) {
                decideConnectionProgress(false);
            }
            sReceiptInstanceMap.remove(receiptNumber);
            mPopupPresenter.clearPairingPopupId(mPopupType, receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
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
        mDdJudgementState = state;
        stopPairingStatus(mDdJudgementState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + mDdJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to decide connection progress.
     * @param isUserInteracted : Contains the user interacted details.
     */
    private void decideConnectionProgress(boolean isUserInteracted) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_MPF_DECIDE_CONNECTION_PROGRESS_TRIGGERED);
        if (mDeviceDetailsPresenter != null) {
            DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
            if (deviceData != null) {
                mDeviceDetailsPresenter.decideConnectionProcess(deviceData, true,
                        PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE, isUserInteracted);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                mLogUtility.warn(PhoneHmiLogIds.MPFH_DVC_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.MPFH_MDVC_DTLS_PRSNTR_NULL);
        }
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
        mLogUtility.info(PhoneHmiLogIds.PH_MAKE_FAV_HANDLER_SET_USER_ACTION, mIsInteraction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsInteraction = " + mIsInteraction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if user interacted or not.
     * @return boolean : Status for user interaction.
     */
    private boolean isUserInteracted() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_MAKE_FAV_HANDLER_IS_USER_INTRACTED, mIsInteraction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsInteraction = " + mIsInteraction);
        TraceLog.exitLog();
        return mIsInteraction;
    }

    /**
     * @brief BroadcastReceiver class for MakePhoneFavorite Popup.
     */
    public static class MakePhoneFavoriteReceiver extends BroadcastReceiver {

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
                    MakePhoneFavoriteHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    String action = intent.getAction();
                    switch (action) {
                        case ACTION_BACK:
                        case ACTION_DO_NOT_MAKE_FAV:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.onClickFavoriteCancel();
                            popupHandler.cancelPopup(receipt);
                            break;

                        case ACTION_FAV_1:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.makeFavorite(PhoneHmiConstants.FAVOURITE_DEVICE_ONE);
                            popupHandler.cancelPopup(receipt);
                            break;

                        case ACTION_FAV_2:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.makeFavorite(PhoneHmiConstants.FAVOURITE_DEVICE_TWO);
                            popupHandler.cancelPopup(receipt);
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
     * @brief Method used to make the device favorite.
     * @param favouriteDevice : Integer to denote favorite device.
     */
    private void makeFavorite(int favouriteDevice) {
        TraceLog.entryLog();
        mDeviceDetailsPresenter.makeFavourite(favouriteDevice, false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel current popup.
     * @param receipt : Receipt of popup.
     */
    private void cancelPopup(int receipt) {
        TraceLog.entryLog();
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        mLogUtility.info(PhoneHmiLogIds.MAKE_PHONE_FAVOURITE_POPUP_CANCEL_RETURN, cancelReturn);
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle the favorite cancel.
     */
    private void onClickFavoriteCancel() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null && mDeviceData != null) {
            mDeviceDetailsPresenter.handleSuccessScreen();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter or "
                    + "mDeviceData is null");
        }
        TraceLog.exitLog();
    }
}