/**
 * @file        RadioRefreshListFragment.java
 * @brief       This file contains the implementation of the radio refresh list fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath C G
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseScanPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowseScanPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief Implementation for RadioRefreshListFragment class.
 *        It contains the implementations required to refresh the radio station list.
 */
public class RadioRefreshListFragment extends MediaBaseFragment
        implements IRadioBrowseScanView, View.OnClickListener {

    /**
     * Constant for keeping radio refresh list timer.
     */
    public static final int RADIO_REFRESH_LIST_TIMER = 3000;

    /**
     * variable to store object of LinearLayout for back press.
     */
    private LinearLayout mLinearLayoutBackPress;

    /**
     * variable to store object of Constraint layout for retry.
     */
    private ConstraintLayout mConstraintLayoutRetry;

    /**
     * variable to store object of FrameLayout for progress.
     */
    private FrameLayout mFrameLayoutProgress;

    /**
     * Variable to store instance of Context.
     */
    private Context mContext;

    /**
     * Variable to store object of IRadioBrowseScanPresenter.
     */
    private IRadioBrowseScanPresenter mRadioBrowseScanPresenter;

    /**
     * Variable to store IRadioBrowseStateChangeNotification.
     */
    private IRadioBrowseStateChangeNotification mRadioBrowseStateChangeNotification;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief RadioRefreshListFragment constructor.
     */
    public RadioRefreshListFragment() {
        mRadioBrowseScanPresenter = new RadioBrowseScanPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mRadioBrowseScanPresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : return view.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_radio_refresh_list, container, false);
    }

    /**
     * @brief Fragment life cycle method onViewCreated.
     * @param view : object of view.
     * @param savedInstanceState : object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.entryLog();
        mContext = view.getContext();
        Fragment fragment = getParentFragment();
        if (fragment instanceof RadioBrowseMultiPaneHorizontalFragment) {
            if (((RadioBrowseMultiPaneHorizontalFragment) fragment).checkFragmentAvailability(MediaUtils
                    .findFragment(getActivity(), MediaFragment.class.getSimpleName()))) {
                mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
            }
        }
        initView(view);
        TraceLog.exitLog();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_back_press) {
            if (getFragmentManager() != null) {
                // Assigning current selected fragment as browse fragment
                mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                getFragmentManager().popBackStack();
                mRadioBrowseStateChangeNotification.popScanFragment();
                setMediaTabVisibility(MediaConstants.CONST_TRUE);
            }
        } else if (viewId == R.id.text_view_retry) {
            loadStationList();
        } else if (viewId == R.id.text_view_cancel) {
            switchToNextBankButton();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Click event not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify radio station list request.
     * @param stationList : station info list.
     */
    @Override
    public void onNotifyRequestStationList(List<StationInfo> stationList) {
        TraceLog.entryLog();
        Handler handler = new Handler();
        Runnable runnable = () -> {
            if (isAdded()) {
                mLogUtility.info(MediaHmiLogIds
                        .RADIO_REFRESH_LIST_NOTIFY_REQ_STATION_LIST_SIZE, stationList.size());
                switchToNextBankButton();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "fragment is not added or null stationList");
            }
        };
        handler.postDelayed(runnable, RADIO_REFRESH_LIST_TIMER);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to listen tab switch to browse when refresh list is added.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
        switchToNextBankButton();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set IRadioBrowseStateChangeNotification.
     * @param stateChangeNotification : Instance of IRadioBrowseStateChangeNotification.
     */
    public void setRadioSwitchTabListener(IRadioBrowseStateChangeNotification
                                                  stateChangeNotification) {
        mRadioBrowseStateChangeNotification = stateChangeNotification;
    }

    /**
     * @brief This method is used to initialize the object of widget
     * @param view : object of view
     */
    private void initView(View view) {
        TraceLog.entryLog();
        mConstraintLayoutRetry = view.findViewById(R.id.constraint_layout_retry);
        mLinearLayoutBackPress = view.findViewById(R.id.linear_layout_back_press);
        mLinearLayoutBackPress.setOnClickListener(this);
        TextView textScanTitle = view.findViewById(R.id.text_scan_title);
        textScanTitle.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_scan));

        TextView textScanMsg = view.findViewById(R.id.text_scan_msg);
        textScanMsg.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_amfm_scanning_msg));

        TextView textRetry = view.findViewById(R.id.text_view_retry);
        textRetry.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.media_button_retry));
        TextView textCancel = view.findViewById(R.id.text_view_cancel);
        textCancel.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.cancel));

        TextView textNoStationsFound = view.findViewById(R.id.text_view_no_station_found);
        textNoStationsFound.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_no_stations_found));

        mFrameLayoutProgress = view.findViewById(R.id.frame_layout_progress);
        mFrameLayoutProgress.setVisibility(View.VISIBLE);
        mConstraintLayoutRetry.setVisibility(View.GONE);

        textRetry.setOnClickListener(this);
        textCancel.setOnClickListener(this);
        loadStationList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load station list.
     */
    private void loadStationList() {
        TraceLog.entryLog();
        mFrameLayoutProgress.setVisibility(View.VISIBLE);
        StationInfo stationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
        int sortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;
        if (stationInfo != null) {
            if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM) {
                sortMode = MediaUtils.getAmStationSortTypeLastMode();
            } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_FM) {
                sortMode = MediaUtils.getFmStationSortTypeLastMode();
            } else {
                TraceLog.log(Log.INFO, TAG, "Not a radio source");
            }
            TraceLog.log(Log.INFO, TAG, "Sort Mode" + sortMode);
            int currentBand = mRadioBrowseScanPresenter.getCurrentSourceState().getSourceType();
            mLogUtility.info(DabHmiLogIds.RRFLF_STATION_LIST_DATA,
                    new Integer[]{sortMode, currentBand});
            if (stationInfo.getBandMode() == RadioConstants.Band.BAND_FM
                    && mRadioBrowseScanPresenter.getFm2Presence() == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
                mLogUtility.info(MediaHmiLogIds.RADIO_REFRESH_LIST_LOAD_STATION_LIST_FM2);
                mRadioBrowseScanPresenter.requestGetStationList(currentBand,
                        RadioConstants.DEFAULT_VALUE, RadioConstants.DEFAULT_VALUE, sortMode);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "stationInfo is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    private void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof RadioBrowseFragment) {
                ((RadioBrowseFragment) fragment).setMediaTabVisibility(visibility);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch to next bank button of bank scroller.
     */
    private void switchToNextBankButton() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_REFRESH_LIST_SWITCH_NEXT);
        if (MediaUtils.isSeven(mContext)) {
            if (getFragmentManager() != null) {
                mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                getFragmentManager().popBackStack();
                mRadioBrowseStateChangeNotification.popScanFragment();
                setMediaTabVisibility(MediaConstants.CONST_TRUE);
            }
        } else {
            Fragment fragment = getParentFragment();
            if (fragment instanceof RadioBrowseMultiPaneHorizontalFragment) {
                String bankScrollItem = MediaStringConstants.RADIO_BROWSE_ALL_STATIONS;
                ((RadioBrowseMultiPaneHorizontalFragment) fragment)
                        .setBankScrollButtonSelect(RadioUtils.getBankScrollButtonIndex(mContext, bankScrollItem,
                                RadioConstants.Band.BAND_FM, RadioConstants.fm2Proxy.FM2_PROXY_PRESENT));
            }
        }
        TraceLog.exitLog();
    }
}
