/**
 * @file        RadioBrowseMultiPaneHorizontalFragment.java
 * @brief       This file contains the implementation of the radio browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vishnu A V
 */


package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowsePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowsePresenterImp;
import com.mitsubishielectric.ahu.app.media.presentation.view.BrowseMultiPaneVerticalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRadioBrowseLastMode;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



public class RadioBrowseMultiPaneVerticalFragment extends RadioBrowseFragment implements IBasePager,
        RadioBrowseSelectorFragment.IRadioBrowseSelectorListener,
        IRadioBrowseStateChangeNotification {


    /**
     * Variable for keeeping instance of IRadioBrowsePresenter.
     */
    private IRadioBrowsePresenter mRadioBrowsePresenter;

    /**
     * Variable for keeping IRadioBrowseLastMode.
     */
    private IRadioBrowseLastMode mRadioBrowseLastMode;

    /**
     * Variable to store object of RadioBrowseScanFragment.
     */
    private RadioBrowseScanFragment mRadioBrowseScanFragment;

    /**
     * Variable to store instance of RadioPresetManagerFragment.
     */
    private RadioPresetManagerFragment mRadioPresetManagerFragment;

    /**
     * Variable to store instance of RadioRefreshListFragment.
     */
    private RadioRefreshListFragment mRadioRefreshListFragment;

    /**
     * Variable to store the status of AM scan.
     */
    private boolean mIsAmScanned = MediaConstants.CONST_FALSE;

    /**
     * Variable to store the status of FM scan.
     */
    private boolean mIsFmScanned = MediaConstants.CONST_FALSE;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;


    /**
     * @brief BrowseFragment constructor.
     */
    public RadioBrowseMultiPaneVerticalFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioBrowsePresenter =
                new RadioBrowsePresenterImp(this);
        initBaseFragment(mRadioBrowsePresenter);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioBrowseMultiPaneHorizontalFragment.class.getSimpleName());
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : object of LayoutInflater.
     * @param  container : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View : return view.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();

        // Inflate the layout for this fragment.
        View view;
        view = inflater.inflate(R.layout.fragment_radio_browse_multi_pane_vertical, container, false);
        if (getArguments() != null) {
            mIsAmScanned = getArguments().getBoolean(MediaConstants.BUNDLE_AM_SCAN_STATUS);
            mIsFmScanned = getArguments().getBoolean(MediaConstants.BUNDLE_FM_SCAN_STATUS);
        }
        radioScanSelected(true);
        radioPresetSelected();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Page selected notification.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_FRAGMENT_ON_PAGE_SELECTED);
        if (isAdded()) {
            if (mRadioPresetManagerFragment != null && mRadioPresetManagerFragment.isAdded()) {
                mRadioPresetManagerFragment.onPageSelected();
            }
            if (mRadioBrowseScanFragment != null && mRadioBrowseScanFragment.isAdded()) {
                mRadioBrowseScanFragment.onPageSelected();
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Fragment is not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Page unselected notification.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_FRAGMENT_ON_PAGE_UNSELECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add RadioBrowseSinglePaneFragment to view.
     */
    private void replaceRadioBrowseSelectorFragment() {
        TraceLog.entryLog();
        if (mRadioBrowseLastMode != null) {
            mRadioBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the radio scan fragment.
     * @param scanAgain : Variable to specify a new scan or load from previous scan.
     */
    @Override
    public void radioScanSelected(boolean scanAgain) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_FRAGMENT_RADIO_SCAN, scanAgain);
        Bundle args = new Bundle();
        args.putBoolean(MediaConstants.BUNDLE_RADIO_SCAN_TYPE, scanAgain);
        args.putBoolean(MediaConstants.BUNDLE_AM_SCAN_STATUS, mIsAmScanned);
        args.putBoolean(MediaConstants.BUNDLE_FM_SCAN_STATUS, mIsFmScanned);
        if (isAdded()) {
            mRadioBrowseScanFragment = new RadioBrowseScanFragment();
            mRadioBrowseScanFragment.setRadioSwitchTabListener(this);
            mRadioBrowseScanFragment.setArguments(args);

            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.linear_layout_media_browse_multi_pane_vertical_container_bottom,
                    mRadioBrowseScanFragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commitAllowingStateLoss();
            if (mRadioBrowseLastMode != null) {
                mRadioBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_SCAN_FRAGMENT);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Fragment not added: ");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the radio preset fragment.
     */
    @Override
    public void radioPresetSelected() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mRadioPresetManagerFragment = new RadioPresetManagerFragment();
        mRadioPresetManagerFragment.setRadioSwitchTabListener(this);
        fragmentTransaction.replace(R.id.linear_layout_media_browse_multi_pane_vertical_container_top,
                mRadioPresetManagerFragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
        if (mRadioBrowseLastMode != null) {
            mRadioBrowseLastMode.setRadioBrowseLastMode(RadioConstants
                    .LastModeBrowseFragment.RADIO_PRESETMANAGER_FRAGMENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the radio refresh fragment.
     */
    @Override
    public void radioRefreshSelected() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mRadioRefreshListFragment = new RadioRefreshListFragment();
        mRadioRefreshListFragment.setRadioSwitchTabListener(this);
        fragmentTransaction.replace(R.id.linear_layout_media_browse_multi_pane_vertical_container_top,
                mRadioRefreshListFragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
        if (mRadioBrowseLastMode != null) {
            mRadioBrowseLastMode.setRadioBrowseLastMode(RadioConstants
                    .LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify removing preset fragment from stack
     */
    @Override
    public void popFragment(int fragmentId, int clickedPosition) {
        TraceLog.entryLog();
        int backStackCount = getFragmentManager().getBackStackEntryCount();
        if (backStackCount > 0 && mRadioBrowseLastMode != null) {
            mRadioBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        } else {
            replaceRadioBrowseSelectorFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify removing scan fragment from stack
     */
    @Override
    public void popScanFragment() {
        TraceLog.entryLog();
        int backStackCount = getFragmentManager().getBackStackEntryCount();
        if (backStackCount > 0 && mRadioBrowseLastMode != null) {
            mRadioBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        } else {
            replaceRadioBrowseSelectorFragment();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.log(Log.INFO, TAG, "onWaveBandChanged");

    }

    /**
     * @brief This method will set IRadioBrowseLastMode instance.
     * @param lastMode : Instance of IRadioBrowseLastMode.
     */
    public void setRadioBrowseLastMode(IRadioBrowseLastMode lastMode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "lastMode : " + lastMode);
        mRadioBrowseLastMode = lastMode;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set AM scanned at least once status in parent.
     * @param isAmScanned : AM scanned or not.
     */
    public void setAmScannedStatus(boolean isAmScanned) {
        Fragment fragment = getParentFragment();
        if (fragment instanceof BrowseMultiPaneVerticalFragment) {
            ((BrowseMultiPaneVerticalFragment) fragment).setAmScannedStatus(isAmScanned);
        }
    }

    /**
     * @brief Method to set FM scanned at least once status in parent.
     * @param isFmScanned : FM scanned or not.
     */
    public void setFmScannedStatus(boolean isFmScanned) {
        Fragment fragment = getParentFragment();
        if (fragment instanceof BrowseMultiPaneVerticalFragment) {
            ((BrowseMultiPaneVerticalFragment) fragment).setFmScannedStatus(isFmScanned);
        }
    }
}
