/**
 * @file        DabBrowseSinglePaneFragment.java
 * @brief       This file contains the implementation of the DAB browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowsePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowsePresenterImp;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRadioBrowseLastMode;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPresetManagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for DabBrowseSinglePaneFragment class.
 *        It contains the implementations required to fulfill the fragments of DAB Browse.
 */
public class DabBrowseSinglePaneFragment extends DabBrowseFragment implements IBasePager,
        DabBrowseSelectorFragment.IDabBrowseSelectorListener,
        IRadioBrowseStateChangeNotification, IDabReplaceMethods {

    /**
     * Variable for keeping instance of IRadioBrowsePresenter.
     */
    private IRadioBrowsePresenter mRadioBrowsePresenter;

    /**
     * Variable to store object of DabBrowseAllListFragment.
     */
    private DabBrowseAllListFragment mDabBrowseAllListFragment;

    /**
     * Variable for keeping IDabBrowseLastMode.
     */
    private IRadioBrowseLastMode mDabBrowseLastMode;

    /**
     * Variable to store object of DabBrowseSelectorFragment.
     */
    private DabBrowseSelectorFragment mDabBrowseSelectorFragment;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store DabEnsambleSubListFragment object.
     */
    private DabEnsambleSubListFragment mDabEnsambleSubListFragment;

    /**
     * Variable to store DabGenreChildManagerFragment object.
     */
    private DabGenreChildManagerFragment mDabGenreChildManagerFragment;

    /**
     * Variable to store DabEnsambleListFragment object.
     **/
    private DabEnsambleListFragment mDabEnsambleListFragment;

    /**
     * Variable to store DabGenreManagerFragment object.
     **/
    private DabGenreManagerFragment mDabGenreManagerFragment;

    /**
     * Variable to store instance of RadioPresetManagerFragment.
     */
    private RadioPresetManagerFragment mRadioPresetManagerFragment;

    /**
     * Variable to store DabPresetManagerFragment object.
     **/
    private DabRefreshListFragment mDabRefreshListFragment;



    /**
     * @brief BrowseFragment constructor.
     */
    public DabBrowseSinglePaneFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioBrowsePresenter = new RadioBrowsePresenterImp(this);
        initBaseFragment(mRadioBrowsePresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           : object of LayoutInflater.
     * @param container          : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View              : return view.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment.
        View view = inflater.inflate(R.layout.fragment_dab_browse_single_pane, container, false);
        if (mDabBrowseLastMode != null) {
            loadRadioBrowseLastView(mDabBrowseLastMode.getRadioBrowseLastMode());
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Page selected notification.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_BROWSE_FRAGMENT_ON_PAGE_SELECTED);
        if (mDabBrowseSelectorFragment != null && mDabBrowseSelectorFragment.isAdded()) {
            mDabBrowseSelectorFragment.onPageSelected();
        } else if (mDabEnsambleSubListFragment != null && mDabEnsambleSubListFragment.isAdded()) {
            mDabEnsambleSubListFragment.onPageSelected();
        } else if (mDabGenreChildManagerFragment != null && mDabGenreChildManagerFragment.isAdded()) {
            mDabGenreChildManagerFragment.onPageSelected();
        } else if (mDabBrowseAllListFragment != null && mDabBrowseAllListFragment.isAdded()) {
            mDabBrowseAllListFragment.onPageSelected();
        } else if (mDabEnsambleListFragment != null && mDabEnsambleListFragment.isAdded()) {
            mDabEnsambleListFragment.onPageSelected();
        } else if (mDabGenreManagerFragment != null && mDabGenreManagerFragment.isAdded()) {
            mDabGenreManagerFragment.onPageSelected();
        } else if (mRadioPresetManagerFragment != null && mRadioPresetManagerFragment.isAdded()) {
            mRadioPresetManagerFragment.onPageSelected();
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_BROWSE_FRAGMENT_ON_PAGE_SELECTED, "Fragment is not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Page unselected notification.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_BROWSE_FRAGMENT_ON_PAGE_UNSELECTED_SELECTED, "onPageUnSelected");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify removing station refresh fragment from stack.
     */
    @Override
    public void popFragment(int fragmentId, int clickedPosition) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_BROWSE_POP_FRAGMENT, fragmentId);
        if (getFragmentManager() != null) {
            int backStackCount = getFragmentManager().getBackStackEntryCount();
            if (backStackCount > 0) {
                mDabBrowseLastMode.setRadioBrowseLastMode(fragmentId);
            } else if (fragmentId == RadioConstants.LastModeBrowseFragment.RADIO_DAB_GENRE_FRAGMENT) {
                dabGenreSelected(clickedPosition);
            } else if (fragmentId == RadioConstants.LastModeBrowseFragment.RADIO_DAB_ENSAMBLE_FRAGMENT) {
                dabEnsambleSelected(clickedPosition);
            } else {
                replaceDabBrowseSelectorFragment();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getFragmentManager() is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set IDabBrowseLastMode instance.
     * @param lastMode : Instance of IDabBrowseLastMode.
     */
    public void setRadioBrowseLastMode(IRadioBrowseLastMode lastMode) {
        mDabBrowseLastMode = lastMode;
    }

    /**
     * @brief Method to replace the dab preset fragment.
     */
    @Override
    public void dabPresetSelected() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        if (mRadioPresetManagerFragment == null) {
            mRadioPresetManagerFragment = new RadioPresetManagerFragment();
        }
        mRadioPresetManagerFragment.setRadioSwitchTabListener(this);
        fragmentTransaction.replace(R.id.linear_layout_dab_browse_single_pane_container,
                mRadioPresetManagerFragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
        mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_PRESETMANAGER_FRAGMENT);
        // Assigning current selected fragment as browse preset fragment
        mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.PRESET_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the all station list fragment.
     */
    @Override
    public void dabAllSelected() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        if (mDabBrowseAllListFragment == null) {
            mDabBrowseAllListFragment = new DabBrowseAllListFragment();
        }
        mDabBrowseAllListFragment.setDabSwitchTabListener(this);
        fragmentTransaction.replace(R.id.linear_layout_dab_browse_single_pane_container, mDabBrowseAllListFragment);
        fragmentTransaction.commitAllowingStateLoss();
        mDabBrowseLastMode.setRadioBrowseLastMode(
                RadioConstants.LastModeBrowseFragment.RADIO_DAB_ALL_STATIONS_FRAGMENT);
        // Assigning current selected fragment as browse scan fragment
        mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.SCAN_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the dab Genre fragment.
     * @param clickedPosition : Clicked position
     */
    @Override
    public void dabGenreSelected(int clickedPosition) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt("clicked_position", clickedPosition);
        if (mDabGenreManagerFragment == null) {
            mDabGenreManagerFragment = new DabGenreManagerFragment();
        }
        mDabGenreManagerFragment.setArguments(bundle);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mDabGenreManagerFragment.setDabSwitchTabListener(this);
        fragmentTransaction.replace(R.id.linear_layout_dab_browse_single_pane_container, mDabGenreManagerFragment);
        mDabGenreManagerFragment.setRadioBrowseLastMode(this);
        fragmentTransaction.commitAllowingStateLoss();
        mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        // Assigning current selected fragment as browse preset fragment
        mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.GENRE_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the dab ensemble fragment.
     * @param clickedPosition : Clicked position
     */
    @Override
    public void dabEnsambleSelected(int clickedPosition) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt("clicked_position", clickedPosition);
        if (mDabEnsambleListFragment == null) {
            mDabEnsambleListFragment = new DabEnsambleListFragment();
        }
        mDabEnsambleListFragment.setArguments(bundle);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mDabEnsambleListFragment.setDabSwitchTabListener(this);
        fragmentTransaction.replace(R.id.linear_layout_dab_browse_single_pane_container, mDabEnsambleListFragment);
        mDabEnsambleListFragment.setRadioBrowseLastMode(this);
        fragmentTransaction.commitAllowingStateLoss();
        mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        // Assigning current selected fragment as browse preset fragment
        mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.ENSEMBLE_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the dab ensamble fragment.
     */
    @Override
    public void dabRefreshListSelected() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        if (mDabRefreshListFragment == null) {
            mDabRefreshListFragment = new DabRefreshListFragment();
        }
        fragmentTransaction.replace(R.id.linear_layout_dab_browse_single_pane_container, mDabRefreshListFragment);
        mDabRefreshListFragment.setDabSwitchTabListener(this);
        mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        fragmentTransaction.commitAllowingStateLoss();
        mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.REFRESH_LIST_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add DabGenreChildManagerFragment to view.
     * @param position : Clicked position.
     * @param genreName : Genre name
     */
    @Override
    public void replaceGenreChildListFragment(int position, String genreName) {
        TraceLog.entryLog();
        if (mDabGenreChildManagerFragment == null) {
            mDabGenreChildManagerFragment = new DabGenreChildManagerFragment();
        }
        Bundle bundle = new Bundle();
        bundle.putInt("position", position);
        bundle.putString("genreName", genreName);
        mDabGenreChildManagerFragment.setArguments(bundle);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mDabGenreChildManagerFragment.setDabSwitchTabListener(this);
        fragmentTransaction.replace(R.id.linear_layout_dab_browse_single_pane_container, mDabGenreChildManagerFragment);
        fragmentTransaction.commitAllowingStateLoss();
        mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_DAB_GENRE_FRAGMENT);
        // Assigning current selected fragment as browse preset fragment
        mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.GENRE_CHILD_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add DabEnsambleSubListFragment to view.
     * @param position  : Clicked position.
     * @param ensembleName : Ensemble name
     */
    public void replaceEnsambleSubListFragment(int position, String ensembleName) {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction;
        fragmentTransaction = getChildFragmentManager().beginTransaction();
        if (mDabEnsambleSubListFragment == null) {
            mDabEnsambleSubListFragment = new DabEnsambleSubListFragment();
        }
        Bundle bundle = new Bundle();
        bundle.putInt(MediaConstants.BrowseBundleKey.POSITION, position);
        bundle.putString(MediaConstants.BrowseBundleKey.ENSEMBLE_NAME, ensembleName);
        mDabEnsambleSubListFragment.setArguments(bundle);
        mDabEnsambleSubListFragment.setDabSwitchTabListener(this);
        fragmentTransaction.replace(R.id.linear_layout_dab_browse_single_pane_container, mDabEnsambleSubListFragment);
        fragmentTransaction.commitAllowingStateLoss();
        mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_DAB_ENSAMBLE_FRAGMENT);
        // Assigning current selected fragment as browse preset fragment
        mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.ENSEMBLE_CHILD_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show last visible fragment.
     * @param lastFragment : Last fragment loaded in browse for DAB.
     */
    private void loadRadioBrowseLastView(int lastFragment) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "loadRadioBrowseLastView lastFragment:" + lastFragment);
        mLogUtility.info(DabHmiLogIds.DAB_BROWSE_FRAGMENT_LAST_FRAGMENT, lastFragment);
        switch (lastFragment) {
            case RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT:
                replaceDabBrowseSelectorFragment();
                break;

            case RadioConstants.LastModeBrowseFragment.RADIO_PRESETMANAGER_FRAGMENT:
                dabPresetSelected();
                break;

            case RadioConstants.LastModeBrowseFragment.RADIO_DAB_GENRE_FRAGMENT:
                dabGenreSelected(RadioConstants.INVALID_VALUE);
                break;

            case RadioConstants.LastModeBrowseFragment.RADIO_DAB_ENSAMBLE_FRAGMENT:
                dabEnsambleSelected(RadioConstants.INVALID_VALUE);
                break;

            case RadioConstants.LastModeBrowseFragment.RADIO_DAB_ALL_STATIONS_FRAGMENT:
                dabAllSelected();
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid last fragment");
                break;
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to add DabBrowseSinglePaneFragment to view.
     */
    private void replaceDabBrowseSelectorFragment() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_REPLACE_BROWSE_FRAGMENT);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        if (mDabBrowseSelectorFragment == null) {
            mDabBrowseSelectorFragment = new DabBrowseSelectorFragment();
        }
        mDabBrowseSelectorFragment.setRadioBrowseSelectorListener(this);
        fragmentTransaction.replace(R.id.linear_layout_dab_browse_single_pane_container, mDabBrowseSelectorFragment);
        fragmentTransaction.commitAllowingStateLoss();
        mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        TraceLog.exitLog();
    }


}
