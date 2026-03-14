/**
 * @file ClimateFrontFragment.java
 * @brief ClimateFrontFragment loads view for Front Climate properties.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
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
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomImageButton;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomImageView;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomRelativeLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomSegmentProgress;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomTextView;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.SegmentProgress;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.components.temperature.ITemperatureListener;
import com.mitsubishielectric.ahu.app.climate.common.components.temperature.TemperatureView;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.ClimateFrontPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.IClimateFrontPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.ClimateSeatBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat.IClimateSeatBasePresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.ClimateDriverFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.ClimatePassengerFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimateSeatBaseView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief ClimateFrontFragment loads view for Front Climate properties.
 */
public class ClimateFrontFragment extends Fragment implements IClimateFrontView, IBasePager,
        View.OnTouchListener, SegmentProgress.OnClickSegmentProgress, Animation
                .AnimationListener, IClimateSeatBaseView, ITouchUpdater, ITemperatureListener {

    /**
     * Variable that holds the default selected index
     */
    private static final int BLOWER_SPEED_SNA = 127;

    /**
     * Instance of ITouchToneListener
     */
    ITouchToneListener mToneListener;

    /**
     * Instance of Fragment
     */
    Fragment mParentFragment;

    /**
     * Instance of Climate Front Presenter
     */
    private IClimateFrontPresenter mClimateFrontPresenter;

    /**
     * Instance of Climate Front Presenter
     */
    private IPageLoaderListener mPageLoaderListener;

    /*
     * Image button for Sync
     */
    private CustomTextView mBtnSyncTemp;

    /*
     * Image button for Max Defrost
     */
    private TextView mBtnMaxDefrost;

    /*
     * Image button for Rear window defogger
     */
    private TextView mBtnRearDefrost;

    /*
     * Image button for Front window defogger
     */
    private TextView mBtnFrontDefrost;

    /*
     * RelativeLayout for Max window defogger
     */
    private CustomRelativeLayout mRelativeMaxDefrost;

    /*
     * View for sync
     */
    private View mViewSync;

    /*
     * RelativeLayout for Front window defogger
     */
    private CustomRelativeLayout mRelativeFrontDefrost;

    /*
     * RelativeLayout for Rear window defogger
     */
    private CustomRelativeLayout mRelativeRearDefrost;

    /*
     * Button for Max AC
     */
    private CustomTextView mBtnMaxAc;

    /*
     * Image button for AC
     */
    private CustomTextView mBtnAcPower;

    /*
     * Image button for Recirculation
     */
    private CustomImageButton mBtnRecirculation;

    /*
     * Image button for Auto
     */
    private CustomTextView mBtnAutoStatus;

    /*
     * Image button for Climate off
     */
    private CustomTextView mBtnClimateOnOff;

    /*
     * View for Air flow to panel
     */
    private CustomRelativeLayout mAirflowPanelBg;

    /*
     * View for Air flow to floor
     */
    private CustomRelativeLayout mAirflowFloorBg;

    /*
     * View for Air flow defrost
     */
    private CustomRelativeLayout mAirflowWindshieldBg;

    /*
     * View for Air flow panel/feet
     */
    private CustomRelativeLayout mAirflowPanelFloorBg;

    /*
     * View for Air flow windshield/feet
     */
    private CustomRelativeLayout mAirflowWindshieldFloorBg;

    /*
     * Image button for Air flow defrost
     */
    private CustomImageView mBtnAirflowWindshield;

    /*
     * Image button for Air flow to panel
     */
    private CustomImageView mBtnAirPanel;

    /*
     * Image view for driver graphics
     */
    private ImageView mImgDriverGraphics;

    /*
     * Image button for Air flow to floor
     */
    private CustomImageView mBtnAirFloor;

    /*
     * Image button for Air flow to panel/floor
     */
    private CustomImageView mBtnAirPanelFloor;

    /*
     * Image button for Air flow to Windshield/Feet
     */
    private CustomImageView mBtnAirWindshieldFloor;

    /*
     * Image button for Max Defrost
     */
    private ImageView mImgMaxDefrost;

    /*
     * Image button for Front Defrost
     */
    private ImageView mImgFrontDefrost;

    /*
     * Image button for Rear Defrost
     */
    private ImageView mImgRearDefrost;

    /**
     * Layout for fan speed image
     */
    private CustomSegmentProgress mBlowerProgress;

    /**
     * Layout for driver temp.
     */
    private TemperatureView mLeftTempContainer;

    /**
     * Layout for passenger temp.
     */
    private TemperatureView mRightTempContainer;

    /**
     * Layout for passenger temp.
     */
    private View mBottomViewContainer;

    /**
     * Driver seat view
     */
    private FrameLayout mLeftSeatHolder;

    /**
     * Passenger seat view
     */
    private FrameLayout mRightSeatHolder;

    /**
     * AC button view
     */
    private CustomRelativeLayout mBtnAc;

    /**
     * Defrost button view
     */
    private View mBtnRearDefrostView;

    /**
     * MAX AC button view
     */
    private RelativeLayout mBtnMaxAcView;

    /**
     * AC button view
     */
    private CustomRelativeLayout mBtnAuto;

    /**
     * Passenger seat view
     */
    private TextView mBlowerFanAuto;

    /**
     * Parent activity context.
     */
    private Context mContext;

    /**
     * Windshield view.
     */
    private View mViewWindshieldDivider;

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
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of action tracker.
     */
    private boolean mActionDown = false;

    /**
     * Instance of the util constant.
     */
    private ScreenConfig mScrConfig;

    /**
     * Variable to hold the bounds of view.
     */
    private Rect mViewRect;

    /**
     * Initial state
     */
    private int mPowerStatus;

    /**
     * Page id state
     */
    private final int mPageId = Constants.PageId.FRONT_ON;

    /**
     * Initial state
     */
    private boolean mSeatAnimation;

    /**
     * To check whether the screen is transparent or not
     */
    private boolean mIsTransparent;

    /**
     * Instance of the Util class
     */
    private IUtil mUtil;

    /**
     * Instance of the Util classview
     */
    private View mView1;

    /**
     * Instance of the Util classview
     */
    private View mView2;

    /**
     * Instance of the Util classview
     */
    private View mView3;

    /**
     * Instance of the Util classview
     */
    private View mView4;

    /**
     * @brief Default constructor.
     */
    public ClimateFrontFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
        mUtil = Util.getInstance();
    }

    /**
     * @brief Method returns the instance of this class.
     * @return fragment instance
     */
    public static ClimateFrontFragment newInstance() {
        TraceLog.entryLog();
        Bundle args = new Bundle();
        ClimateFrontFragment fragment = new ClimateFrontFragment();
        fragment.setArguments(args);
        TraceLog.exitLog();
        return fragment;
    }

    /**
     * @breif Method gets called on Fragment crated.
     * @param savedInstanceState Bundle instance.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getContext();
        mClimateFrontPresenter =
                new ClimateFrontPresenter(mContext, this, this);

        if (!mScrConfig.isSeatTabAvailable()  && !mUtil.isPnetArchitecture()) {
            mClimateDriverFragment = ClimateDriverFragment.newInstance();
            mClimatePassengerFragment = ClimatePassengerFragment.newInstance();
            mClimateSeatBasePresenter = new ClimateSeatBasePresenter(this);
        }
        checkInitialPowerStatus();
        TraceLog.log(Log.INFO, TAG, "Climate Front page onCreate");
        mLogUtility.debug(Constants.LOG_CLIMATE_FRONT_PAGE_CREATED,
                "Climate Front page onCreate");
    }

    /**
     * @brief Method invokes when view is created
     *
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return: mFrontFragmentView
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        int viewId = ScreenConfig.getInstance().getFrontHvacControlViewId();
        TraceLog.exitLog();
        return inflater.inflate(viewId, container, false);
    }

    /**
     * @breif Method gets called on view is successfully crated.
     * @param view Current fragment view.
     * @param savedInstanceState Bundle instance.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Climate Front page onCreate view");
        initView(view);
        setTextValues();
        if (mPageLoaderListener != null) {
            mPageLoaderListener.onChildPageLoaded(mPageId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method get called on activity resumed.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.log(Log.INFO, TAG, "Climate Front page updateCurrentStatus");
        registerObserver();
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            mSeatAnimation = false;
            mClimateSeatBasePresenter.loadView(mContext);
        }
        mPowerStatus = mClimateFrontPresenter.getPowerStatus();
        mClimateFrontPresenter.updateCurrentStatus();
        if (mPowerStatus == Constants.STATUS_ON) {
            disableCompleteView(true);
        } else {
            disableCompleteView(false);
        }
        if (mUtil.isPnetArchitecture()) {
            // Set background for icons
            setBackgroundForPnet();
        }
    }

    /**
     * @brief Method get called on activity paused
     */
    @Override
    public void onPause() {
        unregisterObserver();
        TraceLog.log("make the temperatures and bottom view container invisible ");
        mLeftTempContainer.setVisibility(View.INVISIBLE);
        mLeftTempContainer.animate().cancel();
        mRightTempContainer.setVisibility(View.INVISIBLE);
        mRightTempContainer.animate().cancel();
        mBottomViewContainer.setVisibility(View.INVISIBLE);
        mBottomViewContainer.animate().cancel();
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            TraceLog.log(Log.INFO, TAG, "onPause Left/Right Invisible");
            if (mLeftSeatHolder != null && mRightSeatHolder != null) {
                mLeftSeatHolder.setVisibility(View.INVISIBLE);
                mLeftSeatHolder.animate().cancel();
                mRightSeatHolder.setVisibility(View.INVISIBLE);
                mRightSeatHolder.animate().cancel();
                mClimateSeatBasePresenter.deActivePage(mContext);
            }
        }
        super.onPause();
    }

    /**
     * @breif Method to add page sate listener.
     * @param listener Current listener.
     */
    @Override
    public void addPageStateListener(IPageLoaderListener listener) {
        mPageLoaderListener = listener;
    }

    /**
     * @brief Method to register the observer.
     */
    @Override
    public void registerObserver() {
        mClimateFrontPresenter.start();
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            mClimateSeatBasePresenter.startObserving();
        }
    }

    /**
     * @brief Method to un register the observer.
     */
    @Override
    public void unregisterObserver() {
        mClimateFrontPresenter.stop();
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            mClimateSeatBasePresenter.stopObserving();
        }
    }

    /**
     * @breif Method to check initial power status
     */
    public void checkInitialPowerStatus() {
        Bundle bundle = getArguments();
        if (bundle != null) {
            mPowerStatus = bundle.getInt(Constants.CLIMATE_INITIAL_POWER_STATUS);
            if (!isStateSaved()) {
                setArguments(null);
            } else {
                mLogUtility.warn(Constants.LOG_FRAGMENT_STATE_SAVED, "State saved");
            }
        }
        TraceLog.log(Log.INFO, TAG, "checkInitialPowerStatus() mPowerStatus: " + mPowerStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_INITIAL_POWER_STATUS, mPowerStatus);
    }


    /**
     * @brief Method to register the button
     *        events of front fragment.
     * @param view Current fragment view.
     */
    @Override
    public void initView(View view) {

        mToneListener = null;
        mParentFragment = getParentFragment();
        mToneListener = (ITouchToneListener) mParentFragment;
        initFrontBaseView(view);

        /*
         * Initialization of the seat view*/
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            initSeatView(view);
        }

        if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
            intiTriModeDetails(view);
        }
    }

    /**
     * @brief Method to register the button
     *        events of front fragment.
     * @param view Current fragment view.
     */
    public void initFrontBaseView(View view) {
        TraceLog.entryLog();
        mLeftTempContainer = view.findViewById(R.id.li_automatic_left);
        mLeftTempContainer.createView(mScrConfig.getFrontTemperatureType());
        mLeftTempContainer.setListener(this);

        mRightTempContainer = view.findViewById(R.id.li_automatic_right);
        mRightTempContainer.createView(mScrConfig.getFrontTemperatureType());
        mRightTempContainer.setListener(this);

        mBottomViewContainer = view.findViewById(R.id.li_blower_fan_progress);
        mBottomViewContainer.setVisibility(View.INVISIBLE);
        mBlowerProgress = view.findViewById(R.id.blower_fan_progress);
        mBlowerProgress.setItemSelectedListener(this);
        mBlowerProgress.setOnTouchToneListener(mToneListener);

        mRelativeMaxDefrost = view.findViewById(R.id.relative_max_defrost);
        mRelativeFrontDefrost = view.findViewById(R.id.relative_front_defrost);
        mRelativeRearDefrost = view.findViewById(R.id.relative_rear_defrost);

        view.findViewById(R.id.relative_max_defrost).setOnTouchListener(this);
        mRelativeMaxDefrost.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.relative_front_defrost).setOnTouchListener(this);
        mRelativeFrontDefrost.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.relative_rear_defrost).setOnTouchListener(this);
        mRelativeRearDefrost.setOnTouchToneListener(mToneListener);

        mImgMaxDefrost = view.findViewById(R.id.image_max_defrost);
        mImgFrontDefrost = view.findViewById(R.id.image_front_defrost);
        mImgRearDefrost = view.findViewById(R.id.image_rear_defrost);

        view.findViewById(R.id.button_sync).setOnTouchListener(this);
        mBtnSyncTemp = view.findViewById(R.id.button_sync);
        mBtnSyncTemp.setOnTouchToneListener(mToneListener);

        mViewSync = view.findViewById(R.id.v_sync);

        view.findViewById(R.id.button_ac).setOnTouchListener(this);
        mBtnAcPower = view.findViewById(R.id.button_ac);
        mBtnAcPower.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.button_max_ac).setOnTouchListener(this);
        mBtnMaxAc = view.findViewById(R.id.button_max_ac);
        mBtnMaxAc.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.button_RecirculateAir).setOnTouchListener(this);
        mBtnRecirculation = view.findViewById(R.id.button_RecirculateAir);
        mBtnRecirculation.setOnTouchToneListener(mToneListener);

        mBtnMaxDefrost = view.findViewById(R.id.button_max_defrost);

        mBtnRearDefrost = view.findViewById(R.id.button_rear_defrost);

        mBtnFrontDefrost = view.findViewById(R.id.button_front_defrost);

        mViewWindshieldDivider = view.findViewById(R.id.view4);

        view.findViewById(R.id.button_auto).setOnTouchListener(this);
        mBtnAutoStatus = view.findViewById(R.id.button_auto);
        mBtnAutoStatus.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.button_on_off).setOnTouchListener(this);
        mBtnClimateOnOff = view.findViewById(R.id.button_on_off);
        mBtnClimateOnOff.setOnTouchToneListener(mToneListener);


        int screenSize = ScreenResolution.getInstance(getActivity()).getScreenSize();
        if ((screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)
                && mPowerStatus == Constants.STATUS_OFF) {
            mBtnClimateOnOff.setVisibility(View.GONE);
            mBtnAutoStatus.setVisibility(View.GONE);
        }

        view.findViewById(R.id.button_airflow_windshield).setOnTouchListener(this);
        mBtnAirflowWindshield = view.findViewById(R.id.button_airflow_windshield);
        mBtnAirflowWindshield.setOnTouchToneListener(mToneListener);
        /*CACDF-165516 Remove View of windshield [front defrost]*/
        mBtnAirflowWindshield.setVisibility(View.GONE);

        view.findViewById(R.id.button_air_panel).setOnTouchListener(this);
        mBtnAirPanel = view.findViewById(R.id.button_air_panel);
        mBtnAirPanel.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.button_air_floor).setOnTouchListener(this);
        mBtnAirFloor = view.findViewById(R.id.button_air_floor);
        mBtnAirFloor.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.button_air_panel_floor).setOnTouchListener(this);
        mBtnAirPanelFloor = view.findViewById(R.id.button_air_panel_floor);
        mBtnAirPanelFloor.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.button_air_windshield_feet).setOnTouchListener(this);
        mBtnAirWindshieldFloor = view.findViewById(R.id.button_air_windshield_feet);
        mBtnAirWindshieldFloor.setOnTouchToneListener(mToneListener);

        mBlowerFanAuto = view.findViewById(R.id.blower_fan_auto);

        view.findViewById(R.id.li_airflow_windshield).setOnTouchListener(this);
        mAirflowWindshieldBg = view.findViewById(R.id.li_airflow_windshield);
        mAirflowWindshieldBg.setOnTouchToneListener(mToneListener);
        /*CACDF-165516 Remove View of windshield [front defrost]*/
        mAirflowWindshieldBg.setVisibility(View.GONE);

        view.findViewById(R.id.li_airflow_panel).setOnTouchListener(this);
        mAirflowPanelBg = view.findViewById(R.id.li_airflow_panel);
        mAirflowPanelBg.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.li_airflow_floor).setOnTouchListener(this);
        mAirflowFloorBg = view.findViewById(R.id.li_airflow_floor);
        mAirflowFloorBg.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.li_airflow_windshield_floor).setOnTouchListener(this);
        mAirflowWindshieldFloorBg = view.findViewById(R.id.li_airflow_windshield_floor);
        mAirflowWindshieldFloorBg.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.li_airflow_panel_floor).setOnTouchListener(this);
        mAirflowPanelFloorBg = view.findViewById(R.id.li_airflow_panel_floor);
        mAirflowPanelFloorBg.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.rl_button_ac).setOnTouchListener(this);
        mBtnAc = view.findViewById(R.id.rl_button_ac);
        mBtnAc.setOnTouchToneListener(mToneListener);

        view.findViewById(R.id.rl_auto).setOnTouchListener(this);
        mBtnAuto = view.findViewById(R.id.rl_auto);
        mBtnAuto.setOnTouchToneListener(mToneListener);


        view.findViewById(R.id.rl_button_max_ac).setOnTouchListener(this);
        mBtnMaxAcView = view.findViewById(R.id.rl_button_max_ac);

        view.findViewById(R.id.relative_rear_defrost).setOnTouchListener(this);
        mBtnRearDefrostView = view.findViewById(R.id.relative_rear_defrost);

        mView1 = view.findViewById(R.id.view1);
        mView2 = view.findViewById(R.id.view2);
        mView3 = view.findViewById(R.id.view3);
        mView4 = view.findViewById(R.id.view4);
        TraceLog.exitLog();
    }

    /**
     * @brief : visible to views.
     */
    private void setViewVisible(View view) {
        if (view != null) {
            view.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief : Load Passenger and seat views
     */
    private void initSeatView(View view) {
        mLeftSeatHolder = view.findViewById(R.id.frame_left_seat_container);
        if (mLeftSeatHolder != null) {
            TraceLog.log(Log.INFO, TAG, "initSeatView Left Invisible");
            mLogUtility.debug(Constants.LOG_CLIMATE_HMI_LEFT_SEAT_VIEW_INVISIBLE);
            mLeftSeatHolder.setVisibility(View.INVISIBLE);
        }
        mRightSeatHolder = view.findViewById(R.id.frame_right_seat_container);
        if (mRightSeatHolder != null) {
            TraceLog.log(Log.INFO, TAG, "initSeatView Right Invisible");
            mLogUtility.debug(Constants.LOG_CLIMATE_HMI_RIGHT_SEAT_VIEW_INVISIBLE);
            mRightSeatHolder.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * @breif Method to  init wl extra details.
     * @param view Current frg view.
     */
    private void intiTriModeDetails(View view) {
        mImgDriverGraphics = view.findViewById(R.id.img_driver_graphics);
    }

    /**
     * @brief : Set value for textView
     */
    private void setTextValues() {
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()
                || mScrConfig.isTenPointTwoFive() || mScrConfig.isSevenInch())  {
            mBtnRearDefrost.setText(Util.getStringResource(getContext(), ResourceConstants
                    .CLIMATE_REAR_TEXT));
            mBtnMaxDefrost.setText(Util.getStringResource(getContext(), ResourceConstants
                    .CLIMATE_MAX_TEXT));
            if (mScrConfig.isBevVehicle()) {
                mBtnFrontDefrost.setText(Util.getStringResource(getContext(), ResourceConstants
                        .CLIMATE_MAX_TEXT));
            } else {
                mBtnFrontDefrost.setText(Util.getStringResource(getContext(), ResourceConstants
                        .CLIMATE_FRONT_TEXT));
            }
        }
    }

    /**
     * @param colorId AC Status button color id.
     * @param statusAc status of AC
     */
    @Override
    public void updateAcStatus(int colorId, boolean statusAc) {
        if (isAdded()) {
            mBtnAcPower.setSelected(statusAc);
        }
    }

    /**
     * @brief Method to update view for Auto mode
     * @param colorId Auto button color id Status
     * @param statusAutoView status of Auto view
     */
    @Override
    public void updateAutoView(int colorId, boolean statusAutoView) {
        if (isAdded()) {
            if (statusAutoView) {
                mBtnAutoStatus.setSelected(true);
            } else {
                mBtnAutoStatus.setSelected(false);
            }
        }
    }

    /**
     * @brief Method to update Climate Status
     * @param colorId Climate Status color.
     * @param climateStatus status of climate
     */
    @Override
    public void updateClimateStatusView(int colorId, boolean climateStatus) {
        if (isAdded()) {
            mBtnClimateOnOff.setTextColor(colorId);
            if (climateStatus) {
                mBtnClimateOnOff.setSelected(true);
            } else {
                mBtnClimateOnOff.setSelected(false);
            }
        }
    }

    /**
     * @brief Method to update Climate Status
     */
    @Override
    public void hideOffFeatureView() {
        mBtnClimateOnOff.setVisibility(View.INVISIBLE);
    }

    /**
     * @brief Method to update view for Rear De-Mist
     * @param colorId Rear-Demist Status color id
     * @param rearDefrostIcon Rear Defrost Status icon.
     * @param rearDefrostStatus status of rear defrost
     */
    @Override
    public void updateRearDefrostView(int colorId, Drawable rearDefrostIcon, boolean rearDefrostStatus) {
        if (isAdded()) {
            if (mImgRearDefrost != null) {
                mImgRearDefrost.setImageDrawable(rearDefrostIcon);
                mRelativeRearDefrost.setSelected(rearDefrostStatus);
                mBtnRearDefrost.setSelected(rearDefrostStatus);
            }
        }
    }

    /**
     * @brief Method to update MAX AC mode
     * @param colorId Maximum AC Status color id.
     * @param maxAcStatus status of max Ac
     */
    @Override
    public void updateMaxAcView(int colorId, boolean maxAcStatus) {
        TraceLog.log(Log.DEBUG, "updateMaxDefrostView maxDefrostStatus : ",
                    "" + maxAcStatus);
        if (isAdded()) {
            mBtnMaxAc.setSelected(maxAcStatus);
            mBtnMaxAcView.setSelected(maxAcStatus);
        }
    }

    /**
     * @brief Method to update MAX DEFROST mode
     * @param colorId Maximum DEFROST Status color id.
     * @param maxDefrostStatus status of max defrost view
     */
    @Override
    public void updateMaxDefrostView(int colorId, boolean maxDefrostStatus) {
        if (isAdded()) {
            TraceLog.log(Log.INFO, "updateMaxDefrostView maxDefrostStatus : ",
                    "" + maxDefrostStatus);
            mRelativeMaxDefrost.setSelected(maxDefrostStatus);
            mBtnMaxDefrost.setSelected(maxDefrostStatus);
            if (mImgMaxDefrost != null) {
                mImgMaxDefrost.setColorFilter(colorId);
            }
        }
    }

    /**
     * @brief Method to update Front Defrost mode
     * @param colorId Front Defrost Status color id.
     * @param status status of fron defrost view.
     */
    @Override
    public void updateFrontDefrostView(int colorId, boolean status) {
        if (isAdded()) {
            TraceLog.log(Log.INFO, "updateFrontDefrostView frontDefrostStatus : ",
                    "" + status);
            mRelativeFrontDefrost.setSelected(status);
            mBtnFrontDefrost.setSelected(status);
            if (mImgFrontDefrost != null) {
                mImgFrontDefrost.setColorFilter(colorId);
            }
        }
    }

    /**
     * @brief Method to update view for Sync
     * @param colorId Sync Status color id.
     * @param syncStatus status of sync
     */
    @Override
    public void updateSyncView(int colorId, boolean syncStatus) {
        if (isAdded()) {
            TraceLog.log(Log.INFO, "updateSyncView syncStatus : ", "" + syncStatus);
            mBtnSyncTemp.setSelected(syncStatus);
        }
    }

    /**
     * @brief Method to update view for Recirculation
     * @param drawable Recirculation Status drawable.
     * @param status status of recirculation view
     */
    @Override
    public void updateRecirculationView(Drawable drawable, boolean status) {
        if (isAdded()) {
            TraceLog.log(Log.INFO, "updateRecirculationView status : ", "" + status);
            mBtnRecirculation.setImageDrawable(drawable);
            if (status) {
                mBtnRecirculation.setSelected(true);
            } else {
                mBtnRecirculation.setSelected(false);
            }
        }
    }

    /**
     * @brief Method to update view for Fan Speed
     * @param speed Fan Speed
     */
    @Override
    public void updateBlowerSpeedView(int speed) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Notifying blower speed " + speed);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_BLOWER_SPEED_VIEW, speed);
        if (isAdded()) {
            if (speed != BLOWER_SPEED_SNA) {
                mBlowerFanAuto.setVisibility(View.GONE);
                mBlowerProgress.setCurrentSelected(speed, false);
            } else {
                mBlowerProgress.setCurrentSelected(Constants.DEFAULT_INDEX_VALUE, false);
                TraceLog.log(Log.INFO, TAG, "Notifying blower speed " + speed);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Temperature on Right Side
     * @param temperature Temperature
     * @param isValid Valid or not
     */
    @Override
    public void updateRightTemperatureView(String temperature, int isValid) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Notifying Temperature " + temperature);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_RIGHT_TEMPERATURE_TEXT_VIEW, temperature);
        if (isAdded()) {
            if (isValid == HvacServiceInterfaceConstants.VALID_VALUE) {
                mRightTempContainer.setTemp(temperature);
            } else {
                mRightTempContainer.setTemp(ResourceConstants.CF_TEXT_TEMP_DASH);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Right Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Right Side
     *        Temperature View.
     * @param temperature status of Right Side Temperature View.
     */
    @Override
    public void updateRightTemperatureView(int temperature) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Notifying Temperature " + temperature);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_RIGHT_TEMPERATURE_PROGRESS_VIEW, temperature);
        if (isAdded()) {
            mRightTempContainer.updateProgress(temperature);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Left Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Left Side
     *        Temperature View.
     * @param temperature status of Left Side Temperature View.
     */
    @Override
    public void updateLeftTemperatureView(int temperature) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Notifying Temperature " + temperature);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_LEFT_TEMPERATURE_PROGRESS_VIEW, temperature);
        if (isAdded()) {
            mLeftTempContainer.updateProgress(temperature);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Temperature on Left Side
     * @param temperature Temperature
     * @param isValid Valid or not
     */
    @Override
    public void updateLeftTemperatureView(String temperature, int isValid) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Notifying Temperature " + temperature);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_LEFT_TEMPERATURE_TEXT_VIEW, temperature);
        if (isAdded()) {
            if (isValid == HvacServiceInterfaceConstants.VALID_VALUE) {
                mLeftTempContainer.setTemp(temperature);
            } else {
                mLeftTempContainer.setTemp(ResourceConstants.CF_TEXT_TEMP_DASH);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for disabling View of Recirculation
     */
    @Override
    public void disableRecirculationView() {
        if (isAdded()) {
            mBtnRecirculation.setEnabled(false);
        }
    }

    /**
     * @brief Method for enabling View of Recirculation
     */
    @Override
    public void enableRecirculationView() {
        if (isAdded()) {
            mBtnRecirculation.setEnabled(true);
        }
    }

    /**
     * @brief Method for enabling View of AC
     */
    @Override
    public void enableAcView() {
        if (isAdded()) {
            mBtnAc.setEnabled(true);
            mBtnAcPower.setEnabled(true);
        }

    }

    /**
     * @brief Method for disabling View of AC
     */
    @Override
    public void disableAcView() {
        if (isAdded()) {
            mBtnAc.setEnabled(false);
            mBtnAcPower.setEnabled(false);
        }

    }

    /**
     * @brief Method for enabling View of MAX AC
     */
    @Override
    public void enableMaxAcView() {
        if (isAdded()) {
            mBtnMaxAcView.setEnabled(true);
            mBtnMaxAc.setEnabled(true);
        }
    }

    /**
     * @brief Method for disabling View of MAX AC
     */
    @Override
    public void disableMaxAcView() {
        if (isAdded()) {
            mBtnMaxAcView.setEnabled(false);
            mBtnMaxAc.setEnabled(false);
        }
    }

    /**
     * @brief Method for enabling View of Rear Defrost
     */
    @Override
    public void enableRearDefrostView() {
        if (isAdded()) {
            mBtnRearDefrostView.setEnabled(true);
            mBtnRearDefrost.setEnabled(true);
            mImgRearDefrost.setEnabled(true);
        }
    }

    /**
     * @brief Method for enabling View of AUTO
     */
    @Override
    public void enableAutoView() {
        if (isAdded()) {
            mBtnAuto.setEnabled(true);
            mBtnAutoStatus.setEnabled(true);
        }
    }

    /**
     * @brief Method for disabling View of AUTO
     */
    @Override
    public void disableAutoView() {
        if (isAdded()) {
            mBtnAuto.setEnabled(false);
            mBtnAutoStatus.setEnabled(false);
        }
    }

    /**
     * @brief Method for converting drawable state
     * @param drawable icon background
     * @return  selected drawable icon background
     */
    public Drawable getDrawableSelectedState(Drawable drawable) {
        if (drawable != null) {
            if (drawable.getState().length > 0) {
                drawable.setState(new int[]{android.R.attr.state_selected});
            }
        }
        return drawable;
    }

    /**
     * @brief Method to update view for Air Flow on Face
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     * @param airFlowStatus status of air flow view
     */
    @Override
    public void updateAirFlowPanelView(int colorId, Drawable drawable, boolean airFlowStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                TraceLog.log(Log.INFO, TAG, "updateAirFlowPanelView_Pnet" + airFlowStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATE_AIRFLOW_PANEL_VIEW_PNET, airFlowStatus);
                mBtnAirPanel.setImageDrawable(drawable);
                mAirflowPanelBg.setSelected(airFlowStatus);
                mBtnAirPanel.setSelected(airFlowStatus);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Air Flow on Face
     * @param colorId status of Face Air Flow View.
     * @param drawable icon drawable to be updated
     * @param backgroundDrawable icon drawable for background
     */
    @Override
    public void updateAirFlowPanelView(int colorId, Drawable drawable, Drawable backgroundDrawable) {
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mAirflowPanelBg.setBackground(backgroundDrawable);
                mBtnAirPanel.setImageDrawable(drawable);
            }
        }
    }

    /**
     * @brief Method to update view for Air Flow on Feet
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     * @param airFlowStatus status of air flow view
     */
    @Override
    public void updateAirFlowFloorView(int colorId, Drawable drawable, boolean airFlowStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                TraceLog.log(Log.INFO, TAG, "updateAirFlowFloorView_Pnet" + airFlowStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATE_AIRFLOW_FLOOR_VIEW_PNET, airFlowStatus);
                mBtnAirFloor.setImageDrawable(drawable);
                mAirflowFloorBg.setSelected(airFlowStatus);
                mBtnAirFloor.setSelected(airFlowStatus);
            }
        }
        TraceLog.exitLog();
    }

    /**
     *
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     * @param backgroundDrawable Backround Drawable for the layout
     */
    @Override
    public void updateAirFlowFloorView(int colorId, Drawable drawable, Drawable backgroundDrawable) {
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mAirflowFloorBg.setBackground(backgroundDrawable);
                mBtnAirFloor.setImageDrawable(drawable);
            }
        }
    }

    @Override
    public void updateAirFlowWindshieldFloorView(int colorId, Drawable drawable, boolean airFlowStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                TraceLog.log(Log.INFO, TAG, "updateAirFlowWindshieldFloorView_Pnet" + airFlowStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATE_WINDSHIELD_FLOOR_VIEW_PNET, airFlowStatus);
                mBtnAirWindshieldFloor.setImageDrawable(drawable);
                mBtnAirWindshieldFloor.setSelected(airFlowStatus);
                mAirflowWindshieldFloorBg.setSelected(airFlowStatus);
            }
        }
        TraceLog.exitLog();
    }

    @Override
    public void updateAirFlowPanelFloorView(int colorId, Drawable drawable, boolean airFlowStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                TraceLog.log(Log.INFO, TAG, "updateAirFlowPanelFloorView_Pnet" + airFlowStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATE_PANEL_FLOOR_VIEW_PNET, airFlowStatus);
                mBtnAirPanelFloor.setImageDrawable(drawable);
                mAirflowPanelFloorBg.setSelected(airFlowStatus);
                mBtnAirPanelFloor.setSelected(airFlowStatus);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Air Flow on WindShield
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     * @param airFlowStatus status of air flow
     */
    @Override
    public void updateAirFlowWindShieldView(int colorId, Drawable drawable, boolean airFlowStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                TraceLog.log(Log.INFO, TAG, "updateAirFlowWindShieldView_Pnet" + airFlowStatus);
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATE_WINDSHIELD_VIEW_PNET, airFlowStatus);
                mBtnAirflowWindshield.setImageDrawable(drawable);
                mAirflowWindshieldBg.setSelected(airFlowStatus);
                mBtnAirflowWindshield.setSelected(airFlowStatus);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Air Flow on WindShield
     * @param colorId status of Windshield Air Flow View.
     * @param drawable icon drawable to be updated
     * @param backgroundDrawable icon drawable for background
     */
    @Override
    public void updateAirFlowWindShieldView(int colorId, Drawable drawable, Drawable backgroundDrawable) {
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mAirflowWindshieldBg.setBackground(backgroundDrawable);
                mBtnAirflowWindshield.setImageDrawable(drawable);
            }
        }
    }

    /**
     * @brief Method for disabling Rear-Demist
     */
    @Override
    public void disableRearDefrostView() {
        if (isAdded()) {
            mBtnRearDefrostView.setEnabled(false);
            mBtnRearDefrost.setEnabled(false);
            mImgRearDefrost.setEnabled(false);
        }
    }

    /**
     * @brief Method invokes when Page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, TAG, "onPageSelected on Front Fragment");
        if (mClimateFrontPresenter != null) {
            mClimateFrontPresenter.updateCurrentStatus();
        }
        if (!mScrConfig.isSeatTabAvailable() && mPowerStatus == Constants.STATUS_ON
                && mClimateSeatBasePresenter != null && !mUtil.isPnetArchitecture()) {
            mSeatAnimation = false;
            mClimateSeatBasePresenter.updateInitialState();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.log(Log.DEBUG, TAG, "onPageUnselected for front Fragment");
        mLeftTempContainer.setVisibility(View.INVISIBLE);
        mLeftTempContainer.animate().cancel();
        mRightTempContainer.setVisibility(View.INVISIBLE);
        mRightTempContainer.animate().cancel();
        mBottomViewContainer.setVisibility(View.INVISIBLE);
        mBottomViewContainer.animate().cancel();
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            TraceLog.log(Log.DEBUG, TAG, "page unselected Left/Right Invisible");
            if (mLeftSeatHolder != null && mRightSeatHolder != null) {
                mLeftSeatHolder.setVisibility(View.INVISIBLE);
                mLeftSeatHolder.animate().cancel();
                mRightSeatHolder.setVisibility(View.INVISIBLE);
                mRightSeatHolder.animate().cancel();
            }
        }
    }

    /**
     * @param selected : selected index.
     * @param pressStatus : press status.
     * @brief Method to handle item selected event
     */
    @Override
    public void onItemSelected(int selected, int pressStatus) {
        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
            mClimateFrontPresenter.onBlowerSpeedSelected(selected,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else {
            mClimateFrontPresenter.onBlowerSpeedSelected(selected,
                    HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
        }
    }

    /**
     * @breif Method gets called on the touch of the view attached to the listener,
     *        and handel the user touch in and touch up event, When touch in Method sends a
     *        press status to the Service and on touch up it sends not pressed status to the
     *        service.
     * @param v Currently touched view.
     * @param event Touch event related to the user action.
     * @return boolean.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        TraceLog.entryLog();
        int i = event.getAction();
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_ON_TOUCH_ID, i);
        try {
            if (i == MotionEvent.ACTION_DOWN) {
                mViewRect = new Rect(v.getLeft(), v.getTop(), v.getRight(), v.getBottom());
                TraceLog.log(Log.DEBUG, TAG, " ACTION_DOWN mViewRect " + mViewRect.flattenToString());

                mActionDown = true;
                v.setPressed(true);
                mClimateFrontPresenter.onViewTouchEvent(v.getId(), mActionDown);
            } else if ((i == MotionEvent.ACTION_UP
                    || i == MotionEvent.ACTION_CANCEL) && mActionDown) {
                TraceLog.log(Log.WARN, TAG, " ACTION_CANCEL|ACTION_UP ");

                mActionDown = false;
                v.setPressed(false);
                mClimateFrontPresenter.onViewTouchEvent(v.getId(), mActionDown);
            } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
                TraceLog.log(Log.DEBUG, TAG, " mActionDown " + mActionDown + " ACTION_MOVE " + v.getLeft()
                        + " " + (int) event.getX() + " " + v.getTop() + " " + (int) event.getY());

                if (mViewRect != null && !mViewRect.contains(v.getLeft() + (int) event.getX(),
                        v.getTop() + (int) event.getY()) && mActionDown) {
                    TraceLog.log(Log.DEBUG, TAG, " ACTION_MOVE onViewTouchEvent sent");

                    // User moved outside bounds, trigger Not Pressed
                    mActionDown = false;
                    v.setPressed(false);
                    mClimateFrontPresenter.onViewTouchEvent(v.getId(), mActionDown);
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
     * @brief Method to handle view events, On Touch of the view sending the press status and send
     *        press to status to the service.
     * @param id id of the selected view.
     * @param pressStatus Press status of view.
     */
    @Override
    public void updateTouchQueue(int id, int pressStatus) {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_VIEW_ID, id);
        if (id == R.id.button_ac) {
            TraceLog.log(Log.INFO, TAG, " AC press status : " + pressStatus);
            mClimateFrontPresenter.onAcViewChanged(pressStatus);

        } else if (id == R.id.button_max_ac) {
            TraceLog.log(Log.INFO, TAG, " Max AC press status : " + pressStatus);
            mClimateFrontPresenter.onMaxAcViewChanged(pressStatus);

        } else if (id == R.id.relative_max_defrost) {
            TraceLog.log(TAG, " Max Defrost press status : " + pressStatus);
            mClimateFrontPresenter.onMaxDefrostViewChanged(pressStatus);

        } else if (id == R.id.button_sync) {
            TraceLog.log(TAG, "sync press status : " + pressStatus);
            mClimateFrontPresenter.onSyncViewChanged(pressStatus);

        } else if (id == R.id.button_RecirculateAir) {
            TraceLog.log(TAG, "RecirculateAir press status : " + pressStatus);
            mClimateFrontPresenter.onRecirculationViewChanged(pressStatus);

        } else if (id == R.id.relative_rear_defrost) {
            TraceLog.log(TAG, "rear_defrost press status : " + pressStatus);
            mClimateFrontPresenter.onRearDefrostViewChanged(pressStatus);

        } else if (id == R.id.relative_front_defrost) {
            TraceLog.log(TAG, "rear_defrost press status : " + pressStatus);
            mClimateFrontPresenter.onFrontDefrostViewChanged(pressStatus);

        } else if (id == R.id.button_on_off) {
            TraceLog.log(TAG, "On_off press status : " + pressStatus);
            mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TOUCH_QUEUE, pressStatus);
            mClimateFrontPresenter.onClimateStatusViewChanged(pressStatus);

        } else if (id == R.id.button_air_floor || id == R.id.li_airflow_floor) {
            TraceLog.log(TAG, "Air_floor press status : " + pressStatus);
            mClimateFrontPresenter.onAirFlowFloortViewChanged(pressStatus);

        } else if (id == R.id.button_airflow_windshield || id == R.id.li_airflow_windshield) {
            mClimateFrontPresenter.onAirflowWindshieldChanged(pressStatus);
            TraceLog.log(Log.INFO, TAG, "Air_floor press status : " + pressStatus);

        } else if (id == R.id.button_air_panel || id == R.id.li_airflow_panel) {
            mClimateFrontPresenter.onAirFlowPanelViewChanged(pressStatus);
            TraceLog.log(Log.INFO, TAG, "Air_panel press status : " + pressStatus);

        } else if (id == R.id.button_air_panel_floor || id == R.id.li_airflow_panel_floor) {
            mClimateFrontPresenter.onAirFlowPanelFloorViewChanged(pressStatus);
            TraceLog.log(Log.INFO, TAG, "Air_panel press status : " + pressStatus);

        } else if (id == R.id.button_air_windshield_feet || id == R.id.li_airflow_windshield_floor) {
            mClimateFrontPresenter.onAirFlowWindshieldFloorViewChanged(pressStatus);
            TraceLog.log(Log.INFO, TAG, "Air_panel press status : " + pressStatus);

        } else if (id == R.id.button_auto) {
            mClimateFrontPresenter.onAutoStatusViewChanged(pressStatus);
            TraceLog.log(TAG, "Auto press status : " + pressStatus);

        } else {
            TraceLog.log(Log.DEBUG, TAG, "View id not recognized");
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_INVALID_VIEW_ID);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to handle the temperature view update.
     * @param viewId Current view id.
     * @param action Current action , Pressed or not pressed.
     */
    @Override
    public void onUpArrowPressed(int viewId, int action) {
        if (viewId == R.id.li_automatic_left) {
            mClimateFrontPresenter.onLeftTemperatureUp(action);
        } else {
            mClimateFrontPresenter.onRightTemperatureUp(action);
        }
        TraceLog.log(TAG, " left_up_arrow press status : " + action);
    }

    /**
     * @breif Method to handle the temperature view update.
     * @param viewId Current view id.
     * @param action Current action , Pressed or not pressed.
     */
    @Override
    public void onDownArrowPressed(int viewId, int action) {
        if (viewId == R.id.li_automatic_left) {
            mClimateFrontPresenter.onLeftTemperatureDown(action);
        } else {
            mClimateFrontPresenter.onRightTemperatureDown(action);
        }
        TraceLog.log(TAG, " left_down_arrow press status : " + action);
    }

    /**
     * @breif Method to handle the temperature view update.
     * @param viewId Current view id.
     * @param index new changed index.
     */
    @Override
    public void onProgressChanged(int viewId, int index) {
        if (viewId == R.id.li_automatic_left) {
            mClimateFrontPresenter.onLeftTemperatureSelect(index);
        } else {
            mClimateFrontPresenter.onRightTemperatureSelect(index);
        }
        TraceLog.log(TAG, "Temp progress status : " + index);
    }

    /**
     * @breif Method to handle the temperature status view update.
     * @param viewId Current view id.
     * @param index new changed index.
     */
    @Override
    public void onStatusProgressChanged(int viewId, int index) {
        mClimateFrontPresenter.onStatusTemperatureSelect(viewId, index);
        TraceLog.log(TAG, "Temp progress status bar status  : " + index);
    }

    /**
     * @breif Method to init the section animation.
     * @param leftTemp left temperature availability
     * @param rightTemp right temperature availability
     */
    @Override
    public void onInitViewAnimation(boolean leftTemp, boolean rightTemp) {
        mLeftTempContainer.clearAnimation();
        mRightTempContainer.clearAnimation();
        mBottomViewContainer.clearAnimation();

        if (mPowerStatus == Constants.STATUS_OFF) {
            if (leftTemp) {
                mLeftTempContainer.setVisibility(View.VISIBLE);
            }
            if (rightTemp) {
                mRightTempContainer.setVisibility(View.VISIBLE);
            }
            mBottomViewContainer.setVisibility(View.VISIBLE);
        } else {
            if (leftTemp) {
                Animation mLeftAnimation = AnimationUtils.loadAnimation(mContext, R.anim.left_in_animation);
                mLeftAnimation.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {}

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        mLeftTempContainer.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {}
                });
                mLeftTempContainer.startAnimation(mLeftAnimation);
            }

            if (rightTemp) {
                Animation mRightAnimation = AnimationUtils.loadAnimation(mContext, R.anim.right_in_animation);
                mRightAnimation.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation){}

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        mRightTempContainer.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {}
                });
                mRightTempContainer.startAnimation(mRightAnimation);
            }

            Animation mBottomAnimation = AnimationUtils.loadAnimation(mContext, R.anim.bottom_in_animation);
            mBottomAnimation.setAnimationListener(this);
            mBottomViewContainer.setVisibility(View.VISIBLE);
            mBottomViewContainer.startAnimation(mBottomAnimation);
        }
    }

    /**
     * @breif Method to init the section animation.
     */
    @Override
    public void onInitViewAnimation() {
        if (mLeftSeatHolder != null && mRightSeatHolder != null
                && !mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            if (mPowerStatus == Constants.STATUS_ON) {
                mLeftSeatHolder.setVisibility(View.VISIBLE);
                mRightSeatHolder.setVisibility(View.VISIBLE);
                doSeatAnimation();
            } else {
                TraceLog.log(Log.DEBUG, TAG, "initSeatViewAnim Left/Right GOne");
                mLeftSeatHolder.setVisibility(View.GONE);
                mRightSeatHolder.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @breif Method to do seat feature animation.
     */
    private void doSeatAnimation() {
        if (!mSeatAnimation) {
            mSeatAnimation = true;
            /*
             * Clearing old animation reference.*/
            mLeftSeatHolder.clearAnimation();
            mRightSeatHolder.clearAnimation();
            Animation mLeftAnimation = AnimationUtils.loadAnimation(mContext, R.anim.left_in_animation);
            mLeftSeatHolder.startAnimation(mLeftAnimation);
            Animation mRightAnimation = AnimationUtils.loadAnimation(mContext, R.anim.right_in_animation);
            mRightSeatHolder.startAnimation(mRightAnimation);
            mRightAnimation.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    TraceLog.log(Log.DEBUG, TAG, "doSeatAnim Left/Right visible");
                    mLeftSeatHolder.setVisibility(View.VISIBLE);
                    mRightSeatHolder.setVisibility(View.VISIBLE);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
        }
    }

    /**
     * @brief Method to hide the Sync feature.
     */
    @Override
    public void hideSyncFeatureView() {
        if (isAdded()) {
            mBtnSyncTemp.setVisibility(View.GONE);
            if (mViewSync != null) {
                mViewSync.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Method to show the Sync feature.
     */
    @Override
    public void showSyncFeatureView() {
        if (isAdded()) {
            mBtnSyncTemp.setVisibility(View.VISIBLE);
            if (mViewSync != null) {
                mViewSync.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @brief Method to hide the AC feature.
     */
    @Override
    public void hideAcFeatureView() {
        if (isAdded()) {
            mBtnAcPower.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to show the AC feature.
     */
    @Override
    public void showAcFeatureView() {
        if (isAdded()) {
            mBtnAcPower.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to hide the Auto feature.
     */
    @Override
    public void hideAutoFeatureView() {
        if (isAdded()) {
            mBtnAutoStatus.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * @brief Method to show the Auto feature.
     */
    @Override
    public void showAutoFeatureView() {
        if (isAdded()) {
            mBtnAutoStatus.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to hide the Climate button feature.
     */
    @Override
    public void hideClimateStatusFeatureView() {
        if (isAdded()) {
            mBtnClimateOnOff.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to show the Climate button feature.
     */
    @Override
    public void showClimateStatusFeatureView() {
        TraceLog.log(Log.INFO, TAG, "showClimateStatusFeatureView() called mPowerStatus: " + mPowerStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_FEATURE_VUEW_POWER_STATUS, mPowerStatus);
        if (isAdded()) {
            int screenSize = ScreenResolution.getInstance(getActivity()).getScreenSize();
            if (!(mPowerStatus == Constants.STATUS_OFF
                    && (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE))) {
                mBtnClimateOnOff.setVisibility(View.VISIBLE);
                TraceLog.log(Log.INFO, TAG, "showClimateStatusFeatureView() mBtnClimateOnOff setVisibility VISIBLE");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_ON_OFF_BUTTON_VISIBLE);
            }
        }
    }

    /**
     * @brief Method to hide the Rear defrost feature.
     */
    @Override
    public void hideRearDefrostView() {
        if (isAdded()) {
            mRelativeRearDefrost.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to show the Rear defrost feature.
     */
    @Override
    public void showRearDefrostView() {
        if (isAdded()) {
            mRelativeRearDefrost.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to hide the MaxAc feature.
     */
    @Override
    public void hideMaxAcFeatureView() {
        if (isAdded()) {
            mBtnMaxAc.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to show the MaxAc feature.
     */
    @Override
    public void showMaxAcFeatureView() {
        if (isAdded()) {
            mBtnMaxAc.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to hide the Max Defrost feature.
     */
    @Override
    public void hideMaxDefrostStatusView() {
        if (isAdded()) {
            mRelativeMaxDefrost.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to show the Front Defrost feature.
     */
    @Override
    public void showMaxDefrostStatusView() {
        if (isAdded()) {
            mRelativeMaxDefrost.setVisibility(View.VISIBLE);
            hideFrontDefrostStatusView();
        }
    }

    /**
     * @brief Method to hide the Front Defrost feature.
     */
    @Override
    public void hideFrontDefrostStatusView() {
        if (isAdded()) {
            mRelativeFrontDefrost.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to show the Max Defrost feature.
     */
    @Override
    public void showFrontDefrostStatusView() {
        if (isAdded()) {
            hideMaxDefrostStatusView();
            mRelativeFrontDefrost.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to hide the Recirculation feature.
     */
    @Override
    public void hideRecirculationFeatureView() {
        if (isAdded()) {
            mBtnRecirculation.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to show the Recirculation feature.
     */
    @Override
    public void showRecirculationFeatureView() {
        if (isAdded()) {
            mBtnRecirculation.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to hide driver Temperature feature.
     */
    @Override
    public void hideLeftTemperatureFeatureView() {
        if (isAdded()) {
            mLeftTempContainer.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to show driver Temperature feature.
     */
    @Override
    public void showLeftTemperatureFeatureView() {
        //Animation will make it visible
    }

    /**
     * @brief Method to hide passenger Temperature feature.
     */
    @Override
    public void hideRightTemperatureFeatureView() {
        if (isAdded()) {
            mRightTempContainer.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to show passenger Temperature feature.
     */
    @Override
    public void showRightTemperatureFeatureView() {
        //Animation will make it visible
    }

    /**
     * @brief Method to hide Speed feature.
     */
    @Override
    public void hideBlowerSpeedFeatureView() {
        TraceLog.entryLog();
        if (isAdded()) {
            mBlowerProgress.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update auto mode.
     */
    @Override
    public void updateBlowerSpeedAutoMode() {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_BLOWER_SPEED_AUTO);
        if (mBlowerFanAuto != null) {
            TraceLog.log(Log.INFO, TAG, "BlowerFanAuto setVisibility");
            mBlowerFanAuto.setVisibility(View.VISIBLE);
        }
        mBlowerProgress.setCurrentSelected(Constants.DEFAULT_INDEX_VALUE, true);
        mBlowerProgress.setVisibility(View.VISIBLE);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to disable auto mode.
     */
    @Override
    public void disableBlowerSpeedAutoMode() {
        TraceLog.entryLog();
        if (mBlowerFanAuto != null) {
            mBlowerFanAuto.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show Speed feature.
     */
    @Override
    public void showBlowerSpeedFeatureView() {
        mBlowerProgress.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide Airflow panel feature.
     */
    @Override
    public void hideAirFlowPanelView() {
        mAirflowPanelBg.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show Airflow panel feature.
     */
    @Override
    public void showAirFlowPanelView() {
        setViewVisible(mView1);
        mAirflowPanelBg.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide Airflow floor feature.
     */
    @Override
    public void hideAirFlowFloorView() {
        mAirflowFloorBg.setVisibility(View.GONE);
    }

    /**
     * @brief Method to hide Airflow floor feature.
     */
    @Override
    public void showAirFlowFloorView() {
        setViewVisible(mView3);
        mAirflowFloorBg.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide Airflow windshield feature.
     */
    @Override
    public void hideAirFlowWindshieldView() {
        TraceLog.entryLog();
        mAirflowWindshieldBg.setVisibility(View.GONE);
        if (mViewWindshieldDivider != null) {
            mViewWindshieldDivider.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show Airflow windshield feature.
     */
    @Override
    public void showAirFlowWindshieldView() {
        mAirflowWindshieldBg.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide Airflow panel/floor feature.
     */
    @Override
    public void hideAirFlowPanelFloorView() {
        mAirflowPanelFloorBg.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show Airflow panel/floor feature.
     */
    @Override
    public void showAirFlowPanelFloorView() {
        setViewVisible(mView2);
        mAirflowPanelFloorBg.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide Airflow windshield/floor feature.
     */
    @Override
    public void hideAirFlowWindshieldFloorView() {
        mAirflowWindshieldFloorBg.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show Airflow windshield/floor feature.
     */
    @Override
    public void showAirFlowWindshieldFloorView() {
        setViewVisible(mView4);
        mAirflowWindshieldFloorBg.setVisibility(View.VISIBLE);
    }

    /**
     * @breif Method get called when animation gets started.
     * @param animation Current animation
     */
    @Override
    public void onAnimationStart(Animation animation) {
        // Animation handled
    }

    /**
     * @breif Method get called when animation end.
     * @param animation Current animation
     */
    @Override
    public void onAnimationEnd(Animation animation) {
        mBottomViewContainer.setVisibility(View.VISIBLE);
        if (mPowerStatus == Constants.STATUS_OFF) {
            mClimateFrontPresenter.enableListener(false);
        }
    }

    /**
     * @breif Method get called when animation gets repeated.
     * @param animation Current animation
     */
    @Override
    public void onAnimationRepeat(Animation animation) {
        //Animation is handled.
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
     * @param isEnabled - True -Enable, False - Disable
     * @briedf enable and disable Climate Front View
     */
    @Override
    public void enableDisableClimateOnView(boolean isEnabled, int powerStatus) {
        mPowerStatus = powerStatus;
        if (!isEnabled) {           //Handle Not Pressed status when Off Fragment switch happens on long press.
            mClimateFrontPresenter.resetPowerStatus();
        }
        if (!mScrConfig.isSeatTabAvailable() && !mUtil.isPnetArchitecture()) {
            if (isEnabled) {
                mSeatAnimation = false;
                mClimateSeatBasePresenter.updateInitialState();
            } else {
                if (mLeftSeatHolder != null) {
                    mLeftSeatHolder.setVisibility(View.GONE);
                }

                if (mRightSeatHolder != null) {
                    mRightSeatHolder.setVisibility(View.GONE);
                }
            }
        }

        /*
         * Updating the listener*/
        mClimateFrontPresenter.enableListener(true);
        mClimateFrontPresenter.updateCurrentStatus();
        disableCompleteView(isEnabled);
    }

    /**
     * @brief Method to disable view, Since climate is oFF
     *        and loading this on view.
     */
    @Override
    public void disableCompleteView(boolean isEnabled) {
        TraceLog.log(Log.INFO, TAG, "disableCompleteView() called with: isEnabled = [" + isEnabled + "]");
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_DISABLE_COMPLETE_VIEW, isEnabled);
        if (mBtnSyncTemp != null)  {
            mBtnSyncTemp.setEnabled(isEnabled);
        }

        if (mBtnAcPower != null) {
            mBtnAcPower.setEnabled(isEnabled);
        }

        if (mBtnMaxAc != null) {
            mBtnMaxAc.setEnabled(isEnabled);
        }

        if (mBtnRecirculation != null) {
            mBtnRecirculation.setEnabled(isEnabled);
        }

        if (mBtnMaxDefrost != null) {
            mBtnMaxDefrost.setEnabled(isEnabled);
        }

        if (mBtnRearDefrost != null) {
            mBtnRearDefrost.setEnabled(isEnabled);
        }

        if (mBtnFrontDefrost != null) {
            mBtnFrontDefrost.setEnabled(isEnabled);
        }

        /*Hiding the extra view in off page*/
        mBtnAutoStatus.setEnabled(isEnabled);
        mBtnAutoStatus.setVisibility(View.INVISIBLE);
        mBtnClimateOnOff.setEnabled(isEnabled);
        mBtnClimateOnOff.setVisibility(View.INVISIBLE);
        mBlowerProgress.setEnabled(isEnabled);
        mBlowerProgress.setVisibility(View.INVISIBLE);

        mLeftTempContainer.setEnabled(isEnabled);
        mRightTempContainer.setEnabled(isEnabled);
        if (ScreenResolution.getInstance(getActivity()).getScreenSize()
                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || ScreenResolution.getInstance(getActivity()).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mBtnClimateOnOff.setVisibility(isEnabled ? View.VISIBLE : View.GONE);
            TraceLog.log(Log.INFO, TAG,
                    "disableCompleteView() mBtnClimateOnOff.setVisibility " + (isEnabled ? "VISIBLE" : "GONE"));
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_DISABLE_COMPLETE_VIEW,
                    "disableCompleteView() mBtnClimateOnOff.setVisibility " + (isEnabled ? "VISIBLE" : "GONE"));
            mBtnAutoStatus.setVisibility(isEnabled ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * @brief Set initial background image.
     */
    private void setBackgroundForPnet() {
        TraceLog.entryLog();
        if (mScrConfig.isAirflowModeAvailable()) {
            mBtnAirPanel.setImageDrawable(Util.getAirflowDashboardDrawable(mContext));
            mBtnAirFloor.setImageDrawable(Util.getAirflowFloorDrawable(mContext));
            mBtnAirPanelFloor.setImageDrawable(Util.getAirflowPanelFloorDrawable(mContext));
            mBtnAirWindshieldFloor.setImageDrawable(Util.getAirflowWindshieldFloorDrawable(mContext));
        }
        TraceLog.exitLog();
    }
}
