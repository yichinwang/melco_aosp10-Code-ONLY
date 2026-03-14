/**
 * @file        ClimateRearFragment.java
 * @brief       ClimateRearFragment loads fragment for Climate Rear tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.rear;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomImageView;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomLinearLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomRelativeLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomSegmentProgress;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomTextView;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.components.temperature.ITemperatureListener;
import com.mitsubishielectric.ahu.app.climate.common.components.temperature.TemperatureView;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear.ClimateRearPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear.IClimateRearPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Class to load the  rear details of the climate rear tab.*/
public class ClimateRearFragment extends Fragment implements View.OnTouchListener, IClimateRearFragment, IBasePager,
        Animation.AnimationListener, ITouchUpdater, ITemperatureListener {

    /**
     * Variable that holds the SNA index value.
     */
    private static final int FAN_SPEED_SNA = 127;

    /**
     * Instance of ITouchToneListener
     */
    ITouchToneListener mToneListener;

    /**
     * Instance of Fragment
     */
    Fragment mParentFragment;

    /**
     * Instance of the Left Temperature text view.
     */
    private TextView mLeftTempValueTv;

    /**
     * Instance of the Right Temperature text view.
     */
    private TextView mRightTempValueTv;

    /**
     * Instance of the Sync button.
     */
    private CustomTextView mTempSyncBtn;

    /**
     * Instance of the Lock Button.
     */
    private CustomTextView mLockBtn;

    /**
     * Instance of the Off Button.
     */
    private CustomTextView mOffBtn;

    /**
     * Instance of the Auto Button.
     */
    private CustomTextView mAutoBtn;

    /**
     * Instance of the progress bar.
     */
    private CustomSegmentProgress mBlowerProgressBar;

    /**
     * Instance of the presenter class.
     */
    private IClimateRearPresenter mClimateRearPresenter;

    /**
     * Instance for the mode container.
     */
    private View mRearModeContainer;

    /**
     * Instance for the panel/floor mixed bg.
     */
    private CustomRelativeLayout mModePanelFloorBg;

    /**
     * Instance for panel/floor
     */
    private CustomImageView mPanelFloorIcon;

    /**
     * Instance for the Floor mode bg.
     */
    private CustomLinearLayout mModeFloorBg;

    /**
     * Instance for the Floor mode icon.
     */
    private CustomImageView mModeFloorIcon;

    /**
     * Instance for the Panel mode bg.
     */
    private CustomRelativeLayout mModePanelBg;

    /**
     * Instance for the Panel mode icon.
     */
    private CustomImageView mModePanelIcon;

    /*
     * Image view for driver graphics
     */
    private ImageView mImgDriverGraphics;

    /**
     * Instance of the Left Temperature view.
     */
    private View mLeftTemperatureControlView;

    /**
     * Instance of the Right Temperature view.
     */
    private View mRightTemperatureControlView;

    /**
     * Instance of the left Temperature view.
     */
    private TemperatureView mLeftTempView;

    /**
     * Instance of the Right Temperature view.
     */
    private TemperatureView mRightTempView;

    /**
     * Layout for passenger temp.
     */
    private View mBottomViewContainer;

    /**
     * Parent activity context.
     */
    private Context mContext;

    /**
     * Instance of the blower text.
     */
    private TextView mBlowerAutoText;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of action tracker.
     */
    private boolean mActionDown = false;

    /**
     * Instance of the Util class
     */
    private IUtil mUtil;

    /**
     * Instance of the log utility.
     */
    private ScreenConfig mScrConfig;

    /**
     * Instance for the wind shield bg.
     */
    private View mModeWindShieldBg;
    /**
     * Instance for the Wind shield icon.
     */
    private CustomLinearLayout mWindShieldIcon;

    /**
     * @breif Default constructor.
     */
    public ClimateRearFragment() {
        mUtil = Util.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @brief Use this factory method to create a new instance of
     *        this fragment using the provided parameters.
     * @return A new instance of fragment ClimateRearFragment.
     */
    public static ClimateRearFragment newInstance() {
        return new ClimateRearFragment();
    }

    /**
     * @breif Method gets called on the page creation of the fragment page.
     * @param savedInstanceState Current activity bundle instance.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getContext();
        mClimateRearPresenter = new ClimateRearPresenter(this,
                getContext(), this);
    }

    /**
     * @breif Method gets called on the fragment view creation.
     * @param inflater Current activity view inflater instance.
     * @param container Container view group where fragment has to load.
     * @param savedInstanceState Current activity bundle instance.
     * @return Current view instance for the fragment.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        int viewId = ScreenConfig.getInstance().getRearViewId();
        TraceLog.exitLog();
        return inflater.inflate(viewId, container, false);
    }

    /**
     * @breif Method gets called on the fragment view created.
     * @param view Current fragment view instance.
     * @param savedInstanceState Current activity bundle instance.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        checkAndUpdateView(view);
    }

    /**
     * @brief: Check and initialize seat view
     */
    private void checkAndUpdateView(View view) {
        init(view);
        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            mImgDriverGraphics = view.findViewById(R.id.img_driver_graphics);
        }
    }

    /**
     * @brief Method to init the rear fragment view instance.
     * @param view Current view instance of the fragment.
     */
    private void init(View view) {

        mToneListener = null;
        mParentFragment = getParentFragment();
        mToneListener = (ITouchToneListener) mParentFragment;


        TemperatureView.Type type;
        mLeftTemperatureControlView = view.findViewById(R.id.rl_left_temp_container);
        mRightTemperatureControlView = view.findViewById(R.id.rl_right_temp_container);

        mLeftTempValueTv = view.findViewById(R.id.rear_left_text_value);
        mRightTempValueTv = view.findViewById(R.id.rear_right_text_value);

        if (mScrConfig.isSevenInch() && mUtil.isPnetArchitecture()) {
            type = mScrConfig.getRearTemperatureType();
        } else {
            type = mScrConfig.getFrontTemperatureType();
        }

        if (ScreenConfig.getInstance().isTemperatureTextRequired() && !mScrConfig.isSevenInch()
                && !mUtil.isPnetArchitecture()) {
            mLeftTempValueTv.setVisibility(View.VISIBLE);
            mRightTempValueTv.setVisibility(View.VISIBLE);
        } else {
            mLeftTempValueTv.setVisibility(View.GONE);
            mRightTempValueTv.setVisibility(View.GONE);
        }

        mLeftTempView = view.findViewById(R.id.rear_li_automatic_left);
        mLeftTempView.createView(type);
        mLeftTempView.setListener(this);

        mRightTempView = view.findViewById(R.id.rear_li_automatic_right);
        mRightTempView.createView(type);
        mRightTempView.setListener(this);

        mBottomViewContainer = view.findViewById(R.id.li_blower_fan_progress);
        mBottomViewContainer.setVisibility(View.INVISIBLE);

        mOffBtn = view.findViewById(R.id.rear_off_btn);
        mOffBtn.setOnTouchListener(this);
        mOffBtn.setOnTouchToneListener(mToneListener);

        mAutoBtn = view.findViewById(R.id.rear_auto_btn);
        mAutoBtn.setOnTouchListener(this);
        mAutoBtn.setOnTouchToneListener(mToneListener);

        mTempSyncBtn = view.findViewById(R.id.rear_temp_sync_btn);
        mTempSyncBtn.setOnTouchListener(this);
        mTempSyncBtn.setOnTouchToneListener(mToneListener);

        mLockBtn = view.findViewById(R.id.rear_temp_lock_btn);
        mLockBtn.setOnTouchListener(this);
        mLockBtn.setOnTouchToneListener(mToneListener);

        mBlowerProgressBar = view.findViewById(R.id.rear_blower_fan_progress);
        mBlowerProgressBar.setItemSelectedListener((selected, pressStatus) -> {
            if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                mClimateRearPresenter.onBlowerSpeedSelected(selected,
                        HvacServiceInterfaceConstants.PressStatus.PRESSED);
            } else {
                mClimateRearPresenter.onBlowerSpeedSelected(selected,
                        HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            }
        });
        mBlowerProgressBar.setOnTouchToneListener(mToneListener);

        mRearModeContainer = view.findViewById(R.id.air_flow_mode_container);
        if (mUtil.isPnetArchitecture()) {
            mModePanelFloorBg = view.findViewById(R.id.rear_airflow_panel_floor);
            mModePanelFloorBg.setOnTouchListener(this);
            mModePanelFloorBg.setOnTouchToneListener(mToneListener);

            mPanelFloorIcon = view.findViewById(R.id.rear_airflow_panel_floor_icon);
            mPanelFloorIcon.setOnTouchListener(this);
            mPanelFloorIcon.setOnTouchToneListener(mToneListener);
        }
        mModeFloorBg = view.findViewById(R.id.rear_airflow_floor);
        mModeFloorBg.setOnTouchListener(this);
        mModeFloorBg.setOnTouchToneListener(mToneListener);

        mModeFloorIcon = view.findViewById(R.id.rear_floor_icon);
        mModeFloorIcon.setOnTouchListener(this);
        mModeFloorIcon.setOnTouchToneListener(mToneListener);

        mModePanelBg = view.findViewById(R.id.rear_airflow_panel);
        mModePanelBg.setOnTouchListener(this);
        mModePanelBg.setOnTouchToneListener(mToneListener);

        mModePanelIcon = view.findViewById(R.id.rear_panel_icon);
        mModePanelIcon.setOnTouchListener(this);
        mModePanelIcon.setOnTouchToneListener(mToneListener);

        mBlowerAutoText = view.findViewById(R.id.rear_blower_fan_auto);

        mModeWindShieldBg = view.findViewById(R.id.rear_airflow_windshield);

        mWindShieldIcon = view.findViewById(R.id.rear_windshield_icon);
        mWindShieldIcon.setOnTouchListener(this);
        mWindShieldIcon.setOnTouchToneListener(mToneListener);

        if (mScrConfig.isSevenInch() || mScrConfig.isTenPointTwoFive()) {
            mRearModeContainer = view.findViewById(R.id.air_flow_mode_container);
        }
    }

    /**
     *@breif Called when the fragment is re-open to the user and actively running.
     *       This is generally Activity's lifecycle.
     */
    @Override
    public void onResume() {
        super.onResume();
        mClimateRearPresenter.start();
        mClimateRearPresenter.updateInitialState();
        if (mUtil.isPnetArchitecture()) {
            // Set background for icons
            setBackgroundForPnet();
        }
    }

    /**
     *@breif Called when the fragment is invisible to the user and actively running.
     *       This is generally Activity's lifecycle.
     */
    @Override
    public void onPause() {
        mClimateRearPresenter.stop();
        mLeftTemperatureControlView.setVisibility(View.INVISIBLE);
        mLeftTemperatureControlView.animate().cancel();
        mRightTemperatureControlView.setVisibility(View.INVISIBLE);
        mRightTemperatureControlView.animate().cancel();
        mBottomViewContainer.setVisibility(View.INVISIBLE);
        mBottomViewContainer.animate().cancel();
        TraceLog.log(Log.INFO, Constants.TAG, "Rear screen not touch onPause");
        mLogUtility.debug(Constants.LOG_CLIMATE_REAR_PAGE_SELCTED, "Rear screen not touch onPause");
        super.onPause();
    }

    /**
     * @breif Method gets called on the touch event on the view.
     * @param v Current touched view instance.
     * @param event Current event on that touched view.
     * @return Boolean as touched handled or not.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        TraceLog.entryLog();
        int i = event.getAction();
        if (i == MotionEvent.ACTION_DOWN) {
            mActionDown = true;
            v.setPressed(true);
            mClimateRearPresenter.onTouchEvent(v.getId(), mActionDown);
        } else if ((i == MotionEvent.ACTION_UP
                || i == MotionEvent.ACTION_CANCEL) && mActionDown) {
            mActionDown = false;
            v.setPressed(false);
            mClimateRearPresenter.onTouchEvent(v.getId(), mActionDown);
        } else {
            TraceLog.log(Log.DEBUG, TAG, "ACTION - not the expected");
        }
        return true;
    }

    /**
     * @breif Method to update the touch event.
     * @param viewId Current touched view id.
     * @param pressStatus Button press status.
     */
    @Override
    public void updateTouchQueue(int viewId, int pressStatus) {
        TraceLog.entryLog();
        if (viewId == R.id.rear_temp_sync_btn) {
            mClimateRearPresenter.setSyncState(pressStatus);

        } else if (viewId == R.id.rear_temp_lock_btn) {
            mClimateRearPresenter.setLockState(pressStatus);

        } else if (viewId == R.id.rear_off_btn) {
            mClimateRearPresenter.setOffState(pressStatus);

        } else if (viewId == R.id.rear_auto_btn) {
            mClimateRearPresenter.setAutoState(pressStatus);

        } else if (viewId == R.id.rear_airflow_panel_floor || viewId == R.id.rear_airflow_panel_floor_icon) {
            mClimateRearPresenter.setPanelFloorState(pressStatus);
        } else if (viewId == R.id.rear_windshield_icon) {
            mClimateRearPresenter.setLockState(pressStatus);

        } else if (viewId == R.id.rear_panel_icon || viewId == R.id.rear_airflow_panel) {
            mClimateRearPresenter.setPanelState(pressStatus);

        } else if (viewId == R.id.rear_floor_icon || viewId == R.id.rear_airflow_floor) {
            mClimateRearPresenter.setFloorState(pressStatus);

        } else {
            TraceLog.log(Log.DEBUG, Constants.TAG, " UnHandled click");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update view for Temperature on Left Side
     * @param temperature Temperature
     * @param isValidTemp temperature is valid or not
     */
    @Override
    public void updateLeftTemperatureView(String temperature, int isValidTemp) {
        if (isAdded()) {
            if (mScrConfig.isSevenInch() && mUtil.isPnetArchitecture()) {

                if (isValidTemp == HvacServiceInterfaceConstants.VALID_VALUE) {
                    mLeftTempView.setTemp(temperature);
                } else {
                    mLeftTempView.setTemp(ResourceConstants.CF_TEXT_TEMP_DASH);
                }

            } else {
                if (isValidTemp == HvacServiceInterfaceConstants.VALID_VALUE) {
                    mLeftTempValueTv.setText(temperature);
                } else {
                    mLeftTempValueTv.setText(ResourceConstants.CF_TEXT_TEMP_DASH);
                }
            }
        }
    }

    /**
     * @brief Method to update view for Temperature on Left Side
     * @param temperature Temperature
     */
    @Override
    public void updateLeftTemperatureView(int temperature) {
        if (isAdded()) {
            mLeftTempView.updateProgress(temperature);
        }
    }

    /**
     * @brief Method to update view for Temperature on Left Side
     */
    @Override
    public void hideLeftTemperatureView() {
        if (isAdded()) {
            mLeftTemperatureControlView.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to update view for Temperature on Left Side
     */
    @Override
    public void showLeftTemperatureView() {
        if (isAdded()) {
            mLeftTemperatureControlView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to update view for Temperature on Right Side
     * @param temperature Temperature
     * @param isValid temperature is valid or not
     */
    @Override
    public void updateRightTemperatureView(String temperature, int isValid) {
        if (isAdded()) {
            if (isValid == HvacServiceInterfaceConstants.VALID_VALUE) {
                mRightTempValueTv.setText(temperature);
            } else {
                mRightTempValueTv.setText(ResourceConstants.CF_TEXT_TEMP_DASH);
            }
        }
    }

    /**
     * @brief Method to update view for Temperature on Right Side
     * @param temperature Temperature
     */
    @Override
    public void updateRightTemperatureView(int temperature) {
        if (isAdded()) {
            mRightTempView.updateProgress(temperature);
        }
    }

    /**
     * @brief Method to update view for Temperature on Right Side.
     */
    @Override
    public void hideRightTemperatureView() {
        if (isAdded()) {
            mRightTemperatureControlView.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to update view for Temperature on Right Side.
     */
    @Override
    public void showRightTemperatureView() {
        if (isAdded()) {
            mRightTemperatureControlView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     * @param colorId status of Sync View color id.
     * @param statusSyncView status of sync view
     */
    @Override
    public void updateSyncView(int colorId, boolean statusSyncView) {
        if (isAdded()) {
            mTempSyncBtn.setTextColor(colorId);
            if (statusSyncView) {
                mTempSyncBtn.setSelected(true);
            } else {
                mTempSyncBtn.setSelected(false);
            }
        }
    }

    /**
     * @brief Method to hide sync feature
     */
    @Override
    public void hideSyncFeatureView() {
        if (isAdded()) {
            mTempSyncBtn.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to show sync feature
     */
    @Override
    public void showSyncFeatureView() {
        if (isAdded()) {
            mTempSyncBtn.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Interface to update the Lock View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     * @param colorId status of Sync View color id.
     * @param statusLockView status of lock view
     */
    @Override
    public void updateLockView(int colorId, boolean statusLockView) {
        if (isAdded()) {
            if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                TraceLog.log(Constants.TAG, "invalid case");
                if (statusLockView) {
                    mLockBtn.setText(Util.getStringResource(getContext(), ResourceConstants
                            .CLIMATE_REAR_UNLOCK));
                } else {
                    mLockBtn.setText(Util.getStringResource(getContext(), ResourceConstants
                            .CLIMATE_REAR_LOCK));
                }
            } else {
                mLockBtn.setTextColor(colorId);
                if (statusLockView) {
                    mLockBtn.setSelected(true);
                    mLockBtn.setText(Util.getStringResource(getContext(), ResourceConstants
                            .CLIMATE_REAR_UNLOCK));
                } else {
                    mLockBtn.setSelected(false);
                    mLockBtn.setText(Util.getStringResource(getContext(), ResourceConstants
                            .CLIMATE_REAR_LOCK));
                }
            }
        }
    }

    /**
     * @brief Interface to update the Lock Image.
     * @param status rear lock status.
     */
    @Override
    public void updateLockImage(Drawable status) {
    }

    /**
     * @brief Method to hide lock feature
     */
    @Override
    public void hideLockFeatureView() {
        if (isAdded()) {
            mLockBtn.setVisibility(View.GONE);
            if (mWindShieldIcon != null && !mUtil.isPnetArchitecture()) {
                mWindShieldIcon.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Method to show lock feature
     */
    @Override
    public void showLockFeatureView() {
        if (isAdded()) {
            mLockBtn.setVisibility(View.VISIBLE);
            if (mWindShieldIcon != null && !mUtil.isPnetArchitecture()) {
                mWindShieldIcon.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @brief Interface to update the Off View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     * @param colorId status of Auto  color id.
     * @param statusUpdateOff status of update OFF
     */
    @Override
    public void updateOffView(int colorId, boolean statusUpdateOff) {
        if (isAdded()) {
            mOffBtn.setTextColor(colorId);
            if (statusUpdateOff) {
                mOffBtn.setSelected(true);
            } else {
                mOffBtn.setSelected(false);
            }
        }
    }

    /**
     * @brief Interface to update the Off View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    @Override
    public void hideOffFeatureView() {
        if (isAdded()) {
            mOffBtn.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * @brief Interface to update the Off View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    @Override
    public void showOffFeatureView() {
        if (isAdded()) {
            mOffBtn.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     * @param colorId status of Auto  color id.
     * @param statusAutoView status of auto view
     */
    @Override
    public void updateAutoView(int colorId, boolean statusAutoView) {
        if (isAdded()) {
            mAutoBtn.setTextColor(colorId);
            if (statusAutoView) {
                mAutoBtn.setSelected(true);
            } else {
                mAutoBtn.setSelected(false);
            }
        }
    }

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    @Override
    public void hideAutoFeatureView() {
        if (isAdded()) {
            mAutoBtn.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Interface to update the Auto View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    @Override
    public void showAutoFeatureView() {
        if (isAdded()) {
            mAutoBtn.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Interface to update the Fan Speed View.
     *        Interface provided by Climate Front Fragment Class to update the Fan Speed View.
     * @param speed status of Fan Speed View.
     */
    @Override
    public void updateBlowerSpeedView(int speed) {
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "Notifying blower speed " + speed);
            mLogUtility.debug(Constants.LOG_CLIMATE_REAR_PAGE_SELCTED, "Notifying blower speed " + speed);
            if (speed != FAN_SPEED_SNA) {
                mBlowerProgressBar.setCurrentSelected(speed, false);
                mBlowerAutoText.setVisibility(View.GONE);
            } else {
                mBlowerProgressBar.setCurrentSelected(Constants.DEFAULT_INDEX_VALUE, false);
                TraceLog.log(TAG, "Speed value is SNA");
            }
        }
    }

    /**
     * @brief Interface to update the blower progress View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    @Override
    public void hideBlowerSpeedFeatureView() {
        if (isAdded()) {
            mBlowerProgressBar.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * @brief Interface to update the blower progress View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    @Override
    public void showBlowerSpeedFeatureView() {
        if (isAdded()) {
            mBlowerProgressBar.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Interface to update the blower progress View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    @Override
    public void hideAirFlowModeView() {
        if (isAdded()) {
            if (mRearModeContainer != null) {
                mRearModeContainer.setVisibility(View.INVISIBLE);
            }
        }

    }

    /**
     * @brief Interface to update the blower progress View.
     *        Interface provided by Climate Front Fragment Class to update the Auto View.
     */
    @Override
    public void showAirFlowModeView() {
        if (isAdded()) {
            if (mRearModeContainer != null) {
                mRearModeContainer.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * @breif Method to handle the temperature view update.
     * @param viewId Current view id.
     * @param action Current action , Pressed or not pressed.
     */
    @Override
    public void onUpArrowPressed(int viewId, int action) {
        if (viewId == R.id.rear_li_automatic_left) {
            mClimateRearPresenter.setOnLeftTempIncrease(action);
        } else {
            mClimateRearPresenter.setOnRightTempIncrease(action);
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
        if (viewId == R.id.rear_li_automatic_left) {
            mClimateRearPresenter.setOnLeftTempDecrease(action);
        } else {
            mClimateRearPresenter.setOnRightTempDecrease(action);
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
        if (viewId == R.id.rear_li_automatic_left) {
            mClimateRearPresenter.onLeftTemperatureSelect(index);
        } else {
            mClimateRearPresenter.onRightTemperatureSelect(index);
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
        mClimateRearPresenter.onStatusTemperatureSelect(viewId, index);
        TraceLog.log(TAG, "Temp progress status bar status  : " + index);
    }

    /**
     * @brief Interface to update the Wind shield View.
     */
    @Override
    public void updateModeWindshieldView(int bgColorId, Drawable drawable) {
        if (isAdded()) {
            if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mModeWindShieldBg.setBackgroundColor(bgColorId);
            }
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
     * @brief Interface to update the Mode floor View.
     */
    @Override
    public void updateModeFloorView(int bgColorId, Drawable drawable, boolean statusModeFloor) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                TraceLog.log(Log.INFO, TAG, "updateModeFloorView_Pnet" + statusModeFloor);
                mLogUtility.debug(Constants.LOG_CLIMATE_REAR_PAGE_SELCTED,
                        "updateModeFloorView_Pnet" + statusModeFloor);
                mModeFloorIcon.setImageDrawable(drawable);
                mModeFloorBg.setSelected(statusModeFloor);
                mModeFloorIcon.setSelected(statusModeFloor);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Interface to update the floor View.
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateModeFloorView(int colorId, Drawable drawable, Drawable backgroundDrawable) {
        if (isAdded()) {
            if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mModeFloorBg.setBackground(backgroundDrawable);
                mModeFloorIcon.setImageDrawable(drawable);
            }
        }
    }

    /**
     * @brief Interface to update the Mode Panel View.
     * @param bgColorId status of Face Air Flow View.
     * @param drawable icon drawable to be updated
     * @param status status of update mode panel
     */
    @Override
    public void updateModePanelView(int bgColorId, Drawable drawable, boolean status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                TraceLog.log(Log.INFO, TAG, "updateModePanelView_Pnet" + status);
                mLogUtility.debug(Constants.LOG_CLIMATE_REAR_PAGE_SELCTED, "updateModePanelView_Pnet" + status);

                mModePanelIcon.setImageDrawable(drawable);
                mModePanelBg.setSelected(status);
                mModePanelIcon.setSelected(status);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the panel View.
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateModePanelView(int colorId, Drawable drawable, Drawable backgroundDrawable) {
        if (isAdded()) {
            if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
                mImgDriverGraphics.setImageDrawable(drawable);
            } else {
                mModePanelBg.setBackground(backgroundDrawable);
                mModePanelIcon.setImageDrawable(drawable);
            }
        }
    }

    @Override
    public void updateModePanelFloorView(int bgColorId, Drawable drawable, boolean status) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "updateModePanelFloorView_Pnet" + status);
            mLogUtility.debug(Constants.LOG_CLIMATE_REAR_PAGE_SELCTED, "updateModePanelFloorView_Pnet" + status);
            mPanelFloorIcon.setImageDrawable(drawable);
            mModePanelFloorBg.setSelected(status);
            mPanelFloorIcon.setSelected(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the blower mode auto.update
     */
    @Override
    public void updateBlowerAutoMode() {
        mBlowerAutoText.setVisibility(View.VISIBLE);
        mBlowerProgressBar.setVisibility(View.INVISIBLE);
        mBlowerProgressBar.setCurrentSelected(Constants.DEFAULT_INDEX_VALUE, true);
    }

    /**
     * @brief Method to update the blower mode auto.
     */
    @Override
    public void disableBlowerAutoMode() {
        mBlowerProgressBar.setVisibility(View.VISIBLE);
        mBlowerAutoText.setVisibility(View.GONE);
    }

    /**
     * @brief Method to start animation details.
     * @param leftTemp left temperature availability
     * @param rightTemp right temperature availability
     */
    @Override
    public void onInitViewAnimation(boolean leftTemp, boolean rightTemp, boolean rearZoneTemp) {
        mLeftTemperatureControlView.clearAnimation();
        mRightTemperatureControlView.clearAnimation();
        mBottomViewContainer.clearAnimation();

        if (leftTemp || rearZoneTemp) {
            Animation mLeftAnimation = AnimationUtils.loadAnimation(mContext, R.anim.left_in_animation);
            mLeftAnimation.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    mLeftTemperatureControlView.setVisibility(View.VISIBLE);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            mLeftTemperatureControlView.startAnimation(mLeftAnimation);
        }

        if (rightTemp) {
            Animation mRightAnimation = AnimationUtils.loadAnimation(mContext, R.anim.right_in_animation);
            mRightAnimation.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    mRightTemperatureControlView.setVisibility(View.VISIBLE);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            mRightTemperatureControlView.startAnimation(mRightAnimation);
        }

        Animation mBottomAnimation = AnimationUtils.loadAnimation(mContext, R.anim.bottom_in_animation);
        mBottomAnimation.setAnimationListener(this);
        mBottomViewContainer.setVisibility(View.VISIBLE);
        mBottomViewContainer.startAnimation(mBottomAnimation);
    }

    /**
     * @breif Method to show the airflow windshield/floor.
     */
    @Override
    public void enableDisableClimateOnView(boolean isEnabled) {
        updateEnableState(isEnabled);
        if (isEnabled) {
            mClimateRearPresenter.updateInitialState();
        }
    }

    /**
     * @brief Method to gets called on page selected.
     */
    @Override
    public void onPageSelected() {
        mClimateRearPresenter.updateInitialState();
        mLogUtility.debug(Constants.LOG_CLIMATE_REAR_PAGE_SELCTED);
    }

    /**
     * @brief Method to gets called on page unselected.
     */
    @Override
    public void onPageUnSelected() {
        mLogUtility.info(Constants.LOG_CLIMATE_REAR_PAGE_UNSELCTED);
        mLeftTemperatureControlView.setVisibility(View.INVISIBLE);
        mLeftTemperatureControlView.animate().cancel();
        mRightTemperatureControlView.setVisibility(View.INVISIBLE);
        mRightTemperatureControlView.animate().cancel();
        mBottomViewContainer.setVisibility(View.INVISIBLE);
        mBottomViewContainer.animate().cancel();
    }

    /**
     * @breif Method get called when animation gets started.
     * @param animation Current animation
     */
    @Override
    public void onAnimationStart(Animation animation) {
        if (!mScrConfig.isSevenInch() && !mUtil.isPnetArchitecture()) {
            mLeftTemperatureControlView.setVisibility(View.INVISIBLE);
        }
        mRightTemperatureControlView.setVisibility(View.INVISIBLE);
        mBottomViewContainer.setVisibility(View.INVISIBLE);
    }

    /**
     * @brief Method will get called on animation end.
     * @param animation Animation instance.
     */
    @Override
    public void onAnimationEnd(Animation animation) {
        mBottomViewContainer.setVisibility(View.VISIBLE);
    }

    /**
     * @breif Method get called when animation gets repeated.
     * @param animation Current animation
     */
    @Override
    public void onAnimationRepeat(Animation animation) {
        /*
         *There is not reception on  animation.*/
    }

    /**
     * @brief Method gets called on fragment destroy.
     */
    @Override
    public void onDestroy() {
        mClimateRearPresenter.stop();
        super.onDestroy();
    }

    /**
     * @breif Method to update the enable state.
     * @param isEnable : boolean value for enableState.
     */
    private void updateEnableState(boolean isEnable) {
        mLeftTempView.setEnabled(isEnable);
        mRightTempView.setEnabled(isEnable);
    }

    /**
     * @brief Set initial background image.
     */
    private void setBackgroundForPnet() {
        TraceLog.entryLog();
        mModePanelIcon.setImageDrawable(Util.getAirflowDashboardDrawable(mContext));
        mPanelFloorIcon.setImageDrawable(Util.getAirflowPanelFloorDrawable(mContext));
        mModeFloorIcon.setImageDrawable(Util.getAirflowFloorDrawable(mContext));
        TraceLog.exitLog();
    }
}
