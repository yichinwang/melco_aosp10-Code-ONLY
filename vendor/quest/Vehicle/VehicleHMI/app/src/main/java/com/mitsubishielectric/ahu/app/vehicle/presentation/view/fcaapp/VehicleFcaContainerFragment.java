/**
 * @file       VehicleFcaContainerFragment.java
 * @brief      VehicleFcaContainerFragment displays the information related to BEV and PHEV page.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.fcaapp;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.FcaAppInfo;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.fcaapp.VehicleFcaContainerPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief VehicleFcaContainerFragment displays the information related to BEV and PHEV page.
 */
public class VehicleFcaContainerFragment extends Fragment implements IBasePager,
        IVehicleFcaContainerView, View.OnClickListener {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the value of Fca App Information
     */
    private FcaAppInfo mFcaAppInfo = null;

    /**
     * Button for EV Pages
     */
    private ImageView mLaunchButton;

    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;
    /**
     * Member variable to hold the instance of VehicleFcaContainerFragment
     */
    private VehicleFcaContainerPresenter mVehicleFcaContainerPresenter;

    /**
     * @brief Default constructor
     */
    public VehicleFcaContainerFragment() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief The onAttach method is called when the Fragment instance is associated with an Activity.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mVehicleFcaContainerPresenter
                = new VehicleFcaContainerPresenter(this);
    }

    /**
     * @brief Method invokes when fragment is created
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_electric_hybrid_vehicle, container, false);
        mLaunchButton = mInflatedView.findViewById(R.id.image_electric_hybrid);
        mLaunchButton.setOnClickListener(this);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_FCA_ON_CREATE_VIEW);
        loadLayout();
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Method invokes when Page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (mVehicleFcaContainerPresenter != null) {
            Log.d("HMI_APP", "onPageSelected");
            loadLayout();
        } else {
            Log.d("HMI_APP", "mVehicleFcaContainerPresenter is null onPageSelected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when fragment moves to onResume state of life cycle
     */
    @Override
    public void onResume() {
        super.onResume();
        if (mVehicleFcaContainerPresenter != null) {
            Log.d("HMI_APP", "onResume");
            loadLayout();
        } else {
            Log.d("HMI_APP", "mVehicleFcaContainerPresenter is null onResume");
        }
    }


    /**
     * @brief This method is notified when configuration is changed
     * @param newConfig : New Configuration.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        mInflatedView.invalidate();
        loadLayout();
    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load second party app
     * @param fcaAppInfo : Fca app info
     */
    @Override
    public void loadSecondPartyApp(FcaAppInfo fcaAppInfo) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_FCA_INFO_RECEIVED);
        mFcaAppInfo = fcaAppInfo;
        mVehicleFcaContainerPresenter.setSecondPartyAppPackageName(mFcaAppInfo.getPackageName());
        if (mScreenSize != null) {
            loadLayout();
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_FCA_FRAGMENT_NOT_LOADED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for onClick action for back button.
     * @param view : View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_FCA_BUTTON_CLICK);
        if (mFcaAppInfo != null && view.getId() == R.id.image_electric_hybrid) {
            Log.d("HMI_APP", "onClick");
            mVehicleFcaContainerPresenter.openSecondPartyAppRequest();
        } else {
            Log.d("HMI_APP", "onClick invalid");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_FCA_INVALID_CLICK);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load layout based on package name
     */
    private void loadLayout() {
        TraceLog.entryLog();
        if (mFcaAppInfo != null) {
            boolean status = mVehicleFcaContainerPresenter.getButtonStatus();
            int screenSize = mScreenSize.getData();
            Log.d("HMI_APP", "loadLayout status : " + status);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_FCA_APP_SCREEN_SIZE, screenSize);
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                if (mFcaAppInfo.getPackageName().equals(VehicleHmiConstants.BEV_APP_PACKAGE_NAME)) {
                    int resId = status ? hmi.common.resources.R.drawable.graphics_electric_vehicle_active
                            : hmi.common.resources.R.drawable.graphics_electric_vehicle_disabled;
                    mLaunchButton.setImageDrawable(getContext().getResources()
                            .getDrawable(resId, null));
                } else {
                    int resId = status ? hmi.common.resources.R.drawable.graphics_electric_hybrid_active
                            : hmi.common.resources.R.drawable.graphics_electric_hybrid_disabled;
                    mLaunchButton.setImageDrawable(getContext().getResources()
                            .getDrawable(resId, null));
                }
            } else {
                int resId = status ? hmi.common.resources.R.drawable.graphics_electric_hybrid_active
                        : hmi.common.resources.R.drawable.graphics_electric_hybrid_disabled;
                mLaunchButton.setImageDrawable(getContext().getResources()
                        .getDrawable(resId, null));

            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_FCA_APP_INFO_FRAGMENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Launch button text.
     */
    private String getButtonText() {
        TraceLog.entryLog();
        String text;
        switch (mFcaAppInfo.getPackageName()) {
            case VehicleHmiConstants.BEV_APP_PACKAGE_NAME:
                text = UiResourceConstant.BUTTON_LAUNCH_EV;
                break;
            case VehicleHmiConstants.PHEV_APP_PACKAGE_NAME:
                text = UiResourceConstant.BUTTON_LAUNCH_PHEV;
                break;
            case VehicleHmiConstants.OFF_ROAD_PACKAGE_NAME:
                text = UiResourceConstant.BUTTON_LAUNCH_OFF_ROAD;
                break;
            case VehicleHmiConstants.PERFORMANCE_PACKAGE_NAME:
                text = UiResourceConstant.BUTTON_LAUNCH_PERFORMANCE;
                break;
            default:
                text = VehicleHmiConstants.BLANK_STRING_VALUE;
                break;
        }
        TraceLog.exitLog();
        return text;
    }


    /**
     * @brief Method to get Background resource.
     */
    private int getBackground() {
        TraceLog.entryLog();
        int resource;
        switch (mFcaAppInfo.getPackageName()) {
            case VehicleHmiConstants.BEV_APP_PACKAGE_NAME:
                resource = hmi.common.resources.R.drawable.graphics_ev_launch;
                break;
            case VehicleHmiConstants.PHEV_APP_PACKAGE_NAME:
                resource = hmi.common.resources.R.drawable.graphics_phev_launch;
                break;
            case VehicleHmiConstants.OFF_ROAD_PACKAGE_NAME:
                resource = hmi.common.resources.R.drawable.graphics_offroad_launch;
                break;
            default:
                resource = VehicleHmiConstants.INVALID_INT_VALUE;
                break;
        }
        TraceLog.exitLog();
        return resource;
    }

    /**
     * @brief Invokes the onDestroyView method
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        mVehicleFcaContainerPresenter = null;
        TraceLog.exitLog();
        super.onDestroyView();
    }

}
