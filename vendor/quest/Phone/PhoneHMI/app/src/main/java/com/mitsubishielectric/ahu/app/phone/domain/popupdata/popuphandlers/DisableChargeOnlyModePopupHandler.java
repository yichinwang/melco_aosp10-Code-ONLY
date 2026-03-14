/**
 * @file      DisableComNoConnectedPopupHandler.java
 * @brief     Popup Handler class for disable Charge only mode
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for disable Charge only mode.
 */
public class DisableChargeOnlyModePopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener {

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
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Popup ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Instance of DeviceData
     */
    private static DeviceData sDeviceData;

    /**
     * IDeviceSettingsPresenter instance
     */
    private static IDeviceSettingsPresenter sDeviceSettingsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private static IDeviceDetailsPresenter sDeviceDetailsPresenter;

    /**
     * Represents function type
     */
    private static int sFunctionType;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of ExtPopupNotificationListener
     */
    private ExtPopupNotificationListener mExtPopupNotificationListener;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;


    /**
     * @brief Constructor of DisableComNoConnectedPopupHandler.
     * @param context : Instance of Context.
     * @param extPopupNotificationListener : Instance of ExtPopupNotificationListener.
     * @param deviceData : Device data.
     * @param functionType : Represents function type
     */
    public DisableChargeOnlyModePopupHandler(Context context, ExtPopupNotificationListener
            extPopupNotificationListener, DeviceData deviceData, int functionType) {
        super(context);
        TraceLog.entryLog();
        this.mContext = context;
        this.mExtPopupNotificationListener = extPopupNotificationListener;
        this.sDeviceData = deviceData;
        sDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(context);
        sDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        sFunctionType = functionType;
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
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout.two_button_popup_with_one_message);
                views.setViewVisibility(R.id.text_view_title, View.INVISIBLE);
                sLogUtility.warn(PhoneHmiLogIds.DISABLE_CHARGE_ONLY_MODE_SHOW_POPUP_TEN_POINT_ONE_P);
                setRemoteViewButton(
                        PhoneHmiConstants.TwoButtonPopup.YES_TEXT, R.id.button_one, ACTION_YES, views);
                setRemoteViewButton(
                        PhoneHmiConstants.TwoButtonPopup.NO_TEXT, R.id.button_two, ACTION_NO, views);
                setRemoteViewButton(
                        PhoneHmiConstants.TwoButtonPopup.CLOSE_TEXT, R.id.image_view_icon_close, ACTION_CLOSE, views);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout.popup_two_button);
                setRemoteViewButton(
                        PhoneHmiConstants.TwoButtonPopup.YES_TEXT, R.id.btn_yes, ACTION_YES, views);
                setRemoteViewButton(
                        PhoneHmiConstants.TwoButtonPopup.NO_TEXT, R.id.btn_cancel, ACTION_NO, views);
                setRemoteViewButton(
                        PhoneHmiConstants.TwoButtonPopup.CLOSE_TEXT, R.id.relative_layout_close, ACTION_CLOSE, views);
                buttonIds = new int[]{R.id.btn_yes, R.id.btn_cancel, R.id.relative_layout_close};
            }
            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            //Related to CACDF-15980
            reqInfo.setShowPriority(PhoneHmiConstants.DisableComPopup.PRIORITY)
                    .setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DisableComPopup.LIST_SIZE_ZERO)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                        this, this,
                        PhoneHmiConstants.PhonePopupIds.DISABLE_CHARGE_ONLY_MODE_POPUP));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.DCOMPH_SP_MPOPUP_PRSNTR_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_RECEIPT_NO, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DCOMPH_SP_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of 10.1P");
                sLogUtility.warn(PhoneHmiLogIds.DISABLE_CHARGE_ONLY_MODE_SET_TEXT_TEN_POINT_ONE_P);
                if (sFunctionType == PhoneHmiConstants.FUNCTION_PHONE) {
                    remoteViews.setTextViewText(R.id.text_view_message1, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.TwoButtonPopup.COM_MESSAGE));
                } else if (sFunctionType == PhoneHmiConstants.FUNCTION_MEDIA) {
                    remoteViews.setTextViewText(R.id.text_view_message1, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.TwoButtonPopup.COM_AUDIO_MESSAGE));
                } else if (sFunctionType == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    remoteViews.setTextViewText(R.id.text_view_message1, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.TwoButtonPopup.COM_AA_MESSAGE));
                } else if (sFunctionType == DeviceConstants.PROFILE_CAR_PLAY) {
                    remoteViews.setTextViewText(R.id.text_view_message1, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.TwoButtonPopup.COM_CP_MESSAGE));
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sFunctionType" + sFunctionType);
                }
                remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.TwoButtonPopup.YES));
                remoteViews.setTextViewText(R.id.button_two, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.TwoButtonPopup.NO));
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of other variants");
                if (sFunctionType == PhoneHmiConstants.FUNCTION_PHONE) {
                    remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.TwoButtonPopup.COM_MESSAGE));
                } else if (sFunctionType == PhoneHmiConstants.FUNCTION_MEDIA) {
                    remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.TwoButtonPopup.COM_AUDIO_MESSAGE));
                } else if (sFunctionType == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.TwoButtonPopup.COM_AA_MESSAGE));
                } else if (sFunctionType == DeviceConstants.PROFILE_CAR_PLAY) {
                    remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.TwoButtonPopup.COM_CP_MESSAGE));
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sFunctionType" + sFunctionType);
                }
                remoteViews.setTextViewText(R.id.btn_yes, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.TwoButtonPopup.YES));
                remoteViews.setTextViewText(R.id.btn_cancel, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.TwoButtonPopup.NO));
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.DCOMPH_SRVT_REMOTE_VIEWS_NULL);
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
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), DisableChargeOnlyModePopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_LISTVIEW_GETVIEW,
                new Integer[]{position, receiptNumber, resourceId},
                "position = [" + position + "], sReceiptNumber = ["
                        + receiptNumber + "], resourceId = [" + resourceId + "]");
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
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener for handling sReceiptNumber
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_STATE_CHANGED_PARAMS,
                new Integer[]{displayStatus, receiptNumber, extInfo},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.DISABLE_CHARGE_ONLY_MODE_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.DISABLE_CHARGE_ONLY_MODE_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "Invalid display status");
            sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_INVALID_STATE, "Invalid display status");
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
     * @brief Cancels the popup sent from this class
     */
    private static void cancelPopup() {
        TraceLog.entryLog();
        try {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + sReceiptNumber + "]");
            sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_CANCEL_POPUP, sReceiptNumber,
                    "cancelling popup = [" + sReceiptNumber + "]");
            boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_CANCEL_POPUP_RETURN, cancelReturn,
                    "cancel() return value = [" + cancelReturn + "]");
            if (!cancelReturn) {
                sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
            }
        } catch (RemoteException execption) {
            TraceLog.exceptionLog("cancelPopup:RemoteException", execption);
            sLogUtility.warn(PhoneHmiLogIds.CHARGEMODE_POPUP_EXCEPTION, execption.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_SHOW_COMPLETE, receipt,
                "receipt = [" + receipt + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Disable ChargeOnlyMode Popup.
     */
    public static class DisableChargeOnlyModePopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                String action = intent.getAction();
                switch (action) {
                    case ACTION_CLOSE:
                        handlePopupCancel();
                        break;
                    case ACTION_YES:
                        handleClickYes();
                        break;
                    case ACTION_NO:
                        handleClickNo();
                        break;
                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                        sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_ON_RECEIVE_INVALID, action,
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
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_INVALID_RECEIPT, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is clicked no
         */
        private void handleClickNo() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                cancelPopup();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_INVALID_RECEIPT, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is clicked yes
         */
        private void handleClickYes() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                if (sFunctionType == PhoneHmiConstants.FUNCTION_PHONE) {
                    connectPhone();
                } else if (sFunctionType == PhoneHmiConstants.FUNCTION_MEDIA) {
                    connectAudio();
                } else if (sFunctionType == DeviceConstants.PROFILE_CAR_PLAY
                        || sFunctionType == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    connectProjection();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sFunctionType = " + sFunctionType);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }

        /**
         * Connect device with projection profile after enabling charge only mode
         */
        private void connectProjection() {
            TraceLog.entryLog();
            if (sDeviceData != null && sDeviceDetailsPresenter != null && sDeviceSettingsPresenter != null) {
                String deviceId = sDeviceData.getDeviceId();
                sDeviceSettingsPresenter.changeProfileEnableStatus(deviceId, sFunctionType,
                        true, false);
                sDeviceSettingsPresenter.changeChargeOnlyMode(deviceId, false, false);
                int connectionManagerId = sDeviceData.getConnectionManagerDevId();
                if (sFunctionType == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    sDeviceData.setShouldLaunchProjection(true);
                }
                ProjectionDetailsPresenter.getInstance().startProjection(sDeviceData, sFunctionType);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "starting projection with connectionManagerId = ["
                        + connectionManagerId + "], profile = [" + sFunctionType + "]");
                sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_CONNECT_PROJECTION,
                        new Integer[]{connectionManagerId, sFunctionType});
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sDeviceData is null");
            }
            cancelPopup();
            TraceLog.exitLog();
        }

        /**
         * @brief Method used for connect phone
         */
        private void connectPhone() {
            TraceLog.entryLog();
            if (sDeviceData != null && sDeviceDetailsPresenter != null && sDeviceSettingsPresenter != null) {
                String deviceId = sDeviceData.getDeviceId();
                //User selected HFP profile only, so we need to disable BTSA profile
                sDeviceSettingsPresenter.changeProfileEnableStatus(deviceId, PhoneHmiConstants.FUNCTION_MEDIA,
                        false, false);
                sDeviceSettingsPresenter.changeProfileEnableStatus(deviceId, sFunctionType,
                        true, false);
                sDeviceSettingsPresenter.changeChargeOnlyMode(deviceId, false, false);
                List<DeviceData> listData = sDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants
                        .KEY_HFP_PROFILE);
                if (listData != null) {
                    if (listData.size() > PhoneHmiConstants
                            .DisableComPopup.LIST_SIZE_ONE) {
                        sDeviceDetailsPresenter.decideConnectionProcess(sDeviceData, false,
                                PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE, true);
                    } else {
                        if (!sDeviceDetailsPresenter.getMultiPhoneSupport() || listData.size() > PhoneHmiConstants
                                .DisableComPopup.LIST_SIZE_ZERO) {
                            sDeviceDetailsPresenter.decideConnectionProcess(sDeviceData, false,
                                    PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE, true);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MultiPhoneSupport = "
                                    + sDeviceDetailsPresenter.getMultiPhoneSupport() + "listData.size()"
                                    + listData.size());
                            sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_MULTI_PHONE_SUPPORT,
                                    sDeviceDetailsPresenter.getMultiPhoneSupport(),
                                    "MultiPhoneSupport = " + sDeviceDetailsPresenter.getMultiPhoneSupport());
                        }
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "listData is null");
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sDeviceData is null");
            }
            cancelPopup();
            TraceLog.exitLog();
        }

        /**
         * @brief Method used for connect audio
         */
        private void connectAudio() {
            TraceLog.entryLog();
            if (sDeviceData != null && sDeviceDetailsPresenter != null && sDeviceSettingsPresenter != null) {
                String deviceId = sDeviceData.getDeviceId();
                //User selected BTSA profile only, so we need to disable HFP profile
                sDeviceSettingsPresenter.changeProfileEnableStatus(deviceId, PhoneHmiConstants.FUNCTION_PHONE,
                        false, false);
                sDeviceSettingsPresenter.changeProfileEnableStatus(deviceId, sFunctionType,
                        true, false);
                sDeviceSettingsPresenter.changeChargeOnlyMode(deviceId, false, false);
                sDeviceDetailsPresenter.changeFunctionIconState(sDeviceData.getDeviceId(),
                        sFunctionType, PhoneHmiConstants.FUNCTION_STATE_CONNECT);
            } else {
                sLogUtility.info(PhoneHmiLogIds.CHARGEMODE_POPUP_INVALID_RECEIPT, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sDeviceData is null or "
                        + "sDeviceDetailsPresenter or sDeviceSettingsPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.DCOMPH_CA_SDVC_DATA_OR_SDVC_DTLS_PRSNTR_OR_SDVC_SETTINGS_PRSNTR_NULL);
            }
            cancelPopup();
            TraceLog.exitLog();
        }
    }
}
