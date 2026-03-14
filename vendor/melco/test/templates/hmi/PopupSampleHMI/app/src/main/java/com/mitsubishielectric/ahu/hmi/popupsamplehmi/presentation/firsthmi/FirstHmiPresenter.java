/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.popupsamplehmi.presentation.firsthmi;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.lib.popupsampleappmanager.PopupSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class FirstHmiPresenter implements FirstHmiContract.Presenter {

    private static final String TAG = "PopupSampleHMI:FirstHmiPresenter";

    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    /**
     * Constructor.
     * @param tasksView         instance of View
     */
    public FirstHmiPresenter(FirstHmiContract.View tasksView) {
        tasksView.setPresenter(this);
    }

    @Override
    public void button1Task(String text) {
       LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "button1Task():" + text);

        try {
            PopupSampleAppManager.getInstance().popup(text, 3, 5);
        } catch (RemoteException e) {
           LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in button1Task()");
        }
    }
}
