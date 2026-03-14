/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.cpucomsampleappmanager;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.cpucomsampleappservice.ICpuComSampleAppService;
import com.mitsubishielectric.ahu.appservice.cpucomsampleappservice.ICpuComSampleAppServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class CpuComSampleAppManager {

    private static final String TAG = "CpuComSampleAppManager";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    private static CpuComSampleAppManager sInstance;
    private static ICpuComSampleAppService sService;
    private ICpuComSampleAppCallback mCallback;

    /**
     * This function returns an instance of CpuComSampleAppManager class.
     *
     * @return Instance of CpuComSampleAppManager class.
     */
    public static synchronized CpuComSampleAppManager getInstance() {
        if (sInstance == null) {
            sInstance = new CpuComSampleAppManager();
        }

        return sInstance;
    }

    /**
     * This function sets IBinder of CpuComSampleAppManager as interface.
     *
     * @param iBinder IBinder of CpuComSampleAppManager.
     */
    public static void setBinder(IBinder iBinder) {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "setBinder()");

        if (iBinder == null) {
            throw new NullPointerException("binder is null.");
        }

        sService = ICpuComSampleAppService.Stub.asInterface(iBinder);
    }

    /**
     * This function sends a CpuCommand to obtain Echo command data.
     *
     * @throws NullPointerException throw NullPointerException, if CpuComSampleAppService is null.
     * @throws RemoteException      throw RemoteException, if fail to call getEchoCommand().
     */
    public void getEchoCommand(int buttonNumber) throws RemoteException {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "getEchoCommand()");

        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }

        sService.getEchoCommand(buttonNumber);
    }

    /**
     * This function sets callback function to CpuComSampleAppService.
     *
     * @param callback callback
     * @throws NullPointerException throw NullPointerException, if CpuComSampleAppService is null.
     * @throws RemoteException      throw RemoteException, if fail to call subscribeCallback().
     */
    public void subscribeCallbackFunc(ICpuComSampleAppCallback callback) throws RemoteException {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "subscribeCallbackFunc()");

        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }

        mCallback = callback;

        sService.subscribeCallback(mListener);
    }

    private final ICpuComSampleAppServiceListener mListener =
            new ICpuComSampleAppServiceListener.Stub() {
                @Override
                public void notifyEchoCommandData(byte[] data) throws RemoteException {
                    if (mCallback != null) {
                        String printString = "";

                        for (byte b : data) {
                            printString += Integer.toString(b);
                        }

                        mCallback.onObtained(printString);
                    }
                }
            };
}
