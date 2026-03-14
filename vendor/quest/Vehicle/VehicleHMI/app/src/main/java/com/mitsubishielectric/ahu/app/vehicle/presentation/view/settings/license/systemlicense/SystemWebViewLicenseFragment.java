/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.systemlicense;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.common.LicenseAdapter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.common.LicenseDividerTask;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for SystemWebViewLicenseFragment class.
 */
public class SystemWebViewLicenseFragment extends Fragment {
    private static final String LICENSES_URI =
            "content://com.android.webview.LicenseContentProvider/webview_licenses";

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;
    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private final VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, null);
    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;
    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;
    /**
     * Instance of the ProgressBar for showing progress.
     */
    private ProgressBar mProgressBar;
    private RecyclerView mRecyclerView;

    /**
     * Instance of Data.
     */
    private Data mData = Data.getInstance();

    /**
     * @param inflater           : object of LayoutInflater.
     * @param container          : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : view object.
     * @brief Fragment life cycle method onCreateView.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();

        initializeLogger();
        inflateView(inflater, container);
        initializeBackButton();
        setTitle();
        initializeProgress();
        initializeRecycler();
        initializeWebView();

        TraceLog.exitLog();
        return mInflatedView;
    }

    private void initializeLogger() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
    }

    private void inflateView(LayoutInflater inflater, ViewGroup container) {
        mInflatedView = inflater.inflate(R.layout.fragment_system_webview_license, container, false);
    }

    private void initializeBackButton() {
        ImageView imageViewBack = mInflatedView.findViewById(R.id.image_back_button);
        imageViewBack.setOnClickListener(view -> {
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
                            "isFromSettingsContainer:" + mData.ismIsFromSettingsContainer());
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
        });
    }

    private void setTitle() {
        TextView textViewTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
        textViewTitle.setText(getResources().getString(hmi.common.resources.R.string
                .vf_text_system_webview_licenses));
    }

    private void initializeProgress() {
        mProgressBar = mInflatedView.findViewById(R.id.progress_bar_indicator);
    }

    private void initializeRecycler() {
        mRecyclerView = mInflatedView.findViewById(R.id.system_licenses);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mRecyclerView.setHasFixedSize(true);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void initializeWebView() {
        WebView webview = mInflatedView.findViewById(R.id.webview);
        webview.getSettings().setJavaScriptEnabled(true);
        webview.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView webView, String url) {
                showLicenses(webView);
            }
        });
        webview.loadUrl(LICENSES_URI);
    }

    private void showLicenses(WebView webView) {
        new SystemLicenseJavaScriptInterface().getLicensesPage(webView, licensesPage ->
                new LicenseDividerTask(getContext(), mRecyclerView, licensesPage, licenseParts -> {
                    mProgressBar.setVisibility(View.GONE);
                    mRecyclerView.setVisibility(View.VISIBLE);
                    LicenseAdapter licenseAdapter = new LicenseAdapter(licenseParts);
                    mRecyclerView.setAdapter(licenseAdapter);
                })
                        .execute());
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
}
