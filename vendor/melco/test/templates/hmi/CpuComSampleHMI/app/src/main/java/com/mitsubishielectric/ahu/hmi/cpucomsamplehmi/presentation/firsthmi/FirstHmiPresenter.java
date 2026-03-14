/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.cpucomsamplehmi.presentation.firsthmi;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.cpucomsampleappmanager.CpuComSampleAppManager;
import com.mitsubishielectric.ahu.appservice.lib.cpucomsampleappmanager.ICpuComSampleAppCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class FirstHmiPresenter implements FirstHmiContract.Presenter {

    private static final String TAG = "CpuComSampleHMI:FirstHmiPresenter";

    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    private final FirstHmiContract.View mTasksView;

    /**
     * Constructor.
     *
     * @param tasksView instance of View
     */
    public FirstHmiPresenter(FirstHmiContract.View tasksView) {
        mTasksView = tasksView;
        mTasksView.setPresenter(this);
    }

    @Override
    public void button1Task() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "button1Task()");

        try {
            CpuComSampleAppManager.getInstance().subscribeCallbackFunc(mCallback);
            CpuComSampleAppManager.getInstance().getEchoCommand(1);
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in button1Task()");
        }
    }

    @Override
    public void button2Task() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "button2Task()");

        try {
            CpuComSampleAppManager.getInstance().subscribeCallbackFunc(mCallback);
            CpuComSampleAppManager.getInstance().getEchoCommand(2);
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in button2Task()");
        }
    }

    private final ICpuComSampleAppCallback mCallback = new ICpuComSampleAppCallback() {
        @Override
        public void onObtained(String echoCommandData) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onObtained():" + echoCommandData);

            if (mTasksView.isActive()) {
                mTasksView.showTextView1(echoCommandData);
            }
        }
    };
}
