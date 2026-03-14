/**
 * @file        DabBrowseMultiPaneHorizontalFragment.java
 * @brief       This file contains the implementation of multipane horizontal
 *              fragment of dab browse fragments
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Harish KumarK
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowsePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowsePresenterImp;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRadioBrowseLastMode;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPresetManagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller.BankScroller;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;


public class DabBrowseMultiPaneHorizontalFragment extends DabBrowseFragment implements IBasePager,
        DabBrowseSelectorFragment.IDabBrowseSelectorListener,
        IRadioBrowseStateChangeNotification, IDabReplaceMethods, IDabSetBankScrollButtonSelected {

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
     * Variable to store instance of Bankscroller.
     */
    private BankScroller mBankFragment;

    /**
     * Variable to store Category List
     */
    private ArrayList<String> mCategoryList = new ArrayList<>();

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
     * Variable to store RadioPresetManagerFragment object.
     **/
    private RadioPresetManagerFragment mRadioPresetManagerFragment;

    /**
     * Variable to store DabPresetManagerFragment object.
     **/
    private DabRefreshListFragment mDabRefreshListFragment;

    /**
     * Container for the BrowseCategoryView fragment.
     */
    private LinearLayout mBrowseBankScrollView;

    /**
     * Container for the ParentBrowseCategoryView fragment.
     */
    private LinearLayout mParentBrowseBankScrollView;

    /**
     * View for the top margin.
     */
    private View mView;



    /**
     * @brief BrowseFragment constructor.
     */
    public DabBrowseMultiPaneHorizontalFragment() {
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
        View view = inflater.inflate(R.layout.fragment_dab_browse_multi_pane_horizontal, container, false);
        mBrowseBankScrollView  = view.findViewById(
                R.id.linear_layout_dab_browse_multi_pane_horizontal_container_left);
        mParentBrowseBankScrollView = view.findViewById(
                R.id.parent_linear_layout_dab_browse_multi_pane_horizontal_container_left);
        mView = view.findViewById(R.id.view_multipane);
        if (mDabBrowseLastMode != null) {
            loadRadioBrowseLastView(mDabBrowseLastMode.getRadioBrowseLastMode());
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Page selected notification.
     */
    @Override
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
        if (isAdded() && getActivity() != null) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            if (mRadioPresetManagerFragment == null) {
                mRadioPresetManagerFragment = new RadioPresetManagerFragment();
            }
            mRadioPresetManagerFragment.setRadioSwitchTabListener(this);
            fragmentTransaction.replace(R.id.linear_layout_dab_browse_multi_pane_horizontal_container_right,
                    mRadioPresetManagerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment
                    .RADIO_PRESETMANAGER_FRAGMENT);
            // Assigning current selected fragment as browse preset fragment
            mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.PRESET_FRAGMENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the all station list fragment.
     */
    @Override
    public void dabAllSelected() {
        TraceLog.entryLog();
        if (isAdded() && getActivity() != null) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            if (mDabBrowseAllListFragment == null) {
                mDabBrowseAllListFragment = new DabBrowseAllListFragment();
                mDabBrowseAllListFragment.setIDabSetBankScrollButtonSelectedInstance(this);
            }
            mDabBrowseAllListFragment.setDabSwitchTabListener(this);
            fragmentTransaction.replace(R.id.linear_layout_dab_browse_multi_pane_horizontal_container_right,
                    mDabBrowseAllListFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mDabBrowseLastMode.setRadioBrowseLastMode(
                    RadioConstants.LastModeBrowseFragment.RADIO_DAB_ALL_STATIONS_FRAGMENT);
            // Assigning current selected fragment as browse scan fragment
            if (checkFragmentAvailability(MediaUtils.findFragment(getActivity(),
                    MediaFragment.class.getSimpleName()))) {
                mRadioBrowsePresenter
                        .setCurrentFragment(MediaConstants.FragmentsTag.SCAN_FRAGMENT);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to replace the dab Genre fragment.
     * @param clickedPosition : Clicked position
     */
    @Override
    public void dabGenreSelected(int clickedPosition) {
        TraceLog.entryLog();
        if (isAdded() && getActivity() != null) {
            Bundle bundle = new Bundle();
            bundle.putInt(MediaConstants.BrowseBundleKey.CLICKED_POSITION, clickedPosition);
            if (mDabGenreManagerFragment == null) {
                mDabGenreManagerFragment = new DabGenreManagerFragment();
                mDabGenreManagerFragment.setIDabSetBankScrollButtonSelectedInstance(this);
            }
            mDabGenreManagerFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mDabGenreManagerFragment.setDabSwitchTabListener(this);
            fragmentTransaction.replace(R.id.linear_layout_dab_browse_multi_pane_horizontal_container_right,
                    mDabGenreManagerFragment);
            mDabGenreManagerFragment.setRadioBrowseLastMode(this);
            fragmentTransaction.commitAllowingStateLoss();
            mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
            // Assigning current selected fragment as browse preset fragment
            mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.GENRE_FRAGMENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the dab ensemble fragment.
     * @param clickedPosition : Clicked position
     */
    @Override
    public void dabEnsambleSelected(int clickedPosition) {
        TraceLog.entryLog();
        if (isAdded() && getActivity() != null) {
            Bundle bundle = new Bundle();
            bundle.putInt(MediaConstants.BrowseBundleKey.CLICKED_POSITION, clickedPosition);
            if (mDabEnsambleListFragment == null) {
                mDabEnsambleListFragment = new DabEnsambleListFragment();
            }
            mDabEnsambleListFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mDabEnsambleListFragment.setDabSwitchTabListener(this);
            fragmentTransaction.replace(R.id.linear_layout_dab_browse_multi_pane_horizontal_container_right,
                    mDabEnsambleListFragment);
            mDabEnsambleListFragment.setRadioBrowseLastMode(this);
            fragmentTransaction.commitAllowingStateLoss();
            mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
            // Assigning current selected fragment as browse preset fragment
            mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.ENSEMBLE_FRAGMENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace the dab refresh fragment.
     */
    @Override
    public void dabRefreshListSelected() {
        TraceLog.entryLog();
        if (isAdded() && getActivity() != null) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            if (mDabRefreshListFragment == null) {
                mDabRefreshListFragment = new DabRefreshListFragment();
                mDabRefreshListFragment.setIDabSetBankScrollButtonSelectedInstance(this);
            }
            fragmentTransaction.replace(R.id.linear_layout_dab_browse_multi_pane_horizontal_container_right,
                    mDabRefreshListFragment);
            mDabRefreshListFragment.setDabSwitchTabListener(this);
            mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
            fragmentTransaction.commitAllowingStateLoss();
            mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.REFRESH_LIST_FRAGMENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add DabGenreChildManagerFragment to view.
     * @param position : Clicked position.
     * @param genreName : Genre name
     */
    @Override
    public void replaceGenreChildListFragment(int position, String genreName) {
        mLogUtility.info(DabHmiLogIds.DAB_MULTIPANE_GENRE_SUB_LIST_REPLACE, position);
        TraceLog.entryLog();
        if (isAdded() && getActivity() != null) {
            if (mDabGenreChildManagerFragment == null) {
                mDabGenreChildManagerFragment = new DabGenreChildManagerFragment();
            }
            Bundle bundle = new Bundle();
            bundle.putInt(MediaConstants.BrowseBundleKey.POSITION, position);
            bundle.putString(MediaConstants.BrowseBundleKey.GENRE_NAME, genreName);
            mDabGenreChildManagerFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mDabGenreChildManagerFragment.setDabSwitchTabListener(this);
            fragmentTransaction.replace(R.id.linear_layout_dab_browse_multi_pane_horizontal_container_right,
                    mDabGenreChildManagerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_DAB_GENRE_FRAGMENT);
            // Assigning current selected fragment as browse preset fragment
            mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.GENRE_CHILD_FRAGMENT);
            setBankScrollVisibility(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add DabEnsambleSubListFragment to view.
     * @param position  : Clicked position.
     * @param ensembleName : Ensemble name
     */
    @Override
    public void replaceEnsambleSubListFragment(int position, String ensembleName) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_MULTIPANE_ENSEMBLE_SUB_LIST_REPLACE, position);
        if (isAdded() && getActivity() != null) {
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
            fragmentTransaction.replace(R.id.linear_layout_dab_browse_multi_pane_horizontal_container_right,
                    mDabEnsambleSubListFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment
                    .RADIO_DAB_ENSAMBLE_FRAGMENT);
            // Assigning current selected fragment as browse preset fragment
            mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.ENSEMBLE_CHILD_FRAGMENT);
            setBankScrollVisibility(false);
            // Code to hide the Top bar
            ((MediaMainActivity) getActivity()).enableOrDisableMultipagerTab(false);
        }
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
        addBankScrollFragment();
        mLogUtility.info(DabHmiLogIds.DAB_REPLACE_BROWSE_FRAGMENT);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        if (mDabBrowseSelectorFragment == null) {
            mDabBrowseSelectorFragment = new DabBrowseSelectorFragment();
        }
        mDabBrowseSelectorFragment.setRadioBrowseSelectorListener(this);
        fragmentTransaction.replace(R.id.linear_layout_dab_browse_multi_pane_horizontal_container_right,
                mDabBrowseSelectorFragment);
        fragmentTransaction.commitAllowingStateLoss();
        mDabBrowseLastMode.setRadioBrowseLastMode(RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add BankScroller Fragment
     */
    private void addBankScrollFragment() {
        mCategoryList.clear();
        mCategoryList.add(MediaStringConstants.DAB_BROWSE_ALL_STATION);
        mCategoryList.add(MediaStringConstants.DAB_BROWSE_PRESETS);
        mCategoryList.add(MediaStringConstants.DAB_BROWSE_GENRE);
        mCategoryList.add(MediaStringConstants.DAB_BROWSE_ENSAMBLE);
        mBrowseBankScrollView.setVisibility(View.VISIBLE);

        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();

        mBankFragment =  BankScroller. getInstance(mCategoryList,
                "app_grp_vtl_arr_bt_bg", "app_grp_vtl_arr_start_bt_bg", "app_grp_vtl_arr_end_bt_bg");

        fragmentTransaction.replace(R.id.linear_layout_dab_browse_multi_pane_horizontal_container_left,
                mBankFragment);
        fragmentTransaction.commitAllowingStateLoss();

        mBankFragment.setClickListener(new BankScroller.ItemClickListener() {
            @Override
            public void onItemClick(String item) {
                mLogUtility.info(DabHmiLogIds.DAB_BANK_SCROLLER_SELECTED_ITEM, item);
                TraceLog.log(Log.INFO, TAG, "Selected item: " + item);
                loadDabBrowseSection(item);
            }

            @Override
            public void onItemClick(String item, int index) {
                mLogUtility.info(DabHmiLogIds.DAB_BANK_SCROLLER_SELECTED_ITEM_INDEX, index);
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "Bank scroller click item: " + item + " index: " + index);
                TraceLog.exitLog();
            }
        });
    }

    /**
     * @brief Method to load fragment based on clicks.
     * @param item : Clicked Fragment.
     */
    private void loadDabBrowseSection(String item) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_LOAD_BROWSE_SECTION_ITEM, item);
        switch (item) {
            case MediaStringConstants.DAB_BROWSE_ALL_STATION:
                dabAllSelected();
                break;
            case MediaStringConstants.DAB_BROWSE_PRESETS:
                dabPresetSelected();
                break;
            case MediaStringConstants.DAB_BROWSE_GENRE:
                dabGenreSelected(RadioConstants.INVALID_VALUE);
                break;
            case MediaStringConstants.DAB_BROWSE_ENSAMBLE:
                dabEnsambleSelected(RadioConstants.INVALID_VALUE);
                break;
            case MediaStringConstants.DAB_BROWSE_REFRESH:
                dabRefreshListSelected();
                break;
            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid fragment");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * Method to set the selected bank scroll button index.
     * @param index : Index of selected item.
     */
    @Override
    public void setBankScrollButtonSelected(int index) {
        mLogUtility.info(DabHmiLogIds.DAB_SET_BANK_SCROLL_BUTTON_SELECTED, index);
        mBankFragment.setBankButtonSelected(index);
    }

    /**
     * @brief showHide to set bank scroller visibility.
     * @param showHide : back scroller visibility.
     */
    public void setBankScrollVisibility(boolean showHide) {
        TraceLog.entryLog();
        if (mParentBrowseBankScrollView != null) {
            int visibility = (showHide ? View.VISIBLE : View.GONE);
            mParentBrowseBankScrollView.setVisibility(visibility);
            if (mView != null) {
                mView.setVisibility(visibility);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Check fragment availability.
     * @param fragment : fragment.
     * @return boolean : Returns true if fragment is available and visible.
     */
    public boolean checkFragmentAvailability(Fragment fragment) {
        TraceLog.entryLog();
        boolean result = false;
        if (fragment instanceof MediaFragment
                && (((MediaFragment) fragment).getCurrentTabIndex() == MediaConstants.TabIndex.BROWSE)) {
            result = true;
            TraceLog.log(Log.INFO, TAG, "checkFragmentAvailability DAB Multi pane fragment : " + fragment.toString());
        }
        TraceLog.log(Log.INFO, TAG, "checkFragmentAvailability DAB Multi pane result : " + result);
        TraceLog.log(Log.INFO, TAG, "checkFragmentAvailability DAB Multi pane fragment : " + fragment);
        TraceLog.exitLog();
        return result;
    }


}
