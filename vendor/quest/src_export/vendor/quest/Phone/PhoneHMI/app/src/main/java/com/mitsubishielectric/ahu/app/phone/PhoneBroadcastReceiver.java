/**
 * @file      PhoneBroadcastReceiver.java
 * @brief     BroadcastReceiver of Phone application
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Ajithkumar A.V
 */

package com.mitsubishielectric.ahu.app.phone;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IIncomingCallModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IncomingCallModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneData;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.CallEndPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DeviceConnectionErrorHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DriverDistractionLockPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.EmergencyCallPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.IncomingCallHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.MaximumPairedDevicePopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.PU0047PopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.PhoneBookDownloadCompleteHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.PhoneBookDownloadPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.PhoneBookMaxLimitPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.PowerModePopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.PreviousConnectionLostHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionConnectionErrorPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionNoPhoneConnectedPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ProjectionSwitchNotificationHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.SiriNotAvailablePopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.StartProjectionPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.TransferAndStartProjectionPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.UsbDetachHandler;
import com.mitsubishielectric.ahu.app.phone.notifications.INotificationCenterManager;
import com.mitsubishielectric.ahu.app.phone.notifications.NotificationCenterManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * @brief The BroadcastReceiver of phone application.
 */
public class PhoneBroadcastReceiver extends BroadcastReceiver {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility
            .PONE_HMI_FUNCTION_ID);

    /**
     * Instance of PhoneMenuBarSupport.
     */
    private PhoneMenuBarSupport mPhoneMenuBarSupport;

    /**
     * Instance of MenuBarSupport.
     */
    private MenuBarSupport mMenuBarSupport;

    /**
     * Instance of IDeviceSettingsPresenter.
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Instance of IDeviceSettingsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Instance of IDeviceDetailsModel.
     */
    private IDeviceDetailsModel mDeviceDetailsModel;

    /**
     * Instance of Incoming call Model
     */
    private IIncomingCallModel mIncomingCallModel;

    /**
     * Instance of IBackPressListener
     */
    private IPhoneBookModel.IBackPressListener mBackPressListener;

    /**
     * Instance of DriverDistractionPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Instance of PopupServicePresenter
     */
    private IPopupServicePresenter mPopupServicePresenter;

    /**
     * @brief Overridden method invoked when new broadcast is received.
     * @param context : Context of the using class.
     * @param intent : Intent received from the broadcast.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_ON_RECEIVE);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone_Broadcast_on_receive");
        PhoneBroadCastReceiverEventHandler phoneBroadCastReceiverEventHandler;
        phoneBroadCastReceiverEventHandler = new PhoneBroadCastReceiverEventHandler(this);
        if (mPhoneMenuBarSupport == null && context != null) {
            mPhoneMenuBarSupport = PhoneMenuBarSupport.getInstance(context.getApplicationContext());
            mDeviceSettingsPresenter = DeviceSettingsPresenter
                    .getInstance(context.getApplicationContext());
        }
        if (mMenuBarSupport == null && context != null) {
            mMenuBarSupport = MenuBarSupport.getInstance(context.getApplicationContext());
        }
        if (mIncomingCallModel == null) {
            mIncomingCallModel = IncomingCallModel.getInstance();
        }
        if (mDeviceDetailsPresenter == null) {
            mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        }
        if (mCallDetailsPresenter == null) {
            mCallDetailsPresenter = CallDetailsPresenter.getInstance();
            if (context != null) {
                StatusBarManager.getInstance(context.getApplicationContext());
            } else {
                //context null
            }
        }
        if (mDeviceDetailsModel == null) {
            mDeviceDetailsModel = DeviceDetailsModel.getInstance();
        }
        if (mIncomingCallModel == null) {
            mIncomingCallModel = IncomingCallModel.getInstance();
        }
        if (mDriverDistractionPresenter == null) {
            mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        }
        if (mPopupServicePresenter == null) {
            if (context != null) {
                sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_ON_RECEIVE_POPUP_SERVICE_PRESENTER_NULL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone_Broadcast_on_receive_"
                        + "mPopupServicePresenter_null");
                mPopupServicePresenter = PopupServicePresenter.getInstance(context.getApplicationContext());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "context is null");
                sLogUtility.warn(PhoneHmiLogIds.PBR_OR_CONTEXT_NULL);
            }
        }
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setPhoneBroadcastReceiverData(context, intent);
        hashMap.put(PhoneHmiConstants.KEY_PHONE_BROADCAST_RECEIVER_DATA, phoneData);
        phoneBroadCastReceiverEventHandler.sendMessage(phoneBroadCastReceiverEventHandler
                .obtainMessage(PhoneHmiConstants.PhoneBroadcastReceiverHandlerIndices.ON_RECEIVE,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Checks if same type of popup is already showing for the same device
     * @param popupBundle : Instance of {@link Bundle}
     * @return boolean : true if same popup is already showing
     */
    private boolean isSamePopupShowing(Bundle popupBundle) {
        TraceLog.entryLog();
        boolean isSamePopupShowing = false;
        if (popupBundle != null && popupBundle.containsKey(DeviceConstants.BUNDLE_POPUP_TYPE)
                && popupBundle.containsKey(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)) {
            int popupType = popupBundle.getInt(DeviceConstants.BUNDLE_POPUP_TYPE);
            int connectionManagerId = popupBundle.getInt(
                    DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupType = [" + popupType + "]");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectionManagerId = ["
                    + connectionManagerId + "]");
            switch (popupType) {
                case DeviceConstants.PopupType.PROJECTION_SWITCH_NOTIFICATION:
                    if (ProjectionSwitchNotificationHandler.getReceiptInstanceMap().size()
                            > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                        HashMap<Integer, ProjectionSwitchNotificationHandler> receiptInstanceMap
                                = ProjectionSwitchNotificationHandler.getReceiptInstanceMap();
                        Set<Integer> receiptList = receiptInstanceMap.keySet();
                        for (Integer receipt : receiptList) {
                            if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
                                isSamePopupShowing = true;
                            } else {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                        "popup not showing");
                            }
                        }
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                "SwitchProjectionNotificationHandler.sReceiptInstanceMap.size = 0");
                    }
                    break;

                case DeviceConstants.PopupType.PROJECTION_START_AND_TRANSFER:
                    if (TransferAndStartProjectionPopupHandler.getReceiptInstanceMap().size()
                            > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                        HashMap<Integer, TransferAndStartProjectionPopupHandler> receiptInstanceMap
                                = TransferAndStartProjectionPopupHandler.getReceiptInstanceMap();
                        Set<Integer> receiptList = receiptInstanceMap.keySet();
                        for (Integer receipt : receiptList) {
                            TransferAndStartProjectionPopupHandler transferAndStartProjectionPopupHandler
                                    = receiptInstanceMap.get(receipt);
                            if (transferAndStartProjectionPopupHandler != null) {
                                Bundle bundle = transferAndStartProjectionPopupHandler.getBundle();
                                if (bundle != null && bundle.containsKey(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)
                                        && connectionManagerId == bundle.getInt(
                                        DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)) {
                                    isSamePopupShowing = true;
                                    break;
                                }
                            } else {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                        "transferAndStartProjectionPopupHandler is null");
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "TransferAndStartProjectionPopupHandler.sReceiptInstanceMap.size = 0");
                    }
                    break;

                case DeviceConstants.PopupType.PROJECTION_NOT_AVAILABLE:
                    if (ProjectionConnectionErrorPopupHandler.getReceiptInstanceMap().size()
                            > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                        HashMap<Integer, ProjectionConnectionErrorPopupHandler> receiptInstanceMap
                                = ProjectionConnectionErrorPopupHandler.getReceiptInstanceMap();
                        Set<Integer> receiptList = receiptInstanceMap.keySet();
                        for (Integer receipt : receiptList) {
                            ProjectionConnectionErrorPopupHandler projectionConnectionErrorPopupHandler
                                    = receiptInstanceMap.get(receipt);
                            if (projectionConnectionErrorPopupHandler != null) {
                                Bundle bundle = projectionConnectionErrorPopupHandler.getBundle();
                                if (bundle != null && bundle.containsKey(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)
                                        && connectionManagerId == bundle.getInt(
                                        DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)) {
                                    isSamePopupShowing = true;
                                    break;
                                }
                            } else {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                        "ProjectionConnectionErrorPopupHandler is null");
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "ProjectionConnectionErrorPopupHandler.sReceiptInstanceMap.size = 0");
                    }
                    break;

                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled popup type = "
                            + popupType);
                    break;
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "bundle is null or does not "
                    + "contain popup type or connectionManagerId");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isSamePopupShowing = [" + isSamePopupShowing + "]");
        TraceLog.exitLog();
        return isSamePopupShowing;
    }

    /**
     * @brief Function used to handle onReceive of phoneBroadcastReceiver
     * @param context : Context of the using class.
     * @param intent : Intent received from the broadcast.
     *
     */
    private void handleBroadcastReceiver(Context context, Intent intent) {
        TraceLog.entryLog();
        if (intent != null && context != null) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                if (bundle.containsKey(DeviceConstants.BUNDLE_POPUP_TYPE)) {
                    int popupType = bundle.getInt(DeviceConstants.BUNDLE_POPUP_TYPE);
                    sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_POPUP_TYPE, popupType);
                    switch (popupType) {
                        case DeviceConstants.PopupType.PROJECTION_START_AND_TRANSFER:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PROJECTION_START_AND_TRANSFER");
                            if (!isSamePopupShowing(bundle)) {
                                TransferAndStartProjectionPopupHandler transferAndStartProjectionPopupHandler
                                        = new TransferAndStartProjectionPopupHandler(
                                        context.getApplicationContext());
                                transferAndStartProjectionPopupHandler.showPopup(bundle);
                            } else {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                        "PROJECTION_START_AND_TRANSFER already showing. ");
                            }
                            break;

                        case DeviceConstants.PopupType.PROJECTION_SWITCH_NOTIFICATION:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "PopupType.PROJECTION_SWITCH_NOTIFICATION");
                            if (!isSamePopupShowing(bundle)) {
                                ProjectionSwitchNotificationHandler handler
                                        = new ProjectionSwitchNotificationHandler(context
                                        .getApplicationContext());
                                handler.showPopup(bundle);
                            } else {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                        "PopupType.PROJECTION_SWITCH_NOTIFICATION already showing. ");
                            }
                            break;

                        case DeviceConstants.PopupType.USB_DETACHED_NOTIFICATION:
                            String deviceId = bundle.getString(DeviceConstants.BUNDLE_DEVICE_ID);
                            int profile = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId"
                                    + deviceId + "profile" + profile);
                            sLogUtility.info(PhoneHmiLogIds
                                    .PHONE_BROADCAST_USB_DETACHED_DEVICE_ID, deviceId);
                            sLogUtility.info(PhoneHmiLogIds
                                    .PHONE_BROADCAST_USB_DETACHED_PROFILE, profile);
                            Map<String, DeviceData> dataList = mDeviceDetailsModel.getPairedDevicesListMap();
                            DeviceData data = dataList.get(deviceId);
                            HashMap<Integer, Integer> profileStatusHashMap = data.getProfileMap();
                            profileStatusHashMap.put(profile, PhoneConstants.FUNCTION_STATE_DISCONNECT);
                            data.setProfileMap(profileStatusHashMap);
                            mDeviceDetailsModel.setProjectionStatus(deviceId, profile,
                                    PhoneConstants.FUNCTION_STATE_DISCONNECT);

                            break;

                        case DeviceConstants.PopupType.USB_DETACH:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PopupType.USB_DETACH");
                            UsbDetachHandler usbDetachHandler = new UsbDetachHandler();
                            usbDetachHandler.handleUsbDetach(bundle);
                            break;

                        case DeviceConstants.PopupType.INCOMING_CALL:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupType InComingCall_START");
                            IncomingCallHandler incomingPopupHandler = new IncomingCallHandler(context
                                    .getApplicationContext());
                            incomingPopupHandler.setCallback(PhoneMainActivity.getInstance());
                            incomingPopupHandler.showPopup(bundle);
                            StatusBarManager.getInstance(context.getApplicationContext());
                            break;

                        case DeviceConstants.PopupType.CLOSE_INCOMING_CALL:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupType close InComingCall_START");
                            if (mIncomingCallModel != null && mIncomingCallModel.getActiveStatus()) {
                                // CACDF-39558-close incoming call popup
                                mIncomingCallModel.closeIncomingCallPopupBroadcast(bundle);
                            }
                            break;

                        case DeviceConstants.PopupType.VR_CONNECTED:
                            String deviceAddress = bundle.getString(PhoneConstants.BUNDLE_DEVICE_ADDRESS);
                            StatusBarManager statusBarManagr = StatusBarManager.getInstance(
                                    context.getApplicationContext());
                            if (statusBarManagr != null) {
                                statusBarManagr.setDeviceId(deviceAddress);
                                statusBarManagr.setSiriStatusBarVisibility(true);
                            } else {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "statusBarManagr is null");
                            }
                            break;

                        case DeviceConstants.PopupType.VR_DISCONNECTED:
                            StatusBarManager statusBarMngr = StatusBarManager.getInstance(
                                    context.getApplicationContext());
                            if (statusBarMngr != null) {
                                statusBarMngr.setDeviceId(null);
                                statusBarMngr.setSiriStatusBarVisibility(false);
                            } else {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "statusBarMngr is null");
                            }
                            break;

                        case DeviceConstants.PopupType.SIRI_NOT_AVAILABLE:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Siri_Not_available");
                            if (!mDeviceDetailsPresenter.getSiriNotAvailableStatus()) {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Siri not available popup display");
                                SiriNotAvailablePopupHandler siriPopupHandler
                                        = new SiriNotAvailablePopupHandler(
                                        context.getApplicationContext());
                                siriPopupHandler.showPopup(bundle);
                            } else {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "same popup already showing. "
                                        + "popup ignored");
                            }
                            break;

                        case DeviceConstants.PopupType.PU0047:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupType PU0047_START");
                            // CACDF-30892 if projection is not active then show PU0047 popup
                            if ((mDeviceSettingsPresenter != null
                                    && !mDeviceDetailsPresenter.isAnyProjectionActive())
                                    || ProjectionDetailsPresenter.getInstance().isCarlifeProjectionActive()) {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CL PU0047 : "
                                        + ProjectionDetailsPresenter.getInstance().isCarlifeProjectionActive());
                                PU0047PopupHandler pu0047PopupHandler = new PU0047PopupHandler(context
                                        .getApplicationContext());
                                pu0047PopupHandler.showPopup(bundle);
                            } else {
                                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CL PU0047 else : "
                                        + ProjectionDetailsPresenter.getInstance().isCarlifeProjectionActive());
                                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PopupType.PU0047 Projection active");
                                sLogUtility.warn(PhoneHmiLogIds.PHONE_BROADCAST_RECEIVER_CL_PU0047_ELSE);
                                CallData callData = bundle.getParcelable(PhoneConstants.PU0047.KEY_PU0047);
                                if (callData != null && callData.getDeviceId() != null) {
                                    mCallDetailsPresenter.connectAudio(callData.getDeviceId());
                                } else {
                                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PopupType.PU0047 callData null");
                                    sLogUtility.warn(PhoneHmiLogIds.PHONE_BROADCAST_PU0047_CALLDATA_NULL);
                                }
                            }
                            break;
                        case DeviceConstants.PopupType.PROJECTION_NOT_AVAILABLE:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PopupType.PROJECTION_NOT_AVAILABLE");
                            if (!isSamePopupShowing(bundle)) {
                                ProjectionConnectionErrorPopupHandler errorPopupHandler
                                        = new ProjectionConnectionErrorPopupHandler(
                                        context.getApplicationContext());
                                errorPopupHandler.showPopup(bundle);
                            } else {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                        "PopupType.PROJECTION_NOT_AVAILABLE already showing");
                            }
                            break;

                        case DeviceConstants.PopupType.CALL_ENDED:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PopupType.CALL_ENDED");
                            CallEndPopupHandler callEndPopupHandler
                                    = new CallEndPopupHandler();
                            callEndPopupHandler.checkCallTransferPopups();
                            break;

                        case DeviceConstants.PopupType.DOWNLOADING_PHONEBOOK:
                        case DeviceConstants.PopupType.UPDATING_PHONEBOOK:
                            PhoneBookDownloadPopupHandler phoneBookDownloadPopupHandler = new
                                    PhoneBookDownloadPopupHandler(context.getApplicationContext());
                            phoneBookDownloadPopupHandler.showPopup(bundle);
                            break;

                        case DeviceConstants.PopupType.MAX_CONTACT_LIMIT:
                            if (mDeviceDetailsPresenter != null) {
                                boolean isAnyProjectionActive = mDeviceDetailsPresenter.isAnyProjectionActive();
                                if (!isAnyProjectionActive) {
                                    PhoneBookMaxLimitPopupHandler phoneBookMaxLimitPopupHandler = new
                                            PhoneBookMaxLimitPopupHandler(context.getApplicationContext());
                                    phoneBookMaxLimitPopupHandler.showPopup(null);
                                } else {
                                    sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_PROJECTION_ACTIVE,
                                            isAnyProjectionActive);
                                }
                            }
                            break;

                        case DeviceConstants.PopupType.DOWNLOAD_SUCCESS:
                            PhoneBookDownloadCompleteHandler phoneBookDownloadCompleteHandler = new
                                    PhoneBookDownloadCompleteHandler(context.getApplicationContext());
                            phoneBookDownloadCompleteHandler.showPopup(null);
                            break;

                        case DeviceConstants.PopupType.POWER_MODE:
                            sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_ON_RECEIVE_POWER_MODE_EVENT);
                            PowerModePopupHandler powerModePopupHandler = PowerModePopupHandler
                                    .getInstance(context.getApplicationContext());
                            if (powerModePopupHandler != null && !powerModePopupHandler.isAlreadyShown()) {
                                powerModePopupHandler.showPopup(bundle);
                            } else {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "powerModePopupHandler is null or popup already shown");
                                sLogUtility.info(PhoneHmiLogIds
                                        .PHONE_BROADCAST_POWER_OFF_POPUP_ALREADY_SHOWN_OR_NULL);
                            }
                            break;

                        case DeviceConstants.PopupType.TECHNICAL_ERROR:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "device connection "
                                    + "error");
                            DeviceConnectionErrorHandler connectionErrorHandler = new
                                    DeviceConnectionErrorHandler(context.getApplicationContext());
                            if (!connectionErrorHandler.isAlreadyShown(bundle)) {
                                connectionErrorHandler.showPopup(bundle);
                            } else {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "DeviceConnectionErrorHandler popup already shown");
                            }
                            break;

                        case DeviceConstants.PopupType.MAX_PAIRED_DEVICE:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Max. Paired_Device "
                                    + "popup");
                            sLogUtility.info(PhoneHmiLogIds
                                    .PHONE_BROADCAST_MAX_PAIRED_ACTION_RECEIVED);
                            MaximumPairedDevicePopupHandler maxPairedDeviceHandler = new
                                    MaximumPairedDevicePopupHandler(context.getApplicationContext());
                            if (!isMaximumPairedDevicePopupShowing()) {
                                maxPairedDeviceHandler.showPopup(bundle);
                            } else {
                                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                        "PopupType.MAX_PAIRED_DEVICE already showing");
                            }
                            break;

                        // fix for CACDF-34274 : DeviceUnAvailable popup need to show in case
                        // of  BT off or device out of range
                        case DeviceConstants.PopupType.DEVICE_UNAVAILABLE:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "device un available popup action received");
                            sLogUtility.info(PhoneHmiLogIds
                                    .PHONE_BROADCAST_DEVICE_UNAVAILABLE_ACTION_RECEIVED);
                            if (mDeviceDetailsPresenter != null
                                    && !mDeviceDetailsPresenter.isAnyProjectionActive()) {
                                ProjectionConnectionErrorPopupHandler deviceUnAvailablePopup
                                        = new ProjectionConnectionErrorPopupHandler(
                                        context.getApplicationContext());
                                deviceUnAvailablePopup.showPopup(bundle);
                            }
                            break;

                        case DeviceConstants.PopupType.PREVIOUS_CONNECTION_LOST:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "device connection lost");
                            if (mDeviceDetailsPresenter != null
                                    && !mDeviceDetailsPresenter.isAnyProjectionActive()) {
                                PreviousConnectionLostHandler connectionLostHandler = new
                                        PreviousConnectionLostHandler(context.getApplicationContext());
                                connectionLostHandler.showPopup(bundle);
                            } else {
                                sLogUtility.warn(PhoneHmiLogIds
                                        .PHONE_BROADCAST_DEVICE_SETTING_PRESENTER_NULL);
                            }
                            break;

                        case DeviceConstants.PopupType.START_PROJECTION_POPUP:
                            PhoneMainActivity activity = PhoneMainActivity.getInstance();
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Start Projection "
                                    + "Popup");
                            if (activity != null && activity.isPhoneScreenShowing()) {
                                Bundle projectionBundle = bundle.getBundle(DeviceConstants
                                        .EXTRA_POPUP_BUNDLE);
                                if (projectionBundle != null) {
                                    DeviceData deviceData = (DeviceData) projectionBundle
                                            .get(DeviceConstants.BUNDLE_DEVICE_DATA);
                                    if (deviceData != null && deviceData.getDeviceId()
                                            != null && mDeviceSettingsPresenter != null
                                            && !mDeviceSettingsPresenter
                                            .getProjectionStartPopupShowStatus(deviceData
                                                    .getDeviceId())
                                            && mDeviceDetailsPresenter != null
                                            && !mDeviceDetailsPresenter.isAnyProjectionActive()
                                            && DeviceDetailsPresenter.getInstance()
                                            .getStartProjectionNeedToShowStatus()) {
                                        StartProjectionPopupHandler startProjectionPopupHandler
                                                = new StartProjectionPopupHandler(context
                                                .getApplicationContext());
                                        startProjectionPopupHandler.showPopup(projectionBundle);
                                    } else {
                                        sLogUtility.warn(PhoneHmiLogIds
                                                .PHONE_BROADCAST_START_PROJECTION_POPUP_ALREADY_TRIGGERED);
                                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                                "Already " + "popup triggered.");
                                    }
                                } else {
                                    sLogUtility.warn(PhoneHmiLogIds
                                                    .PHONE_BROADCAST_BUNDLE_NULL,
                                            "PhoneBroadcastReceiver Projection Bundle Null ");
                                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "bundle is "
                                            + "null");
                                }
                            } else {
                                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Phone screen "
                                        + "not showing");
                                sLogUtility.info(PhoneHmiLogIds
                                        .PHONE_BROADCAST_RECEIVER_PHONE_SCREEN_NOT_ACTIVE);
                            }
                            break;

                        case DeviceConstants.PopupType.DD_POPUP:
                            DriverDistractionLockPopupHandler ddlPopupHandler
                                    = new DriverDistractionLockPopupHandler(context.getApplicationContext());
                            ddlPopupHandler.showPopup(null);
                            break;

                        case PhoneConstants.PopupType.NO_PHONE_CONNECTED:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Phone connected popup");
                            sLogUtility.info(PhoneHmiLogIds.PH_PBR_NOPHONE_CONNECTED_POPUP);
                            if (mDeviceDetailsPresenter != null) {
                                Bundle favBundle = new Bundle();
                                favBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                                        PhoneHmiConstants.TAB_ID_DEVICE);
                                boolean ignoreA2dp = bundle.getBoolean(DeviceConstants.BUNDLE_POPUP_IGNORE_A2DP,
                                        false);
                                setSweEventStatus(bundle, PhoneHmiConstants.POPUP_PU0065);
                                sLogUtility.info(PhoneHmiLogIds.PBR_HANDLE_BROADCAST_RECEIVER_IGNORE_A2DP,
                                        ignoreA2dp);
                                favBundle.putBoolean(DeviceConstants.BUNDLE_POPUP_IGNORE_A2DP, ignoreA2dp);
                                // Use new bundle key if A2DP should be ignored
                                mDeviceDetailsPresenter.launchActivity(context,
                                        PhoneHmiConstants.NO_PHONE_CONNECTED_POPUP, favBundle);
                                mDeviceDetailsPresenter.showNoPhoneConnectedPopup(false);
                            }
                            break;
                        case DeviceConstants.PopupType.FUNCTION_NOT_AVAILABLE:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FUNCTION_NOT_AVAILABLE");
                            sLogUtility.info(PhoneHmiLogIds.PH_PBR_SHOW_FUNCTION_NOT_AVAILABLE);
                            // CACDF-67268 : Function not available popup will come under
                            // popup priority 9
                            EmergencyCallPopupHandler emergencyCallPopupHandler = new
                                    EmergencyCallPopupHandler(context.getApplicationContext());
                            emergencyCallPopupHandler.showPopup(bundle);
                            break;

                        case DeviceConstants.PopupType.SHOW_CALL_SCREEN:
                            Intent intent2 = new Intent();
                            bundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                                    PhoneHmiConstants.TAB_ID_CALL_EPF);
                            intent2.putExtra(PhoneHmiConstants.EXTRA_STATUS, bundle);
                            intent2.setClass(context, PhoneMainActivity.class);
                            intent2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            context.startActivity(intent2);
                            break;

                        case DeviceConstants.PopupType.CLOSE_CARLIFE_ACTIVITY:
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Carlife activity finish");
                            ProjectionDetailsPresenter.getInstance().carLifeOnFinishStatus();
                            break;

                        //Fix for CACDF-49154
                            /*case DeviceConstants.PopupType.PROFILE_CONNECTING_STATUS:
                                TraceLog.log(Log.WARN,
                                        PhoneHmiConstants.TAG, "Connecting status received..");
                                int profileType = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
                                String deviceIdFromService = bundle
                                        .getString(DeviceConstants.BUNDLE_DEVICE_ID);
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "ProfileType :: " + profileType + "deviceId ::"
                                                + deviceIdFromService);
                                sLogUtility.info(PhoneHmiLogIds.PBR_CONNECTING_PROFILE, profileType);
                                sLogUtility.info(PhoneHmiLogIds.PBR_CONNECTING_DEV_ID, deviceIdFromService);

                                //CACDF-59707 - Fix for Connecting... text displayed even after
                                // profile connected
                                checkAndUpdateProfileConnectionStatus(profileType, deviceIdFromService);
                                break;*/

                        // CACAQ-10547 implementation
                        case DeviceConstants.PopupType.ACCEPT_AND_TRANSFER_CALL:
                            sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_BROADCAST_SWC_OK_INCOMING_CALL);
                            TraceLog.log(Log.INFO,
                                    PhoneHmiConstants.TAG, "SWC OK triggered for Incoming Call");
                            CallData callData = bundle.getParcelable(PhoneConstants
                                    .IncomingCall.KEY_INCOMINGCALL_DATA);
                            if (mIncomingCallModel != null && mCallDetailsPresenter != null
                                    && mIncomingCallModel.getActiveStatus() && mCallDetailsPresenter
                                    .getIncomingCallDisplayStatus() != PopupConstants.DISPLAY_STATUS_DISPOSE) {
                                if (callData != null) {
                                    //CACAQ-10547- Accept and transfer incoming call
                                    mIncomingCallModel.incomingCallTransfer(callData);
                                } else {
                                    sLogUtility.warn(PhoneHmiLogIds.PBR_ACTION_ACCEPT_AND_TRANSFER_CALLDATA_IS_NULL);
                                    TraceLog.qLog(Log.WARN,
                                            PhoneHmiConstants.TAG, "Calldata is null");
                                }
                            } else {
                                sLogUtility.warn(PhoneHmiLogIds.PBR_NO_INCOMING_CALL_SHOWING);
                                TraceLog.qLog(Log.WARN,
                                        PhoneHmiConstants.TAG, "NO Incoming Call found in HU");
                            }
                            break;

                        case DeviceConstants.PopupType.TOP_ACTIVITY:
                            String topActivity = bundle.getString(DeviceConstants.TOP_ACTIVITY_NAME);
                            TraceLog.log(Log.WARN,
                                    PhoneHmiConstants.TAG, "topActivity :"
                                            + topActivity);
                            if (mDeviceDetailsPresenter != null) {
                                /*FRCR-1073:If projection active, and if it was redirect from projection screen ->
                                 projection screen need to display*/
                                if (mDeviceDetailsPresenter.getTopActivity().contains(PhoneHmiConstants
                                        .PACKAGE_NAME_PROJECTION)) {
                                    ProjectionDetailsPresenter.getInstance().setLastActiveProjectionScreen(true);
                                }
                                mDeviceDetailsPresenter.setTopActivity(topActivity);
                                TraceLog.log(Log.INFO,
                                        PhoneHmiConstants.TAG, "PBR TOP Activity name : "
                                                + topActivity);
                                mDeviceDetailsPresenter.registerForTuneKnob(topActivity);
                            } else {
                                sLogUtility.warn(PhoneHmiLogIds
                                        .PHONE_HMI_BROADCAST_DDP_NULL);
                            }
                            break;

                        case DeviceConstants.PopupType.CONFIG_CHANGES:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    "CONFIG_CHANGES triggered");
                            sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_BROADCAST_CONFIG_CHANGES);
                            if (mIncomingCallModel != null && mIncomingCallModel.getActiveStatus()) {
                                mCallDetailsPresenter.setThemeChangeStatus(true);
                            }
                            StatusBarManager statusBarManager = StatusBarManager
                                    .getInstance(context.getApplicationContext());
                            // Fix for CACDF-100194: statusbar updation after the language change
                            if (statusBarManager != null) {
                                statusBarManager.updateStatusBarOnLanguageChanges();
                            } else {
                                sLogUtility.warn(PhoneHmiLogIds
                                        .PHONE_HMI_BROADCAST_CONFIG_CHANGES_STATUS_BAR_MGR_NULL);
                            }

                            //CACDF-163557: To notify config changes received from PhoneService
                            if (mDeviceDetailsPresenter != null) {
                                mDeviceDetailsPresenter.onConfigChanges();
                            } else {
                                sLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_BROADCAST_CONFIG_CHANGE_LISTNER_NULL);
                            }
                            break;

                        case DeviceConstants.PopupType.ACCEPT_MULTLIPHONE_INCOMING_CALL:
                            if (mIncomingCallModel != null && mIncomingCallModel.getActiveStatus()) {
                                mIncomingCallModel.acceptIncomingCallOnPhoneButton();
                            }
                            break;

                        case DeviceConstants.PopupType.PU0047_CLOSE:
                            sLogUtility.info(PhoneHmiLogIds.PBR_CLOSE_PUOO47);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupType PU0047_close");
                            if (mCallDetailsPresenter != null) {
                                sLogUtility.info(PhoneHmiLogIds.PBR_INVOKE_CLOSE_PU0047);
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "call closePU0047Popup()");
                                mCallDetailsPresenter.closePU0047Popup();
                            } else {
                                sLogUtility.warn(PhoneHmiLogIds.PBR_NOT_INVOKE_CLOSE_PU0047);
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBR_mCallDetailsPresenter is null");
                            }

                            break;

                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid popupType " + "= " + popupType);
                            break;

                    }
                } else if (bundle.containsKey(PhoneHmiConstants.BUNDLE_PROJECTION_PROFILE_TYPE)) {
                    // When DMM sends the intent about Shortcut/AppDrawer click event, DM should request to start
                    // projection or show popup based on click event and current active device
                    String activePhoneData = mDeviceDetailsPresenter.getActivePhoneData();
                    DeviceData deviceData = mDeviceDetailsPresenter.getDeviceDataFromDeviceId(activePhoneData);
                    String profile = bundle.getString(PhoneHmiConstants.BUNDLE_PROJECTION_PROFILE_TYPE);
                    ProjectionDetailsPresenter.getInstance().processAppDrawerClickEvent(context, profile, deviceData);
                } else if (intent.hasExtra(PhoneConstants
                        .CONST_MISSED_CALL_NOTIFICATION_EXTRA)) {
                    INotificationCenterManager notificationCenterManager =
                            NotificationCenterManager.getInstance(context);
                    if (notificationCenterManager != null) {
                        notificationCenterManager.processNotificationIntent(intent, context);
                    }
                    sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_BROADCAST_MISSED_CALL_NOTIFICATION,
                            "missed call notification received");
                } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_MENUBAR_HIGHLIGHT_PACKAGE)) {
                    /*CACDF-118692 : Need to highlight Menubar and then launch Phone application
                    if broadcast with intent having extra menubar highlight packagename received from DMS*/
                    String packageName = intent.getStringExtra(PhoneHmiConstants.EXTRA_MENUBAR_HIGHLIGHT_PACKAGE);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "PBR_MenuBar_Highlight_Package: " + packageName);
                    sLogUtility.info(PhoneHmiLogIds.PBR_MENUBAR_PCKG_NAME, "packageName" + packageName);
                    if (!mDeviceDetailsModel.isPhoneScreenShowing()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBR_Fakehighlight_Called");
                        //CACDF-130872 : HomeSupport API that forces LastMode to skip next top package change
                        if (mPhoneMenuBarSupport != null) {
                            mPhoneMenuBarSupport.setOrRemoveMenuBarHighlight(packageName, true);
                            mPhoneMenuBarSupport.setLastModeSkippedPackage();
                        }
                        //Invoke Phone activity
                        Intent activityIntent = context.getPackageManager()
                                .getLaunchIntentForPackage(
                                        PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
                        context.startActivity(activityIntent);
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DDP_Fakehighlight_PhoneScreenshowing");
                    }
                } else if (bundle.containsKey(PhoneConstants.SHORTCUTLISTENER.KEY_SHORTCUT_LISTENER)) {
                    //To invoke a background listener to listen to the events from home
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Received intent to start listener");
                    sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_SHORTCUT_INTENT);
                } else if (intent.hasExtra(PhoneHmiConstants.KEY_STATUS)) {
                    Bundle extra = intent.getBundleExtra(PhoneHmiConstants.KEY_STATUS);
                    if (extra != null) {
                        int screenId = extra.getInt(PhoneHmiConstants.KEY_SCREEN_ID);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen id from widget" + screenId);
                        sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_RECEIVER_SCREEN_ID_RECEIVED,
                                "Broadcast receiver screen id received" + screenId);
                        StatusBarManager.getInstance(context.getApplicationContext())
                                .setScreenToService(screenId);
                        StatusBarManager.getInstance(context.getApplicationContext()).setStatusBarVisibility();
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.PHONE_BROADCAST_BUNDLE_NULL);
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Widget Bundle is null");
                    }
                } else if (bundle.containsKey(PhoneConstants.BUNDLE_DEVICE_DELETE_SHORTCUT_IDS)) {
                    ArrayList<String> shortcutIds = bundle
                            .getStringArrayList(PhoneConstants.BUNDLE_DEVICE_DELETE_SHORTCUT_IDS);
                    if (shortcutIds != null && !shortcutIds.isEmpty()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Deleted DeviceID:" + shortcutIds.toString());
                        sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_RECEIVER_SHORTCUTS_DELETE_IDS,
                                shortcutIds.toString());
                        //removing shortcuts AppWidget
                        PhoneShortcutManager.getInstance().deleteShortCutsFromAppWidget(shortcutIds, false);
                    } else {
                        TraceLog.qLog(Log.ERROR, PhoneHmiConstants.TAG, "Shortcut list empty/null");
                        sLogUtility.warn(PhoneHmiLogIds.PBR_HBR_CONTEXT_OR_SHRTCT_LIST_EMPTY_OR_NULL);
                    }
                } else if (intent.hasExtra(DeviceConstants.MenuBarSupport.EXTRA_DND_PROJECTION_STATUS)) {
                    bundle = intent.getBundleExtra(DeviceConstants.MenuBarSupport
                            .EXTRA_DND_PROJECTION_STATUS);
                    mPhoneMenuBarSupport.processBroadcastIntent(bundle);
                    sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_BROADCAST_DND_PROJECTION_STATUS,
                            "dnd/projection status is changed broadcast received");
                } else if (intent.hasExtra(PhoneConstants.CONST_RINGTONE_MUTE_STATUS)) {
                    bundle = intent.getBundleExtra(PhoneConstants.CONST_RINGTONE_MUTE_STATUS);
                    if (bundle != null && mIncomingCallModel != null) {
                        boolean muteStatus = bundle.getBoolean(PhoneConstants
                                .RingtoneMuteStatusNotification.KEY_RINGTONE_MUTE_STATUS);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Ringtone mute status " + muteStatus);
                        sLogUtility.info(PhoneHmiLogIds.PH_PBR_RINGTONE_MUTE_STATUS, muteStatus);
                        mIncomingCallModel.updateRingtoneMuteStatus(muteStatus);
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "bundle is null");
                        sLogUtility.info(PhoneHmiLogIds.PH_PBR_RINGTONE_MUTE_STATUS_NULL);
                    }
                } else if (bundle.containsKey(PhoneConstants.BUNDLE_DEVICE_GRAYOUT_SHORTCUT_IDS)) {
                    ArrayList<String> shortcutIds = bundle
                            .getStringArrayList(PhoneConstants.BUNDLE_DEVICE_GRAYOUT_SHORTCUT_IDS);
                    if (shortcutIds != null && !shortcutIds.isEmpty()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Delete shortcuts : "
                                + shortcutIds.toString());
                        sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_RECEIVER_SHORTCUTS_GRAYOUT_IDS,
                                shortcutIds.toString());
                        //Deleting shortcuts,which are not longer available.
                        PhoneShortcutManager.getInstance().deleteShortCutsFromAppWidget(shortcutIds, false);
                    } else {
                        TraceLog.log(Log.ERROR, PhoneHmiConstants.TAG, "Shortcut list empty/null");
                        sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_RECEIVER_SHORTCUTS_GRAYOUT_IDS_NULL);
                    }
                } else if (bundle.containsKey(PhoneConstants.BUNDLE_DEVICE_UPDATE_SHORTCUT_IDS_TO_PERSONAL_ACCOUNT)) {
                    ArrayList<FavoriteContactData> shortcutsToUpdate = bundle
                            .getParcelableArrayList(PhoneConstants
                                    .BUNDLE_DEVICE_UPDATE_SHORTCUT_IDS_TO_PERSONAL_ACCOUNT);
                    if (shortcutsToUpdate != null && !shortcutsToUpdate.isEmpty()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Update shortcuts : "
                                + shortcutsToUpdate.toString());
                        sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_RECEIVER_SHORTCUTS_IDS_TO_UPDATE,
                                shortcutsToUpdate.toString());
                        //To update edited shortcuts to profile
                        PhoneShortcutManager.getInstance().updateEditedShortcutsToProfile(shortcutsToUpdate);
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.PHONE_BROADCAST_RECEIVER_UPDATE_SHORTCUTS_NULL);
                    }
                } else if (bundle.containsKey(PhoneHmiConstants.TAG_SERVICE_START_REQUEST)) {
                    //do nothing
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " SERVICE_BINDING_REQUEST recieved");
                    sLogUtility.info(PhoneHmiLogIds.SERVICE_BINDING_REQUEST_RECIEVED);
                } else if (intent.hasExtra(PhoneHmiConstants.EXTRA_PHONE_SERVICE_PU0540_VR_POPUP)) {
                    Bundle bundleExtras = intent.getBundleExtra(PhoneHmiConstants.EXTRA_PHONE_SERVICE_PU0540_VR_POPUP);
                    if (bundleExtras != null && bundleExtras.getInt(DeviceConstants.BUNDLE_POPUP_TYPE)
                            == DeviceConstants.PopupType.VR_NO_PHONE_CONNECTED) {
                        setSweEventStatus(bundle, PhoneHmiConstants.POPUP_PU0540);
                        //show PU0540 Popup
                        ProjectionNoPhoneConnectedPopupHandler
                                projectionNoPhoneConnectedPopupHandler = new
                                ProjectionNoPhoneConnectedPopupHandler(PhoneMainActivity.getAppContext());
                        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_BROADCAST_VR_NO_PHONE_CONNECTED_SHOW_POPUP);
                        projectionNoPhoneConnectedPopupHandler.showPopup(bundle);
                        PhoneMainActivity.setCustomIntent(intent);
                    } else {
                        sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_BROADCAST_BUNDLE_IS_NULL);
                    }
                } else if (bundle.containsKey(PhoneConstants.BUNDLE_DB_DECRYPTION_COMPLETED)) {
                    boolean decryptionStatus = bundle.getBoolean(PhoneConstants.BUNDLE_DB_DECRYPTION_COMPLETED);
                    sLogUtility.info(PhoneHmiLogIds.DB_DECRYPTION_STATUS, "PBR_DecryptionStatus:"
                            + decryptionStatus);
                    //intimate the shortcut manager that db decryption completed and ready to acccess the db
                    PhoneShortcutManager.getInstance().onDbDecryptionCompleted(decryptionStatus);
                } else if (intent.hasExtra(PhoneHmiConstants.INTENT_START_SERVICE)) {
                    //do nothing
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "START_SERVICE_BINDING_REQUEST recieved");
                    sLogUtility.info(PhoneHmiLogIds.START_SERVICE_BINDING_REQUEST_RECIEVED);
                } else if (intent.hasExtra(PhoneConstants.EXTRA_BACK_BUTTON_PRESS)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "back key press");
                    sLogUtility.info(PhoneHmiLogIds.PH_PBR_BACK_BUTTON);
                    Bundle bundleExtras = intent.getBundleExtra(PhoneConstants.EXTRA_BACK_BUTTON_PRESS);
                    if (bundleExtras != null && bundleExtras.getBoolean(DeviceConstants.BACK_KEY_ACTION)) {
                        // do back key function
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleBroadcastReceiver back press");
                        PhoneBookModel.getInstance().onBackPressed();
                    }
                } else {
                    PhoneMainActivity.setCustomIntent(intent);
                    Intent voiceIntent = new Intent();
                    voiceIntent.setAction(PhoneHmiConstants.ACTION_VOICE_RECOGNITION_LOCAL);
                    voiceIntent.putExtras(bundle);
                    context.sendBroadcast(voiceIntent);
                    sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_SET_INTENT);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PhoneMainActivity intent is set");
                    IPhonePresenter phoneFragmentInstance = PhoneFragmentPresenter.getInstance();
                    /* Need to call checkIntent when intent is received from other modules and Phone
                        application is live*/
                    if (phoneFragmentInstance != null && mDeviceDetailsPresenter != null
                            && mDeviceDetailsPresenter.isPhoneScreenShowing()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBR_onBroadcastReceived");
                        phoneFragmentInstance.onBroadcastReceived(intent);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "phoneFragmentInstance NULL");
                    }
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PHONE_BROADCAST_BUNDLE_NULL);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "bundle is null");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BROADCAST_INTENT_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "intent is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set status of SWE key event for PU0065/PU0540.
     * @param bundle : contains the value from phone service.
     * @param popup : integer to identify popup POPUP_PU0065/POPUP_PU0540.
     */
    private void setSweEventStatus(Bundle bundle, int popup) {
        TraceLog.entryLog();
        boolean isSwcKeyEvent = false;
        if (popup == PhoneHmiConstants.POPUP_PU0065) {
            isSwcKeyEvent = bundle.getBoolean(PhoneHmiConstants.BUNDLE_FROM_SWC_KEY_EVENT,
                    false);
        } else if (popup == PhoneHmiConstants.POPUP_PU0540) {
            if (bundle.getBundle(PhoneHmiConstants.EXTRA_PHONE_SERVICE_PU0540_VR_POPUP) != null) {
                isSwcKeyEvent = bundle.getBundle(PhoneHmiConstants.EXTRA_PHONE_SERVICE_PU0540_VR_POPUP)
                        .getBoolean(PhoneHmiConstants.BUNDLE_FROM_SWC_KEY_EVENT, false);
            }
        } else {
            //Do nothing
        }
        mDeviceDetailsPresenter.setSwcEventStatus(isSwcKeyEvent);
        sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_SWE_EVENT_STATUS, isSwcKeyEvent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update connection status based on broadcast.
     * @param profileType : represents profile.
     * @param deviceId : represents device address.
     */
    private void checkAndUpdateProfileConnectionStatus(int profileType, String deviceId) {
        TraceLog.entryLog();
        //CACDF-64692 - fix for conection mismatch in HMI.
        if (mDeviceDetailsModel != null) {
            DeviceData deviceDataInHmi = mDeviceDetailsModel
                    .getDeviceDataFromDeviceId(deviceId);
            if (deviceDataInHmi != null && deviceDataInHmi
                    .getProfileMap() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DeviceDatainHmi" + deviceDataInHmi.toString());
                sLogUtility.info(PhoneHmiLogIds.DEV_DATA_HMI,
                        deviceDataInHmi.toString());
                HashMap<Integer, Integer> profileMap = deviceDataInHmi.getProfileMap();

                int hfpProfileStatus = profileMap.get(PhoneHmiConstants.KEY_HFP_PROFILE);
                int a2dpProfileStatus = profileMap.get(PhoneHmiConstants.KEY_A2DP_PROFILE);
                int androidAutoStatus = profileMap.get(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);

                // if profile already in connected state ignore connecting status
                // else update connecting status
                if (!(hfpProfileStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                        || a2dpProfileStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                        || androidAutoStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT)) {

                    profileMap.put(profileType, PhoneHmiConstants.FUNCTION_STATE_CONNECTING);
                    deviceDataInHmi.setProfileMap(profileMap);
                    mDeviceDetailsModel.updatePairedDeviceListOnDeviceDataChange(deviceDataInHmi);
                    mDeviceDetailsModel.updateDeviceDataStatusChange(deviceDataInHmi);
                    sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_BROADCAST_CONNECTING_UPDATED);

                } else {
                    TraceLog.log(Log.INFO,
                            PhoneHmiConstants.TAG, "IGNORING "
                                    + "the trigger since already in connected state");
                    sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_BROADCAST_CONNECTING_IGNORED);
                }
            } else {
                TraceLog.qLog(Log.WARN,
                        PhoneHmiConstants.TAG, "DeviceData null");
                sLogUtility.warn(PhoneHmiLogIds.PBR_DEVICE_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN,
                    PhoneHmiConstants.TAG, "DDM null");
            sLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_BROADCAST_DDM_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from BroadcastReceiver
     */
    private static class PhoneBroadCastReceiverEventHandler extends Handler {

        /**
         * WeakReference for PhoneBroadcastReceiver instance
         */
        private final SoftReference<PhoneBroadcastReceiver> mPhoneBroadcastReceiver;

        /**
         * @brief Constructor
         * @param phoneBroadcastReceiver : PhoneBroadcastReceiver instance
         */
        public PhoneBroadCastReceiverEventHandler(PhoneBroadcastReceiver phoneBroadcastReceiver) {
            mPhoneBroadcastReceiver = new SoftReference<>(phoneBroadcastReceiver);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            PhoneBroadcastReceiver phoneBroadcastReceiverInstance = mPhoneBroadcastReceiver.get();
            if (phoneBroadcastReceiverInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PhoneBroadcastReceiver instance is null");
                sLogUtility.warn(PhoneHmiLogIds.PBR_HM_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type : " + type);
            sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_BC_REC_HANDLE_MESSAGE_TYPE, type);
            HashMap hashMap = (HashMap) msg.obj;
            if (hashMap != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = "
                        + type + ", hashmap = " + hashMap.toString());
                if (type == PhoneHmiConstants.PhoneBroadcastReceiverHandlerIndices.ON_RECEIVE) {
                    PhoneData phoneData = (PhoneData) hashMap.get(PhoneHmiConstants.KEY_PHONE_BROADCAST_RECEIVER_DATA);
                    if (phoneData != null) {
                        phoneBroadcastReceiverInstance
                                .handleBroadcastReceiver(phoneData.getContextPhoneBroadcastReceiver(),
                                phoneData.getIntentPhoneBroadcastReceiver());
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "phoneData is null");
                        sLogUtility.warn(PhoneHmiLogIds.PHONE_DATA_IS_NULL);
                    }
                } else {
                    //Do nothing
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "hashMap value is null");
                sLogUtility.warn(PhoneHmiLogIds.PBR_HM_HASHMAP_VALUE_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Overridden function used to check if MaximumPairedDevice popup is already showing for the same device.
     * @return boolean : Represents if same popup is already showing or not
     */
    private boolean isMaximumPairedDevicePopupShowing() {
        TraceLog.entryLog();
        boolean isSamePopupShowing = false;
        if (MaximumPairedDevicePopupHandler.getReceiptInstanceMap().size()
                > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            HashMap<Integer, MaximumPairedDevicePopupHandler> receiptInstanceMap
                    = MaximumPairedDevicePopupHandler.getReceiptInstanceMap();
            Set<Integer> receiptList = receiptInstanceMap.keySet();
            for (Integer receipt : receiptList) {
                if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
                    isSamePopupShowing = true;
                    sLogUtility.info(PhoneHmiLogIds.PHONE_BROADCAST_ON_RECEIVE_MAX_PAIRED_POPUP_SHOWING,
                            isSamePopupShowing);
                    break;
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "MaximumPairedDevicePopupHandler popup not showing");
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "MaximumPairedDevicePopupHandler.sReceiptInstanceMap.size = 0");
        }
        TraceLog.exitLog();
        return isSamePopupShowing;
    }
}

