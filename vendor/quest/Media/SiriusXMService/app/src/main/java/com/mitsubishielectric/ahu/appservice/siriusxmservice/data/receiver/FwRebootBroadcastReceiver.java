/**
 * @file       FwRebootBroadcastReceiver.java
 * @brief      BroadcastReceiver to listen framework service reboot.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhinand P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class FwRebootBroadcastReceiver extends BroadcastReceiver {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor of the class.
     */
    public FwRebootBroadcastReceiver() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to receive broadcast receiver.
     * @param context Context in which the receiver is running.
     * @param intent The intent being received.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        String intentLog = "onReceive() : " + intent.toString();
        mLogUtility.info(SiriusServiceLogIds.FW_REBOOT_BROADCAST_ON_RECEIVE, intentLog);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, intentLog);
        if (intent.hasExtra(Const.ESM_SERVICE)) {
            mLogUtility.info(SiriusServiceLogIds.FW_REBOOT_BROADCAST_ON_RECEIVE_ESM_SERVICE);
            onReceiveEsmService(intent, context);
        }
        if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
            mLogUtility.info(SiriusServiceLogIds.FW_REBOOT_BROADCAST_ON_RECEIVE_VEHICLE_CONFIG_READER_SERVICE);
            onReceiveVehicleConfigManager(intent);
        }
        if (intent.hasExtra(Const.AUDIO_MODE_SERVICE)) {
            mLogUtility.info(SiriusServiceLogIds.FW_REBOOT_BROADCAST_ON_RECEIVE_AUDIO_MODE_MANAGER);
            onReceiveAudioModeManager(intent);
        }
        if (intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)) {
            mLogUtility.info(SiriusServiceLogIds.FW_REBOOT_BROADCAST_ON_RECEIVE_EXTERNAL_INPUT_KEY_SERVICE);
            onReceiveExternalInputKeyService(intent);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the event receive from ESM Service
     * @param intent : Intent being received
     * @param context : object of Context
     */
    private void onReceiveEsmService(Intent intent, Context context) {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onReceive() : ESM_SERVICE");
        Bundle bundle = intent.getExtras();
        if ((bundle != null) && (bundle.getBinder(Const.ESM_SERVICE) != null)) {
            IBinder esmBinder = bundle.getBinder(Const.ESM_SERVICE);
            SiriusxmExtendedServiceManager.getInstance().init(context, esmBinder);
        }
    }

    /**
     * @brief Method to get AudioManagerInstance
     * @param intent : Intent being received.
     */
    private void onReceiveAudioModeManager(Intent intent) {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onReceive() : AUDIO_MODE_SERVICE");
        Bundle bundle = intent.getExtras();
        if ((bundle != null) && (bundle.getBinder(Const.AUDIO_MODE_SERVICE) != null)) {
            IBinder audioManagerBinder = bundle.getBinder(Const.AUDIO_MODE_SERVICE);
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().bindExtService(audioManagerBinder);
        }
    }

    /**
     * @brief Method to bind external input key service.
     * @param intent : Intent being received
     */
    private void onReceiveExternalInputKeyService(Intent intent) {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onReceive() : EXTERNAL_INPUT_KEY_SERVICE");
        Bundle bundle = intent.getExtras();
        if ((bundle != null) && (bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE) != null)) {
            IBinder externalInputBinder = bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE);
            ExternalInputKeyServiceManager.getInstance().setExternalInputKeyServiceBinder(externalInputBinder);
        }
    }

    /**
     * @brief The method to connect to Vehicle Config Manager
     * @param intent : Intent being received.
     */
    private void onReceiveVehicleConfigManager(Intent intent) {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onReceive() : VEHICLE_CONFIG_READER_SERVICE");
        Bundle bundle = intent.getExtras();
        if ((bundle != null) && (bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE) != null)) {
            IBinder readerbinder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
            SiriusxmExtendedServiceManager.getInstance().connectToVehicleConfigManager(readerbinder);
        }
    }
}
