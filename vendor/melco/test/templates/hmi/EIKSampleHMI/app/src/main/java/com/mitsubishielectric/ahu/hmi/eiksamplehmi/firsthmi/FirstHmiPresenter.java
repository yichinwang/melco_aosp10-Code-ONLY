/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.eiksamplehmi.firsthmi;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.eiksampleappservice.IeikBrowseEnterListener;
import com.mitsubishielectric.ahu.appservice.lib.eiksampleappmanager.EIKSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class FirstHmiPresenter implements FirstHmiContract.Presenter {

    private static final String TAG = "EikSampleHMI:FirstHmiPresenter";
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


    /**
     * This function will be called to register the BROWSE_ENTER key events
     */
    @Override
    public void registerBrowseEnterTask() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "registerBrowseEnterTask()");
        try {
            EIKSampleAppManager.getInstance().subscribeBrowseEnterEvents(new IeikBrowseEnterListener.Stub() {
                @Override
                public void onBrowseEnterPress(String action) throws RemoteException {
                    if (mTasksView.isActive()) {
                        mTasksView.setBrowseEnterAction(action);
                    }
                }
            });
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in registerBrowseEnterTask()");
        }
    }


}
