/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.cpucomsampleappservice;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

import static com.mitsubishielectric.ahu.appservice.cpucomsampleappservice.CpuComSampleAppServiceLog.SAMPLE_FUNCTION_ID;

public class CpuComSampleAppService extends Service {

    private static final String TAG = "CpuComSampleAppService";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    // For Echo command
    private static final int ECHO_CMD = 0xFD;
    private static final int ECHO_REQUEST_SUBCMD = 0x00;
    private static final int ECHO_REPLY_SUBCMD = 0x80;
    private static final int ECHO_DATA_TEST_SIZE = 5;

    private CpuComSampleServiceConnecter mServiceConnecter;
    private ServiceLog mServiceLog;
    private ICpuComSampleAppServiceListener mListener;

    /**
     * Lifecycle onCreate.
     */
    @Override
    public void onCreate() {
        super.onCreate();

        // Required if using Logdog.
        MLog.initialize(SAMPLE_FUNCTION_ID, CpuComSampleAppServiceLog.logMessageFormats);
        String className = CpuComSampleAppService.class.getCanonicalName();
        mServiceLog = new ServiceLog(SAMPLE_FUNCTION_ID, className);
        mServiceLog.logOnCreate();

        mServiceConnecter = new CpuComSampleServiceConnecter(this, className, SAMPLE_FUNCTION_ID);

        // register ICpuComServiceErrorListener
        mServiceConnecter.setICpuComServiceErrorListener(mCpuComServiceErrorListener);

        // Should implement for using Extended FW.
        // register BroadcastReceiver of Extended Service Manager.
        mServiceConnecter.registerEsmBroadcastReceiver();
    }

    /**
     * Lifecycle onDestroy.
     */
    @Override
    public void onDestroy() {
        mServiceLog.logOnDestroy();

        // Should implement for using Extended FW.
        // unsubscribe to Vehicle Power Service.
        // unregister BroadcastReceiver of Extended Service Manager.
        mServiceConnecter.disconnect();

        super.onDestroy();
    }

    /**
     * onStartCommand.
     * called from VehiclePowerService at coldboot or from ActiveManager at selfreboot.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mServiceLog.logOnStartCommand();
        super.onStartCommand(intent, flags, startId);

        // Should implement for using Extended FW.
        // connect to Extended FW Manager.
        // and should return START_STICKY.
        mServiceConnecter.connectToEsm(intent);

        return START_STICKY;
    }

    /**
     * onBind().
     * Implementation that considers the operation when called before onStartCommand.
     *
     * @param intent The Intent that was used to bind to this service.
     */
    @Override
    public IBinder onBind(Intent intent) {
        mServiceLog.logOnBind();

        mServiceConnecter.connectToEsm(null);
        return mBinder;
    }

    /**
     * Define your application's IBinder.
     */
    private final ICpuComSampleAppService.Stub mBinder = new ICpuComSampleAppService.Stub() {
        @Override
        public void getEchoCommand(int buttonNumber) throws RemoteException {

            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "getEchoCommand()");

            //Set Listener
            CpuCommand subscribeCommand = new CpuCommand();
            subscribeCommand.cmd = ECHO_CMD;
            subscribeCommand.subCmd = ECHO_REPLY_SUBCMD;
            subscribeCommand.data = new byte[ECHO_DATA_TEST_SIZE];

            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "subscribeCB()");
            CpuComManager.getInstance().subscribeCB(subscribeCommand, mCpuComServiceListener);

            //Send Echo Command
            CpuCommand sendCommand = new CpuCommand();
            sendCommand.cmd = ECHO_CMD;
            sendCommand.subCmd = ECHO_REQUEST_SUBCMD;
            sendCommand.data = new byte[ECHO_DATA_TEST_SIZE];

            switch (buttonNumber) {
                case 1:
                    sendCommand.data[0] = 11;
                    sendCommand.data[1] = 22;
                    sendCommand.data[2] = 33;
                    sendCommand.data[3] = 44;
                    sendCommand.data[4] = 55;
                    break;
                default:
                    sendCommand.data[0] = 12;
                    sendCommand.data[1] = 34;
                    sendCommand.data[2] = 56;
                    sendCommand.data[3] = 78;
                    sendCommand.data[4] = 90;
                    break;
            }

            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "sendCmd()");
            CpuComManager.getInstance().sendCmd(sendCommand);
        }

        @Override
        public void subscribeCallback(ICpuComSampleAppServiceListener listener) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "subscribeCallback()");

            mListener = listener;
        }
    };

    private final ICpuComServiceErrorListener mCpuComServiceErrorListener =
            new ICpuComServiceErrorListener.Stub() {
                @Override
                public void onError(int i, CpuCommand cpuCommand) {
                    LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onError():" + i
                            + " cmd:" + cpuCommand.cmd
                            + " subCmd:" + cpuCommand.subCmd);
                }
            };

    private final ICpuComServiceListener mCpuComServiceListener =
            new ICpuComServiceListener.Stub() {
                @Override
                public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
                    for (int index = 0; index < ECHO_DATA_TEST_SIZE; index++) {
                        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "data[" + index + "]:" + (0xFF & cpuCommand.data[index]));
                    }

                    if (mListener != null) {
                        mListener.notifyEchoCommandData(cpuCommand.data);
                    }
                }
            };
}
