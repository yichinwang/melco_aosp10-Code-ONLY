/**
 * @file      ShortcutPopupHandler.java
 * @brief     Handler class to show popup when shortcuts is clicked, SID : Home_PU0726
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Handler class to show popup when shortcuts is clicked.
 */
public class ShortcutPopupHandler extends PopupBaseHandler implements PopupHandlerListener,
        ExtPopupNotificationListener {

    /**
     * Popup ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable to store Market Type.
     */
    private int mMarketType;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     *  Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public ShortcutPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        this.mContext = context;
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mMarketType = mPhoneBookPresenter.getMarketArea();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(Bundle bundle) {
        PopupManager popupManager = PopupManager.getInstance();
        RemoteViews views;
        int[] buttonIds;
        if (bundle != null && mContext != null) {
            String deviceName = PhoneHmiConstants.EMPTY_CONTACT_NAME;
            String shortcutId = bundle.getString(PhoneHmiConstants.KEY_SHORTCUT_ID);
            FavoriteContactData shortCutData = mPhoneBookPresenter.getShortcut(shortcutId);
            if (shortCutData != null) {
                String contactName = shortCutData.getDisplayName();
                contactName = PhoneUtilities.getContactNameFromRegion(
                        mMarketType, contactName);
                DeviceData deviceData = mDeviceDetailsPresenter.getConnectedDeviceDetails(shortCutData.getDeviceId());
                if (deviceData != null) {
                    deviceName = PhoneUtilities.checkDeviceName(mContext,
                            deviceData.getDeviceName());
                    sLogUtility.info(PhoneHmiLogIds.SHORTCUT_POPUP_DEVICE_NAME, deviceName);
                }
                if (contactName == null || contactName.isEmpty()) {
                    contactName = shortCutData.getContactNumber();
                }
                String displayMessage;

                String contactNameConcat = (contactName != null
                        && contactName.length() > PhoneHmiConstants.CONTACT_NAME_MAX_LENGTH)
                        ? PhoneHmiConstants.STRING_CONCAT_SYMBOL
                        : PhoneHmiConstants.EMPTY_SPACE;
                String deviceNameConcat = (deviceName != null
                        && deviceName.length() > PhoneHmiConstants.DEVICE_NAME_MAX_LENGTH)
                        ? PhoneHmiConstants.STRING_CONCAT_SYMBOL
                        : PhoneHmiConstants.EMPTY_SPACE;

                displayMessage = String.format(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.MakeACallShortcut.POPUP_TEXT), contactName,
                        contactNameConcat, deviceName, deviceNameConcat);
                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenSize : " + mScreenSize);
                    views = new RemoteViews(mContext.getPackageName(),
                            R.layout.two_button_popup_with_one_message);
                    views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
                    views.setViewVisibility(R.id.text_view_title, View.INVISIBLE);
                    views.setTextViewText(R.id.text_view_message1, displayMessage);
                    views.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.PairingScreen.PAIRING_BUTTON_OK));
                    views.setTextViewText(R.id.button_two, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ReplaceDeviceAndFavoriteScreen.REPLACE_CANCEL));
                } else {

                    views = new RemoteViews(mContext.getPackageName(),
                            R.layout.popup_two_button);
                    views.setTextViewText(R.id.tv_message, displayMessage);
                    views.setTextViewText(R.id.btn_yes, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.PairingScreen.PAIRING_BUTTON_OK));
                    views.setTextViewText(R.id.btn_cancel, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ReplaceDeviceAndFavoriteScreen.REPLACE_CANCEL));

                }

                if (popupManager != null) {

                    //Button close
                    Intent closeIntent = PopupManager.getInstance().createIntent();
                    closeIntent.setClass(mContext, ShortcutPopupReceiver.class);
                    closeIntent.setAction(PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_CLOSE);
                    final PendingIntent onClickPendingIntentClose = PendingIntent
                            .getBroadcast(mContext, mPendingIntentReqId,
                                    closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
                    mPendingIntentReqId++;
                    //Button cancel
                    Intent cancelIntent = PopupManager.getInstance().createIntent();
                    cancelIntent.setClass(mContext.getApplicationContext(), ShortcutPopupReceiver.class);
                    cancelIntent.setAction(PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_CANCEL);
                    final PendingIntent onClickPendingIntentCancel = PendingIntent
                            .getBroadcast(mContext, mPendingIntentReqId,
                                    cancelIntent, PendingIntent.FLAG_UPDATE_CURRENT);
                    mPendingIntentReqId++;
                    //Button ok
                    Intent okIntent = PopupManager.getInstance().createIntent();
                    okIntent.setClass(mContext, ShortcutPopupReceiver.class);
                    okIntent.setAction(PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_OK);
                    okIntent.putExtras(bundle);
                    final PendingIntent onClickPendingIntentOk = PendingIntent
                            .getBroadcast(mContext, mPendingIntentReqId,
                                    okIntent, PendingIntent.FLAG_UPDATE_CURRENT);
                    mPendingIntentReqId++;
                    if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenSize : " + mScreenSize);
                        views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntentOk);
                        views.setOnClickPendingIntent(R.id.button_two, onClickPendingIntentCancel);
                        views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntentClose);
                        buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};

                    } else {

                        views.setOnClickPendingIntent(R.id.btn_yes, onClickPendingIntentOk);
                        views.setOnClickPendingIntent(R.id.btn_cancel, onClickPendingIntentCancel);
                        views.setOnClickPendingIntent(R.id.relative_layout_close, onClickPendingIntentClose);
                        buttonIds = new int[]{R.id.btn_yes, R.id.btn_cancel, R.id.relative_layout_close};

                    }
                    ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                    reqInfo.setShowPriority(PhoneHmiConstants.POPUP_PRIORITY_SEARCH_FOR_BLUETOOTH_DEVICES)
                            .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                            .setDisplayTime(PhoneHmiConstants.POPUP_DISPLAY_TIME_DEFAULT)
                            .setContent(views).setUserOperation(true).setCanceledOnTouchOutside(true);


                    reqInfo.setOperationEnabled(true);
                    reqInfo.setOperationEnabledParts(buttonIds);

                    //Register pending intents for button clicks
                    sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                            this, this,
                            PhoneHmiConstants.PhonePopupIds.SHORTCUT_POPUP));

                    PopupManager.getInstance().registerIntent(okIntent, sReceiptNumber);
                    PopupManager.getInstance().registerIntent(cancelIntent, sReceiptNumber);
                    PopupManager.getInstance().registerIntent(closeIntent, sReceiptNumber);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Null Popup Manager");
                    sLogUtility.warn(PhoneHmiLogIds.SPH_SP_POPUP_MNGR_NULL);
                }
                TraceLog.exitLog();
            }
        }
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
     * @brief : Method for populating each item in the popup listview
     * @param i : position in the listview
     * @param i1 :  receipt number of the popup
     * @param i2 :  resource id
     * @return PopupListItemViewInfo: instance of PopupListItemViewInfo will be returned.
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int i, int i1, int i2) {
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
        //Do Nothing
    }

    /**
     * @brief Method will be triggered onStateChanged of popup
     * @param displayStatus :  Popup display status
     * @param textInfo :  Text info of the popup
     * @param receiptNumber : receipt number of the popup
     */
    @Override
    public void onStateChanged(int displayStatus, int textInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + textInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, textInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + textInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.SHORTCUT_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.SHORTCUT_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "invalid status");
            sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_POPUP_INVALID_ID, "invalid status");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        //Do Nothing
    }

    /**
     * @brief Receiver class for actions from shortcut popup
     */
    public static class ShortcutPopupReceiver extends BroadcastReceiver {

        /**
         * Instance of ICallDetailsPresenter.
         */
        private ICallDetailsPresenter mCallDetailsPresenter;

        /**
         * Instance of IDeviceDetailsPresenter.
         */
        private IDeviceDetailsPresenter mDeviceDetailsPresenter;

        /**
         * Instance of IPhoneBookPresenter.
         */
        private IPhoneBookPresenter mPhoneBookPresenter;

        /**
         * Instance of PopupManager.
         */
        private PopupManager mPopupManager;

        /**
         * @brief Default constructor.
         */
        public ShortcutPopupReceiver() {
            mCallDetailsPresenter = CallDetailsPresenter.getInstance();
            mPhoneBookPresenter = PhoneBookPresenter.getInstance();
            mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        }

        /**
         * @brief Overridden method to for receiving broadcast.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            mPopupManager = PopupManager.getInstance();
            if (intent != null && intent.getAction() != null) {
                String action = intent.getAction();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "onReceive: " + action);
                sLogUtility.info(PhoneHmiLogIds.SHORTCUT_POPUP_ON_RECEIVE, intent.getAction(),
                        "onReceive: " + action);
                switch (action) {
                    case PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_CANCEL:
                        actionCancel();
                        break;

                    case PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_CLOSE:
                        actionCancel();
                        break;

                    case PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_OK:
                        actionDial(intent);
                        break;

                    default:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "onReceive: case not handled");
                        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_POPUP_ON_RECEIVE_INVALID, intent.getAction(),
                                "onReceive: case not handled");
                        break;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Null intent or Action" + intent);
                sLogUtility.warn(PhoneHmiLogIds.SPH_OR_INTENT_OR_ACTION_NULL);

            }
            TraceLog.exitLog();
        }


        /**
         * @brief Method to perform cancel button click action
         */
        private void actionCancel() {
            TraceLog.entryLog();
            if (mPopupManager != null) {
                if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                    try {
                        // Cancel popup
                        boolean returnValue = PopupManager.getInstance().cancel(sReceiptNumber, true);
                        TraceLog.log(PhoneHmiConstants.TAG, "return" + returnValue);
                        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_POPUP_CANCEL_RETURN, returnValue,
                                "return" + returnValue);
                    } catch (RemoteException remoteException) {
                        // Error handling
                        TraceLog.exceptionLog(" Exception in actionCancel ", remoteException);
                        sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_POPUP_EXCEPTION, remoteException.getMessage(),
                                " Exception in actionCancel ");
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                    sLogUtility.info(PhoneHmiLogIds.SHORTCUT_POPUP_INVALID_RECEIPT, sReceiptNumber,
                            "sReceiptNumber = " + sReceiptNumber);
                }

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Null Popup Manager");
                sLogUtility.warn(PhoneHmiLogIds.SPH_AC_POPUP_MNGR_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to make a call to the specified number
         * @param intent : Intent received
         */
        private void actionDial(Intent intent) {
            TraceLog.entryLog();
            if (mPopupManager != null) {
                actionCancel();
                if (intent != null && intent.getExtras() != null
                        && intent.getExtras().containsKey(PhoneHmiConstants.KEY_SHORTCUT_ID)) {
                    String shortcutId = intent.getExtras().getString(PhoneHmiConstants.KEY_SHORTCUT_ID);
                    FavoriteContactData shortCutData = mPhoneBookPresenter.getShortcut(shortcutId);
                    if (shortCutData != null) {
                        mDeviceDetailsPresenter.userConnectedDevices(shortCutData.getDeviceId(), true);
                        mCallDetailsPresenter.dial(shortCutData.getContactNumber(),
                                shortCutData.getDeviceId());
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Null shortcut data");
                        sLogUtility.warn(PhoneHmiLogIds.SPH_AD_SHORTCUT_DATA_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Null Popup Manager");
                sLogUtility.warn(PhoneHmiLogIds.SPH_AD_POPUP_MNGR_NULL);
            }
            TraceLog.exitLog();
        }
    }
}
