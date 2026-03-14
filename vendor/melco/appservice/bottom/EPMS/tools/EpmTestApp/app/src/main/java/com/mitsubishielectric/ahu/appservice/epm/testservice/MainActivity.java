/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.testservice;

import static com.mitsubishielectric.ahu.appservice.epm.testservice.log.TestServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.testservice.log.TestServiceLog.LogID.EPMTESTAPP_LOGS;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.epm.testservice.log.TestServiceLog;
import com.mitsubishielectric.ahu.appservice.lib.epm.IEndPointManagerService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class MainActivity extends Activity {

    private static final String EPMS_PACKAGE = "com.mitsubishielectric.ahu.appservice.epm.service";
    private static final String EPMS_SERVICE = EPMS_PACKAGE + ".EndPointManagerService";
    private static final String PACKAGE = "com.mitsubishielectric.ahu.appservice.epm.testservice.";
    public static final String INTENT_START_UPDATE_ACTION = PACKAGE + "START_UPDATE";
    public static final String INTENT_GET_FW_VERSION_ACTION = PACKAGE + "GET_FW_VERSION";
    public static final String INTENT_GET_STATUS_ACTION = PACKAGE + "GET_STATUS";

    private EpmsReceiver mEpmsReceiver = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // setContentView(R.layout.activity_main);

        TestServiceLog.initialize();
        MLog.i(EPMS_FUNCTION_ID, EPMTESTAPP_LOGS, "onCreate");

        IntentFilter filter = new IntentFilter();
        filter.addAction(INTENT_START_UPDATE_ACTION);
        filter.addAction(INTENT_GET_FW_VERSION_ACTION);
        filter.addAction(INTENT_GET_STATUS_ACTION);
        mEpmsReceiver = new EpmsReceiver();
        registerReceiver(mEpmsReceiver, filter);

        if (!connectToEpms()) {
            MLog.i(
                    EPMS_FUNCTION_ID,
                    EPMTESTAPP_LOGS,
                    "onCreate:" + " Error while binding EPMS Service");
            return;
        }
    }

    private boolean connectToEpms() {
        MLog.i(EPMS_FUNCTION_ID, EPMTESTAPP_LOGS, "connectToEpms");

        final ServiceConnection mEpmsServiceConnection =
                new ServiceConnection() {
                    @Override
                    public void onServiceConnected(ComponentName name, IBinder service) {
                        MLog.i(
                                EPMS_FUNCTION_ID,
                                EPMTESTAPP_LOGS,
                                "EpmsServiceConnection:"
                                        + " onServiceConnected: "
                                        + name.getClassName());
                        if (service == null) {
                            MLog.w(
                                    EPMS_FUNCTION_ID,
                                    EPMTESTAPP_LOGS,
                                    "EpmsServiceConnection:"
                                            + " onServiceConnected: service is NULL");
                            return;
                        }

                        IEndPointManagerService mEpmsService =
                                IEndPointManagerService.Stub.asInterface(service);
                        if (mEpmsService == null) {
                            MLog.w(
                                    EPMS_FUNCTION_ID,
                                    EPMTESTAPP_LOGS,
                                    "EpmsServiceConnection:"
                                            + " onServiceConnected: Failed to init mEpmsService");
                        } else {
                            MLog.i(
                                    EPMS_FUNCTION_ID,
                                    EPMTESTAPP_LOGS,
                                    "EpmsServiceConnection:"
                                            + " onServiceConnected: Successfully inited mEpmsService");
                            mEpmsReceiver.setEpmService(mEpmsService);
                        }
                    }

                    @Override
                    public void onServiceDisconnected(ComponentName name) {
                        MLog.i(
                                EPMS_FUNCTION_ID,
                                EPMTESTAPP_LOGS,
                                "onServiceDisconnected: " + name.getClassName());
                    }
                };

        Intent epmsIntent = new Intent();
        epmsIntent.setClassName(EPMS_PACKAGE, EPMS_SERVICE);
        return bindService(epmsIntent, mEpmsServiceConnection, BIND_AUTO_CREATE);
    }
}
