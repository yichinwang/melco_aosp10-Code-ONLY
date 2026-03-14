/**
 * @file       UserTrustedCredentialsFragment.java
 * @brief      UserTrustedCredentialsFragment to show view of User credentials.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief UserTrustedCredentialsFragment to show view of User credentials.
 */
public class UserTrustedCredentialsFragment extends Fragment implements IBasePager, IRootUpdater {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);


    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return UserTrustedCredentialsFragment view.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        exitLog();
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_vehicle_controls, container, false);
    }

    /**
     * @brief Method invokes when Page is selected.
     */
    @Override
    public void onPageSelected() {
        entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_PAGE_SELECTED, "Page Selected");
        exitLog();
    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_PAGE_UNSELECTED, "Page Unselected");
        exitLog();
    }

    /**
     * @brief Method to set Root Updater to BaseActivity.
     * @param context : Context instance
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
    }

    /**
     * @brief Method to update root view.
     */
    @Override
    public void onRootViewUpdate() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }
}
