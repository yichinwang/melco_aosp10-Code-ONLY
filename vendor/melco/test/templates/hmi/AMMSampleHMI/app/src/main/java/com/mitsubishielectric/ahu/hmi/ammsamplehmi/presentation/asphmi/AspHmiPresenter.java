/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.asphmi;

import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ammsampleappservice.IAudioResponseListener;
import com.mitsubishielectric.ahu.appservice.lib.ammsampleappmanager.AmmSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class AspHmiPresenter implements AspHmiContract.Presenter {

    private static final String TAG = "SampleHMI:SecondHmiPresenter";
    private static final String RESPONSE_VALUE = "Response_Value";
    private static final int MICGAIN_VALUE = 0;
    private final AspHmiContract.View mTasksView;
    AmmSampleAppManager mAmmSampleAppManager = AmmSampleAppManager.getInstance();
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    /**
     * Constructor.
     *
     * @param tasksView instance of View
     */
    public AspHmiPresenter(AspHmiContract.View tasksView) {
        mTasksView = tasksView;
        tasksView.setPresenter(this);
    }

    /**
     * ASP service call to set source.
     * Based on the source sample rate is updated.
     *
     * @param id source id
     */
    @Override
    public void setSource(int id) {
        try {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "setSource():" + id);
            int ret = mAmmSampleAppManager.setSource(id);
            if (mTasksView.isActive()) {
                mTasksView.setSampleRateTextView(ret);
            }
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in setSource()");
        }
    }

    /**
     * Enable of Disable ASP.
     *
     * @param toggle enable/disable
     */
    @Override
    public void toggleAsp(boolean toggle) {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "toggleAsp():" + toggle);
        try {
            if (toggle) {
                mAmmSampleAppManager.enableAsp();
            } else {
                mAmmSampleAppManager.disableAsp();
            }
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in toggleAsp()");
        }
    }

    /**
     * Set Mic gain value.
     * We test it by set to 0 and get current value to verify if this is still 0.
     */
    @Override
    public void setMicGain() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "toggleAsp():" + MICGAIN_VALUE);
        try {
            int result = mAmmSampleAppManager.setMicGain(MICGAIN_VALUE);
            if (result == MICGAIN_VALUE) {
                if (mTasksView.isActive()) {
                    mTasksView.setResultTextView("Set MIC_GIAN is success");
                }
            } else {
                if (mTasksView.isActive()) {
                    mTasksView.setResultTextView("Set MIC_GIAN is Failed");
                }
            }
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in setMicGain()");
        }
    }

    /**
     * Mute Mic.
     */
    @Override
    public void setMicMute() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "setMicMute()");
        try {
            mAmmSampleAppManager.setMicMute(new IAudioResponseListener.Stub() {
                @Override
                public void onResponse(Bundle bundle) throws RemoteException {
                    String result = bundle.getString(RESPONSE_VALUE);
                    if (result != null) {
                        if (mTasksView.isActive()) {
                            mTasksView.setResultTextView(result);
                        }
                    }
                }
            });
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in setMicMute()");
        }
    }

    /**
     * SetConfig data.
     */
    @Override
    public void setConfigData() {
        try {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "setConfigData()");
            mAmmSampleAppManager.setConfigData();
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in setConfigData()");
        }
    }

    /**
     * Set ASP mode.
     */
    @Override
    public void setMode() {
        try {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "setMode()");
            mAmmSampleAppManager.setMode();
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in setMode()");
        }
    }

    /**
     * Start/stop ASP based on source selected.
     *
     * @param enable true/false.
     */
    @Override
    public void enableAsp(boolean enable) {
        try {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "enableAsp()" + enable);
            if (enable) {
                mAmmSampleAppManager.startAsp(new IAudioResponseListener.Stub() {
                    @Override
                    public void onResponse(Bundle bundle) throws RemoteException {
                        String response = bundle.getString(RESPONSE_VALUE);
                        if (response != null) {
                            if (mTasksView.isActive()) {
                                mTasksView.setResultTextView(response);
                            }
                        }
                    }
                });
            } else {
                mAmmSampleAppManager.stopAsp();
            }
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in enableAsp()");
        }
    }
}
