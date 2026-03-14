/**
 * @file      SiriusxmBrowseSinglePaneFragment.java
 * @brief     Fragment class used to show Browse list of siriusXm.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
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
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmBrowsePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmBrowsePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPresetManagerFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LoadCategory;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LoadSubCategory;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.SiriusBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for SiriusxmBrowseSinglePaneFragment class.
 *        This class contains the Browse list of siriusXm.
 *        and also extends BrowseFragment class.
 */
public class SiriusxmBrowseSinglePaneFragment extends SiriusxmBrowseFragment implements LoadSubCategory,
        SiriusBrowseStateChangeNotification, LoadCategory, IRadioBrowseStateChangeNotification {

    /**
     * Variable to initialise fragment parameter.
     */
    private static final String CATEGORY_NAME = "param";

    /**
     * Variable for keeping SiriusxmSubCategoryFragment instance
     */
    private SiriusxmSubCategoryFragment mSiriusxmSubCategoryFragment;

    /**
     * Variable for keeping SiriusxmSubCategoryFragment instance
     */
    private SiriusxmSportsSubCategoryLiveSportsFragment mSiriusxmSportsSubCategoryLiveSportsFragment;

    /**
     * Variable for keeping SiriusxmSuperCategoryFragment instance
     */
    private SiriusxmSuperCategoryFragment mSiriusxmSuperCategoryFragment;

    /**
     * Variable for keeping SiriusxmCategoryFragment instance
     */
    private SiriusxmCategoryFragment mSiriusxmCategoryFragment;

    /**
     * Variable for keeping SiriusxmForYouFragment instance
     */
    private  SiriusxmForYouFragment  mSiriusxmForYouFragment;

    /**
     * Variable for keeping ISiriusxmBrowsePresenter instance.
     */
    private ISiriusxmBrowsePresenter mSiriusxmBrowsePresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store instance of RadioPresetManagerFragment.
     */
    private RadioPresetManagerFragment mRadioPresetManagerFragment;

    /**
     * @brief Default Constructor for SiriusxmBrowseSinglePaneFragment fragment.
     */
    public SiriusxmBrowseSinglePaneFragment() {
    }

    /**
     * @brief Constructor for SiriusxmBrowseSinglePaneFragment fragment.
     */
    @SuppressLint("ValidFragment")
    public SiriusxmBrowseSinglePaneFragment(ISiriusXmBrowseLastMode lastMode) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmBrowsePresenter = new SiriusxmBrowsePresenterImpl(this);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_DETAILS, "SiriusxmBrowseSinglePaneFragment "
                + "ISiriusXmBrowseLastMode lastMode");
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
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_siriusxm_browse_single_pane, container, false);
        loadSuperCategoryFragment();
        TraceLog.exitLog();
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
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BROWSE_FRAGMENT_LOAD_FOR_YOU,
                    "fragment name" + fm.getBackStackEntryAt(i).getName());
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
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_DETAILS, "SiriusxmBrowseSinglePaneFragment "
                + "onResume called");
        if (mSiriusxmBrowsePresenter != null && mSiriusxmBrowsePresenter.getSxmNotificationScreen() != null
                && mSiriusxmBrowsePresenter.getSxmNotificationScreen()
                .equals(SiriusxmConstants.Screen.RECOMMENDED)) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_DETAILS, "SiriusxmBrowseSinglePaneFragment "
                    + "getSxmNotificationScreen() != null called");
            removeBackgroundImage();
            loadForYouFragment(SiriusxmConstants.SXM_FOR_YOU);
            mSiriusxmBrowsePresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Load Sub Category fragment.
     * @param categoryName      : Sub category name
     * @param superCategoryName : Super category name
     */
    @Override
    public void onLoadSubCategory(String categoryName, String superCategoryName) {
        TraceLog.log(Log.INFO, TAG, "onLoadSubCategory is called");
        if (categoryName.equalsIgnoreCase(SiriusxmConstants.TEXT_LIVE_SPORTS)) {
            loadSportsSubLiveSportsCategoryFragment(categoryName, superCategoryName);
        } else {
            loadSubCategoryFragment(categoryName, superCategoryName);
        }
    }

    /**
     * @brief Method to load category fragment.
     */
    public void loadSuperCategoryFragment() {
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mSiriusxmSuperCategoryFragment = new SiriusxmSuperCategoryFragment(this, this);
        fragmentTransaction.replace(R.id.frame_layout_siriusxm_browse_single_pane_container,
                mSiriusxmSuperCategoryFragment);
        fragmentTransaction.commitAllowingStateLoss();
    }

    /**
     * @brief To load Sub category fragment.
     * @param categoryName      : SuperCategory name
     * @param superCategoryName : Category name
     */
    public void loadSubCategoryFragment(String categoryName, String superCategoryName) {
        TraceLog.log(Log.INFO, TAG, "loadSubCategoryFragment is called");
        TraceLog.entryLog();
        if (mSiriusxmSubCategoryFragment == null) {
            mSiriusxmSubCategoryFragment = new SiriusxmSubCategoryFragment();
        }
        mSiriusxmSubCategoryFragment.setName(categoryName, superCategoryName);
        if (isAdded()) {
            mSiriusxmSubCategoryFragment.onPageSelected();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mSiriusxmSubCategoryFragment.setSiriusSwitchTabListener(this);
            fragmentTransaction.add(R.id.frame_layout_siriusxm_browse_single_pane_container,
                    mSiriusxmSubCategoryFragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To load Sports Sub category live sports fragment.
     * @param categoryName : Subcategory name
     * @param superCategoryName   : Super Category name
     */
    public void loadSportsSubLiveSportsCategoryFragment(String categoryName, String superCategoryName) {
        TraceLog.entryLog();
        mSiriusxmSportsSubCategoryLiveSportsFragment = new
                SiriusxmSportsSubCategoryLiveSportsFragment(categoryName, superCategoryName);
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mSiriusxmSportsSubCategoryLiveSportsFragment.setSiriusSwitchTabListener(this);
        mSiriusxmSportsSubCategoryLiveSportsFragment.onPageSelected();
        fragmentTransaction.add(R.id.frame_layout_siriusxm_browse_single_pane_container,
                mSiriusxmSportsSubCategoryLiveSportsFragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Call back method to be invoked when a super category is selected
     * @param superCategoryName       : Super category Name
     */
    @Override
    public void onLoadCategory(String superCategoryName) {
        TraceLog.log(Log.INFO, TAG, "Browse single : onLoadCategory" + superCategoryName);
        TraceLog.entryLog();
        if (superCategoryName.equalsIgnoreCase(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_siriusxm_for_you))) {
            loadForYouFragment(superCategoryName);
        } else if (superCategoryName.equalsIgnoreCase(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.radio_amfm_browse_preset_manager_all_presets))) {
            loadPresetManagerFragment();
        } else {
            loadCategoryFragment(superCategoryName, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To load category fragment when selecting super category from main screen.
     * @param superCategoryName        : SuperCategory name
     * @param mLoadSubCategoryCallback : Subcategory callback
     */
    public void loadCategoryFragment(String superCategoryName, LoadSubCategory mLoadSubCategoryCallback) {
        TraceLog.log(Log.INFO, TAG, "Browse single : loadCategoryFragment" + superCategoryName);
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager
                .findFragmentById(R.id.frame_layout_siriusxm_browse_single_pane_container);
        if (fragment instanceof SiriusxmCategoryFragment) {
            mSiriusxmCategoryFragment.setSuperCategoryName(mLoadSubCategoryCallback, superCategoryName);
            return;
        } else if (mSiriusxmCategoryFragment == null) {
            TraceLog.log(Log.INFO, TAG, "Browse single : loadCategoryFragment null");
            mSiriusxmCategoryFragment = SiriusxmCategoryFragment.newInstance(superCategoryName);
            mSiriusxmCategoryFragment.setSuperCategoryNameAndListener(mLoadSubCategoryCallback, superCategoryName);
        } else {
            Bundle args = new Bundle();
            args.putString(CATEGORY_NAME, superCategoryName);
            mSiriusxmCategoryFragment.setArguments(args);
        }
        mSiriusxmCategoryFragment.setSuperCategoryName(superCategoryName);
        mSiriusxmCategoryFragment.onPageSelected();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.add(R.id.frame_layout_siriusxm_browse_single_pane_container,
                mSiriusxmCategoryFragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
    }

    /**
     * @brief To load category fragment when selecting For you super category from main screen.
     * @param superCategoryName : SuperCategory name
     */
    public void loadForYouFragment(String superCategoryName) {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager
                .findFragmentById(R.id.frame_layout_siriusxm_browse_single_pane_container);
        if (fragment instanceof SiriusxmForYouFragment) {
            return;
        } else {
            if (mSiriusxmForYouFragment == null) {
                mSiriusxmForYouFragment = new SiriusxmForYouFragment();
            }
            mSiriusxmForYouFragment.setSuperCategoryName(superCategoryName);
            mSiriusxmForYouFragment.onPageSelected();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.add(R.id.frame_layout_siriusxm_browse_single_pane_container,
                    mSiriusxmForYouFragment);
            mSiriusxmForYouFragment.setSiriusSwitchTabListener(this);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commitAllowingStateLoss();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BROWSE_FRAGMENT_LOAD_FOR_YOU, "BrowseSinglePaneFragment");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load the preset manager fragment.
     */
    private void loadPresetManagerFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id
                .frame_layout_siriusxm_browse_single_pane_container);
        if (fragment instanceof RadioPresetManagerFragment) {
            return;
        } else {
            mRadioPresetManagerFragment = new RadioPresetManagerFragment();
            mRadioPresetManagerFragment.setRadioSwitchTabListener(this);
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_siriusxm_browse_single_pane_container,
                    mRadioPresetManagerFragment);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commitAllowingStateLoss();
            //Assigning current selected fragment as browse preset fragment
            mSiriusxmBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.PRESET_FRAGMENT);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BROWSE_FRAGMENT_ON_LOAD_CATEGORY, "loadPresetManagerFragment");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reload preset list on tab switching.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded()) {
            onPrePageSelected(mSiriusxmSuperCategoryFragment);
            onPrePageSelected(mSiriusxmCategoryFragment);
            onPrePageSelected(mSiriusxmSubCategoryFragment);
            onPrePageSelected(mSiriusxmSportsSubCategoryLiveSportsFragment);
            onPrePageSelected(mSiriusxmForYouFragment);
            onPrePageSelected(mRadioPresetManagerFragment);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onPageSelected : Fragment is not attached");
        }
        TraceLog.exitLog();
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
        SourceStateInfo stateInfo = mSiriusxmBrowsePresenter.getCurrentSourceState();
        if (stateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM
                && screen.equals(SiriusxmConstants.Screen.RECOMMENDED)) {
            removeBackgroundImage();
            loadForYouFragment(SiriusxmConstants.SXM_FOR_YOU);
            mSiriusxmBrowsePresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
        }
        TraceLog.exitLog();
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
}