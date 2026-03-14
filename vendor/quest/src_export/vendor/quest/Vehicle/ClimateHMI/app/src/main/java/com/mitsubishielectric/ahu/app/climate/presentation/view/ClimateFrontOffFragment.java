/**
 * @file ClimateFrontOffFragment.java
 * @brief ClimateFrontOffFragment loads climate front off fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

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
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomFrameLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomImageButton;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomLinearLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomRelativeLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomTextView;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.SegmentProgress;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.ClimateFrontOffPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.IClimateFrontOffPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.ClimateSeatBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.IClimateSeatBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.ClimateDriverFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.ClimatePassengerFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimateSeatBaseView;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief ClimateFrontOffFragment loads view for Climate front off properties.
 */
public class ClimateFrontOffFragment extends Fragment implements IClimateFrontOffView, IBasePager,
        View.OnTouchListener, IClimateSeatBaseView, ITouchUpdater, Animation.AnimationListener {

    /**
     * Instance of ITouchToneListener
     */
    ITouchToneListener mToneListener;

    /**
     * Instance of Fragment
     */
    Fragment mParentFragment;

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
    private ClimateDriverFragment mClimateDriverFragment;

    /**
     * Instance of the ClimatePassengerFragment.
     */
    private ClimatePassengerFragment mClimatePassengerFragment;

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
    private CustomFrameLayout mRelativeOn;

    /**
     * Layout container for Max Defrost
     */
    private CustomFrameLayout mRelativeMaxDefrost;

    /**
     * Layout container for Max Defrost space view
     */
    private View mRelativeMaxDefrostSpaceView;

    /**
     * Layout container for Front Defrost
     */
    private CustomFrameLayout mRelativeFrontDefrost;

    /**
     * Layout container for Front Defrost
     */
    private CustomRelativeLayout mClimateOffBlower;

    /**
     * Layout container for Rear Defrost
     */
    private CustomFrameLayout mRelativeRearDefrost;

    /**
     * Textview for  Sync
     */
    private CustomTextView mTextviewSync;

    /**
     * CustomImageButton for  Recirc
     */
    private CustomImageButton mImageButtonRecirc;

    /**
     * Textview  for Auto
     */
    private CustomTextView mTextviewAuto;

    /**
     * LinearLayout  for Left Temperature
     */
    private CustomLinearLayout mLinearAutomaticLeft;

    /**
     * Relative  for Right Temperature
     */
    private CustomRelativeLayout mRelativeAutomaticRight;

    /**
     * Instance of action tracker.
     */
    private boolean mActionDown = false;

    /**
     * Page id state
     */
    private final int mPageId = Constants.PageId.FRONT_OFF;

    /**
     * Variable to hold the bounds of view.
     */
    private Rect mViewRect;

    /**
     * Instance of the config.
     */
    private ScreenConfig mScrConfig;

    /**
     * Instance of the Util class
     */
    private IUtil mUtil;
    /**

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
     * @brief Default constructor.
     */
    public ClimateFrontOffFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mUtil = Util.getInstance();
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @brief Method returns the instance of this class.
     * @return: fragment
     */
    public static ClimateFrontOffFragment newInstance() {
        TraceLog.entryLog();
        Bundle args = new Bundle();
        ClimateFrontOffFragment fragment = new ClimateFrontOffFragment();
        fragment.setArguments(args);
        TraceLog.exitLog();
        return fragment;
    }

    /**
     * @biref Method will get called on the fragment page creation.
     * @param savedInstanceState Data bundle instance of the activity.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mSeatAnimation = false;
        if (!mIsInitialized) {
            mIsInitialized = true;
            mClimateFrontOffPresenter = new ClimateFrontOffPresenter(getContext(),
                    this, this);
            if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
                mClimateDriverFragment = ClimateDriverFragment.newInstance();
                mClimatePassengerFragment = ClimatePassengerFragment.newInstance();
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
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return mFrontOffFragmentView : view.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        int viewId = ScreenConfig.getInstance().getFrontHvacControlOffViewId();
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
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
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
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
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
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            mLeftSeatHolder.setVisibility(View.INVISIBLE);
            mRightSeatHolder.setVisibility(View.INVISIBLE);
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
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_ON_TOUCH_ID, i);
        try {
            if (i == MotionEvent.ACTION_DOWN) {
                mViewRect = new Rect(v.getLeft(), v.getTop(), v.getRight(), v.getBottom());
                TraceLog.log(Log.WARN, TAG, " ACTION_DOWN mViewRect " + mViewRect.flattenToString());
                mActionDown = true;
                v.setPressed(true);
                mClimateFrontOffPresenter.onViewTouchEvent(v.getId(), mActionDown);
            } else if ((i == MotionEvent.ACTION_UP
                    || i == MotionEvent.ACTION_CANCEL) && mActionDown) {
                TraceLog.log(Log.INFO, TAG, " ACTION_CANCEL|ACTION_UP ");

                mActionDown = false;
                v.setPressed(false);
                mClimateFrontOffPresenter.onViewTouchEvent(v.getId(), mActionDown);
            } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
                TraceLog.log(Log.INFO, TAG, " mActionDown " + mActionDown + " ACTION_MOVE " + v.getLeft()
                        + " " + (int) event.getX() + " " + v.getTop() + " " + (int) event.getY());

                if (mViewRect != null && !mViewRect.contains(v.getLeft() + (int) event.getX(),
                        v.getTop() + (int) event.getY()) && mActionDown) {
                    TraceLog.log(Log.INFO, TAG, " ACTION_MOVE onViewTouchEvent sent");

                    // User moved outside bounds, trigger Not Pressed
                    mActionDown = false;
                    v.setPressed(false);
                    mClimateFrontOffPresenter.onViewTouchEvent(v.getId(), mActionDown);
                }
            } else {
                TraceLog.log(Log.DEBUG, TAG, " ACTION onViewTouchEvent not valid");
            }
        } catch (IllegalStateException e) {
            mLogUtility.warn(Constants.LOG_CLIMATE_HMI_ILLEGALSTATE_ERROR);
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
        } else if (viewId == R.id.relative_on || viewId == R.id.climate_off_blower
                || viewId == R.id.li_automatic_left || viewId == R.id.li_automatic_right) {
            TraceLog.log(TAG, "off press status : " + status);
            mClimateFrontOffPresenter.onClimateStatusViewChanged(status);
        } else {
            TraceLog.log(Log.INFO, TAG, "Value not recognized");
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_ON_TOUCH_ID, "Value not recognized");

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
                if (mScrConfig.isSevenInch() && mRelativeMaxDefrostSpaceView != null) {
                    mRelativeMaxDefrostSpaceView.setVisibility(View.VISIBLE);
                }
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
                if (mScrConfig.isSevenInch() && mRelativeMaxDefrostSpaceView != null) {
                    mRelativeMaxDefrostSpaceView.setVisibility(View.GONE);
                }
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
        TraceLog.log(Log.INFO, TAG, "updateWlBlowerFeature isAvailable:" + isAvailable);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_WL_BLOWER_AVILABILITY, "isAvailable" + isAvailable);
        if (isAdded()) {
            SegmentProgress mSegmentProgress = getView().findViewById(R.id.blower_fan_progress);
            if (isAvailable) {
                mSegmentProgress.setVisibility(View.VISIBLE);
                mSegmentProgress.setCurrentSelected(status, false);
                mSegmentProgress.setDisabledView();
            } else {
                mSegmentProgress.setCurrentSelected(Constants.DEFAULT_INDEX_VALUE, false);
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
            CustomImageButton mRecric = getView().findViewById(R.id.button_RecirculateAir);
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
            CustomImageButton mRecirc = getView().findViewById(R.id.button_RecirculateAir);
            mRecirc.setImageDrawable(drawable);
            mRecirc.setVisibility(isAvailable ? View.VISIBLE : View.GONE);
            mRecirc.setEnabled(false);
        }
    }

    /**
     * @breif Method to register the observer.
     */
    @Override
    public void registerObserver() {
        mClimateFrontOffPresenter.start();
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            mClimateSeatBasePresenter.startObserving();
        }
    }

    /**
     * @breif Method to unregister the observer.
     */
    @Override
    public void unregisterObserver() {
        mClimateFrontOffPresenter.stop();
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            mClimateSeatBasePresenter.stopObserving();
        }
    }

    /**
     * @brief Method invokes when Page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.log(Log.DEBUG, TAG, "onPageSelected");
        if (mClimateFrontOffPresenter != null) {
            mClimateFrontOffPresenter.getAllProperty();
        }

        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            mSeatAnimation = false;
            mClimateSeatBasePresenter.updateInitialState();
        }
    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            mLeftSeatHolder.setVisibility(View.INVISIBLE);
            mRightSeatHolder.setVisibility(View.INVISIBLE);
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
     * @brief Method to register the button events of front fragment.
     */
    private void intiBaseView(View view) {
        TraceLog.entryLog();

        mToneListener = null;
        mParentFragment = getParentFragment();
        mToneListener = (ITouchToneListener) mParentFragment;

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


        if (mScrConfig.isSevenInch()) {
            mRelativeMaxDefrostSpaceView = view.findViewById(R.id.view1);

        }

        mRelativeMaxDefrost.setOnTouchListener(this);
        mRelativeMaxDefrost.setOnTouchToneListener(mToneListener);

        mRelativeRearDefrost.setOnTouchListener(this);
        mRelativeRearDefrost.setOnTouchToneListener(mToneListener);

        mRelativeFrontDefrost.setOnTouchListener(this);
        mRelativeFrontDefrost.setOnTouchToneListener(mToneListener);

        mRelativeOn.setOnTouchListener(this);
        mRelativeOn.setOnTouchToneListener(mToneListener);



        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            if (mClimateFrontOffPresenter.getLeftTempAvailability()) {
                mLinearAutomaticLeft = view.findViewById(R.id.li_automatic_left);
                mLinearAutomaticLeft.setOnTouchListener(this);
                mLinearAutomaticLeft.setOnTouchToneListener(mToneListener);
            }

            if (mClimateFrontOffPresenter.getRightTempAvailability()) {
                mRelativeAutomaticRight = view.findViewById(R.id.li_automatic_right);
                mRelativeAutomaticRight.setOnTouchListener(this);
                mRelativeAutomaticRight.setOnTouchToneListener(mToneListener);
            }

            view.findViewById(R.id.climate_off_blower).setOnTouchListener(this);
            mClimateOffBlower = view.findViewById(R.id.climate_off_blower);
            mClimateOffBlower.setOnTouchToneListener(mToneListener);

            mTextviewSync = view.findViewById(R.id.button_sync);
            mTextviewAuto = view.findViewById(R.id.button_auto);
            mImageButtonRecirc = view.findViewById(R.id.button_RecirculateAir);
            mTextviewSync.setOnTouchListener(this);
            mTextviewSync.setOnTouchToneListener(mToneListener);

            mTextviewAuto.setOnTouchListener(this);
            mTextviewAuto.setOnTouchToneListener(mToneListener);

            mImageButtonRecirc.setOnTouchListener(this);
            mImageButtonRecirc.setOnTouchToneListener(mToneListener);

        }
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
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            mLeftSeatHolder = view.findViewById(R.id.frame_left_seat_container);
            mRightSeatHolder = view.findViewById(R.id.frame_right_seat_container);
            if (mLeftSeatHolder == null || mRightSeatHolder == null) {
                return;
            }
            mLeftSeatHolder.setVisibility(View.INVISIBLE);
            mRightSeatHolder.setVisibility(View.INVISIBLE);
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
        if (isAdded()) {
            if (!mScrConfig.isSeatTabAvailable() && !mSeatAnimation && !mUtil.isPnetArchitecture()) {
                mSeatAnimation = true;

                if (mLeftSeatHolder == null || mRightSeatHolder == null) {
                    return;
                }
                /*
                 * Clearing old animation reference.*/
                mLeftSeatHolder.clearAnimation();
                mRightSeatHolder.clearAnimation();

                if (mScrConfig.isTenPointTwoFive()) {
                    mLeftSeatHolder.setVisibility(View.INVISIBLE);
                    mRightSeatHolder.setVisibility(View.INVISIBLE);
                } else {
                    mLeftSeatHolder.setVisibility(View.VISIBLE);
                    mRightSeatHolder.setVisibility(View.VISIBLE);
                    mLeftSeatHolder.startAnimation(mLeftAnimation);
                    mRightSeatHolder.startAnimation(mRightAnimation);
                }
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
        if (!mScrConfig.isSeatTabAvailable()) {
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
