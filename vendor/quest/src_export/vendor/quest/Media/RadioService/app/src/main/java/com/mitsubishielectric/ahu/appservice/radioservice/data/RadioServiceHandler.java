/**
 * @file      RadioServiceHandler.java
 * @brief     This is the Handler class for aidl broadcast to Media HMI
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * @brief Handler class for notifying aidl broadcast from to Media HMI.
 *        This will avoid concurrent notification.
 */
public class RadioServiceHandler extends Handler {

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private final WeakReference<RadioServiceManager> mRadioServiceInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     *@brief This is the default constructor for RadioServiceHandler.
     */
    public RadioServiceHandler(RadioServiceManager radioServiceManager) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRadioServiceInstance = new WeakReference<>(radioServiceManager);
    }

    /**
     * @brief     This method is called when the sendMessage() method of handler is called.
     * @param     msg : Instance of Message, which contains the information passed
     *            through the callback.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     * @exception IllegalStateException : Throws when this method is not in an appropriate
     *            state for the requested operation.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);
        TraceLog.entryLog();
        RadioServiceManager radioServiceManager = mRadioServiceInstance.get();
        if (radioServiceManager != null) {
            int broadcastCount = radioServiceManager.beginBroadcast();
            mLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_HANDLER_HANDLE_MSG,
                    new Integer[]{broadcastCount, msg.what});
            TraceLog.log(Log.INFO, RadioConstants.TAG, "msg:" + msg.what + " broadcastCount:" + broadcastCount);

            for (int index = RadioConstants.ZERO_VALUE; index < broadcastCount; index++) {
                try {
                    switch (msg.what) {
                        case RadioConstants.AIDL_NOTIFY_BAND_CHANGE:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onWaveBandChanged((StationInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_STATION_CHANGE:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onCurrentStationChanged((StationInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_METADATA_CHANGE:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onMetaDataChanged((MetaInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_SCAN_PROGRESS:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onNotifyScanProgress((int) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_REQUEST_STATION_LIST_STATUS:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onRequestStationListComplete((int) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_REQUEST_STATION_LIST_UPDATE:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onNotifyRequestStationList(msg.arg1,
                                    (List<StationInfo>) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_PRESET_STATUS:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onPresetChanged(msg.arg1, msg.arg2,
                                    (PresetInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_TUNE_STATUS:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onTuneComplete((StationInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_TUNE_SCAN_CONTINUE_STATUS:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onTuneScanContinue((StationInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_TUNE_SCAN_COMPLETE_STATUS:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onTuneScanComplete(msg.arg1, (StationInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_SEEK_STATUS:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onSeekComplete(msg.arg1, (StationInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_STATUS:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onRequestScanStationListComplete(msg.arg1, msg.arg2);
                            break;

                        case RadioConstants.AIDL_NOTIFY_STATION_LIST_SIZE:
                            mLogUtility.info(RadioServiceLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_STATION_LIST_SIZE);
                            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "onUpdateStationListHanlder : "
                                    + (int) msg.obj);
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onUpdateStationList((int) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_RADIO_ACTIVE_CHANGED:
                            mLogUtility.info(RadioServiceLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_RADIO_ACTIVE_CHANGED);
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onRadioActiveChanged");
                            radioServiceManager.getCallbackList().getBroadcastItem(index)
                                    .onRadioActiveChanged((boolean) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_CANCEL_STATION_SCAN:
                            mLogUtility.info(RadioServiceLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_CANCEL_STATION_SCAN);
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onRequestScanStationListCancel");
                            radioServiceManager.getCallbackList().getBroadcastItem(index)
                                    .onRequestScanStationListCancel();
                            break;

                        case RadioConstants.AIDL_NOTIFY_AUDIO_STATE_CHANGED:
                            mLogUtility.info(RadioServiceLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_AUDIO_STATE_CHANGED);
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onAudioStateChanged");
                            radioServiceManager.getCallbackList().getBroadcastItem(index)
                                    .onAudioStateChanged((int) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_TUNER_INITIALIZE:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onTunerInitialize();
                            break;

                        case RadioConstants.AIDL_NOTIFY_RADIO_FW_DISCONNECTED:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onRadioDisconnected();
                            break;

                        case RadioConstants.AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE:
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onPhoneCallStateChanged((boolean) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY:
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onRadioPersonalAccountReady");
                            mLogUtility.info(RadioServiceLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_PERSONAL_ACCOUNT_READY);
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onRadioPersonalAccountReady();
                            break;

                        case RadioConstants.AIDL_NOTIFY_RADIO_EPG_LIST_UPDATE:
                            TraceLog.log(Log.INFO,  RadioConstants.TAG, "onRadioPersonalAccountReady");
                            mLogUtility.info(RadioServiceDabLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_EPG_LIST_UPDATE);
                            Bundle epgBundle = (Bundle) msg.getData();
                            int reason = epgBundle.getInt(RadioConstants.BUNDLE_EPG_REASON);
                            StationIdInfo serviceId = epgBundle.getParcelable(RadioConstants.BUNDLE_SERVICE_ID);
                            List<EpgInfo> epgs = epgBundle.getParcelableArrayList(RadioConstants.BUNDLE_EPG_LIST);
                            radioServiceManager.getCallbackList().getBroadcastItem(index)
                                    .onCurrentEpgChanged(reason, serviceId, epgs);
                            break;

                        case RadioConstants.AIDL_NOTIFY_TIME_FORMAT:
                            TraceLog.log(Log.INFO,  RadioConstants.TAG, "AIDL_NOTIFY_TIME_FORMAT");
                            radioServiceManager.getCallbackList().getBroadcastItem(index)
                                    .onTimeFormatChanged((int) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_AF_STATUS_CHANGE:
                            TraceLog.log(Log.INFO, RadioConstants.TAG,
                                    "on RadioServiceHandler onAfStatus Change");
                            mLogUtility.info(RadioServiceLogIds
                                    .SET_AF_STATUS);
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).onAFStatusChanged((int) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_RADIO_KEYSENSE_POPUP_STATUS:
                            TraceLog.log(Log.INFO, RadioConstants.TAG,
                                    "Key sense popup state");
                            radioServiceManager.getCallbackList().getBroadcastItem(
                                    index).notifyKeySensePopupStatus((int) msg.obj);
                            break;

                        default:

                            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                    "HandleMessage: message not recognised");

                            break;
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                }
            }
            radioServiceManager.finishBroadcast();
        }
        TraceLog.exitLog();
    }
}
