/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.secondhmi;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class SecondHmiPresenter implements SecondHmiContract.Presenter {

    private static final String TAG = "DdcSampleHMI:SecondHmiPresenter";
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;
    private final SecondHmiContract.View mTasksView;
    private IJudgmentListener mType3Listener;
    private IJudgmentListener mType4Listener;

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
     * This function will be called when the Type3 Button is clicked by the user
     */
    @Override
    public void buttonType3Task() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "btnType3Task()");
        mType3Listener = new IJudgmentListener.Stub() {
            @Override
            public void onStateChanged(EJudgmentType eJudgmentType, ERestrictionState eRestrictionState) throws RemoteException {
                boolean isEnabled = true;
                if (eJudgmentType == EJudgmentType.Type3) {
                    if (eRestrictionState == ERestrictionState.RESTRICTED)
                        isEnabled = false;
                    else
                        isEnabled = true;
                }

                if (mTasksView.isActive()) {
                    mTasksView.setEnabledButtonType3(isEnabled);
                }
            }
        };
        try {
            DdControlServiceManager.getInstance().subscribe(EJudgmentType.Type3, mType3Listener);
        } catch (RemoteException e) {
           LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in btnType3Task()");
        }
    }

    /**
     * This function will be called when the Type4 Button is clicked by the user
     */
    @Override
    public void buttonType4Task() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "btnType4Task()");
        mType4Listener = new IJudgmentListener.Stub() {
            @Override
            public void onStateChanged(EJudgmentType eJudgmentType, ERestrictionState eRestrictionState) throws RemoteException {
                boolean isEnabled = true;
                if (eJudgmentType == EJudgmentType.Type4) {
                    if (eRestrictionState == ERestrictionState.RESTRICTED)
                        isEnabled = false;
                    else
                        isEnabled = true;
                }

                if (mTasksView.isActive()) {
                    mTasksView.setEnabledButtonType4(isEnabled);
                }
            }
        };
        try {
            DdControlServiceManager.getInstance().subscribe(EJudgmentType.Type4, mType4Listener);
        } catch (RemoteException e) {
           LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in btnType4Task()");
        }
    }

    /**
     * This function will be called to unsubscribe the callback registered
     */
    @Override
    public void unsubscribeTask() {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "unsubscribeTask()");
        try {
            if (mType3Listener != null)
                DdControlServiceManager.getInstance().unsubscribe(EJudgmentType.Type3, mType3Listener);
            if (mType4Listener != null)
                DdControlServiceManager.getInstance().unsubscribe(EJudgmentType.Type4, mType4Listener);
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in unsubscribeTask()");
        }
    }


}
