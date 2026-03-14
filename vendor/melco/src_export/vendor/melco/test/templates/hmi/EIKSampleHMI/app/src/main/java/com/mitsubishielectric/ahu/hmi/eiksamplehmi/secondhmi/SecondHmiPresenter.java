/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.eiksamplehmi.secondhmi;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.eiksampleappservice.IeikTuneScrollListener;
import com.mitsubishielectric.ahu.appservice.lib.eiksampleappmanager.EIKSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class SecondHmiPresenter implements SecondHmiContract.Presenter {

    private static final String TAG = "EikSampleHMI:SecondHmiPresenter";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;
    private final SecondHmiContract.View mTasksView;

    /**
     * Constructor.
     *
     * @param tasksView instance of View
     */
    public SecondHmiPresenter(SecondHmiContract.View tasksView) {
        mTasksView = tasksView;
        tasksView.setPresenter(this);
    }

    /**
     * This function will be called to register the TUNE_SCROLL event
     */
    @Override
    public void registerTuneScrollTask() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "registerTuneScrollTask()");
        try {
            EIKSampleAppManager.getInstance().subscribeTuneScrollEvents(new IeikTuneScrollListener.Stub() {
                @Override
                public void onTuneScrollPress(int value) throws RemoteException {
                    if (mTasksView.isActive()) {
                        mTasksView.setTuneScrollValue(value);
                    }
                }

            });
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in registerTuneScrollTask()");
        }
    }

}
