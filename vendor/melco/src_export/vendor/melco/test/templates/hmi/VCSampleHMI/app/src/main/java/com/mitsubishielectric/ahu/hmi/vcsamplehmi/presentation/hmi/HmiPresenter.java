/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.vcsamplehmi.presentation.hmi;

import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.vcsampleappmanager.VCSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

import java.nio.charset.StandardCharsets;

public class HmiPresenter implements HmiContract.Presenter {

    private static final String TAG = "VCSampleHMI:HmiPresenter";
    private final HmiContract.View mTasksView;
    private static final String CONFIG_VALUE = "Config_value";
    private static final int ERROR_OK = 0;
    private static final int ERROR_RET = -1;
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;

    /**
     * Constructor.
     *
     * @param tasksView instance of View
     */
    public HmiPresenter(HmiContract.View tasksView) {
        mTasksView = tasksView;
        mTasksView.setPresenter(this);
    }

    /**
     * Presenter implementation for readConfig.
     * This will call SampleAppService getVehicleConfig method and update UI based on result.
     *
     * @param configName  name of config.
     * @param type        type of config.
     * @param configValue value of config, return from service.
     */
    @Override
    public void readConfig(String configName, int type, Bundle configValue) {
        LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "readConfig" + configName);
        try {
            int retValue = VCSampleAppManager.getInstance().getVehicleConfig(configName, type, configValue);
            Object value = configValue.get(CONFIG_VALUE);
            if (value == null) {
                if (mTasksView.isActive()) {
                    mTasksView.setConfigResultTextView(ERROR_RET);
                }
                return;
            }
            String result = null;
            if (value instanceof byte[]) {
                result = new String((byte[]) value, StandardCharsets.UTF_8);
            } else {
                result = value.toString();
            }
            if (retValue == ERROR_OK) {
                if (mTasksView.isActive()) {
                    mTasksView.setConfigValueEditText(result);
                    mTasksView.setConfigResultTextView(ERROR_OK);
                }
            } else {
                if (mTasksView.isActive()) {
                    mTasksView.setConfigResultTextView(ERROR_RET);
                }
            }
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in readConfig()");
        }
    }

}
