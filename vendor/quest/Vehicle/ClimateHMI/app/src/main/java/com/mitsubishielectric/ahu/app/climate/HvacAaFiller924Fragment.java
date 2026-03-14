/**
 * @file       HvacAaFiller924Fragment.java
 * @brief      HvacAaFiller924Fragment class manage to show the comfort details page in android auto.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.androidauto.HvacAutoBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.androidauto.IhvacAutoBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto.ClimateFrontAutoOffFrg;
import com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto.ClimateFrontAutoOn924Frg;
import com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto.IhvacAutoFragment;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @breif Class to provide the HVAC details for the android Auto
 */
public class HvacAaFiller924Fragment extends MeaaFragment implements IhvacAutoFragment {

    /**
     * Instance of the presenter.
     */
    private IhvacAutoBasePresenter mAutoPresenter;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the LogUtil.
     */
    private ScreenConfig mScrConfig;

    /**
     * Instance of screen config.
     */
    private ClimateFrontAutoOn924Frg mClimateFrontAutoFragment;

    /**
     * Instance of screen config.
     */
    private ClimateFrontAutoOffFrg mClimateAutoOffFragment;

    /**
     * Instance for the page change listener.
     */
    private IBasePager mIBasePager;

    /**
     * @brief Default constructor.
     */
    public HvacAaFiller924Fragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @brief Method gets called on Fragment on create.
     * @param savedInstance Bundle data instance.
     */
    @Override
    public void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        mScrConfig.setScreenSize(ScreenResolution
                .getInstance(getApplicationContext()).getScreenSize());
        mAutoPresenter = new HvacAutoBasePresenter(this);
        mClimateFrontAutoFragment = new ClimateFrontAutoOn924Frg();
        mClimateAutoOffFragment = new ClimateFrontAutoOffFrg();
    }

    /**
     * @brief Method invokes when view is created.
     * @param inflater : LayoutInflater object that can be used to inflate any views fragment
     * @param container : Contains the view to be attached
     * @return View : View of TripAWidgetFragment.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, Constants.TAG, "Auto on View Create called");
        return inflater.inflate(R.layout.fragment_hvacaafiller924, container, false);
    }

    /**
     * @brief Method gets called on view is created.
     * @param view Current view reference.
     * @param savedInstanceState Current bundle instance.
     */
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    /**
     * @brief Default method get called from the fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.log(Log.INFO, Constants.TAG, "On Resume called");
        mAutoPresenter.onRegisterObserver();
        bindService();
    }

    /**
     * @brief Default method get called from the fragment.
     */
    @Override
    public void onPause() {
        TraceLog.log(Log.INFO, Constants.TAG, "On pause called");
        mAutoPresenter.unRegisterObserver();
        unBindService();
        super.onPause();
    }

    /**
     * @brief Method to initialize Fragments.
     */
    public void bindService() {
        TraceLog.log(Log.INFO, Constants.TAG, "initiating Hvac service connection");
        mLogUtility.debug(Constants.LOG_INIT_HVAC_SERVICE_CONNECTION,
                "initiating Hvac service connection");
        mAutoPresenter.bindService(getContext());
    }

    /**
     * @brief Method to de initialization of instance.
     */
    public void unBindService() {
        TraceLog.log(Log.INFO, Constants.TAG, "initiating Hvac service dis connection");
        mLogUtility.debug(Constants.LOG_INIT_HVAC_SERVICE_DISCONNECTION,
                "initiating Hvac service dis connection");
        mAutoPresenter.unBindService(getContext());
    }

    /**
     * @brief Method to load the climate on page.
     */
    @Override
    public void loadClimateOnPage() {
        TraceLog.entryLog();
        FragmentManager manager = getChildFragmentManager();
        Fragment fragment = manager.findFragmentById(R.id.auto_container);
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            if (fragment == null) {
                Bundle bundle = new Bundle();
                bundle.putInt(Constants.CLIMATE_INITIAL_POWER_STATUS, Constants.STATUS_ON);
                mClimateFrontAutoFragment.setArguments(bundle);
                mIBasePager = mClimateFrontAutoFragment;
                manager.beginTransaction()
                        .replace(R.id.auto_container, mClimateFrontAutoFragment,
                                ClimateFrontAutoOn924Frg.class.getSimpleName())
                        .commitAllowingStateLoss();
            } else {
                if (fragment instanceof ClimateFrontAutoOffFrg) {
                    ((ClimateFrontAutoOffFrg) fragment).unregisterObserver();
                    manager.popBackStack(ClimateFrontAutoOffFrg.class.getSimpleName(),
                            FragmentManager.POP_BACK_STACK_INCLUSIVE);
                }
                fragment = manager.findFragmentByTag(ClimateFrontAutoOn924Frg.class.getSimpleName());
                if (fragment != null) {
                    ((ClimateFrontAutoOn924Frg) fragment)
                            .enableDisableClimateOnView(true, Constants.STATUS_ON);
                    mIBasePager = (ClimateFrontAutoOn924Frg) fragment;
                }
            }
        } else {
            if (fragment instanceof ClimateFrontAutoOn924Frg) {
                ((ClimateFrontAutoOn924Frg) fragment).onPageSelected();
            } else {
                Util.getInstance().clearWidgetBackStack(manager);
                Bundle bundle = new Bundle();
                bundle.putInt(Constants.CLIMATE_INITIAL_POWER_STATUS, Constants.STATUS_ON);
                mClimateFrontAutoFragment.setArguments(bundle);
                mIBasePager = mClimateFrontAutoFragment;
                manager.beginTransaction()
                        .replace(R.id.auto_container, mClimateFrontAutoFragment,
                                ClimateFrontAutoOn924Frg.class.getSimpleName())
                        .commitAllowingStateLoss();
            }
        }
        TraceLog.log(Log.DEBUG, Constants.TAG, "Loading ClimateFrontFragment On frg");
        mLogUtility.debug(Constants.LOG_CLIMATE_FRONT_OFF_FRAGMENT,
                "Loading ClimateFrontFragment On frg");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load the climate off page.
     */
    @Override
    public void loadClimateOffPage() {
        TraceLog.entryLog();
        FragmentManager manager = getChildFragmentManager();
        Fragment fragment = manager.findFragmentById(R.id.auto_container);
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            if (fragment == null) {
                Bundle bundle = new Bundle();
                bundle.putInt(Constants.CLIMATE_INITIAL_POWER_STATUS, Constants.STATUS_OFF);
                mClimateFrontAutoFragment.setArguments(bundle);
                manager.beginTransaction()
                        .replace(R.id.auto_container, mClimateFrontAutoFragment,
                                ClimateFrontAutoOn924Frg.class.getSimpleName())
                        .commitAllowingStateLoss();

                //Loading the climate off fragment
                mIBasePager = mClimateAutoOffFragment;
                manager.beginTransaction()
                        .add(R.id.auto_container, mClimateAutoOffFragment,
                                ClimateFrontAutoOffFrg.class.getSimpleName())
                        .addToBackStack(ClimateFrontAutoOffFrg.class.getSimpleName())
                        .commitAllowingStateLoss();
            } else {
                if (fragment instanceof ClimateFrontAutoOn924Frg) {
                    ((ClimateFrontAutoOn924Frg) fragment)
                            .enableDisableClimateOnView(false, Constants.STATUS_OFF);

                    //Loading the climate off fragment
                    mIBasePager = mClimateAutoOffFragment;
                    manager.beginTransaction()
                            .add(R.id.auto_container, mClimateAutoOffFragment)
                            .addToBackStack(ClimateFrontAutoOffFrg.class.getSimpleName())
                            .commitAllowingStateLoss();
                } else {
                    ((ClimateFrontAutoOffFrg) fragment).onPageSelected();
                }
            }
        } else {
            if (fragment instanceof ClimateFrontAutoOffFrg) {
                ((ClimateFrontAutoOffFrg) fragment).onPageSelected();
            } else {
                Util.getInstance().clearWidgetBackStack(manager);
                mIBasePager = mClimateAutoOffFragment;
                manager.beginTransaction()
                        .replace(R.id.auto_container, mClimateAutoOffFragment,
                                ClimateFrontAutoOffFrg.class.getSimpleName())
                        .commitAllowingStateLoss();
            }
        }
        TraceLog.log(Log.DEBUG, Constants.TAG, "Loading ClimateFrontFragment Off frg");
        mLogUtility.debug(Constants.LOG_CLIMATE_FRONT_OFF_FRAGMENT,
                "Loading ClimateFrontFragment Off frg");
        TraceLog.exitLog();
    }
}
