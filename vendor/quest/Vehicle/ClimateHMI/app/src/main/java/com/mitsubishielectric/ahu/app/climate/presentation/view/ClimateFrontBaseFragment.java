/**
 * @file        ClimateFrontBaseFragment.java
 * @brief       ClimateFrontBaseFragment loads fragment for Climate On or Climate Off.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Anila
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.ClimateFrontBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.IClimateFrontBasePresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief ClimateFrontBaseFragment loads fragment for Climate On or Climate Off.
 */
public class ClimateFrontBaseFragment extends Fragment implements IWlBasePager,
        IClimateFrontBaseView, IPageLoaderListener, ITouchToneListener {

    /**
     * Instance of Climate Front Base Presenter.
     */
    private final IClimateFrontBasePresenter mClimateFrontBasePresenter
            = new ClimateFrontBasePresenter(this);

    /**
     * Instance for the page change listener.
     */
    private IBasePager mIBasePager;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of screen config.
     */
    private ScreenConfig mScrConfig;

    /**
     * Instance of screen config.
     */
    private final ClimateFrontFragment mClimateFrontFragment
            =  ClimateFrontFragment.newInstance();

    /**
     * Instance of screen config.
     */
    private final ClimateFrontOffFragment mClimateOffFragment
            = ClimateFrontOffFragment.newInstance();

    /**
     * Instance of screen config.
     */
    private boolean mIsFirstTime;

    /**
     * Instance of screen config.
     */
    private boolean mIsFirstOffPage;

    /**
     * @brief Default constructor.
     */
    public ClimateFrontBaseFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
    }


    /**
     * @brief Method returns the instance of this class.
     * @return: fragment
     */
    public static ClimateFrontBaseFragment newInstance() {
        TraceLog.entryLog();
        Bundle args = new Bundle();
        ClimateFrontBaseFragment fragment = new ClimateFrontBaseFragment();
        fragment.setArguments(args);
        TraceLog.exitLog();
        return fragment;
    }

    /**
     * @biref : Method gets called on Fragment created.
     * @param savedInstanceState Bundle instance.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mIsFirstTime = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when view is created
     *
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return: mClimateFrontBaseFragmentView
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        View climateFrontBaseFragmentView = inflater.inflate(R.layout.fragment_front_base,
                container, false);
        TraceLog.exitLog();
        return climateFrontBaseFragmentView;
    }

    /**
     * @biref : Method gets called on Fragment on Resume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mLogUtility.info(Constants.LOG_CLIMATEFRONT_ONRESUME_CALLED, "isVisible: "
                + isVisible() + ",isAdded: " + isAdded() + ",uservisiblehint: " + getUserVisibleHint());
        mClimateFrontBasePresenter.start();
        if (isAdded() && getUserVisibleHint()) {
            mClimateFrontBasePresenter.setClimateVisibility(true);
        }
        if (!mIsFirstTime) {
            mIsFirstTime = true;
            mClimateFrontBasePresenter.loadView();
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
        mLogUtility.info(Constants.LOG_CLIMATE_FRONT_VISIBLEHINT_CALLED, "visible: "
                + isVisibleToUser + ",isResume: " + isResumed());
        if (isResumed() && isVisibleToUser) {
            mClimateFrontBasePresenter.setClimateVisibility(true);
        }
    }

    /**
     * @biref : Method gets called on Fragment on pause.
     */
    @Override
    public void onPause() {
        mClimateFrontBasePresenter.stopClimateStatusObserving();
        super.onPause();
    }

    /**
     * @brief Method invokes when Page is selected.
     */
    @Override
    public void onPageSelected() {
        if (!isAdded()) {
            return;
        }
        mLogUtility.info(Constants.LOG_CLIMATEFRONT_PAGESELECTED_CALLED);
        mClimateFrontBasePresenter.setClimateVisibility(true);
        if (mClimateFrontBasePresenter.isPowerStatusChanged()) {
            mClimateFrontBasePresenter.updateNewPowerChange();
        } else if (mIBasePager != null) {
            mIBasePager.onPageSelected();
            TraceLog.log(Log.DEBUG, TAG, "onPageSelected");
        } else {
            TraceLog.log(Log.DEBUG, TAG, "onPageSelected mIBasePager is null");
        }

    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        if (isAdded() && mIBasePager != null) {
            mIBasePager.onPageUnSelected();
            TraceLog.log(Log.DEBUG, TAG, "onPageUnSelected");
        }
    }

    /**
     * @breif Method to load the climate page.
     */
    @Override
    public void loadClimatePage() {
        TraceLog.log(Log.INFO, Constants.TAG, "loadClimatePage() called");
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_FRONT_PAGE_CALLED);
        if (!isAdded()) {
            return;
        }

        TraceLog.entryLog();
        FragmentManager manager = getChildFragmentManager();
        Fragment fragment = manager.findFragmentById(R.id.front_holder);
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            boolean isNull = fragment == null;
            TraceLog.log(Log.INFO, Constants.TAG, "loadClimatePage() fragment == null : " + isNull);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_FRAGMRNT_NULL);
            if (isNull) {
                Bundle bundle = new Bundle();
                bundle.putInt(Constants.CLIMATE_INITIAL_POWER_STATUS, Constants.STATUS_ON);
                mClimateFrontFragment.setArguments(bundle);
                mClimateFrontFragment.addPageStateListener(null);
                mIBasePager = mClimateFrontFragment;
                manager.beginTransaction()
                        .replace(R.id.front_holder, mClimateFrontFragment,
                                ClimateFrontFragment.class.getSimpleName())
                        .commitAllowingStateLoss();
            } else {
                if (fragment instanceof ClimateFrontOffFragment) {
                    ((ClimateFrontOffFragment) fragment).unregisterObserver();
                }
                manager.popBackStack(ClimateFrontOffFragment.class.getSimpleName(),
                        FragmentManager.POP_BACK_STACK_INCLUSIVE);
                fragment = manager.findFragmentByTag(ClimateFrontFragment.class.getSimpleName());
                if (fragment != null) {
                    ((ClimateFrontFragment) fragment)
                            .enableDisableClimateOnView(true, Constants.STATUS_ON);
                    mIBasePager = (ClimateFrontFragment) fragment;
                }
            }
        } else {
            boolean isFrontFragmentInstance = fragment instanceof ClimateFrontFragment;
            TraceLog.log(Log.INFO, Constants.TAG, "loadClimatePage() fragment instanceof "
                    + "ClimateFrontFragment : " + isFrontFragmentInstance);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_FRONT_PAGE_CALLED,
                    "loadClimatePage() fragment instanceof, ClimateFrontBaseFragment : " + isFrontFragmentInstance);

            if (isFrontFragmentInstance) {
                ((ClimateFrontFragment) fragment).onPageSelected();
            } else {
                unRegisterFragment(fragment, manager);
                Bundle bundle = new Bundle();
                bundle.putInt(Constants.CLIMATE_INITIAL_POWER_STATUS, Constants.STATUS_ON);
                mClimateFrontFragment.setArguments(bundle);
                mIBasePager = mClimateFrontFragment;
                manager.beginTransaction()
                        .replace(R.id.front_holder, mClimateFrontFragment,
                                ClimateFrontFragment.class.getSimpleName())
                        .addToBackStack(ClimateFrontFragment.class.getSimpleName())
                        .commitAllowingStateLoss();
            }
        }

        TraceLog.log(Log.INFO, Constants.TAG, "Loading ClimateFrontFragment On frg");
        mLogUtility.debug(Constants.LOG_CLIMATE_FRONT_OFF_FRAGMENT,
                "Loading ClimateFrontFragment On frg");
        TraceLog.exitLog();
    }

    /**
     * @breif Method to load the climate off page.
     */
    @Override
    public void loadClimateOffPage() {
        TraceLog.log(Log.INFO, Constants.TAG, "loadClimateOffPage() called");
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_OFF_PAGE_CALLED);
        if (!isAdded()) {
            return;
        }

        TraceLog.entryLog();
        FragmentManager manager = getChildFragmentManager();
        Fragment fragment = manager.findFragmentById(R.id.front_holder);
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            boolean isNull = fragment == null;
            TraceLog.log(Log.INFO, Constants.TAG, "loadClimateOffPage() fragment == null : " + (isNull));
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_FRAGMRNT_NULL, isNull);
            if (isNull) {
                Bundle bundle = new Bundle();
                bundle.putInt(Constants.CLIMATE_INITIAL_POWER_STATUS, Constants.STATUS_OFF);
                bundle.putBoolean(Constants.IS_TRANSPARENT, true);
                mClimateFrontFragment.setArguments(bundle);
                mClimateFrontFragment.addPageStateListener(this);
                manager.beginTransaction()
                        .replace(R.id.front_holder, mClimateFrontFragment,
                                ClimateFrontFragment.class.getSimpleName())
                        .commitAllowingStateLoss();
                mIsFirstOffPage = true;
            } else {
                boolean isFrontFragment = fragment instanceof ClimateFrontFragment;
                TraceLog.log(Log.INFO, Constants.TAG, "loadClimateOffPage() fragment instanceof"
                        + " ClimateFrontFragment : " + isFrontFragment);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_OFF_PAGE_CALLED,
                        "loadClimateOffPage() fragment instanceof ClimateFrontBaseFragment : " + isFrontFragment);

                if (isFrontFragment) {
                    //Loading the climate off fragment
                    addOffPage();
                    ((ClimateFrontFragment) fragment)
                            .enableDisableClimateOnView(false, Constants.STATUS_OFF);
                } else {
                    ((ClimateFrontOffFragment) fragment).onPageSelected();
                }
            }
        } else {
            boolean isFrontOffFragmentInstance = fragment instanceof ClimateFrontOffFragment;
            TraceLog.log(Log.INFO, Constants.TAG, "loadClimateOffPage() fragment instanceof "
                    + "ClimateFrontOffFragment : " + isFrontOffFragmentInstance);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_OFF_PAGE_CALLED,
                    "loadClimateOffPage() fragment instanceof ClimateFrontOffFragment : " + isFrontOffFragmentInstance);
            if (isFrontOffFragmentInstance) {
                ((ClimateFrontOffFragment) fragment).onPageSelected();
            } else {
                unRegisterFragment(fragment, manager);
                mIBasePager = mClimateOffFragment;
                manager.beginTransaction()
                        .replace(R.id.front_holder, mClimateOffFragment,
                                ClimateFrontOffFragment.class.getSimpleName())
                        .addToBackStack(ClimateFrontOffFragment.class.getSimpleName())
                        .commitAllowingStateLoss();
            }
        }

        TraceLog.log(Log.INFO, Constants.TAG, "Loading ClimateFrontFragment Off frg");
        mLogUtility.debug(Constants.LOG_CLIMATE_FRONT_OFF_FRAGMENT,
                "Loading ClimateFrontFragment Off frg");
        TraceLog.exitLog();
    }

    /**
     * @brief Mathod to add the off page on top of the added page.
     *
     */
    private void addOffPage() {
        if (!isAdded()) {
            return;
        }
        FragmentManager manager = getChildFragmentManager();
        mIBasePager = mClimateOffFragment;
        manager.beginTransaction()
                .add(R.id.front_holder, mClimateOffFragment,
                        ClimateFrontOffFragment.class.getSimpleName())
                .addToBackStack(ClimateFrontOffFragment.class.getSimpleName())
                .commitAllowingStateLoss();
    }

    /**
     * @brief Method to unregister the fragment method.
     */
    private void unRegisterFragment(Fragment fragment, FragmentManager manager) {
        if (fragment == null) {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Fragment is null");
        } else if (fragment instanceof ClimateFrontOffFragment) {
            ((ClimateFrontOffFragment) fragment).unregisterObserver();
            manager.popBackStackImmediate(ClimateFrontOffFragment.class.getSimpleName(),
                    FragmentManager.POP_BACK_STACK_INCLUSIVE);
        } else if (fragment instanceof ClimateFrontFragment) {
            ((ClimateFrontFragment) fragment).unregisterObserver();
            manager.popBackStackImmediate(ClimateFrontFragment.class.getSimpleName(),
                    FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }  else {
            TraceLog.log(Log.DEBUG, TAG, "unRegisterFragment not a climate fragment");
        }
    }

    /**
     * @brief Method invokes when fragment is destroyed.
     */
    @Override
    public void onDestroy() {
        mClimateFrontBasePresenter.stopClimateStatusObserving();
        super.onDestroy();
    }

    /**
     * @breif Method to notifies the service connection*/
    @Override
    public void onServiceConnected() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mClimateFrontBasePresenter.isPowerStatusChanged()) {
                mClimateFrontBasePresenter.updateNewPowerChange();
            } else if (mIBasePager != null) {
                mIBasePager.onPageSelected();
                TraceLog.log(Log.DEBUG, TAG, "onPageSelected");
            }  else {
                TraceLog.log(Log.DEBUG, TAG, "onServiceConnected mIBasePager is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to load the child page loading status.
     * @param childPageId Current child page id.
     */
    @Override
    public void onChildPageLoaded(int childPageId) {
        if (isAdded() && childPageId == Constants.PageId.FRONT_ON
                && mClimateFrontBasePresenter.getPowerStatus() == Constants.STATUS_OFF
                && mIsFirstOffPage) {
            mIsFirstOffPage = false;
            addOffPage();
        }
    }

    /**
     * @breif Method to load the child page remove status.
     * @param childPageId Current child page id.
     */
    @Override
    public void onChildPageRemoved(int childPageId) {

    }

    @Override
    public boolean onTouched(View view) {
        return Util.getInstance().playSoundEffect(getContext(), view);
    }
}
