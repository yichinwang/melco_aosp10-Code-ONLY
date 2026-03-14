/**
 * @file        RadioBrowseMultiPaneHorizontalFragment.java
 * @brief       This file contains the implementation of the radio browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vishnu A V
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowsePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowsePresenterImp;
import com.mitsubishielectric.ahu.app.media.presentation.view.BrowseMultiPaneHorizontalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRadioBrowseLastMode;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller.BankScroller;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;


/**
 * @brief Implementation for RadioBrowseMultiPaneHorizontalFragment class.
 *        It contains the implementations required to fulfill the fragments of RadioBrowse.
 */
public class RadioBrowseMultiPaneHorizontalFragment extends RadioBrowseFragment implements IBasePager,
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
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store instance of Bankscroller.
     */
    private BankScroller mBankFragment;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEpf = false;

    /**
     * Variable to store screen resolution for 10.25 screen
     */
    private boolean mScreenDensityTptf = false;

    /**
     * Variable to store screen resolution for 10.1 screen
     */
    private boolean mScreenDensityTpo = false;

    /**
     * Variable to store Category List
     */
    private ArrayList<String> mCategoryList = new ArrayList<>();

    /**
     * Variable to store the pageselected value.
     */
    private boolean mIsFirstTimePageLoaded = false;

    /**
     * Variable to store the bandMode value.
     */
    private int mBandMode = -1;

    /**
     * Variable to store the fm2Presence value.
     */
    private int mFm2Presence = -1;

    /**
     * Variable to store the Radio Scan selected value.
     */
    private boolean mRadioScanSelected = false;

    /**
     * Variable to store the Radio Preset selected value.
     */
    private boolean mRadioPresetSelected = false;

    /**
     * Variable to store the status of AM scan.
     */
    private boolean mIsAmScanned = MediaConstants.CONST_FALSE;

    /**
     * Variable to store the status of FM scan.
     */
    private boolean mIsFmScanned = MediaConstants.CONST_FALSE;

    /**
     * Variable to store the status of bank scroll scan button click.
     */
    private boolean mBankScrollScanClicked = MediaConstants.CONST_FALSE;

    /**
     * Variable to store the radio refresh selected value.
     */
    private boolean mRadioRefreshSelected = MediaConstants.CONST_FALSE;

    /**
     * Variable to store sort mode
     */
    private int mSortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;


    /**
     * @brief BrowseFragment constructor.
     */
    public RadioBrowseMultiPaneHorizontalFragment() {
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
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mContext = getActivity().getApplicationContext();
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpo = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityTptf = MediaUtils.isTenPointTwoFive(mContext);
        mBandMode = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getCurrentBand();
        if (getArguments() != null) {
            mIsAmScanned = getArguments().getBoolean(MediaConstants.BUNDLE_AM_SCAN_STATUS);
            mIsFmScanned = getArguments().getBoolean(MediaConstants.BUNDLE_FM_SCAN_STATUS);
        }
        mBankScrollScanClicked = MediaConstants.CONST_FALSE;
        setFm2Presence(mRadioBrowsePresenter.getFm2Presence());
        loadRadioBrowseLastView(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        // Inflate the layout for this fragment.
        View view = inflater.inflate(R.layout.fragment_radio_browse_multi_pane_horizontal, container, false);
        addBankScrollFragment();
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
            if (!mIsFirstTimePageLoaded) {
                mIsFirstTimePageLoaded = true;
            }
            if (mRadioScanSelected && mRadioBrowseScanFragment != null
                    && mRadioBrowseScanFragment.isAdded()) {
                mRadioBrowseScanFragment.onPageSelected();
            } else if (mRadioRefreshSelected && mRadioRefreshListFragment != null
                    && mRadioRefreshListFragment.isAdded()) {
                mRadioRefreshListFragment.onPageSelected();
            } else if (mRadioPresetSelected && mRadioPresetManagerFragment != null
                    && mRadioPresetManagerFragment.isAdded()) {
                mRadioPresetManagerFragment.onPageSelected();
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "mRadioPresetManagerFragment is null");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG,
                    "RadioBrowseMultiPaneHorizontalFragment is not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mRadioBrowseLastMode = null;
        mRadioBrowseScanFragment = null;
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mContext = null;
    }

    @Override
    public void onResume() {
        super.onResume();
        int dualTuner = mRadioBrowsePresenter.getFm2Presence();
        if ((mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTptf)
                && dualTuner == RadioConstants.fm2Proxy.FM2_PROXY_ABSENT) {
            if (mRadioPresetManagerFragment != null && mRadioPresetManagerFragment.isAdded() && mRadioScanSelected) {
                mRadioPresetManagerFragment.hideFragment();
            }
        }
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
        mRadioScanSelected = true;
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_FRAGMENT_RADIO_SCAN, scanAgain);
        Bundle args = new Bundle();
        args.putBoolean(MediaConstants.BUNDLE_AM_SCAN_STATUS, mIsAmScanned);
        args.putBoolean(MediaConstants.BUNDLE_FM_SCAN_STATUS, mIsFmScanned);
        args.putBoolean(MediaConstants.BUNDLE_RADIO_SCAN_TYPE, scanAgain);
        args.putBoolean(MediaConstants.BUNDLE_SCAN_CLICK_STATUS, mBankScrollScanClicked);
        args.putInt(MediaConstants.BUNDLE_SCAN_SORT_MODE, mSortMode);
        mBankScrollScanClicked = MediaConstants.CONST_TRUE;
        if (isAdded()) {
            if (mRadioBrowseScanFragment == null) {
                mRadioBrowseScanFragment = new RadioBrowseScanFragment();
                mRadioBrowseScanFragment.setRadioSwitchTabListener(this);
                mRadioBrowseScanFragment.setArguments(args);
            } else {
                if (mRadioBrowseScanFragment.getArguments() != null) {
                    mRadioBrowseScanFragment.getArguments().clear();
                    mRadioBrowseScanFragment.getArguments().putAll(args);
                    mRadioBrowseScanFragment.updateView(mSortMode);
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "mRadioBrowseScanFragment args is null");
                }
            }
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.linear_layout_radio_browse_multi_pane_horizontal_container_right,
                    mRadioBrowseScanFragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commitAllowingStateLoss();
            if (checkFragmentAvailability(MediaUtils.findFragment(getActivity(),
                    MediaFragment.class.getSimpleName()))) {
                mRadioBrowsePresenter
                        .setCurrentFragment(MediaConstants.FragmentsTag.SCAN_FRAGMENT);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Radio browse fragment is not added");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the radio preset fragment.
     */
    @Override
    public void radioPresetSelected() {
        TraceLog.entryLog();
        mRadioPresetSelected = true;
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mRadioPresetManagerFragment = new RadioPresetManagerFragment();
        mRadioPresetManagerFragment.setRadioSwitchTabListener(this);
        fragmentTransaction.replace(R.id.linear_layout_radio_browse_multi_pane_horizontal_container_right,
                mRadioPresetManagerFragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
        if (mRadioBrowseLastMode != null) {
            mRadioBrowseLastMode.setRadioBrowseLastMode(RadioConstants
                    .LastModeBrowseFragment.RADIO_PRESETMANAGER_FRAGMENT);
        }
        if (checkFragmentAvailability(MediaUtils.findFragment(getActivity(),
                MediaFragment.class.getSimpleName()))) {
            String status = "RadioBrowseMultiPaneHorizontalFragment : radioPresetSelected "
                    + mRadioBrowsePresenter.getCurrentFragment();
            TraceLog.log(Log.INFO, TAG, status);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
            mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.PRESET_FRAGMENT);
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
        fragmentTransaction.replace(R.id.linear_layout_radio_browse_multi_pane_horizontal_container_right,
                mRadioRefreshListFragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
        if (mRadioBrowseLastMode != null) {
            mRadioBrowseLastMode.setRadioBrowseLastMode(RadioConstants
                    .LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        }
        if (checkFragmentAvailability(MediaUtils.findFragment(getActivity(),
                MediaFragment.class.getSimpleName()))) {
            mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.REFRESH_LIST_FRAGMENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to make Bankscroller selectable.
     * @param position : index for selection in bankscroller.
     */
    public void setBankScrollButtonSelect(int position) {
        TraceLog.entryLog();
        if (mBankFragment != null) {
            mBankFragment.setBankButtonSelected(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set AM scanned at least once status in parent.
     * @param isAmScanned : AM scanned or not.
     */
    public void setAmScannedStatus(boolean isAmScanned) {
        Fragment fragment = getParentFragment();
        if (fragment instanceof BrowseMultiPaneHorizontalFragment) {
            ((BrowseMultiPaneHorizontalFragment) fragment).setAmScannedStatus(isAmScanned);
        }
    }

    /**
     * @brief Method to set FM scanned at least once status in parent.
     * @param isFmScanned : FM scanned or not.
     */
    public void setFmScannedStatus(boolean isFmScanned) {
        Fragment fragment = getParentFragment();
        if (fragment instanceof BrowseMultiPaneHorizontalFragment) {
            ((BrowseMultiPaneHorizontalFragment) fragment).setFmScannedStatus(isFmScanned);
        }
    }

    /**
     * @brief Method to show last visible fragment.
     * @param lastFragment : Last fragment loaded in browse for AM/FM.
     */
    private void loadRadioBrowseLastView(int lastFragment) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_FRAGMENT_LAST_FRAGMENT, lastFragment);
        switch (lastFragment) {
            case RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT:
                replaceRadioBrowseSelectorFragment();
                break;

            case RadioConstants.LastModeBrowseFragment.RADIO_SCAN_FRAGMENT:
                getSortLastMode();
                radioScanSelected(false);
                break;

            case RadioConstants.LastModeBrowseFragment.RADIO_PRESETMANAGER_FRAGMENT:
                radioPresetSelected();
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid last fragment");
                break;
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
     * Get radio band mode.
     *
     * @return the band mode
     */
    public int getBandMode() {
        return mBandMode;
    }

    /**
     * Set radio band mode.
     *
     * @param bandMode the band mode
     */
    public void setBandMode(int bandMode) {
        this.mBandMode = bandMode;
    }

    /**
     * Get fm2 presence.
     *
     * @return the fm 2 presence
     */
    public int getFm2Presence() {
        return mFm2Presence;
    }

    /**
     * Set fm 2 presence.
     *
     * @param fm2Presence the fm 2 presence
     */
    public void setFm2Presence(int fm2Presence) {
        this.mFm2Presence = fm2Presence;
    }

    /**
     * @brief Method to add BankScroller Fragment
     */
    private void addBankScrollFragment() {
        TraceLog.entryLog();
        if (mCategoryList != null && isAdded()) {
            loadCategoryList();
            FragmentManager fragmentManager = getChildFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mBankFragment = BankScroller.getInstance(mCategoryList,
                    "app_grp_vtl_arr_bt_bg", "app_grp_vtl_arr_start_bt_bg",
                    "app_grp_vtl_arr_end_bt_bg");
            fragmentTransaction.replace(R.id.linear_layout_radio_browse_multi_pane_horizontal_container_left,
                    mBankFragment);
            fragmentTransaction.commitAllowingStateLoss();
        }

        mBankFragment.setClickListener(new BankScroller.ItemClickListener() {
            @Override
            public void onItemClick(String item) {

            }

            @Override
            public void onItemClick(String item, int index) {
                int newSortMode = mSortMode;
                // Handles click here
                switch (item) {
                    case MediaStringConstants.RADIO_BROWSE_REFRESH:
                        if (!mRadioRefreshSelected) {
                            mRadioPresetSelected = false;
                            mRadioScanSelected = false;
                            mRadioRefreshSelected = true;
                            radioRefreshSelected();
                        }
                        break;
                    case MediaStringConstants.RADIO_BROWSE_ALL_STATIONS:
                    case MediaStringConstants.RADIO_BROWSE_SCAN:
                    case MediaStringConstants.RADIO_STATION_SORT_BY_FREQUENCY:
                    case MediaStringConstants.RADIO_STATION_SORT_BY_STRENGTH:
                        if (item.equalsIgnoreCase(MediaStringConstants.RADIO_STATION_SORT_BY_FREQUENCY)) {
                            newSortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;
                        } else if (item.equalsIgnoreCase(MediaStringConstants.RADIO_STATION_SORT_BY_STRENGTH)) {
                            newSortMode = RadioConstants.SORT_MODE.SORT_MODE_SIGNALSTRENGTH;
                        } else {
                            TraceLog.log(Log.INFO, TAG, "Scan or All station selected");
                        }
                        if (!mRadioScanSelected || mSortMode != newSortMode) {
                            mRadioRefreshSelected = false;
                            mRadioPresetSelected = false;
                            mRadioScanSelected = true;
                            mSortMode = newSortMode;
                            radioScanSelected(true);
                        }
                        break;
                    case MediaStringConstants.RADIO_BROWSE_ALL_PRESETS:
                        if (!mRadioPresetSelected) {
                            mRadioRefreshSelected = false;
                            mRadioScanSelected = false;
                            mRadioPresetSelected = true;
                            radioPresetSelected();
                        }
                        break;
                    default:
                        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Default bank scroll item click");
                }
            }
        });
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
     * @brief Method to add categories to list for bank scroll items.
     */
    private void loadCategoryList() {
        TraceLog.entryLog();
        mCategoryList.clear();
        if (getBandMode() == RadioConstants.Band.BAND_FM
                && getFm2Presence() == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
            int marketArea = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getMarketArea();
            mLogUtility.info(DabHmiLogIds.RBMPHF_LOAD_CATEGORY_COUNTRCODE, marketArea);
            TraceLog.log(Log.INFO, TAG, "loadCategoryList marketArea: " + marketArea);
            mCategoryList.add(MediaStringConstants.RADIO_BROWSE_ALL_STATIONS);
            mCategoryList.add(MediaStringConstants.RADIO_BROWSE_ALL_PRESETS);
        } else {
            mCategoryList.add(MediaStringConstants.RADIO_BROWSE_SCAN);
            mCategoryList.add(MediaStringConstants.RADIO_BROWSE_ALL_PRESETS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get last sort mode.
     */
    private void getSortLastMode() {
        TraceLog.entryLog();
        if (getBandMode() == RadioConstants.Band.BAND_AM) {
            mSortMode = MediaUtils.getAmStationSortTypeLastMode();
        } else if (getBandMode() == RadioConstants.Band.BAND_FM) {
            mSortMode = MediaUtils.getFmStationSortTypeLastMode();
        } else {
            TraceLog.log(Log.INFO, TAG, "Not a radio source");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief check scan fragment availability.
     * @param fragment : fragment.
     * @return boolean : Returns true if fragment is available and visible.
     */
    public boolean checkFragmentAvailability(Fragment fragment) {
        TraceLog.entryLog();
        boolean result = false;
        if (fragment instanceof MediaFragment
                && (((MediaFragment) fragment).getCurrentTabIndex() == MediaConstants.TabIndex.BROWSE)) {
            result = true;
        }
        TraceLog.log(Log.INFO, TAG, "checkFragmentAvailability Radio multi pane result : "
                + result);
        TraceLog.exitLog();
        return result;
    }
}