/**
 * @file ClimateFrontAutoOn617Frg.java
 * @brief ClimateFrontAutoOn617Frg loads view for Front Climate properties.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto;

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
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.climate.R;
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
import com.mitsubishielectric.ahu.app.climate.presentation.view.IClimateFrontView;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IPageLoaderListener;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimateSeatBaseView;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief ClimateFrontFragment loads view for Front Climate properties.
 */
public class ClimateFrontAutoOn617Frg extends MeaaFragment implements IClimateFrontView,
        View.OnTouchListener, SegmentProgress.OnClickSegmentProgress, Animation.AnimationListener,
        ITouchUpdater, ITemperatureListener, IClimateSeatBaseView, IBasePager {

    /**
     * Instance of Climate Front Presenter
     */
    private IClimateFrontPresenter mClimateFrontPresenter;

    /*
     * Image button for Sync
     */
    private TextView mBtnSyncTemp;

    /**
     * Variable to hold the bounds of view.
     */
    private Rect mViewRect;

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
    private View mRelativeMaxDefrost;

    /*
     * RelativeLayout for Front window defogger
     */
    private View mRelativeFrontDefrost;

    /*
     * RelativeLayout for Rear window defogger
     */
    private View mRelativeRearDefrost;

    /*
     * Button for Max AC
     */
    private TextView mBtnMaxAc;

    /*
     * Image button for AC
     */
    private TextView mBtnAcPower;

    /*
     * Image button for Recirculation
     */
    private ImageButton mBtnRecirculation;

    /*
     * Image button for Auto
     */
    private TextView mBtnAutoStatus;

    /*
     * Image button for Climate off
     */
    private TextView mBtnClimateOnOff;

    /*
     * View for Air flow to panel
     */
    private View mAirflowPanelBg;

    /*
     * View for Air flow to floor
     */
    private View mAirflowFloorBg;

    /*
     * View for Air flow defrost
     */
    private View mAirflowWindshieldBg;

    /*
     * View for Air flow panel/feet
     */
    private View mAirflowPanelFloorBg;

    /*
     * View for Air flow windshield/feet
     */
    private View mAirflowWindshieldFloorBg;

    /*
     * Image button for Air flow defrost
     */
    private ImageView mBtnAirflowWindshield;

    /*
     * Image button for Air flow to panel
     */
    private ImageView mBtnAirPanel;

    /*
     * Image view for driver graphics
     */
    private ImageView mImgDriverGraphics;

    /*
     * Image button for Air flow to floor
     */
    private ImageView mBtnAirFloor;

    /*
     * Image button for Air flow to panel/floor
     */
    private ImageView mBtnAirPanelFloor;

    /*
     * Image button for Air flow to Windshield/Feet
     */
    private ImageView mBtnAirWindshieldFloor;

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
    private SegmentProgress mBlowerProgress;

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
    private RelativeLayout mBtnAc;

    /**
     * Defrost button view
     */
    private View mBtnRearDefrostView;

    /**
     * MAX AC button view
     */
    private RelativeLayout mBtnMaxacView;

    /**
     * AC button view
     */
    private RelativeLayout mBtnAuto;

    /**
     * Passenger seat view
     */
    private TextView mBlowerFanAuto;

    /**
     * Parent activity context.
     */
    private Context mContext;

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
     * Page id state
     */
    private final int mPageId = Constants.PageId.FRONT_AUTO_ON;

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
     * Initial state
     */
    private int mPowerStatus;

    /**
     * Initial state
     */
    private boolean mSeatAnimation;

    /**
     * @brief Default constructor.
     */
    public ClimateFrontAutoOn617Frg() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @brief Method gets called on Fragment on create.
     * @param savedInstanceState Bundle data instance.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getContext();
        mClimateFrontPresenter = new ClimateFrontPresenter(getContext(),
                this, this);

        if (!mScrConfig.isAutoSeatTabAvailable()) {
            mClimateDriverFragment = new ClimateAutoDriverFrg();
            mClimatePassengerFragment = new ClimateAutoPassengerFrg();
            mClimateSeatBasePresenter = new ClimateSeatBasePresenter(this);
        }
        checkInitialPowerStatus();
        TraceLog.log(Log.INFO, Constants.TAG, "Climate Front page onCreate");
        mLogUtility.debug(Constants.LOG_CLIMATE_FRONT_PAGE_CREATED,
                "Climate Front page onCreate");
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
        int viewId = getFrontAutoHvacControlViewId();
        TraceLog.exitLog();
        return inflater.inflate(viewId, container, false);
    }

    /**
     * @breif Method gets called on view is successfully crated.
     * @param view Current fragment view.
     * @param savedInstanceState Bundle instance.
     */
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, Constants.TAG, "Climate Front page onCreate view");
        initView(view);
        setTextValues();
        TraceLog.exitLog();
    }

    /**
     * @brief Method get called on activity resumed.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.log(Log.INFO, Constants.TAG, "Climate Front page updateCurrentStatus");
        if (!mScrConfig.isAutoSeatTabAvailable()) {
            mClimateSeatBasePresenter.startObserving();
            mSeatAnimation = false;
            mClimateSeatBasePresenter.loadView(mContext);
        }
        mClimateFrontPresenter.start();
        mClimateFrontPresenter.updateCurrentStatus();
        if (mPowerStatus == Constants.STATUS_ON) {
            disableCompleteView(true);
        } else {
            disableCompleteView(false);
        }
    }

    /**
     * @brief Method get called on activity paused
     */
    @Override
    public void onPause() {
        mClimateFrontPresenter.stop();
        TraceLog.log("make the temperatures and bottom view container invisible ");
        mLeftTempContainer.setVisibility(View.INVISIBLE);
        mLeftTempContainer.animate().cancel();
        mRightTempContainer.setVisibility(View.INVISIBLE);
        mRightTempContainer.animate().cancel();
        mBottomViewContainer.setVisibility(View.INVISIBLE);
        mBottomViewContainer.animate().cancel();

        if (!mScrConfig.isAutoSeatTabAvailable() && mClimateSeatBasePresenter != null
                && mLeftSeatHolder != null && mRightSeatHolder != null) {
            mClimateSeatBasePresenter.stopObserving();
            mLeftSeatHolder.setVisibility(View.INVISIBLE);
            mLeftSeatHolder.animate().cancel();
            mRightSeatHolder.setVisibility(View.INVISIBLE);
            mRightSeatHolder.animate().cancel();
            mClimateSeatBasePresenter.deActivePage(mContext);
        }
        super.onPause();
    }

    /**
     * @breif Method to check initial power status
     */
    public void checkInitialPowerStatus() {
        Bundle bundle = getArguments();
        if (bundle != null) {
            mPowerStatus = bundle.getInt(Constants.CLIMATE_INITIAL_POWER_STATUS);
        }
    }

    /**
     * @brief Method to register the button
     *        events of front fragment.
     * @param view Current fragment view.
     */
    @Override
    public void initView(View view) {
        initFrontBaseView(view);
        /*
         * Initialization of the seat view*/
        if (!mScrConfig.isAutoSeatTabAvailable()) {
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
        mBlowerProgress = view.findViewById(R.id.blower_fan_progress);
        mBlowerProgress.setItemSelectedListener(this);


        mRelativeMaxDefrost = view.findViewById(R.id.relative_max_defrost);
        mRelativeFrontDefrost = view.findViewById(R.id.relative_front_defrost);
        mRelativeRearDefrost = view.findViewById(R.id.relative_rear_defrost);
        view.findViewById(R.id.relative_max_defrost).setOnTouchListener(this);
        view.findViewById(R.id.relative_front_defrost).setOnTouchListener(this);
        view.findViewById(R.id.relative_rear_defrost).setOnTouchListener(this);

        mImgMaxDefrost = view.findViewById(R.id.image_max_defrost);
        mImgFrontDefrost = view.findViewById(R.id.image_front_defrost);
        mImgRearDefrost = view.findViewById(R.id.image_rear_defrost);

        view.findViewById(R.id.button_sync).setOnTouchListener(this);
        mBtnSyncTemp = view.findViewById(R.id.button_sync);

        view.findViewById(R.id.button_ac).setOnTouchListener(this);
        mBtnAcPower = view.findViewById(R.id.button_ac);

        view.findViewById(R.id.button_max_ac).setOnTouchListener(this);
        mBtnMaxAc = view.findViewById(R.id.button_max_ac);

        view.findViewById(R.id.button_RecirculateAir).setOnTouchListener(this);
        mBtnRecirculation = view.findViewById(R.id.button_RecirculateAir);

        mBtnMaxDefrost = view.findViewById(R.id.button_max_defrost);

        mBtnRearDefrost = view.findViewById(R.id.button_rear_defrost);

        mBtnFrontDefrost = view.findViewById(R.id.button_front_defrost);

        view.findViewById(R.id.button_auto).setOnTouchListener(this);
        mBtnAutoStatus = view.findViewById(R.id.button_auto);

        view.findViewById(R.id.button_on_off).setOnTouchListener(this);
        mBtnClimateOnOff = view.findViewById(R.id.button_on_off);

        view.findViewById(R.id.button_airflow_windshield).setOnTouchListener(this);
        mBtnAirflowWindshield = view.findViewById(R.id.button_airflow_windshield);

        view.findViewById(R.id.button_air_panel).setOnTouchListener(this);
        mBtnAirPanel = view.findViewById(R.id.button_air_panel);

        view.findViewById(R.id.button_air_floor).setOnTouchListener(this);
        mBtnAirFloor = view.findViewById(R.id.button_air_floor);

        view.findViewById(R.id.button_air_panel_floor).setOnTouchListener(this);
        mBtnAirPanelFloor = view.findViewById(R.id.button_air_panel_floor);

        view.findViewById(R.id.button_air_windshield_feet).setOnTouchListener(this);
        mBtnAirWindshieldFloor = view.findViewById(R.id.button_air_windshield_feet);

        mBlowerFanAuto = view.findViewById(R.id.blower_fan_auto);

        view.findViewById(R.id.li_airflow_windshield).setOnTouchListener(this);
        mAirflowWindshieldBg = view.findViewById(R.id.li_airflow_windshield);

        view.findViewById(R.id.li_airflow_panel).setOnTouchListener(this);
        mAirflowPanelBg = view.findViewById(R.id.li_airflow_panel);

        view.findViewById(R.id.li_airflow_floor).setOnTouchListener(this);
        mAirflowFloorBg = view.findViewById(R.id.li_airflow_floor);

        view.findViewById(R.id.li_airflow_windshield_floor).setOnTouchListener(this);
        mAirflowWindshieldFloorBg = view.findViewById(R.id.li_airflow_windshield_floor);

        view.findViewById(R.id.li_airflow_panel_floor).setOnTouchListener(this);
        mAirflowPanelFloorBg = view.findViewById(R.id.li_airflow_panel_floor);

        view.findViewById(R.id.rl_button_ac).setOnTouchListener(this);
        mBtnAc = view.findViewById(R.id.rl_button_ac);

        view.findViewById(R.id.rl_auto).setOnTouchListener(this);
        mBtnAuto = view.findViewById(R.id.rl_auto);

        view.findViewById(R.id.rl_button_max_ac).setOnTouchListener(this);
        mBtnMaxacView = view.findViewById(R.id.rl_button_max_ac);

        view.findViewById(R.id.relative_rear_defrost).setOnTouchListener(this);
        mBtnRearDefrostView = view.findViewById(R.id.relative_rear_defrost);

        TraceLog.exitLog();
    }

    /**
     * @brief : Load Passenger and seat views
     */
    private void initSeatView(View view) {
        mLeftSeatHolder = view.findViewById(R.id.frame_left_seat_container);
        if (mLeftSeatHolder != null) {
            mLeftSeatHolder.setVisibility(View.INVISIBLE);
        }
        mRightSeatHolder = view.findViewById(R.id.frame_right_seat_container);
        if (mRightSeatHolder != null) {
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
        } else {
            mBtnRearDefrost.setText(Util.getStringResource(getContext(), ResourceConstants
                    .CLIMATE_REAR_TEXT));
            mBtnMaxDefrost.setText(Util.getStringResource(getContext(), ResourceConstants
                    .CLIMATE_MAX_TEXT));
        }
    }

    /**
     * @param colorId AC Status button color id.
     * @param statusAc status of AC
     */
    @Override
    public void updateAcStatus(int colorId, boolean statusAc) {
        if (isAdded()) {
            mBtnAcPower.setTextColor(colorId);
            if (statusAc) {
                mBtnAcPower.setSelected(true);
            } else {
                mBtnAcPower.setSelected(false);
            }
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
            mBtnAutoStatus.setTextColor(colorId);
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
     * @param rearDefrostStatus status of rear defrost
     */
    @Override
    public void updateRearDefrostView(int colorId, Drawable rearDefrostIcon, boolean rearDefrostStatus) {
        if (isAdded()) {
            mBtnRearDefrost.setTextColor(colorId);
            if (mImgRearDefrost != null) {
                mImgRearDefrost.setImageDrawable(rearDefrostIcon);
            }
            if (rearDefrostStatus) {
                mRelativeRearDefrost.setSelected(true);
            } else {
                mRelativeRearDefrost.setSelected(false);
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
        if (isAdded()) {
            mBtnMaxAc.setTextColor(colorId);
            if (maxAcStatus) {
                mBtnMaxAc.setSelected(true);
            } else {
                mBtnMaxAc.setSelected(false);
            }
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
            mBtnMaxDefrost.setTextColor(colorId);
            if (maxDefrostStatus) {
                mRelativeMaxDefrost.setSelected(true);
            } else {
                mRelativeMaxDefrost.setSelected(false);
            }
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
            mBtnFrontDefrost.setTextColor(colorId);
            if (status) {
                mRelativeFrontDefrost.setSelected(true);
            } else {
                mRelativeFrontDefrost.setSelected(false);
            }
            if (mImgFrontDefrost != null) {
                mImgFrontDefrost.setColorFilter(colorId);
            }
        }
    }

    /**
     * @breif Method to add page sate listener.
     * @param listener Current listener.
     */
    @Override
    public void addPageStateListener(IPageLoaderListener listener) {

    }

    @Override
    public void registerObserver() {

    }

    @Override
    public void unregisterObserver() {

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
            mBtnSyncTemp.setTextColor(colorId);
            if (syncStatus) {
                mBtnSyncTemp.setSelected(true);
            } else {
                mBtnSyncTemp.setSelected(false);
            }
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
        TraceLog.log(Constants.TAG, "Notifying blower speed " + speed);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_BLOWER_SPEED_VIEW);
        if (isAdded()) {
            mBlowerFanAuto.setVisibility(View.GONE);
            mBlowerProgress.setCurrentSelected(speed, false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Temperature on Right Side
     * @param temperature Temperature
     */
    @Override
    public void updateRightTemperatureView(String temperature, int valid) {
        if (isAdded()) {
            if (valid == HvacServiceInterfaceConstants.VALID_VALUE) {
                mRightTempContainer.setTemp(temperature);
            } else {
                mRightTempContainer.setTemp(ResourceConstants.CF_TEXT_TEMP_DASH);
            }
        }
    }

    /**
     * @brief Interface to update the Right Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Right Side
     *        Temperature View.
     * @param temperature status of Right Side Temperature View.
     */
    @Override
    public void updateRightTemperatureView(int temperature) {
        if (isAdded()) {
            mRightTempContainer.updateProgress(temperature);
        }
    }

    /**
     * @brief Interface to update the Left Side Temperature View.
     *        Interface provided by Climate Front Fragment Class to update the Left Side
     *        Temperature View.
     * @param temperature status of Left Side Temperature View.
     */
    @Override
    public void updateLeftTemperatureView(int temperature) {
        if (isAdded()) {
            mLeftTempContainer.updateProgress(temperature);
        }
    }

    /**
     * @brief Method to update view for Temperature on Left Side
     * @param temperature Temperature
     */
    @Override
    public void updateLeftTemperatureView(String temperature, int isValid) {
        if (isAdded()) {
            if (isValid == HvacServiceInterfaceConstants.VALID_VALUE) {
                mLeftTempContainer.setTemp(temperature);
            } else {
                mLeftTempContainer.setTemp(ResourceConstants.CF_TEXT_TEMP_DASH);
            }
        }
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
            mBtnMaxacView.setEnabled(true);
            mBtnMaxAc.setEnabled(true);
        }
    }

    /**
     * @brief Method for disabling View of MAX AC
     */
    @Override
    public void disableMaxAcView() {
        if (isAdded()) {
            mBtnMaxacView.setEnabled(false);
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
            mBtnRearDefrost.setEnabled(false);
            mImgRearDefrost.setEnabled(false);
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
     * @brief Method to update view for Air Flow on Face
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     * @param airFlowStatus status of air flow view
     */
    @Override
    public void updateAirFlowPanelView(int colorId, Drawable drawable, boolean airFlowStatus) {
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mBtnAirPanel.setImageDrawable(drawable);
                if (airFlowStatus) {
                    mAirflowPanelBg.setSelected(true);
                } else {
                    mAirflowPanelBg.setSelected(false);
                }
            }
        }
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
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mBtnAirFloor.setImageDrawable(drawable);
                if (airFlowStatus) {
                    mAirflowFloorBg.setSelected(true);
                } else {
                    mAirflowFloorBg.setSelected(false);
                }
            }
        }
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
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mBtnAirWindshieldFloor.setImageDrawable(drawable);
                if (airFlowStatus) {
                    mAirflowWindshieldFloorBg.setSelected(true);
                } else {
                    mAirflowWindshieldFloorBg.setSelected(false);
                }
            }
        }
    }

    @Override
    public void updateAirFlowPanelFloorView(int colorId, Drawable drawable, boolean airFlowStatus) {
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mBtnAirPanelFloor.setImageDrawable(drawable);
                if (airFlowStatus) {
                    mAirflowPanelFloorBg.setSelected(true);
                } else {
                    mAirflowPanelFloorBg.setSelected(false);
                }
            }
        }
    }

    /**
     * @brief Method to update view for Air Flow on WindShield
     * @param colorId icon background
     * @param drawable icon drawable to be updated
     * @param airFlowStatus status of air flow
     */
    @Override
    public void updateAirFlowWindShieldView(int colorId, Drawable drawable, boolean airFlowStatus) {
        if (isAdded()) {
            if (mScrConfig.isTriModeAvailable() && !mScrConfig.isAlternateTriModeAvailable()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mBtnAirflowWindshield.setImageDrawable(drawable);
                if (airFlowStatus) {
                    mAirflowWindshieldBg.setSelected(true);
                } else {
                    mAirflowWindshieldBg.setSelected(false);
                }
            }
        }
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
        TraceLog.log(Log.DEBUG, Constants.TAG, "onPageSelected on Front Fragment");
        if (mClimateFrontPresenter != null) {
            mClimateFrontPresenter.updateCurrentStatus();
        }
        if (!mScrConfig.isAutoSeatTabAvailable() && mPowerStatus == Constants.STATUS_ON) {
            mSeatAnimation = false;
            mClimateSeatBasePresenter.updateInitialState();
        }
    }

    /**
     * @brief Method invokes when Page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.log(Log.DEBUG, Constants.TAG, "onPageUnselected for front Fragment");
        mLeftTempContainer.setVisibility(View.INVISIBLE);
        mLeftTempContainer.animate().cancel();
        mRightTempContainer.setVisibility(View.INVISIBLE);
        mRightTempContainer.animate().cancel();
        mBottomViewContainer.setVisibility(View.INVISIBLE);
        mBottomViewContainer.animate().cancel();
        if (!mScrConfig.isAutoSeatTabAvailable()) {
            mLeftSeatHolder.setVisibility(View.INVISIBLE);
            mLeftSeatHolder.animate().cancel();
            mRightSeatHolder.setVisibility(View.INVISIBLE);
            mRightSeatHolder.animate().cancel();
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
        if (i == MotionEvent.ACTION_DOWN) {
            mViewRect = new Rect(v.getLeft(), v.getTop(), v.getRight(), v.getBottom());
            mActionDown = true;
            v.setPressed(true);
            mClimateFrontPresenter.onViewTouchEvent(v.getId(), mActionDown);
        } else if ((i == MotionEvent.ACTION_UP
                || i == MotionEvent.ACTION_CANCEL) && mActionDown) {
            mActionDown = false;
            v.setPressed(false);
            mClimateFrontPresenter.onViewTouchEvent(v.getId(), mActionDown);
        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
            if (mViewRect != null && !mViewRect.contains(v.getLeft() + (int) event.getX(),
                    v.getTop() + (int) event.getY()) && mActionDown) {
                mActionDown = false;
                v.setPressed(false);
                mClimateFrontPresenter.onViewTouchEvent(v.getId(), mActionDown);
            }
        }  else {
            TraceLog.log(Log.DEBUG, Constants.TAG, "Not valid action");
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

        if (id == R.id.button_ac) {
            TraceLog.log(Constants.TAG, " AC press status : " + pressStatus);
            mClimateFrontPresenter.onAcViewChanged(pressStatus);

        } else if (id == R.id.button_max_ac) {
            TraceLog.log(Constants.TAG, " Max AC press status : " + pressStatus);
            mClimateFrontPresenter.onMaxAcViewChanged(pressStatus);

        } else if (id == R.id.relative_max_defrost) {
            TraceLog.log(Constants.TAG, " Max Defrost press status : " + pressStatus);
            mClimateFrontPresenter.onMaxDefrostViewChanged(pressStatus);

        } else if (id == R.id.button_sync) {
            TraceLog.log(Constants.TAG, "sync press status : " + pressStatus);
            mClimateFrontPresenter.onSyncViewChanged(pressStatus);

        } else if (id == R.id.button_RecirculateAir) {
            TraceLog.log(Constants.TAG, "RecirculateAir press status : " + pressStatus);
            mClimateFrontPresenter.onRecirculationViewChanged(pressStatus);

        } else if (id == R.id.relative_rear_defrost) {
            TraceLog.log(Constants.TAG, "rear_defrost press status : " + pressStatus);
            mClimateFrontPresenter.onRearDefrostViewChanged(pressStatus);

        } else if (id == R.id.relative_front_defrost) {
            TraceLog.log(Constants.TAG, "rear_defrost press status : " + pressStatus);
            mClimateFrontPresenter.onFrontDefrostViewChanged(pressStatus);

        } else if (id == R.id.button_on_off) {
            TraceLog.log(Constants.TAG, "On_off press status : " + pressStatus);
            mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TOUCH_QUEUE, pressStatus);
            mClimateFrontPresenter.onClimateStatusViewChanged(pressStatus);

        } else if (id == R.id.button_air_floor || id == R.id.li_airflow_floor) {
            TraceLog.log(Constants.TAG, "Air_floor press status : " + pressStatus);
            mClimateFrontPresenter.onAirFlowFloortViewChanged(pressStatus);

        } else if (id == R.id.button_airflow_windshield || id == R.id.li_airflow_windshield) {
            mClimateFrontPresenter.onAirflowWindshieldChanged(pressStatus);
            TraceLog.log(Constants.TAG, "Air_floor press status : " + pressStatus);

        } else if (id == R.id.button_air_panel || id == R.id.li_airflow_panel) {
            mClimateFrontPresenter.onAirFlowPanelViewChanged(pressStatus);
            TraceLog.log(Constants.TAG, "Air_panel press status : " + pressStatus);

        } else if (id == R.id.button_air_panel_floor || id == R.id.li_airflow_panel_floor) {
            mClimateFrontPresenter.onAirFlowPanelFloorViewChanged(pressStatus);
            TraceLog.log(Constants.TAG, "Air_panel press status : " + pressStatus);

        } else if (id == R.id.button_air_windshield_feet || id == R.id.li_airflow_windshield_floor) {
            mClimateFrontPresenter.onAirFlowWindshieldFloorViewChanged(pressStatus);
            TraceLog.log(Constants.TAG, "Air_panel press status : " + pressStatus);

        } else if (id == R.id.button_auto) {
            mClimateFrontPresenter.onAutoStatusViewChanged(pressStatus);
            TraceLog.log(Constants.TAG, "Auto press status : " + pressStatus);

        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "View id not recognized");
        }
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
        TraceLog.log(Constants.TAG, " left_up_arrow press status : " + action);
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
        TraceLog.log(Constants.TAG, " left_down_arrow press status : " + action);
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
        TraceLog.log(Constants.TAG, "Temp progress status : " + index);
    }

    @Override
    public void onStatusProgressChanged(int viewId, int index) {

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
                    public void onAnimationStart(Animation animation) {}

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
            mBottomViewContainer.startAnimation(mBottomAnimation);
        }
    }

    /**
     * @breif Method to init the section animation.
     */
    @Override
    public void onInitViewAnimation() {
        /*
         * Doing seat animation.*/
        if (!mScrConfig.isAutoSeatTabAvailable() && mLeftSeatHolder != null && mRightSeatHolder != null) {
            if (mPowerStatus == Constants.STATUS_ON) {
                mLeftSeatHolder.setVisibility(View.VISIBLE);
                mRightSeatHolder.setVisibility(View.VISIBLE);
                doSeatAnimation();
            } else {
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
            mLeftAnimation.setAnimationListener(new Animation.AnimationListener() {

                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    mLeftSeatHolder.setVisibility(View.VISIBLE);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            mLeftSeatHolder.startAnimation(mLeftAnimation);
            Animation mRightAnimation = AnimationUtils.loadAnimation(mContext, R.anim.right_in_animation);
            mRightSeatHolder.startAnimation(mRightAnimation);
            mRightAnimation.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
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
        mBtnSyncTemp.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show the Sync feature.
     */
    @Override
    public void showSyncFeatureView() {
        mBtnSyncTemp.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide the AC feature.
     */
    @Override
    public void hideAcFeatureView() {
        mBtnAcPower.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show the AC feature.
     */
    @Override
    public void showAcFeatureView() {
        mBtnAcPower.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide the Auto feature.
     */
    @Override
    public void hideAutoFeatureView() {
        mBtnAutoStatus.setVisibility(View.INVISIBLE);
    }

    /**
     * @brief Method to show the Auto feature.
     */
    @Override
    public void showAutoFeatureView() {
        mBtnAutoStatus.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide the Climate button feature.
     */
    @Override
    public void hideClimateStatusFeatureView() {
        mBtnClimateOnOff.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show the Climate button feature.
     */
    @Override
    public void showClimateStatusFeatureView() {
        mBtnClimateOnOff.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide the Rear defrost feature.
     */
    @Override
    public void hideRearDefrostView() {
        mRelativeRearDefrost.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show the Rear defrost feature.
     */
    @Override
    public void showRearDefrostView() {
        mRelativeRearDefrost.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide the MaxAc feature.
     */
    @Override
    public void hideMaxAcFeatureView() {
        mBtnMaxAc.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show the MaxAc feature.
     */
    @Override
    public void showMaxAcFeatureView() {
        mBtnMaxAc.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide the Max Defrost feature.
     */
    @Override
    public void hideMaxDefrostStatusView() {
        mRelativeMaxDefrost.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show the Front Defrost feature.
     */
    @Override
    public void showMaxDefrostStatusView() {
        mRelativeMaxDefrost.setVisibility(View.VISIBLE);
        hideFrontDefrostStatusView();
    }

    /**
     * @brief Method to hide the Front Defrost feature.
     */
    @Override
    public void hideFrontDefrostStatusView() {
        mRelativeFrontDefrost.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show the Max Defrost feature.
     */
    @Override
    public void showFrontDefrostStatusView() {
        hideMaxDefrostStatusView();
        mRelativeFrontDefrost.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide the Recirculation feature.
     */
    @Override
    public void hideRecirculationFeatureView() {
        mBtnRecirculation.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show the Recirculation feature.
     */
    @Override
    public void showRecirculationFeatureView() {
        mBtnRecirculation.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide driver Temperature feature.
     */
    @Override
    public void hideLeftTemperatureFeatureView() {
        mLeftTempContainer.setVisibility(View.GONE);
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
        mRightTempContainer.setVisibility(View.GONE);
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
        mBlowerProgress.setVisibility(View.GONE);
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
            TraceLog.log(Constants.TAG, "BlowerFanAuto setVisibility");
            mBlowerFanAuto.setVisibility(View.VISIBLE);
        }
        mBlowerProgress.setCurrentSelected(Constants.DEFAULT_INDEX_VALUE, true);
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
        mAirflowFloorBg.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to hide Airflow windshield feature.
     */
    @Override
    public void hideAirFlowWindshieldView() {
        mAirflowWindshieldBg.setVisibility(View.GONE);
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
        if (!mScrConfig.isAutoSeatTabAvailable()) {
            if (isEnabled) {
                mSeatAnimation = false;
                mClimateSeatBasePresenter.updateInitialState();
            } else {
                mLeftSeatHolder.setVisibility(View.GONE);
                mRightSeatHolder.setVisibility(View.GONE);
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
        if (mBtnSyncTemp != null)  {
            mBtnSyncTemp.setEnabled(isEnabled);
            mBtnSyncTemp.setTextColor(isEnabled ? Utils.getResourceColor(mContext,
                    ResourceConstants.COLOR_DEFAULT) : Utils.getResourceColor(mContext,
                    ResourceConstants.DISABLED));
        }

        if (mBtnAcPower != null) {
            mBtnAcPower.setEnabled(isEnabled);
            mBtnAcPower.setTextColor(isEnabled ? Utils.getResourceColor(mContext,
                    ResourceConstants.COLOR_DEFAULT) : Utils.getResourceColor(mContext,
                    ResourceConstants.DISABLED));
        }

        if (mBtnMaxAc != null) {
            mBtnMaxAc.setEnabled(isEnabled);
            mBtnMaxAc.setTextColor(isEnabled ? Utils.getResourceColor(mContext,
                    ResourceConstants.COLOR_DEFAULT) : Utils.getResourceColor(mContext,
                    ResourceConstants.DISABLED));
        }

        if (mBtnRecirculation != null) {
            mBtnRecirculation.setEnabled(isEnabled);
        }

        if (mBtnMaxDefrost != null) {
            mBtnMaxDefrost.setEnabled(isEnabled);
            mBtnMaxDefrost.setTextColor(isEnabled ? Utils.getResourceColor(mContext,
                    ResourceConstants.COLOR_DEFAULT) : Utils.getResourceColor(mContext,
                    ResourceConstants.DISABLED));
        }

        if (mBtnRearDefrost != null) {
            mBtnRearDefrost.setEnabled(isEnabled);
            mBtnRearDefrost.setTextColor(isEnabled ? Utils.getResourceColor(mContext,
                    ResourceConstants.COLOR_DEFAULT) : Utils.getResourceColor(mContext,
                    ResourceConstants.DISABLED));
        }

        if (mBtnFrontDefrost != null) {
            mBtnFrontDefrost.setEnabled(isEnabled);
            mBtnFrontDefrost.setTextColor(isEnabled ? Utils.getResourceColor(mContext,
                    ResourceConstants.COLOR_DEFAULT) : Utils.getResourceColor(mContext,
                    ResourceConstants.DISABLED));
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
    }

    /**
     * @brief Method to provide the current view id for the climate front
     *        HVAC control page.
     * @return Return the respective view id.
     */
    private int getFrontAutoHvacControlViewId() {
        int id;
        if (ScreenConfig.getInstance().isTriModeAvailable()
                && !ScreenConfig.getInstance().isAlternateTriModeAvailable()) {
            id = R.layout.fragment_frontauto_on_trimode;
        } else {
            id = R.layout.fragment_frontauto_on_airflow617;
        }
        return id;
    }
}
