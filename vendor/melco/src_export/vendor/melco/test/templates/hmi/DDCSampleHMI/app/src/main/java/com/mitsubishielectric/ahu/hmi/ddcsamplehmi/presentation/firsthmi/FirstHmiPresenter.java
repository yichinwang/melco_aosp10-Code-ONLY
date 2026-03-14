/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.firsthmi;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class FirstHmiPresenter implements FirstHmiContract.Presenter {

    private static final String TAG = "DdcSampleHMI:FirstHmiPresenter";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;
    private final FirstHmiContract.View mTasksView;
    private IJudgmentListener mType1Listener;
    private IJudgmentListener mType2Listener;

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
     * This function will be called when the Type1 Button is clicked by the user
     */
    @Override
    public void buttonType1Task() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "btnType1Task()");
        mType1Listener = new IJudgmentListener.Stub() {
            @Override
            public void onStateChanged(EJudgmentType eJudgmentType, ERestrictionState eRestrictionState) throws RemoteException {
                boolean isEnabled = true;
                if (eJudgmentType == EJudgmentType.Type1) {
                    if (eRestrictionState == ERestrictionState.RESTRICTED)
                        isEnabled = false;
                    else
                        isEnabled = true;
                }

                if (mTasksView.isActive()) {
                    mTasksView.setEnabledButtonType1(isEnabled);
                }
            }
        };

        try {
            DdControlServiceManager.getInstance().subscribe(EJudgmentType.Type1, mType1Listener);
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in btnType1Task()");
        }
    }

    /**
     * This function will be called when the Type2 Button is clicked by the user
     */
    @Override
    public void buttonType2Task() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "btnType2Task()");
        mType2Listener = new IJudgmentListener.Stub() {
            @Override
            public void onStateChanged(EJudgmentType eJudgmentType, ERestrictionState eRestrictionState) throws RemoteException {
                boolean isEnabled = true;
                if (eJudgmentType == EJudgmentType.Type2) {
                    if (eRestrictionState == ERestrictionState.RESTRICTED)
                        isEnabled = false;
                    else
                        isEnabled = true;
                }

                if (mTasksView.isActive()) {
                    mTasksView.setEnabledButtonType2(isEnabled);
                }
            }
        };
        try {
            DdControlServiceManager.getInstance().subscribe(EJudgmentType.Type2, mType2Listener);
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in btnType2Task()");
        }
    }

    /**
     * This function will be called to unsubscribe the callback registered
     */
    @Override
    public void unsubscribeTask() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "unsubscribeTask()");
        try {
            if (mType1Listener != null)
                DdControlServiceManager.getInstance().unsubscribe(EJudgmentType.Type1, mType1Listener);
            if (mType2Listener != null)
                DdControlServiceManager.getInstance().unsubscribe(EJudgmentType.Type2, mType2Listener);
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in unsubscribeTask()");
        }
    }

}
