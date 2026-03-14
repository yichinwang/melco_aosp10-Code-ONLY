/**
 * @file FwRebootBroadcastReceiver.java
 * @brief BroadcastReceiver to listen framework service reboot.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Rahul H
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioCpuComManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioExtendedServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class implements a BroadcastReceiver to listen to framework service reboot.
 */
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
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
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
        mLogUtility.info(RadioServiceLogIds.FW_REBOOT_BROADCAST_ON_RECEIVE);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "onReceive() : " + intent.toString());
        Bundle bundle;
        if (intent.hasExtra(Const.ESM_SERVICE)) {
            mLogUtility.info(RadioServiceLogIds.FW_REBOOT_BROADCAST_ON_RECEIVE_ESM_SERVICE);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "onReceive() : ESM_SERVICE");
            bundle = intent.getExtras();
            if ((bundle != null) && (bundle.getBinder(Const.ESM_SERVICE) != null)) {
                IBinder esmBinder = bundle.getBinder(Const.ESM_SERVICE);
                RadioExtendedServiceManager.getInstance().registerToExtendedServiceManager(esmBinder);
            }
        }
        if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
            mLogUtility.info(RadioServiceLogIds.FW_REBOOT_BROADCAST_ON_RECEIVE_VEHICLE_CONFIG_READER_SERVICE);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "onReceive() : VEHICLE_CONFIG_READER_SERVICE");
            bundle = intent.getExtras();
            if ((bundle != null) && (bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE) != null)) {
                IBinder readerbinder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                RadioExtendedServiceManager.getInstance().connectToVehicleConfigManager(readerbinder);
            }
        }
        if (intent.hasExtra(Const.AUDIO_MODE_SERVICE)) {
            mLogUtility.info(RadioServiceLogIds.FW_REBOOT_BROADCAST_ON_RECEIVE_AUDIO_MODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "onReceive() : AUDIO_MODE_MANAGER");
            bundle = intent.getExtras();
            if ((bundle != null) && (bundle.getBinder(Const.AUDIO_MODE_SERVICE) != null)) {
                IBinder audioManagerBinder = bundle.getBinder(Const.AUDIO_MODE_SERVICE);
                RadioAudioManager.getRadioAudioManagerInstance().bindExtService(audioManagerBinder);
            }
        }
        if (intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)) {
            mLogUtility.info(RadioServiceLogIds.FW_REBOOT_BROADCAST_ON_RECEIVE_EXTERNAL_INPUT_KEY_SERVICE);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "onReceive() : EXTERNAL_INPUT_KEY_SERVICE");
            bundle = intent.getExtras();
            if ((bundle != null) && (bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE) != null)) {
                IBinder externalInputBinder = bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE);
                ExternalInputKeyServiceManager.getInstance().setExternalInputKeyServiceBinder(externalInputBinder);
            }
        }
        if (intent.hasExtra(Const.CPU_COM_SERVICE)) {
            bundle = intent.getExtras();
            if ((bundle != null) && (bundle.getBinder(Const.CPU_COM_SERVICE) != null)) {
                IBinder binder = bundle.getBinder(Const.CPU_COM_SERVICE);
                RadioCpuComManager.getInstance().setBinder(binder);
            }
        }

        if (intent.hasExtra(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)) {
            bundle = intent.getExtras();
            if ((bundle != null) && (bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE) != null)) {
                IBinder binder = bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                DriverDistractionManager.getInstance().setBinder(binder);
            }
        }

    }
}
