/**
 * @file      SiriusxmBrowseMultiPaneHorizontalFragment.java
 * @brief     Fragment class used to show multipane browse list of siriusXm.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhijith D
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmBrowsePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmBrowsePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPresetManagerFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LoadCategory;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LoadSubCategory;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.SiriusBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller.BankScroller;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief   Implementation for SiriusxmBrowseMultiPaneHorizontalFragment class.
 *          SiriusxmBrowseMultiPaneHorizontalFragment contains the implementations for showing multipane
 *          of SiriusXm Browse.
 */
public class SiriusxmBrowseMultiPaneHorizontalFragment extends SiriusxmBrowseFragment implements LoadSubCategory,
        SiriusBrowseStateChangeNotification, LoadCategory, IRadioBrowseStateChangeNotification {
    /**
     * Variable for keeping SiriusxmBankscroller fragment tag..
     */
    public static final String SXM_BANK_SCROLLER = "SxmBankScroller";

    /**
     * Variable for keeping SiriusxmSubCategoryFragment instance.
     */
    private SiriusxmSubCategoryFragment mSiriusxmSubCategoryFragment;

    /**
     * Variable for keeping SiriusxmCategoryFragment instance.
     */
    private SiriusxmCategoryFragment mSiriusxmCategoryFragment;

    /**
     * Variable for keeping SiriusxmSportsSubCategoryLiveSportsFragment instance.
     */
    private SiriusxmSportsSubCategoryLiveSportsFragment mSiriusSportsSubCategoryLiveSportsFragment;

    /**
     * Variable for keeping SiriusxmForYouFragment instance.
     */
    private SiriusxmForYouFragment mSiriusxmForYouFragment;

    /**
     * Variable for keeping ISiriusxmBrowsePresenter instance.
     */
    private ISiriusxmBrowsePresenter mSiriusxmBrowsePresenter;

    /**
     * List to store object of SuperCategoryInfo.
     */
    private List<CategoryInfo> mSuperCategoryInfoList = new ArrayList<>();

    /**
     * List to store string array of super category.
     */
    private ArrayList<String> mSuperCategoryNameList = new ArrayList<>();

    /**
     * List to store object of bank scroller.
     */
    private BankScroller mBankScrollerFragment;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store instance of RadioPresetManagerFragment.
     */
    private RadioPresetManagerFragment mRadioPresetManagerFragment;

    /**
     * @brief Constructor for SiriusxmBrowseSinglePaneFragment fragment.
     */
    @SuppressLint("ValidFragment")
    public SiriusxmBrowseMultiPaneHorizontalFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmBrowsePresenter = new SiriusxmBrowsePresenterImpl(this);
        initBaseFragment(mSiriusxmBrowsePresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           : Object of LayoutInflater.
     * @param container          : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return View : Object of Sirius browse View.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        addForYouTile();
        if (mSiriusxmBrowsePresenter != null) {
            mSuperCategoryInfoList.addAll(mSiriusxmBrowsePresenter
                    .getSuperCategoryList(MediaConstants.INDEX_ONE));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "onCreateView: SiriusxmBrowsePresenter is null");
        }
        addPresetTile();
        View view =  inflater.inflate(R.layout.fragment_siriusxm_browse_multi_pane_horizontal,
                container, false);
        loadBankScrollerFragment();
        loadForYouFragment(SiriusxmConstants.SXM_FOR_YOU);
        return view;
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        FragmentManager fm = getChildFragmentManager();
        for (int i = fm.getBackStackEntryCount() - 1; i >= 0; i--) {
            TraceLog.log(Log.INFO, TAG, "fragment name" + fm.getBackStackEntryAt(i).getName());

            if (fm.getBackStackEntryAt(i) != null
                    && fm.getBackStackEntryAt(i).getName() != null
                    && ("category".equalsIgnoreCase(fm.getBackStackEntryAt(i).getName())
                    || "subcategory".equalsIgnoreCase(fm.getBackStackEntryAt(i).getName()))) {

                fm.popBackStack();
            }
        }
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "onResume "
                + "SiriusxmBrowseMultiPaneHorizontalFragment");
        if (mSiriusxmBrowsePresenter != null && mSiriusxmBrowsePresenter.getSxmNotificationScreen() != null
                && mSiriusxmBrowsePresenter.getSxmNotificationScreen()
                .equals(SiriusxmConstants.Screen.RECOMMENDED)) {
            removeBackgroundImage();
            loadForYouFragment(SiriusxmConstants.SXM_FOR_YOU);
            mSiriusxmBrowsePresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (getActivity() != null) {
            TraceLog.log(Log.INFO, TAG, "onDestroyView: Activity FM : " + getActivity().getSupportFragmentManager()
                    + "Fragment FM : " + getFragmentManager());
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction;
            Fragment fragmentBankScroller = fragmentManager.findFragmentByTag(SXM_BANK_SCROLLER);
            if (fragmentBankScroller != null) {
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.remove(fragmentBankScroller);
                fragmentTransaction.commitAllowingStateLoss();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_MULTI_PANE_BROWSE_FRAGMENT_TAG_NULL);
                TraceLog.log(Log.INFO, TAG, "fragmentBankScroller is null");
            }

            Fragment fragmentChannelList = fragmentManager.findFragmentByTag(SiriusXmConstants.SUB_CATEGORY);
            if (fragmentChannelList != null) {
                fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.remove(fragmentChannelList);
                fragmentTransaction.commitAllowingStateLoss();
            } else {
                TraceLog.log(Log.INFO, TAG, "fragmentChannelList is null");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_MULTIPANE_BROWSE_FRAGMENT_TAG_NULL);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_MULTI_PANE_BROWSE_FRAGMENT_CONTEXT_NULL);
            TraceLog.log(Log.INFO, TAG, "Fragment Context is null");
        }
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mSiriusxmForYouFragment = null;
        mSiriusxmSubCategoryFragment = null;
        mSiriusxmCategoryFragment = null;
        mSiriusxmBrowsePresenter = null;
        mRadioPresetManagerFragment = null;
    }

    /**
     * @brief Method to Load Sub Category fragment.
     * @param categoryName      : Sub category name
     * @param superCategoryName : Super category name
     */
    @Override
    public void onLoadSubCategory(String categoryName, String superCategoryName) {
        if (categoryName.equalsIgnoreCase(SiriusxmConstants.TEXT_LIVE_SPORTS)) {
            loadSportsSubLiveSportsCategoryFragment(categoryName, superCategoryName);
        } else {
            loadSubCategoryFragment(categoryName, superCategoryName);
        }
    }

    /**
     * @brief To load Sub category fragment.
     * @param categoryName      : SuperCategory name
     * @param superCategoryName : Category name
     */
    public void loadSubCategoryFragment(String categoryName, String superCategoryName) {

        if (mSiriusxmSubCategoryFragment == null) {
            mSiriusxmSubCategoryFragment = new SiriusxmSubCategoryFragment();
        }
        mSiriusxmSubCategoryFragment.setName(categoryName, superCategoryName);
        if (!mSiriusxmSubCategoryFragment.isVisible()) {
            mSiriusxmSubCategoryFragment.onPageSelected();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mSiriusxmSubCategoryFragment.setSiriusSwitchTabListener(this);
            fragmentTransaction.replace(R.id.frame_layout_root_container,
                    mSiriusxmSubCategoryFragment, SiriusXmConstants.SUB_CATEGORY);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commitAllowingStateLoss();
        }
    }

    /**
     * @brief To load Sports Sub category live sports fragment.
     * @param subCategoryName : Subcategory name
     * @param categoryName    : Category name
     */
    public void loadSportsSubLiveSportsCategoryFragment(String subCategoryName, String categoryName) {
        mSiriusSportsSubCategoryLiveSportsFragment = new
                SiriusxmSportsSubCategoryLiveSportsFragment(subCategoryName, categoryName);
        if (mSiriusxmBrowsePresenter != null) {
            mSiriusxmBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_LIVESPORTS_FRAGMENT);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "loadSportsSubLiveSportsCategoryFragment:SiriusxmBrowsePresenter is null");
        }
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mSiriusSportsSubCategoryLiveSportsFragment.setSiriusSwitchTabListener(this);
        fragmentTransaction.replace(R.id.frame_layout_root_container, mSiriusSportsSubCategoryLiveSportsFragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
    }

    /**
     * @brief Call back method to be invoked when a super category is selected
     * @param superCategoryName       : Super category Name
     */
    @Override
    public void onLoadCategory(String superCategoryName) {
        if (superCategoryName.equalsIgnoreCase(SiriusxmConstants.SXM_FOR_YOU)) {
            loadForYouFragment(superCategoryName);
        } else {
            loadCategoryFragment(superCategoryName, this);
        }
    }

    /**
     * @brief To load category fragment when selecting super category from main screen.
     * @param superCategoryName        : SuperCategory name
     * @param mLoadSubCategoryCallback : Subcategory callback
     */
    public void loadCategoryFragment(String superCategoryName, LoadSubCategory mLoadSubCategoryCallback) {
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager
                .findFragmentById(R.id.linear_layout_sxm_browse_multi_pane_horizontal_container_right);
        if (fragment instanceof SiriusxmCategoryFragment) {
            if (mSiriusxmCategoryFragment != null) {
                mSiriusxmCategoryFragment.setSuperCategoryName(mLoadSubCategoryCallback, superCategoryName);
                mSiriusxmCategoryFragment.onPageSelected();
            }
            return;
        } else {
            if (mSiriusxmCategoryFragment == null) {
                mSiriusxmCategoryFragment =  SiriusxmCategoryFragment.newInstance(superCategoryName);
                mSiriusxmCategoryFragment.setSuperCategoryNameAndListener(mLoadSubCategoryCallback, superCategoryName);
            }
            mSiriusxmCategoryFragment.setSuperCategoryName(superCategoryName);
            mSiriusxmCategoryFragment.onPageSelected();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.linear_layout_sxm_browse_multi_pane_horizontal_container_right,
                    mSiriusxmCategoryFragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commitAllowingStateLoss();
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_BROWSE_FRAGMENT_ON_LOAD_CATEGORY);
    }

    /**
     * @brief To load category fragment when selecting For you super category from main screen.
     * @param superCategoryName : SuperCategory name
     */
    public void loadForYouFragment(String superCategoryName) {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id
                .linear_layout_sxm_browse_multi_pane_horizontal_container_right);
        if (fragment instanceof SiriusxmForYouFragment) {
            return;
        } else {
            if (mSiriusxmForYouFragment == null) {
                mSiriusxmForYouFragment = new SiriusxmForYouFragment();
            }
            mSiriusxmForYouFragment.setSuperCategoryName(superCategoryName);
            mSiriusxmForYouFragment.onPageSelected();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id
                    .linear_layout_sxm_browse_multi_pane_horizontal_container_right, mSiriusxmForYouFragment);
            mSiriusxmForYouFragment.setSiriusSwitchTabListener(this);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commitAllowingStateLoss();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BROWSE_FRAGMENT_LOAD_FOR_YOU, "BrowseMultiPaneHorizontalFragment");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reload preset list on tab switching.
     */
    public void onPageSelected() {
        if (isAdded()) {
            if (mSiriusxmCategoryFragment != null) {
                onPrePageSelected(mSiriusxmCategoryFragment);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "SiriusxmCategoryFragment is null");
            }
            if (mSiriusxmSubCategoryFragment != null) {
                onPrePageSelected(mSiriusxmSubCategoryFragment);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "SiriusxmSubCategoryFragment is null");
            }
            if (mSiriusxmForYouFragment != null) {
                onPrePageSelected(mSiriusxmForYouFragment);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "SiriusxmForYouFragment is null");
            }
            onPrePageSelected(mSiriusSportsSubCategoryLiveSportsFragment);
            onPrePageSelected(mRadioPresetManagerFragment);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onPageSelected : Fragment is not attached");
        }
    }

    /**
     * @brief Method to reload preset list on tab switching.
     * @param fragment : Instance of MediaBaseFragment.
     */
    private void onPrePageSelected(MediaBaseFragment fragment) {
        if (fragment != null && fragment.isAdded()) {
            fragment.onPageSelected();
        }
    }

    /**
     * @brief Method to notify sxm screen navigation event.
     * @param screen : Screen name.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        if (mSiriusxmBrowsePresenter != null) {
            SourceStateInfo stateInfo = mSiriusxmBrowsePresenter.getCurrentSourceState();
            if (stateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM
                    && screen.equals(SiriusxmConstants.Screen.RECOMMENDED)) {
                removeBackgroundImage();
                loadForYouFragment(SiriusxmConstants.SXM_FOR_YOU);
                mSiriusxmBrowsePresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "sxmScreenNavigationEvent: SiriusxmBrowsePresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify sxm super category list.
     * @param superCategoryInfo : List of CategoryInfo.
     */
    @Override
    public void onNotifyBrowseSuperCategoryList(List<CategoryInfo> superCategoryInfo) {
        if (getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            addForYouTile();
            mSuperCategoryInfoList.addAll(superCategoryInfo);
            addPresetTile();
            loadBankScrollerFragment();
        }
    }

    /**
     * @brief Callback method when service is ready.
     * @param serviceStatus : Service state.
     */
    @Override
    public void onNotifyServiceReady(int serviceStatus) {
        if (getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            int serviceState = serviceStatus;
            mSuperCategoryInfoList.clear();
            if (mSiriusxmBrowsePresenter != null) {
                mSuperCategoryInfoList.addAll(mSiriusxmBrowsePresenter.getSuperCategoryList(serviceState));
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "onNotifyServiceReady: SiriusxmBrowsePresenter is null");
            }
        }
    }

    /**
     * @brief Method to remove now playing background image.
     */
    public void removeBackgroundImage() {
        TraceLog.entryLog();
        if (isAdded() && getContext() != null) {
            ((MediaMainActivity) getContext()).updateAlbumArtWithDelay(null);
        }
        TraceLog.exitLog();
    }

    /**
     *@brief Method to get the screen size.
     */
    public int getScreenSize() {
        return ScreenResolution.getInstance(getContext()).getScreenSize();
    }

    /**
     * @brief Method for loading bank scroller fragment.
     */
    private void loadBankScrollerFragment() {
        TraceLog.entryLog();
        mSuperCategoryNameList.clear();
        boolean isUpdateReceived;
        for (CategoryInfo categoryInfo : mSuperCategoryInfoList) {
            mSuperCategoryNameList.add(categoryInfo.getName());
        }
        FragmentManager fragmentManager = getChildFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        if (mSiriusxmBrowsePresenter != null) {
            isUpdateReceived = mSiriusxmBrowsePresenter.getIsChannelUpdated();
            String superCategoryName = mSiriusxmBrowsePresenter.getSuperCategoryName();
            if (isUpdateReceived && superCategoryName != null && !superCategoryName.isEmpty()) {
                TraceLog.log(Log.INFO, TAG, "onNotifyBrowseSuperCategoryList not empty"
                        + "superCategoryName" + superCategoryName);
                boolean isSuperCategoryAvailable = false;
                checkSuperCategoryName(superCategoryName, isSuperCategoryAvailable);
            } else {
                initializeBankScroller(MediaConstants.CONST_ZERO);
                mSiriusxmBrowsePresenter.setSuperCategoryName(SiriusxmConstants.SXM_FOR_YOU);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "loadBankScrollerFragment: SiriusxmBrowsePresenter is null");
        }
        fragmentTransaction.replace(R.id.linear_layout_sxm_browse_multi_pane_horizontal_container_left,
                mBankScrollerFragment, SXM_BANK_SCROLLER);
        mBankScrollerFragment.setIsStringId(false);
        fragmentTransaction.commitAllowingStateLoss();
        mBankScrollerFragment.setClickListener(new BankScroller.ItemClickListener() {
            @Override
            public void onItemClick(String superCategoryName) {
                if (getContext() != null) {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "Category name : " + superCategoryName);
                    loadSuperCategoryFragment(superCategoryName);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "loadBankScrollerFragment : Context is null");
                }
            }

            @Override
            public void onItemClick(String item, int index) {
                //Method to item click listener.

            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load super category list.
     * @param superCategoryName : stores supercategory name.
     */
    private void loadSuperCategoryFragment(String superCategoryName) {
        if (mSiriusxmBrowsePresenter != null) {
            mSiriusxmBrowsePresenter.setSuperCategoryName(superCategoryName);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "loadSuperCategoryFragment: SiriusxmBrowsePresenter is null");
        }
        if (superCategoryName.equalsIgnoreCase(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_siriusxm_for_you))) {
            loadForYouFragment(superCategoryName);
        } else if (superCategoryName.equalsIgnoreCase(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.radio_amfm_browse_preset_manager_all_presets))) {
            loadPresetManagerFragment();
        } else {
            loadCategoryListFragment(superCategoryName);
        }
    }

    /**
     * Method to check super category name.
     * @param superCategoryName    : stores supercategory name.
     * @param isSuperCategoryAvailable : boolean for checking category name is available or not.
     */

    private void checkSuperCategoryName(String superCategoryName, boolean isSuperCategoryAvailable) {
        for (int i = 0; i < mSuperCategoryNameList.size(); i++) {
            if (superCategoryName.equalsIgnoreCase(mSuperCategoryNameList.get(i))) {
                isSuperCategoryAvailable = true;
                initializeBankScroller(i);
                break;
            }
        }
        if (!isSuperCategoryAvailable) {
            initializeBankScroller(MediaConstants.CONST_ZERO);
            if (mSiriusxmBrowsePresenter != null) {
                mSiriusxmBrowsePresenter.setSuperCategoryName(SiriusxmConstants.SXM_FOR_YOU);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "Foryou recycler is null");
            }
        }
    }

    /**
     * @brief To add for you tile to super category list.
     */
    private void addForYouTile() {
        TraceLog.entryLog();
        mSuperCategoryInfoList.clear();
        CategoryInfo categoryInfoList = new CategoryInfo();
        categoryInfoList.setName(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_siriusxm_for_you));
        mSuperCategoryInfoList.add(categoryInfoList);
        TraceLog.exitLog();
    }

    /**
     * @brief To initialize the bank scroller.
     * @param indexValue : Index of the items in the list.
     */
    private void initializeBankScroller(int indexValue) {
        TraceLog.log(Log.INFO, TAG, "initializeBankScroller called" + indexValue);
        mBankScrollerFragment = BankScroller.getInstance(mSuperCategoryNameList,
                "media_sxm_grp_vtl_arr_bt_bg",
                "media_sxm_grp_vtl_arr_start_bt_bg",
                "media_sxm_grp_vtl_arr_end_bt_bg", indexValue);
    }

    /**
     * @brief Method to load super category list
     */
    private void loadCategoryListFragment(String superCategoryName) {
        loadCategoryFragment(superCategoryName, this);
    }

    /**
     * @brief Method to load the preset manager fragment.
     */
    private void loadPresetManagerFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id
                .linear_layout_sxm_browse_multi_pane_horizontal_container_right);
        if (fragment instanceof RadioPresetManagerFragment) {
            return;
        } else {
            if (mRadioPresetManagerFragment == null) {
                mRadioPresetManagerFragment = new RadioPresetManagerFragment();
            }
            mRadioPresetManagerFragment.setRadioSwitchTabListener(this);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.linear_layout_sxm_browse_multi_pane_horizontal_container_right,
                    mRadioPresetManagerFragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commitAllowingStateLoss();

            boolean isLinearShownStatus = ServiceInterfaceManager.getInstance().getMediaHmiData().getLinearTunerStatus();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_LINEAR_TUNER_SHOWN, isLinearShownStatus);
            // Assigning current selected fragment as browse preset fragment
            if (mSiriusxmBrowsePresenter != null && !isLinearShownStatus) {
                String status = "SiriusxmBrowseMultiPaneHorizontalFragment : loadPresetManagerFragment "
                        + mSiriusxmBrowsePresenter.getCurrentFragment();
                TraceLog.log(Log.INFO, TAG, status);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
                mSiriusxmBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.PRESET_FRAGMENT);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "loadPresetManagerFragment: SiriusxmBrowsePresenter is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add preset item to the list.
     */
    private void addPresetTile() {
        TraceLog.entryLog();
        CategoryInfo categoryInfoList = new CategoryInfo();
        categoryInfoList.setName(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.radio_amfm_browse_preset_manager_all_presets));
        mSuperCategoryInfoList.add(categoryInfoList);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify removing scan fragment from stack
     * @param fragmentId        : Id of fragment to remove from stack
     * @param clickedPosition   : Clicked position
     */
    @Override
    public void popFragment(int fragmentId, int clickedPosition) {
        //Implementation not required.
    }

    /**
     * @brief Method to notify removing scan fragment from stack
     */
    @Override
    public void popScanFragment() {
        //Implementation not required.
    }

    /**
     * @brief Method to notify siriusxm sub category fragment unselected.
     */
    public void onPageUnSelected() {
        TraceLog.log(Log.INFO, TAG, "SiriusxmBrowseMultiPaneHorizontalFragment :onPageUnSelected");
        if (mSiriusxmSubCategoryFragment != null && mSiriusxmSubCategoryFragment.isAdded()) {
            mSiriusxmSubCategoryFragment.onPageUnSelected();
        }
    }
}