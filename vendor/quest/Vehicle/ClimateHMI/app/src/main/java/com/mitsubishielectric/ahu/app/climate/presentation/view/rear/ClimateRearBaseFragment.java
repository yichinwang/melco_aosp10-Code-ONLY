/**
 * @file        ClimateRearBaseFragment.java
 * @brief       ClimateRearBaseFragment class for the  fragment for Climate Rear base tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.rear;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.components.wl.IWlBasePager;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear.ClimateRearBasePresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Class to provide the base class for the rear page details*/
public class ClimateRearBaseFragment extends Fragment implements IClimateRearBasePage,
        IWlBasePager, ITouchToneListener,  IBasePager  {

    /**
     * Instance of the base pager.
     */
    private IBasePager mIBasePager;

    /**
     * Instance of the base presenter.
     */
    private ClimateRearBasePresenter mBasePresenter;

    /**
     * Instance of the log utility.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the log utility.
     */
    private ScreenConfig mScrConfig;

    /**
     * Instance of rear fragment.
     */
    private ClimateRearFragment mClimateRearFragment;

    /**
     * Instance of rear fragment.
     */
    private ClimateRearOffPage mClimateRearOffPage;

    /**
     * Instance of Frame layout
     */
    private FrameLayout mLayout;

    /**
     * Instance of rear blower fragment.
     */
    private ClimateAlternativeRearBlowerFragment mClimateAlternativeRearBlowerFragment;

    /**
     * Handler for performing tab operation.
     */
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * @breif Default constructor.
     */
    public ClimateRearBaseFragment() {
        mIBasePager = null;
        mScrConfig = ScreenConfig.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @breif Method to get the instance of the fragment. This Method to flow the factory
     *        pattern of data object creation and the required the data of the message to
     *        be passed as parameter.
     * @return Current object.
     */
    public static ClimateRearBaseFragment getNewInstance() {
        ClimateRearBaseFragment page = new ClimateRearBaseFragment();
        Bundle bundle = new Bundle();
        page.setArguments(bundle);
        return page;
    }

    /**
     * @breif Method gets called on the fragment creation.
     * @param savedInstanceState Current activity bundle instance.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mBasePresenter = new ClimateRearBasePresenter(getContext(), this);
        mClimateRearFragment = ClimateRearFragment.newInstance();
        mClimateRearOffPage = ClimateRearOffPage.newInstance();
        mClimateAlternativeRearBlowerFragment = ClimateAlternativeRearBlowerFragment.newInstance();
    }

    /**
     * @breif Method get called on the view creation for the fragment.
     * @param inflater Current inflater for the fragment.
     * @param container Current container of the fragment.
     * @param savedInstanceState Current activity bundle instance.
     * @return
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_rear_base, container, false);
        mLayout = view.findViewById(R.id.rear_base_holder);
        return view;
    }

    /**
     * @breif Method to load the rear climate off page.
     */
    @Override
    public void onResume() {
        super.onResume();
        if (mBasePresenter != null) {
            mBasePresenter.start();
            mBasePresenter.loadInitialDetails();
            mLogUtility.info(Constants.LOG_CLIMATE_REAR_ONRESUME_CALLED, "isVisible: "
                    + isVisible() + ",isAdded: " + isAdded() + ",uservisiblehint: " + getUserVisibleHint());
            TraceLog.log(Log.INFO, Constants.TAG, "onResume isAdded" + isAdded()
                    + " uservisiblehint:" + getUserVisibleHint());
            if (isAdded() && getUserVisibleHint()) {
                mBasePresenter.setClimateVisibility(false);
                mBasePresenter.setRearScreenVisibility(true);
            }
        }
    }

    /**
     *@brief Set a hint to the system about whether this fragment's UI is currently visible
     *     to the user. This hint defaults to true and is persistent across fragment instance
     *     state save and restore.
     * @param isVisibleToUser true if this fragment's UI is currently visible to the user (default),
     *                       false if it is not.
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        mLogUtility.info(Constants.LOG_CLIMATE_REAR_VISIBLEHINT_CALLED, "visible: "
                + isVisibleToUser + ",isResume: " + isResumed());
        TraceLog.log(Log.INFO, Constants.TAG, "setUserVisibleHint isResume"
                + isResumed() + " isVisibleToUser:" + isVisibleToUser);
        if (mBasePresenter != null && isResumed() && isVisibleToUser) {
            mBasePresenter.setClimateVisibility(false);
            TraceLog.log(Log.INFO, Constants.TAG, "setRearScreenVisibility true from setUserVisibleHint");
            mLogUtility.info(Constants.LOG_CLIMATE_REAR_BASE_FRAGMENT,
                    "setRearScreenVisibility true from setUserVisibleHint");
            mBasePresenter.setRearScreenVisibility(true);
        }
    }

    /**
     * @breif Method to load the rear climate off page.
     */
    @Override
    public void onPause() {
        mLogUtility.info(Constants.LOG_CLIMATE_REAR_ONPAUSE_CALLED);
        mBasePresenter.stop();
        super.onPause();
    }

    /**
     * @breif Method to load the rear climate off page.
     */
    @Override
    public void loadClimateRearOffPage() {
        if (!isAdded()) {
            return;
        }
        TraceLog.entryLog();
        FragmentManager manager = getChildFragmentManager();
        Fragment fragment = manager.findFragmentById(R.id.rear_base_holder);
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            if (fragment == null) {
                manager.beginTransaction()
                        .replace(R.id.rear_base_holder, mClimateRearFragment,
                                ClimateRearFragment.class.getSimpleName())
                        .commitAllowingStateLoss();

                //Loading off page
                mIBasePager = mClimateRearOffPage;
                manager.beginTransaction()
                        .add(R.id.rear_base_holder, mClimateRearOffPage,
                                ClimateRearOffPage.class.getSimpleName())
                        .addToBackStack(ClimateRearOffPage.class.getSimpleName())
                        .commitAllowingStateLoss();
            } else {
                if (fragment instanceof ClimateRearFragment) {
                    ((ClimateRearFragment) fragment)
                            .enableDisableClimateOnView(false);

                    //Loading off page
                    mIBasePager = mClimateRearOffPage;
                    manager.beginTransaction()
                            .add(R.id.rear_base_holder, mClimateRearOffPage,
                                    ClimateRearOffPage.class.getSimpleName())
                            .addToBackStack(ClimateRearOffPage.class.getSimpleName())
                            .commitAllowingStateLoss();
                } else {
                    ((ClimateRearOffPage) fragment).onPageSelected();
                }
            }
        }  else {
            if (fragment instanceof ClimateRearOffPage) {
                ((ClimateRearOffPage) fragment).onPageSelected();
            } else {
                Util.getInstance().clearBackStack(manager);
                mIBasePager = mClimateRearOffPage;
                manager.beginTransaction()
                        .replace(R.id.rear_base_holder, mClimateRearOffPage,
                                ClimateRearOffPage.class.getSimpleName())
                        .commitAllowingStateLoss();
            }
        }
        TraceLog.log(Log.DEBUG, Constants.TAG, "Loading ClimateRearOffFragment frg");
        mLogUtility.debug(Constants.LOG_CLIMATE_REAR_FRAGMENT,
                "Loading ClimateRearOffFragment frg");
        TraceLog.exitLog();
    }

    /**
     * @breif Method to load the rear climate on page.
     */
    @Override
    public void loadClimateRearOnPage() {
        if (!isAdded()) {
            return;
        }

        TraceLog.entryLog();
        FragmentManager manager = getChildFragmentManager();
        Fragment fragment = manager.findFragmentById(R.id.rear_base_holder);
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            if (fragment == null) {
                mIBasePager = mClimateRearFragment;
                manager.beginTransaction()
                        .replace(R.id.rear_base_holder, mClimateRearFragment,
                        ClimateRearFragment.class.getSimpleName())
                        .commitAllowingStateLoss();
            } else {
                if (fragment instanceof ClimateRearOffPage) {
                    manager.popBackStackImmediate(ClimateRearOffPage.class.getSimpleName(),
                            FragmentManager.POP_BACK_STACK_INCLUSIVE);
                }

                fragment = manager.findFragmentByTag(ClimateRearFragment.class.getSimpleName());
                if (fragment != null) {
                    ((ClimateRearFragment) fragment)
                            .enableDisableClimateOnView(true);
                    mIBasePager = (ClimateRearFragment) fragment;
                }
            }
        } else {
            if (fragment instanceof ClimateRearFragment) {
                ((ClimateRearFragment) fragment).onPageSelected();
            } else {
                Util.getInstance().clearBackStack(manager);
                mIBasePager = mClimateRearFragment;
                manager.beginTransaction()
                        .replace(R.id.rear_base_holder, mClimateRearFragment,
                                ClimateRearFragment.class.getSimpleName())
                        .commitAllowingStateLoss();
            }
        }
        TraceLog.log(Log.DEBUG, Constants.TAG, "Loading ClimateRearFragment frg");
        mLogUtility.debug(Constants.LOG_CLIMATE_REAR_FRAGMENT,
                "Loading ClimateRearFragment frg");
        TraceLog.exitLog();
    }

    /**
     * @brif Method to load the climate rear blower page.
     */
    @Override
    public void loadClimateRearBlowerPage() {
        if (!isAdded()) {
            return;
        }

        FragmentManager manager = getChildFragmentManager();
        Fragment fragment = manager.findFragmentById(R.id.rear_base_holder);
        if (fragment == null) {
            Util.getInstance().clearBackStack(manager);
            mIBasePager = mClimateAlternativeRearBlowerFragment;
            manager.beginTransaction()
                    .replace(R.id.rear_base_holder, mClimateAlternativeRearBlowerFragment,
                            ClimateAlternativeRearBlowerFragment.class.getSimpleName())
                    .commitAllowingStateLoss();
        } else if (fragment instanceof ClimateAlternativeRearBlowerFragment) {
            ((ClimateAlternativeRearBlowerFragment) fragment).onPageSelected();
        } else {
            Util.getInstance().clearBackStack(manager);
            mIBasePager = mClimateAlternativeRearBlowerFragment;
            manager.beginTransaction()
                    .replace(R.id.rear_base_holder, mClimateAlternativeRearBlowerFragment,
                            ClimateAlternativeRearBlowerFragment.class.getSimpleName())
                    .commitAllowingStateLoss();
        }
    }

    /**
     * @breif Method get called when the page gets selected.
     */
    @Override
    public void onPageSelected() {
        if (!isAdded()) {
            return;
        }
        if (mBasePresenter != null) {
            mBasePresenter.setClimateVisibility(false);
            TraceLog.log(Log.INFO, Constants.TAG, "setRearScreenVisibility true from onPageSelected");
            mLogUtility.info(Constants.LOG_CLIMATE_REARBASE_PAGE_SELCTED,
                    "setRearScreenVisibility true from onPageSelected");
            mBasePresenter.setRearScreenVisibility(true);
            if (mBasePresenter.isPowerStatusChanged()) {
                mBasePresenter.updateNewPowerChange();
            } else if (mIBasePager != null) {
                mIBasePager.onPageSelected();
            } else {
                TraceLog.log("onPageSelected mIBasePager is null");
            }

        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "ClimateRearBaseFragment onPageSelected error");
            mLogUtility.info(Constants.LOG_CLIMATE_REARBASE_PAGE_SELCTED,
                    "ClimateRearBaseFragment onPageSelected error");
        }
    }

    /**
     * @breif Method get called when the page gets di-selected.
     */
    @Override
    public void onPageUnSelected() {
        if (mIBasePager != null) {
            mIBasePager.onPageUnSelected();
        }
        if (mBasePresenter != null) {
            mBasePresenter.setClimateVisibility(true);
            TraceLog.log(Log.INFO, Constants.TAG, "setRearScreenVisibility false from onPageUnSelected");
            mLogUtility.info(Constants.LOG_CLIMATE_REARBASE_PAGE_UNSELCTED,
                    "setRearScreenVisibility false from onPageUnSelected");
            mBasePresenter.setRearScreenVisibility(false);
        }
    }

    /**
     * @breif Method will gets called on service connection.
     */
    @Override
    public void onServiceConnected() {
        mBasePresenter.loadInitialDetails();
    }

    /**
     * @breif Method gets called on destroy of fragment.
     */
    @Override
    public void onDestroy() {
        mBasePresenter.stop();
        super.onDestroy();
    }

    @Override
    public boolean onTouched(View view) {
        return Util.getInstance().playSoundEffect(getContext(), view);
    }

    /**
     * @brief Method gets called on state changed of the rear tab
     * @param status :Status of the tab.true-Enabled, false otherwise
     */
    @Override
    public void onTabStateChanged(boolean status) {
        if (!isAdded()) {
            return;
        }
        TraceLog.log(Log.INFO, "onTabStateChanged", "onTabStateChanged : " + status);
        mLogUtility.info(Constants.LOG_CLIMATE_REAR_INVISIBLE_TABSTATECHANGED, status);
        mHandler.post(() -> {
            if (mLayout != null) {
                if (status) {
                    mLayout.setVisibility(View.VISIBLE);
                } else {
                    mLayout.setVisibility(View.GONE);
                }
            } else {
                TraceLog.log(Log.WARN, "onTabStateChanged", "mLayout : " + mLayout);
            }
        });
    }
}
