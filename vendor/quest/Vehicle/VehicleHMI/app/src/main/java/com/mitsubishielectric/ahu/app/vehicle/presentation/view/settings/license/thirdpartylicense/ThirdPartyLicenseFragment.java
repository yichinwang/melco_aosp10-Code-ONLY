/**
 * @file       ThirdPartyLicenseFragment.java
 * @brief      ThirdPartyLicenseFragment loads view for Third Party License.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.thirdpartylicense;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.ILicenseSettingView;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.common.LicenseAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;
import java.util.List;

/**
 * @brief   Implementation for ThirdPartyLicenseFragment class.
 *          ThirdPartyLicenseFragment class contains the implementations for showing licence information
 *          and also extends Fragment class.
 */
public class ThirdPartyLicenseFragment extends Fragment implements View.OnClickListener, ILicenseSettingView {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;

    /**
     * View for Auto play on
     */
    private WebView mWebview;

    /**
     * Variable to store back button image.
     */
    private ImageView mImageViewBack;

    /**
     * TextView for auto play title
     */
    private TextView mTextViewTitle;

    /**
     * Instance of the ProgressBar for showing progress.
     */
    private ProgressBar mProgressBar;

    private Data mData = Data.getInstance();

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, null);

    private RecyclerView mRecyclerView;

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : view object.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        mInflatedView = (View) inflater.inflate(R.layout.fragment_third_party_license, container, false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mWebview = mInflatedView.findViewById(R.id.webview);
        mImageViewBack = mInflatedView.findViewById(R.id.image_back_button);
        mTextViewTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
        mProgressBar = mInflatedView.findViewById(R.id
                .progress_bar_indicator);
        mRecyclerView = mInflatedView.findViewById(R.id.third_party_licenses);

        mImageViewBack.setOnClickListener(this);

        mTextViewTitle.setText(getResources().getString(hmi.common.resources.R.string
                .vf_text_third_party_licenses));
        mVehicleSettingsDetailPresenter.addViewListener(this);

        WebSettings webSettings = mWebview.getSettings();
        webSettings.setJavaScriptEnabled(true);

        initializeRecyclerView();
        mVehicleSettingsDetailPresenter.loadLicenseData(getActivity());

        TraceLog.exitLog();
        return mInflatedView;
    }


    private void initializeRecyclerView() {
        mRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mRecyclerView.setHasFixedSize(true);
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MCHOSENAUTOPLAYID, view.getId());
        int viewId = view.getId();
        if (viewId == R.id.image_back_button) {
            if (mProgressBar.getVisibility() == View.VISIBLE) {
                mProgressBar.setVisibility(View.GONE);
            }
            int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "ismIsFromSettingsContainer:" + mData.ismIsFromSettingsContainer());
                mData.setmIsFromSettingsContainer(true);
                mVehicleSettingsDetailPresenter.removeLastView(VehicleHmiConstants
                        .DEFAULT_INT_VALUE_ONE);
            } else {
                mData.setmIsFromSettingsContainer(false);
            }
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailPresenter.setBackButtonPressed();
            }
            mVehicleSettingsDetailPresenter.updateView();
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK);
            TraceLog.log(TAG, "click event not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        TraceLog.exitLog();

    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to invoke onPause fragment.
     * @param id : property kind.
     * @param value : property value.
     */
    @Override
    public void updateSettingView(int id, String value) {
        TraceLog.log("updateSettingView");
        List<String> lstMatchedItems = Arrays.asList(value.split("\n"));
        TraceLog.log("strings.count: " + lstMatchedItems.size());
        TraceLog.log("showlicense");
        mProgressBar.setVisibility(View.GONE);
        mRecyclerView.setVisibility(View.VISIBLE);
        LicenseAdapter licenseAdapter;
        licenseAdapter = new LicenseAdapter(lstMatchedItems);
        mRecyclerView.setAdapter(licenseAdapter);
        TraceLog.log("adapter set");
    }

}
