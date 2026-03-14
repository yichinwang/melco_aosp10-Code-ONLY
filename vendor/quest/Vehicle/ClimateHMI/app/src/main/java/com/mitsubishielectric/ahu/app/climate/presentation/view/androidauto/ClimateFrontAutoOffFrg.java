/**
 * @file ClimateFrontAutoOn617Frg.java
 * @brief ClimateFrontAutoOn617Frg loads view for Front Climate properties.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto;

import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.SegmentProgress;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.ClimateFrontOffPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.IClimateFrontOffPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.ClimateSeatBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.IClimateSeatBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IClimateFrontOffView;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimateSeatBaseView;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief ClimateFrontFragment loads view for Front Climate properties.
 */
public class ClimateFrontAutoOffFrg extends MeaaFragment implements IClimateFrontOffView,
        View.OnTouchListener, IClimateSeatBaseView, ITouchUpdater, Animation.AnimationListener, IBasePager {

    /**
     * Instance of climate front off presenter
     */
    private IClimateFrontOffPresenter mClimateFrontOffPresenter;

    /**
     * Instance for the left in animation.
     */
    private Animation mLeftAnimation;

    /**
     * Instance for the right in animation.
     */
    private Animation mRightAnimation;

    /**
     * Driver seat view
     */
    private FrameLayout mLeftSeatHolder;

    /**
     * Passenger seat view
     */
    private FrameLayout mRightSeatHolder;

    /**
     * Instance of the IClimateSeatBasePresenter.
     */
    private IClimateSeatBasePresenter mClimateSeatBasePresenter;

    /**
     * Instance of the ClimateDriverFragment.
     */
    private ClimateAutoDriverFrg mClimateDriverFragment;

    /**
     * Instance of the ClimatePassengerFragment.
     */
    private ClimateAutoPassengerFrg mClimatePassengerFragment;

    /**
     * Text view for Max AC
     */
    private TextView mTxtBtnMaxDefrostStatus;

    /**
     * Text view for Front AC
     */
    private TextView mTxtBtnFrontDefrostStatus;

    /**
     * Text view for rear Defrost.
     */
    private TextView mTxtBtnRearWindowDefrost;

    /**
     * Image view for Rear Defrost
     */
    private ImageView mImageRearDefrost;

    /**
     * Image view for Max
     */
    private ImageView mImageMaxDefrost;

    /**
     * Image view for Front Defrost
     */
    private ImageView mImageFrontDefrost;

    /**
     * Layout container for ON button
     */
    private View mRelativeOn;

    /**
     * Layout container for Max Defrost
     */
    private View mRelativeMaxDefrost;

    /**
     * Layout container for Front Defrost
     */
    private View mRelativeFrontDefrost;

    /**
     * Layout container for Rear Defrost
     */
    private View mRelativeRearDefrost;

    /**
     * Instance of action tracker.
     */
    private boolean mActionDown = false;

    /**
     * Instance of the config.
     */
    private ScreenConfig mScrConfig;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Initial state
     */
    private boolean mSeatAnimation;

    /**
     * Initial state
     */
    private boolean mIsInitialized;

    /**
     * Variable to hold the bounds of view.
     */
    private Rect mViewRect;

    /**
     * @brief Default constructor.
     */
    public ClimateFrontAutoOffFrg() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @biref Method will get called on the fragment page creation.
     * @param savedInstanceState Data bundle instance of the activity.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mSeatAnimation = false;
        if (!mIsInitialized) {
            mIsInitialized = true;
            mClimateFrontOffPresenter = new ClimateFrontOffPresenter(getContext(),
                    this, this);
            if (!mScrConfig.isAutoSeatTabAvailable()) {
                mClimateDriverFragment = new ClimateAutoDriverFrg();
                mClimatePassengerFragment = new ClimateAutoPassengerFrg();
                mClimateSeatBasePresenter = new ClimateSeatBasePresenter(this);

                /*
                 * Init animation.*/
                mLeftAnimation = AnimationUtils.loadAnimation(getContext(), R.anim.left_in_animation);
                mLeftAnimation.setAnimationListener(this);
                mRightAnimation = AnimationUtils.loadAnimation(getContext(), R.anim.right_in_animation);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when view is created
     * @param inflater : LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container : Contains the view to be attached
     * @return mFrontOffFragmentView : view.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        int viewId = ScreenConfig.getInstance().getFrontAutoHvacControlOffViewId();
        TraceLog.exitLog();
        return inflater.inflate(viewId, container, false);
    }

    /**
     * @brief Method invokes when view is created
     * @param view : Current view instance of the fragment.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.entryLog();
        intiBaseView(view);
        initView(view);
        setTextValues();
        registerObserver();
        mClimateFrontOffPresenter.getAllProperty();

        /*
         * Loading the wl and compass details.*/
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            mClimateFrontOffPresenter.collectWlDetails();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method get called on activity resumed.
     */
    @Override
    public void onResume() {
        super.onResume();
        if (!mScrConfig.isAutoSeatTabAvailable()) {
            mSeatAnimation = false;
            if (mScrConfig.isTenPointTwoFive()) {
                mClimateSeatBasePresenter.loadView(getContext());
            } else {
                mClimateSeatBasePresenter.updateInitialState();
            }
        }
    }

    /**
     * @brief Method get called on activity paused
     */
    @Override
    public void onPause() {
        super.onPause();
        if (!mScrConfig.isAutoSeatTabAvailable()) {
            if (mLeftSeatHolder != null && mRightSeatHolder != null) {
                mLeftSeatHolder.setVisibility(View.INVISIBLE);
                mRightSeatHolder.setVisibility(View.INVISIBLE);
            }
            if (mScrConfig.isTenPointTwoFive()) {
                mClimateSeatBasePresenter.deActivePage(getContext());
            }
        }
    }

    /**
     * @breif Method gets called on the touch of the view attached to the listener,
     *        and handel the user touch in and touch up event, When touch in Method sends a
     *        press status to the Service and on touch up it sends not pressed status to the
     *        service.
     * @param v : Currently touched view.
     * @param event : Touch event related to the user action.
     * @return boolean : event.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        TraceLog.entryLog();
        int i = event.getAction();
        if (i == MotionEvent.ACTION_DOWN) {
            mViewRect = new Rect(v.getLeft(), v.getTop(), v.getRight(), v.getBottom());
            mActionDown = true;
            v.setPressed(true);
            mClimateFrontOffPresenter.onViewTouchEvent(v.getId(), mActionDown);
        } else if ((i == MotionEvent.ACTION_UP
                || i == MotionEvent.ACTION_CANCEL) && mActionDown) {
            mActionDown = false;
            v.setPressed(false);
            mClimateFrontOffPresenter.onViewTouchEvent(v.getId(), mActionDown);
        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
            if (mViewRect != null && !mViewRect.contains(v.getLeft() + (int) event.getX(),
                    v.getTop() + (int) event.getY()) && mActionDown) {
                mActionDown = false;
                v.setPressed(false);
                mClimateFrontOffPresenter.onViewTouchEvent(v.getId(), mActionDown);
            }
        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Not valid action");
        }
        v.getParent().requestDisallowInterceptTouchEvent(mActionDown);
        return mActionDown;
    }

    /**
     * @brief Method to compose pressed request with feature.
     * @param viewId : clicked feature id
     * @param status : status.
     */
    @Override
    public void updateTouchQueue(int viewId, int status) {

        TraceLog.entryLog();
        if (viewId == R.id.relative_front_defrost) {
            mClimateFrontOffPresenter.onFrontDefrostViewChanged(status);
        } else if (viewId == R.id.relative_max_defrost) {
            mClimateFrontOffPresenter.onMaxDefrostViewChanged(status);
        } else if (viewId == R.id.relative_rear_defrost) {
            mClimateFrontOffPresenter.onRearDefrostViewChanged(status);
        } else if (viewId == R.id.relative_on) {
            mClimateFrontOffPresenter.onClimateStatusViewChanged(status);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Value not recognized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     */
    @Override
    public void showMaxDefrostView() {
        if (isAdded()) {
            if (mRelativeMaxDefrost != null) {
                mRelativeMaxDefrost.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     */
    @Override
    public void hideMaxDefrostView() {
        if (isAdded()) {
            if (mRelativeMaxDefrost != null) {
                mRelativeMaxDefrost.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Interface to update front defrost view
     *        Interface provided by Climate Front Base Fragment Class to update front defrost view.
     */
    @Override
    public void showFrontDefrostView() {
        if (isAdded()) {
            if (mRelativeFrontDefrost != null) {
                mRelativeFrontDefrost.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @brief Interface to update front defrost view
     *        Interface provided by Climate Front Base Fragment Class to update front defrost view.
     */
    @Override
    public void hideFrontDefrostView() {
        if (isAdded()) {
            if (mRelativeFrontDefrost != null) {
                mRelativeFrontDefrost.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     */
    @Override
    public void showRearDefrostView() {
        if (isAdded()) {
            if (mRelativeRearDefrost != null) {
                mRelativeRearDefrost.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     */
    @Override
    public void hideRearDefrostView() {
        if (isAdded()) {
            if (mRelativeRearDefrost != null) {
                mRelativeRearDefrost.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    @Override
    public void updateWlSyncFeature(boolean isAvailable, int status) {
        if (isAdded()) {
            TextView mSync = getView().findViewById(R.id.button_sync);
            mSync.setVisibility(isAvailable ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    @Override
    public void updateWlBlowerFeature(boolean isAvailable, int status) {
        if (isAdded()) {
            SegmentProgress mSegmentProgress = getView().findViewById(R.id.blower_fan_progress);
            if (isAvailable) {
                mSegmentProgress.setVisibility(View.VISIBLE);
                mSegmentProgress.setCurrentSelected(status, false);
            } else {
                mSegmentProgress.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    @Override
    public void updateWlAutoFeature(boolean isAvailable, int status) {
        if (isAdded()) {
            TextView mAuto = getView().findViewById(R.id.button_auto);
            mAuto.setVisibility(isAvailable ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    @Override
    public void updateWlRecirculationFeature(boolean isAvailable, int status) {
        if (isAdded()) {
            ImageButton mRecric = getView().findViewById(R.id.button_RecirculateAir);
            mRecric.setVisibility(isAvailable ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param drawable Current drawable.
     */
    @Override
    public void updateRecirculationDrawable(boolean isAvailable, Drawable drawable) {
        if (isAdded()) {
            ImageButton mRecirc = getView().findViewById(R.id.button_RecirculateAir);
            mRecirc.setImageDrawable(drawable);
            mRecirc.setVisibility(isAvailable ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * @breif Method to register the observer.
     */
    @Override
    public void registerObserver() {
        mClimateFrontOffPresenter.start();
        if (!mScrConfig.isAutoSeatTabAvailable()) {
            mClimateSeatBasePresenter.startObserving();
        }
    }

    /**
     * @breif Method to unregister the observer.
     */
    @Override
    public void unregisterObserver() {
        mClimateFrontOffPresenter.stop();
        if (!mScrConfig.isAutoSeatTabAvailable()) {
            mClimateSeatBasePresenter.stopObserving();
        }
    }

    /**
     * @brief Method to update view for max defrost.
     * @param colorId : Max defrost status
     * @param statusMaxDefrost status of max defrost
     */
    @Override
    public void updateMaxDefrostView(int colorId, boolean statusMaxDefrost) {
        TraceLog.entryLog();
        mTxtBtnMaxDefrostStatus.setTextColor(colorId);
        if (mImageMaxDefrost != null) {
            mImageMaxDefrost.setColorFilter(colorId);
        }
        if (statusMaxDefrost) {
            mRelativeMaxDefrost.setSelected(true);
        } else {
            mRelativeMaxDefrost.setSelected(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for max defrost.
     * @param colorId : Front defrost status
     * @param statusFronDefrost status of front defrost
     */
    @Override
    public void updateFrontDefrostView(int colorId, boolean statusFronDefrost) {
        TraceLog.entryLog();
        mTxtBtnFrontDefrostStatus.setTextColor(colorId);
        if (mImageFrontDefrost != null) {
            mImageFrontDefrost.setColorFilter(colorId);
        }
        if (statusFronDefrost) {
            mRelativeFrontDefrost.setSelected(true);
        } else {
            mRelativeFrontDefrost.setSelected(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for rear defrost.
     * @param colorId : Rear defrost status
     * @param statusRearDefrost status of rear defrost
     */
    @Override
    public void updateRearDefrostView(int colorId, boolean statusRearDefrost) {
        TraceLog.entryLog();
        mTxtBtnRearWindowDefrost.setTextColor(colorId);
        if (mImageRearDefrost != null) {
            mImageRearDefrost.setColorFilter(colorId);
        }
        if (statusRearDefrost) {
            mRelativeRearDefrost.setSelected(true);
        } else {
            mRelativeRearDefrost.setSelected(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when Page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.log(Log.DEBUG, Constants.TAG, "onPageSelected");
        if (mClimateFrontOffPresenter != null) {
            mClimateFrontOffPresenter.getAllProperty();
        }

        if (!mScrConfig.isAutoSeatTabAvailable()) {
            mSeatAnimation = false;
            mClimateSeatBasePresenter.updateInitialState();
        }
    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        if (!mScrConfig.isAutoSeatTabAvailable()) {
            mLeftSeatHolder.setVisibility(View.INVISIBLE);
            mRightSeatHolder.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * @brief Method to register the button events of front fragment.
     */
    private void intiBaseView(View view) {
        TraceLog.entryLog();

        mTxtBtnMaxDefrostStatus = view.findViewById(R.id.button_max_defrost);
        mTxtBtnRearWindowDefrost = view.findViewById(R.id.button_rear_defrost);
        mTxtBtnFrontDefrostStatus = view.findViewById(R.id.button_front_defrost);

        mRelativeOn = view.findViewById(R.id.relative_on);

        mImageRearDefrost = view.findViewById(R.id.img_rear_defrost);
        mImageMaxDefrost = view.findViewById(R.id.img_max_defrost);
        mImageFrontDefrost = view.findViewById(R.id.img_front_defrost);

        mRelativeMaxDefrost = view.findViewById(R.id.relative_max_defrost);
        mRelativeRearDefrost = view.findViewById(R.id.relative_rear_defrost);
        mRelativeFrontDefrost = view.findViewById(R.id.relative_front_defrost);

        mRelativeMaxDefrost.setOnTouchListener(this);
        mRelativeRearDefrost.setOnTouchListener(this);
        mRelativeFrontDefrost.setOnTouchListener(this);
        mRelativeOn.setOnTouchListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief : Set value for textView
     */
    private void setTextValues() {
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()
                || mScrConfig.isTenPointTwoFive() || mScrConfig.isSevenInch()) {
            mTxtBtnRearWindowDefrost.setText(getContext().getResources()
                    .getString(hmi.common.resources.R.string.cf_text_rear_button));
            mTxtBtnMaxDefrostStatus.setText(getContext().getResources()
                    .getString(hmi.common.resources.R.string.cf_text_max_climate_off));
            if (mScrConfig.isBevVehicle()) {
                mTxtBtnFrontDefrostStatus.setText(getContext().getResources()
                        .getString(hmi.common.resources.R.string.cf_text_max_climate_off));
            } else {
                mTxtBtnFrontDefrostStatus.setText(getContext().getResources()
                        .getString(hmi.common.resources.R.string.cf_text_climate_off_front));
            }

        } else {
            mTxtBtnRearWindowDefrost.setText(getContext().getResources()
                    .getString(hmi.common.resources.R.string.cf_text_rear_button));
            mTxtBtnMaxDefrostStatus.setText(getContext().getResources()
                    .getString(hmi.common.resources.R.string.cf_text_max_climate_off));
            mTxtBtnFrontDefrostStatus.setText(getContext().getResources()
                    .getString(hmi.common.resources.R.string.cf_text_climate_off_front));
        }
    }

    /**
     * @breif Method to init view.
     * @param view Current view reference of the fragment.
     */
    @Override
    public void initView(View view) {
        if (!mScrConfig.isAutoSeatTabAvailable()) {
            mLeftSeatHolder = view.findViewById(R.id.frame_left_seat_container);
            if (mLeftSeatHolder != null) {
                mLeftSeatHolder.setVisibility(View.INVISIBLE);
            }
            mRightSeatHolder = view.findViewById(R.id.frame_right_seat_container);
            if (mRightSeatHolder != null) {
                mRightSeatHolder.setVisibility(View.INVISIBLE);
            }
        }
    }

    /**
     * @breif Method load the Left hand driver, For left hand driver HU will be the left hand
     *        side position , Loading the driver view to the left side and passenger view to the
     *        right side in head unit.
     */
    @Override
    public void loadLeftHandDrive() {
        TraceLog.entryLog();
        if (isAdded()) {
            loadLeftSeat(mClimateDriverFragment);
            loadRightSeat(mClimatePassengerFragment);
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
        if (isAdded()) {
            loadRightSeat(mClimateDriverFragment);
            loadLeftSeat(mClimatePassengerFragment);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onInitViewAnimation() {
        if (!mScrConfig.isAutoSeatTabAvailable() && !mSeatAnimation) {
            mSeatAnimation = true;
            /*
             * Clearing old animation reference.*/
            if (mLeftSeatHolder != null && mRightSeatHolder != null) {
                mLeftSeatHolder.clearAnimation();
                mRightSeatHolder.clearAnimation();
                mLeftSeatHolder.setVisibility(View.VISIBLE);
                mRightSeatHolder.setVisibility(View.VISIBLE);
                mLeftSeatHolder.startAnimation(mLeftAnimation);
                mRightSeatHolder.startAnimation(mRightAnimation);
            }
        }
    }

    /**
     * @breif Method to load the fragment to the left container of the page.
     * @param fragment Fragment instance to load.
     */
    private void loadLeftSeat(Fragment fragment) {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_left_seat_container, fragment).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to load the fragment to the right container of the page.
     * @param fragment Fragment instance to load.
     */
    private void loadRightSeat(Fragment fragment) {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_right_seat_container, fragment).commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @breif Method get called when animation gets started.
     * @param animation Current animation
     */
    @Override
    public void onAnimationStart(Animation animation) {

    }

    /**
     * @breif Method get called when animation end.
     * @param animation Current animation
     */
    @Override
    public void onAnimationEnd(Animation animation) {
        if (!mScrConfig.isAutoSeatTabAvailable()) {
            mLeftSeatHolder.setVisibility(View.VISIBLE);
            mRightSeatHolder.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @breif Method get called when animation gets repeated.
     * @param animation Current animation
     */
    @Override
    public void onAnimationRepeat(Animation animation) {

    }

    /**
     * @breif Method gets called on fragment destroyed.
     */
    @Override
    public void onDestroyView() {
        unregisterObserver();
        super.onDestroyView();
    }
}

