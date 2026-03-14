/**
 * @file       ClimateWidgetDetailsOffFragment.java
 * @brief      ClimateWidgetDetailsOffFragment class manage to show the climate off widget details.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.climate.ClimateWidgetFragment;
import com.mitsubishielectric.ahu.app.climate.R;

import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.ClimateWidgetDetailsOffPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget.IClimateWidgetDetailsOffPresenter;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Class to handel the Climate off page functionality.
 */
public class ClimateWidgetDetailsOffFragment extends MeaaFragment implements
        IClimateWidgetDetailsOffInterface, View.OnClickListener {

    /**
     * Constant for  sync button pressed delay
     */
    private static final int PRESS_DELAY = 20;

    /**
     * Instance of the IClimateWidgetDetailsOffPresenter class.
     */
    private IClimateWidgetDetailsOffPresenter mClimateWidgetDetailsOffPresenter;

    /**
     * Instance of action tracker.
     */
    private boolean mActionDown = false;

    /**
     * Instance for Linearlayout
     */
    private LinearLayout mWidgetTitle;

    /**
     * Instance for Textview Title
     */
    private TextView mTitleView;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Handler
     */
    private Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * @brief Default constructor
     */
    public ClimateWidgetDetailsOffFragment() {
        /*
         *Required empty public constructor*/
    }

    /**
     * @brief Method to gets called on fragment creation.
     * @param savedInstanceState Current parent activity bundle instance.*/
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mClimateWidgetDetailsOffPresenter = new ClimateWidgetDetailsOffPresenter(this);
    }

    /**
     * @brief Method gets called on fragment view creation.
     * @param inflater Current activity view inflater.
     * @param container Current fragment launching container.
     * @return Fragment view instance.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        View view;
        int width = 0;
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        ClimateWidgetFragment climateWidgetFragment = (ClimateWidgetFragment) getParentFragment();
        if (climateWidgetFragment != null) {
            width = climateWidgetFragment.getWidth();
        }

        if (isSmallFrag()) {
            view = inflater.inflate(R.layout.fragment_climate_widget_details_off_50_50, container, false);
        } else if (Util.isTenPointOneP(getActivity())
                && width == Constants.WIDGET_ONE_FULL_WIDTH_POTRAIT) {
            view = inflater.inflate(R.layout.fragment_climate_widget_details_off_50_50, container, false);
        } else {
            view = inflater.inflate(R.layout.fragment_climate_widget_details_off, container, false);
        }

        return view;
    }

    /**
     * @brief Method gets called on fragment view creation.
     * @param view Current fragment view object.
     * @param savedInstanceState Current activity bundle instance.
     */
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView(view);
    }

    /**
     * @breif Method to init the fragment view details.
     * @param view Current fragment view instance.
     */
    @Override
    public void initView(View view) {
        view.findViewById(R.id.button_on).setOnClickListener(this);
        //CACDF-128029 - When user touch on climate OFF widget title need to load Comfort main page
        mTitleView = view.findViewById(R.id.text_widget_title);
        mTitleView.setOnClickListener(this);
        // CACDF-137479 fix : widget title and bg refresh with activity context
        mWidgetTitle = view.findViewById(R.id.layout_widget_title);
        mWidgetTitle.setBackground(Util.getDrawableResource(getActivity(), ResourceConstants.WIDGET_TITLE_BAKCGROUND));
        mTitleView.setTextColor(Util.getColorResource(getActivity(), ResourceConstants.WIDGET_TITLE_TEXTCOLOR));
    }

    /**
     * @brief Method to handle the view press status.
     * @param id Current press view id.
     * @param pressStatus Button press status value.
     */
    @Override
    public void onViewTouchEvent(int id, int pressStatus) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Mehtod to check the curretn change difference more then 50
     *          either in positive or negative way.
     * @return There is change or not.
     */
    private boolean isSmallFrag() {
        int width = 0;
        int height = 0;
        ClimateWidgetFragment climateWidgetFragment = (ClimateWidgetFragment) getParentFragment();
        if (climateWidgetFragment != null) {
            width = climateWidgetFragment.getWidth();
            height = climateWidgetFragment.getHeight();
        }
        boolean isSmall;
        if ((ScreenConfig.getInstance().isTenPointOne()
                || ScreenConfig.getInstance().isEightPointFour())
                && width == Constants.WIDGET_ONE_FULL_WIDTH
                && (height == Constants.WIDGET_ONE_FULL_HEIGHT
                || height == Constants.WIDGET_ONE_FULL_HEIGHT_TEN)) {
            isSmall = true;
        } else {
            isSmall = false;
        }
        return isSmall;
    }

    /**
     * method to handle click events
     * @param v : Instance of View
     */
    @Override
    public void onClick(View v) {
        TraceLog.log(Log.INFO, Constants.TAG, "ClimateWidgetDetailsOffFragment onClick id : " + v.getId());
        mLogUtility.info(Constants.LOG_CLIMATE_WIDGET_DETAILS_OFF_FRAGMENT,
                "ClimateWidgetDetailsOffFragment onClick id : " + v.getId());

        if (v.getId() == R.id.button_on) {
            mClimateWidgetDetailsOffPresenter.setClimatePowerStatus(HvacServiceInterfaceConstants.PressStatus.PRESSED);
            mClimateWidgetDetailsOffPresenter.setClimatePowerStatus(
                    HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
        } else if (v.getId() == R.id.text_widget_title) {
            Intent intent = getApplicationContext().getPackageManager()
                    .getLaunchIntentForPackage(Constants.CLIMATE_HMI_PACKAGE_NAME);
            intent.putExtra(Constants.EXTRA_CLIMATE_TAB_INDEX,
                    Constants.CLIMATE_TAB_INDEX);
            startActivity(intent);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, " Unhandled id ");
        }
    }
}
