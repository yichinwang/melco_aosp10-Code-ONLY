/**
 * @file TrustedCredentialsFragment.java
 * @brief TrustedCredentialsFragment loads view for System and user Trusted credentials.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license;

import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.PagerFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief Implementation for TrustedCredentialsFragment class.
 *          TrustedCredentialsFragment loads view for System and user Trusted credentials.
 *          and also extends Fragment class.
 */
public class TrustedCredentialsFragment extends Fragment implements View.OnClickListener {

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
     * Variable to store back button image.
     */
    private ImageView mImageViewBack;

    /**
     * TextView for auto play title
     */
    private TextView mTextViewTitle;

    /**
     * Variable to hold pager view
     */
    private FrameLayout mPagerView;

    private ProgressBar mProgressBar;

    /**
     * Pager fragment instance for Tab-View creation
     */
    private MultiPagerFragment mPageGroupViewFragment;

    /**
     * Instance of SystemTrustedCredentialsFragment.
     */
    private SystemTrustedCredentialsFragment mSystemTrustedCredentialsFragment;

    private Data mData = Data.getInstance();

    /**
     * Instance of UserTrustedCredentialsFragment.
     */
    private UserTrustedCredentialsFragment mUserTrustedCredentialsFragment;

    /**
     * Array to keep the fragments for Pager
     */
    private ArrayList<PagerFragment> mPagerFragments = new ArrayList<>();

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, null);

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
        mInflatedView = (View) inflater.inflate(R.layout.fragment_trusted_credentials, container, false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mPageGroupViewFragment = new MultiPagerFragment();
        mSystemTrustedCredentialsFragment = new SystemTrustedCredentialsFragment();
        mUserTrustedCredentialsFragment = new UserTrustedCredentialsFragment();

        mImageViewBack = mInflatedView.findViewById(R.id.image_back_button);
        mTextViewTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
        mPagerView = mInflatedView.findViewById(R.id.frame_layout_pgv_holder);
        mProgressBar = mInflatedView.findViewById(R.id.progress_bar_indicator);
        mImageViewBack.setOnClickListener(this);

        mTextViewTitle.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.ENCRYPT_TRUSTED_CREDENTIALS));
        updateTabs();

        TraceLog.exitLog();
        return mInflatedView;
    }

    public void hideProgressBar() {
        mProgressBar.setVisibility(View.GONE);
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
            int screenSize = VehicleTripPropertyPool.getInstance().getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "ismIsFromSettingsContainer:" + mData.ismIsFromSettingsContainer());
                mData.setmIsFromSettingsContainer(true);
                mVehicleSettingsDetailPresenter.removeLastView(VehicleHmiConstants
                        .DEFAULT_INT_VALUE_TWO);
            } else {
                mData.setmIsFromSettingsContainer(false);
            }
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailPresenter.setBackButtonPressed();
            }
            mVehicleSettingsDetailPresenter.updateDetailView();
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
     * @brief Method will update the tabs in the fragment
     */
    public void updateTabs() {
        TraceLog.entryLog();

        PagerFragment pagerFragment;

        int tabIndex = VehicleHmiConstants.INITIAL_TAB_INDEX;
        if (mPageGroupViewFragment != null && mPageGroupViewFragment.getCurrentPageIndex()
                == CommonControlConstants.INVALID_PAGE) {

            pagerFragment = new PagerFragment();
            pagerFragment
                    .setFragmentTabName(Util.getStringResource(getContext(), UiResourceConstant
                            .TRUSTED_CREDENTIALS_SYSTEM));
            pagerFragment.setFragment(mSystemTrustedCredentialsFragment);
            mPagerFragments.add(tabIndex, pagerFragment);
            tabIndex++;

            pagerFragment = new PagerFragment();
            pagerFragment
                    .setFragmentTabName(Util.getStringResource(getContext(), UiResourceConstant
                            .TRUSTED_CREDENTIALS_USER));
            pagerFragment.setFragment(mUserTrustedCredentialsFragment);
            mPagerFragments.add(tabIndex, pagerFragment);

            mPageGroupViewFragment.setPagerFragments(mPagerFragments);
            double dimension = getResources()
                    .getDimension(R.dimen.tab_highlight_width);
            double metrics = getResources().getDisplayMetrics().density;
            double result = dimension / metrics;
            mPageGroupViewFragment.setTabHighlightWidth((int) result);
            if (!getActivity().isFinishing()) {
                getChildFragmentManager().beginTransaction().add(R.id.frame_layout_pgv_holder,
                        mPageGroupViewFragment).commitAllowingStateLoss();
                getChildFragmentManager().executePendingTransactions();
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_MULTIPLE_FRAGMET_NOT_INITIALIZED);
        }
        if (!mData.ismIsOpenedFromTripWidget()) {
            mPagerView.setVisibility(View.VISIBLE);
        }
        TraceLog.exitLog();
    }
}