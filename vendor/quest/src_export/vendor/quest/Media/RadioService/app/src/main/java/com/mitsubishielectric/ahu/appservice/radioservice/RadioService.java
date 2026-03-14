/**
 * @file      RadioService.java
 * @brief     Radio Service Base class, Media HMI bind to this class for communicating with
 *            the Radio Tuner
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice;

import android.app.Service;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.receiver.FwRebootBroadcastReceiver;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioServiceInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.IpcRadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioExtendedServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Base class for Radio service. Media HMI binds to this class and communicating using
 *        AIDL interface.This class bind to the Radio Tuner for communicating with
 *        the Tuner in the framework.
 */
public class RadioService extends Service {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Class providing the log writing methods which write callback function logs for Service class.
     */
    private ServiceLog mServiceLog = new ServiceLog(LogUtility.RADIO_SRV_FUNCTION_ID,
            "RadioService");

    /**
     * Instance of FwRebootBroadcastReceiver
     */
    private FwRebootBroadcastReceiver mReceiver;

    /**
     * @brief This is the default constructor for RadioService.
     */
    public RadioService() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief This method is called by the system when the service is first created.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        mLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_ONCREATE);
        mServiceLog.logOnCreate();
        //Register intent to listen broadcast of framework service reboot and esm reboot
        IntentFilter intent = new IntentFilter();
        intent.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        intent.addAction(Const.ESM_REBOOT_ACTION_INTENT);
        mReceiver = new FwRebootBroadcastReceiver();
        registerReceiver(mReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);
    }

    /**
     * @brief  This method is called when service starts.
     * @param  intent : Intent passed to startService.
     * @param  flags : Additional data about this start request.
     * @param  startId : A unique integer representing this specific request to start.
     * @return int: The return value indicates what semantics the system should use for
     *         the service's current started state. It may be one of the constants associated
     *         with the START_CONTINUATION_MASK bits.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        TraceLog.entryLog();
        mServiceLog.logOnStartCommand();
        mLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_ONSTART_COMMAND, new Integer[]{startId, flags});
        if (RadioCommonInfo.getInstance().getInitRadioStartupSeqStatus()) {
            initRadioStartupSeq(intent);
        }
        TraceLog.exitLog();

        return Service.START_STICKY;
    }

    /**
     * @brief This method is called during startup initialization
     * @param intent : Intent passed to startService.
     */
    private void initRadioStartupSeq(Intent intent) {
        TraceLog.entryLog();
        RadioCommonInfo.getInstance().setInitRadioStartupSeqStatus(false);
        mLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_STARTUP_SEQUENCE);

        // Creating the instance of ExternalInputKeyServiceManager.
        ExternalInputKeyServiceManager.getInstance().setContext(getApplicationContext());

        // Creating the IPC service connection.
        IpcRadioServiceManager.getInstance().registerIpcService(getApplicationContext());

        // Creating the extended service connection.
        RadioExtendedServiceManager.getInstance().init(getApplicationContext(), intent);
        RadioCommonInfo.getInstance().setContext(getApplicationContext());
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called when the Media HMI bind with the radio service.
     * @param  intent : Intent passed while calling bind service.
     * @return IBinder : Return the binder object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_ON_BIND);
        if (RadioCommonInfo.getInstance().getInitRadioStartupSeqStatus()) {
            initRadioStartupSeq(intent);
        }
        TraceLog.exitLog();
        return new RadioServiceInterface();
    }

    /**
     * @brief  This method is called when the Radio service destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_DESTROY);
        mServiceLog.logOnDestroy();
        unregisterReceiver(mReceiver);
    }
}
