/**
 * @file        DabRefreshListFragment.java
 * @brief       This file contains the implementation
 *              of the Dab fetching data and progress display fragment
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha Thasneem G
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseScanPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowseScanPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseScanView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * A simple {@link Fragment} subclass.
 */
public class DabRefreshListFragment extends MediaBaseFragment implements IRadioBrowseScanView, View.OnClickListener {

    /**
     * Constant for keeping dab all list index.
     */
    public static final int DAB_ALL_LIST_INDEX = 1;

    /**
     * Constant for keeping dab all list index in 8.4 and 10.1l variant.
     */
    public static final int DAB_ALL_LIST_INDEX_0 = 0;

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
     * Variable to store object of IRadioBrowseScanPresenter.
     */
    private IRadioBrowseScanPresenter mRadioBrowseScanPresenter;

    /**
     * Variable to keep the IDabSetBankScrollButtonSelected instance.
     */
    private IDabSetBankScrollButtonSelected mIDabSetBankScrollButtonSelected;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * variable to store the fragment loading status
     */
    private boolean mIsFragmentLoadFirstTime = true;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store IRadioBrowseStateChangeNotification.
     */
    private IRadioBrowseStateChangeNotification mDabBrowseStateChangeNotification;

    /**
     *  DabInfoPopupFragment Constructor
     */
    public DabRefreshListFragment() {
        mRadioBrowseScanPresenter = new RadioBrowseScanPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mRadioBrowseScanPresenter);
    }

    /**
     * @brief Method to set the value for mIDabSetBankScrollButtonSelected
     * @param mIDabSetBankScrollButtonSelected :instance of IDabSetBankScrollButtonSelected.
     */
    public void setIDabSetBankScrollButtonSelectedInstance(
            IDabSetBankScrollButtonSelected mIDabSetBankScrollButtonSelected) {
        this.mIDabSetBankScrollButtonSelected = mIDabSetBankScrollButtonSelected;
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater           : Object of LayoutInflater.
     * @param  container          : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View               : Return View.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_radio_refresh_list, container, false);
        mContext = view.getContext();
        initializeUi(view);
        return view;
    }

    /**
     * @brief Initialize the widgets.
     * @param view : object of View.
     */
    public void initializeUi(View view) {
        TraceLog.entryLog();
        if (!MediaUtils.isTenPointTwoFive(getContext())) {
            initView(view);
        } else {
            if (mIsFragmentLoadFirstTime) {
                mFrameLayoutProgress = view.findViewById(R.id.frame_layout_progress);
                mFrameLayoutProgress.setVisibility(View.GONE);
                mIDabSetBankScrollButtonSelected.setBankScrollButtonSelected(DAB_ALL_LIST_INDEX);
                mIsFragmentLoadFirstTime = false;
            } else {
                initView(view);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * This method is used to initialize the object of widget
     * @param view : object of view
     */
    public void initView(View view) {
        TraceLog.entryLog();
        mConstraintLayoutRetry = view.findViewById(R.id.constraint_layout_retry);
        mLinearLayoutBackPress = view.findViewById(R.id.linear_layout_back_press);
        mLinearLayoutBackPress.setOnClickListener(this);
        TextView textScanTitle = view.findViewById(R.id.text_scan_title);
        textScanTitle.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.radio_amfm_textview_text_scan));

        TextView textScanMsg = view.findViewById(R.id.text_scan_msg);
        textScanMsg.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.radio_amfm_scanning_msg));

        TextView textRetry = view.findViewById(R.id.text_view_retry);
        textRetry.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.media_dab_button_text_retry));

        TextView textNoStationsFound = view.findViewById(R.id.text_view_no_station_found);
        textNoStationsFound.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.radio_amfm_textview_text_no_stations_found));

        mFrameLayoutProgress = view.findViewById(R.id.frame_layout_progress);
        mFrameLayoutProgress.setVisibility(View.VISIBLE);
        mConstraintLayoutRetry.setVisibility(View.GONE);
        TextView textCancel = view.findViewById(R.id.text_view_cancel);
        textCancel.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.cancel));

        textRetry.setOnClickListener(this);
        textCancel.setOnClickListener(this);
        getStationList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get scanned station list
     */
    public void getStationList() {
        mRadioBrowseScanPresenter.onRefreshListButtonPressed();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param v : Object of view.
     */
    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.linear_layout_back_press) {
            if (getFragmentManager() != null) {
                // Assigning current selected fragment as browse fragment
                mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                getFragmentManager().popBackStack();
                mDabBrowseStateChangeNotification.popFragment(
                        RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT, RadioConstants.INVALID_VALUE);
                if (getActivity() != null) {
                    ((MediaMainActivity) getActivity()).enableOrDisableMultipagerTab(true);
                }
            }
        } else if (viewId == R.id.text_view_retry) {
            mFrameLayoutProgress.setVisibility(View.VISIBLE);
            mRadioBrowseScanPresenter.onRefreshListButtonPressed();
        } else if (viewId == R.id.text_view_cancel) {
            mFrameLayoutProgress.setVisibility(View.GONE);
            if (!MediaUtils.isSeven(getContext())) {
                if (MediaUtils.isTenPointTwoFive(getContext())) {
                    mIDabSetBankScrollButtonSelected.setBankScrollButtonSelected(DAB_ALL_LIST_INDEX);
                } else {
                    mIDabSetBankScrollButtonSelected.setBankScrollButtonSelected(DAB_ALL_LIST_INDEX_0);
                }
            } else {
                // Assigning current selected fragment as browse fragment
                mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                getFragmentManager().popBackStack();
                mDabBrowseStateChangeNotification.popFragment(
                        RadioConstants.LastModeBrowseFragment
                                .RADIO_BROWSE_FRAGMENT, RadioConstants.INVALID_VALUE);
                if (getActivity() != null) {
                    ((MediaMainActivity) getActivity())
                            .enableOrDisableMultipagerTab(true);
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event not handled");
        }
    }

    /**
     * @brief Method is used to notify dab station list size.
     * @param listSize : station list size.
     */
    @Override
    public void onUpdateStationList(int listSize) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_RFRSH_UPDATE_LIST, "List size" + listSize);
        Handler handler = new Handler();
        Runnable runnable = () -> {
            if (isAdded()) {
                if (!MediaUtils.isSeven(mContext)) {
                    mFrameLayoutProgress.setVisibility(View.GONE);
                    if (MediaUtils.isTenPointTwoFive(getContext())) {
                        mIDabSetBankScrollButtonSelected.setBankScrollButtonSelected(DAB_ALL_LIST_INDEX);
                    } else {
                        mIDabSetBankScrollButtonSelected.setBankScrollButtonSelected(DAB_ALL_LIST_INDEX_0);
                    }
                    mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_BROWSE_TAB_ADDED);
                } else {
                    // Assigning current selected fragment as browse fragment
                    mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                    getFragmentManager().popBackStack();
                    mDabBrowseStateChangeNotification.popFragment(
                            RadioConstants.LastModeBrowseFragment
                                    .RADIO_BROWSE_FRAGMENT, RadioConstants.INVALID_VALUE);
                    if (getActivity() != null) {
                        ((MediaMainActivity) getActivity())
                                .enableOrDisableMultipagerTab(true);
                    }
                }
            }
        };
        handler.postDelayed(runnable, MediaConstants.REFRESH_LIST_HANDLER_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set IDabBrowseStateChangeNotification.
     * @param stateChangeNotification : Instance of IDabBrowseStateChangeNotification.
     */
    public void setDabSwitchTabListener(IRadioBrowseStateChangeNotification
                                                stateChangeNotification) {
        mDabBrowseStateChangeNotification = stateChangeNotification;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        if (getActivity() != null) {
            if (ScreenResolution.getInstance(getContext()).getScreenSize()
                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || ScreenResolution.getInstance(getContext()).getScreenSize()
                    == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                ((MediaMainActivity) getActivity()).enableOrDisableMultipagerTab(true);
            } else if (ScreenResolution.getInstance(getContext()).getScreenSize()
                    != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                ((MediaMainActivity) getActivity()).enableOrDisableMultipagerTab(false);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT, "In else case,onResume");
            }
        }
        TraceLog.exitLog();
    }
}
