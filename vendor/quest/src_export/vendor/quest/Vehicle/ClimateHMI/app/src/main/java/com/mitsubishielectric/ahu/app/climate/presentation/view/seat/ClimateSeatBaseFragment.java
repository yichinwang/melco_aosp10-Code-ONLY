/**
 * @file        ClimateSeatBaseFragment.java
 * @brief       ClimateSeatBaseFragment loads fragment for seat arrangement on left hand
 *              drive and right hand drive.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.seat;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.components.wl.IWlBasePager;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.ClimateSeatBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.IClimateSeatBasePresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @breif Class to manage the left hand rive and right hand drive view management.
 */

public class ClimateSeatBaseFragment extends Fragment implements IWlBasePager, IClimateSeatBaseView,
        Animation.AnimationListener, ITouchToneListener {

    /**
     * Instance of the IClimateSeatBasePresenter.
     */
    private IClimateSeatBasePresenter mClimateSeatBasePresenter;

    /**
     * Instance for the left in animation.
     */
    private  Animation mLeftAnimation;

    /**
     * Instance for the right in animation.
     */
    private Animation mRightAnimation;

    /**
     * Instance for the Left seat feature holder.
     */
    private FrameLayout mLeftSeatHolder;

    /**
     * Instance for the right seat holder.
     */
    private FrameLayout mRightSeatHolder;

    /**
     * Instance for the activity constant.
     */
    private Context mContext;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * @breif Default constructor.
     */
    public ClimateSeatBaseFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     * @return A new instance of fragment ClimateSeatBaseFragment.
     */
    public static ClimateSeatBaseFragment newInstance() {
        return new ClimateSeatBaseFragment();
    }

    /**
     * @breif Method gets called on the on create of page.
     * @param savedInstanceState Current bundle data.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getContext();
        mClimateSeatBasePresenter = new ClimateSeatBasePresenter(this);
        mLeftAnimation = AnimationUtils.loadAnimation(mContext, R.anim.left_in_animation);
        mLeftAnimation.setAnimationListener(this);
        mRightAnimation = AnimationUtils.loadAnimation(mContext, R.anim.right_in_animation);
    }

    /**
     * @brief Method invokes when view is creating
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return: mClimateFrontBaseFragmentView
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_seat_base, container, false);
    }

    /**
     * @brief Method invokes when view is created
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @param view current view of the fragment.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView(view);
    }

    /**
     * @brief Method gets called on resume of the activity.
     */
    @Override
    public void onResume() {
        super.onResume();
        mLogUtility.info(Constants.LOG_CLIMATESEATS_ONRESUME_CALLED, "isVisible: "
                + isVisible() + ",isAdded: " + isAdded() + ",uservisiblehint: " + getUserVisibleHint());
        if (mClimateSeatBasePresenter != null) {
            mClimateSeatBasePresenter.startObserving();
            if (isAdded() && getUserVisibleHint()) {
                mClimateSeatBasePresenter.setClimateVisibility(true);
            }
            mClimateSeatBasePresenter.loadView(mContext);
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
        mLogUtility.info(Constants.LOG_CLIMATE_SEATS_VISIBLEHINT_CALLED, "visible: "
                + isVisibleToUser + ",isResume: " + isResumed());
        if (mClimateSeatBasePresenter != null && isResumed() && isVisibleToUser) {
            mClimateSeatBasePresenter.setClimateVisibility(true);
        }
    }

    /**
     * @brief Method will get called on activity pause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();

        mLeftSeatHolder.setVisibility(View.INVISIBLE);
        mLeftSeatHolder.animate().cancel();
        mRightSeatHolder.setVisibility(View.INVISIBLE);
        mRightSeatHolder.animate().cancel();

        /*
         * Unbinding the service.*/
        mClimateSeatBasePresenter.stopObserving();
        mClimateSeatBasePresenter.deActivePage(mContext);

        super.onPause();

        TraceLog.exitLog();
    }

    /**
     * @brief Method to init view items,
     * @param view Current view reference of the fragment.
     */
    @Override
    public void initView(View view) {
        mLeftSeatHolder = view.findViewById(R.id.left_seat_holder);
        mRightSeatHolder = view.findViewById(R.id.right_seat_holder);
        mLogUtility.debug(Constants.LOG_CLIMATE_SEAT_ANIMATION);
    }

    /**
     * @breif Method load the Left hand driver, For left hand driver HU will be the left hand side
     *        position , Loading the driver view to the left side and passenger view to the right
     *        side in head unit.
     */
    @Override
    public void loadLeftHandDrive() {
        TraceLog.entryLog();
        FragmentManager manager = getChildFragmentManager();
        Fragment fragment = manager.findFragmentById(R.id.left_seat_holder);
        if (!(fragment instanceof ClimateDriverFragment)) {
            FragmentTransaction transaction = manager.beginTransaction();
            ClimateDriverFragment climateFragment = ClimateDriverFragment.newInstance();
            transaction.replace(R.id.left_seat_holder, climateFragment).commit();
            mLogUtility.debug(Constants.LOG_CLIMATE_SEAT_LEFT_HAND);
        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Already Driver is in left side.");
        }

        Fragment psgFragment = manager.findFragmentById(R.id.right_seat_holder);
        if (!(psgFragment instanceof ClimatePassengerFragment)) {
            FragmentTransaction transaction = manager.beginTransaction();
            ClimatePassengerFragment climateFragment = ClimatePassengerFragment.newInstance();
            transaction.replace(R.id.right_seat_holder, climateFragment).commit();
            mLogUtility.debug(Constants.LOG_CLIMATE_SEAT_LEFT_HAND);
        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Already Passenger is in right side.");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method load the Right hand driver, For Right hand driver HU will be the right hand side
     *        position , Loading the driver view to the right side and passenger view to the left
     *        side in head unit.
     */
    @Override
    public void loadRightHandDrive() {
        TraceLog.entryLog();
        FragmentManager manager = getChildFragmentManager();
        Fragment fragment = manager.findFragmentById(R.id.right_seat_holder);
        if (!(fragment instanceof ClimateDriverFragment)) {
            FragmentTransaction transaction = manager.beginTransaction();
            ClimateDriverFragment climateFragment = ClimateDriverFragment.newInstance();
            transaction.replace(R.id.right_seat_holder, climateFragment).commit();
            mLogUtility.debug(Constants.LOG_CLIMATE_SEAT_RIGHT_HAND);
        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Already Driver is in right side.");
        }

        Fragment psgFragment = manager.findFragmentById(R.id.left_seat_holder);
        if (!(psgFragment instanceof ClimatePassengerFragment)) {
            FragmentTransaction transaction = manager.beginTransaction();
            ClimatePassengerFragment climateFragment = ClimatePassengerFragment.newInstance();
            transaction.replace(R.id.left_seat_holder, climateFragment).commit();
            mLogUtility.debug(Constants.LOG_CLIMATE_SEAT_RIGHT_HAND);
        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Passenger Driver is in left side.");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method gets called on the page selected.
     */
    @Override
    public void onPageSelected() {
        mLogUtility.info(Constants.LOG_CLIMATESEATS_ONPAGESELECTED_CALLED);
        if (mClimateSeatBasePresenter != null) {
            mClimateSeatBasePresenter.updateInitialState();
            mClimateSeatBasePresenter.setClimateVisibility(true);
        }
    }

    /**
     * @breif Method gets called on the page unselected.
     */
    @Override
    public void onPageUnSelected() {

        if (mLeftSeatHolder == null || mRightSeatHolder == null) {
            return;
        }
        /*
         * Hiding element on page unselected.*/
        mLeftSeatHolder.setVisibility(View.INVISIBLE);
        mLeftSeatHolder.animate().cancel();
        mRightSeatHolder.setVisibility(View.INVISIBLE);
        mRightSeatHolder.animate().cancel();
    }

    /**
     * @breif Method to init the section animation.
     */
    @Override
    public void onInitViewAnimation() {
        /*
         * Clearing old animation reference.*/
        mLeftSeatHolder.clearAnimation();
        mRightSeatHolder.clearAnimation();

        mLeftSeatHolder.startAnimation(mLeftAnimation);
        mRightSeatHolder.startAnimation(mRightAnimation);
    }

    /**
     * @brief Method will get called on Animation started.
     * @param animation Animation instance.
     */
    @Override
    public void onAnimationStart(Animation animation) {

    }

    /**
     * @brief Method will get called on animation end.
     * @param animation Animation instance.
     */
    @Override
    public void onAnimationEnd(Animation animation) {
        mLeftSeatHolder.setVisibility(View.VISIBLE);
        mRightSeatHolder.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method will get called if animation repeated.
     * @param animation Animation instance.
     */
    @Override
    public void onAnimationRepeat(Animation animation) {

    }

    @Override
    public boolean onTouched(View view) {
        return Util.getInstance().playSoundEffect(getContext(), view);
    }
}
