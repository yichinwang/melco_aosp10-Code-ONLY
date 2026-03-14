/**
 * @file        ClimateAlternativeRearBlowerFragment.java
 * @brief       ClimateAlternativeRearBlowerFragment loads fragment for Climate Rear tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.rear;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomConstraintLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomRelativeLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomSegmentProgress;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.SegmentProgress;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear.ClimateAlternativeRearBlowerPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear.IClimateRearBlowerPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Class to load the  rear details of the climate rear tab.*/
public class ClimateAlternativeRearBlowerFragment extends Fragment implements View.OnTouchListener,
        IClimateAlternativeRearBlowerFragment, IBasePager, Animation.AnimationListener, ITouchUpdater,
        SegmentProgress.OnClickSegmentProgress {

    /**
     * Constant defining blower Status SNA.
     */
    public static final int BLOWER_STATUS_SNA = 7;

    /**
     * Instance of ITouchToneListener
     */
    ITouchToneListener mToneListener;

    /**
     * Instance of Fragment
     */
    Fragment mParentFragment;

    /**
     * Instance of the heading text view.
     */
    private TextView mRearBlowerStatus;

    /**
     * Instance of the sub heading text view.
     */
    private TextView mRearBlowerInfo;

    /**
     * Instance of the Lock Button.
     */
    private CustomConstraintLayout mLockBtn;

    /**
     * Instance of the On/Off Button.
     */
    private CustomRelativeLayout mOnOffBtn;

    /**
     * Instance of the lock/unlock Button text view.
     */
    private TextView mRearLockUnLockText;

    /**
     * Instance of the lock/unlock Button text view.
     */
    private ImageView mRearLockUnLockImg;

    /**
     * Instance of the On/Off Button text view.
     */
    private TextView mRearBlowerOnOffBtn;

    /**
     * Layout for fan speed image
     */
    private CustomSegmentProgress mBlowerProgress;

    /**
     * Instance of the presenter class.
     */
    private IClimateRearBlowerPresenter mClimateRearPresenter;

    /**
     * Parent activity context.
     */
    private Context mContext;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of action tracker.
     */
    private boolean mActionDown = false;

    /**
     * Rear power status.
     */
    private int mRearPowerStatus = Constants.STATUS_OFF;

    /**
     * Rear mode status.
     */
    private int mFrontalModeStatus = Constants.STATUS_OFF;

    /**
     * Instance of the log utility.
     */
    private ScreenConfig mScrConfig;

    /**
     * Lock status
     */
    private boolean mLockStatus = false;

    /**
     * @breif Default constructor.
     */
    public ClimateAlternativeRearBlowerFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @brief Use this factory method to create a new instance of
     *        this fragment using the provided parameters.
     * @return A new instance of fragment ClimateRearFragment.
     */
    public static ClimateAlternativeRearBlowerFragment newInstance() {
        return new ClimateAlternativeRearBlowerFragment();
    }

    /**
     * @breif Method gets called on the page creation of the fragment page.
     * @param savedInstanceState Current activity bundle instance.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.log(Log.INFO, Constants.TAG, "ClimateAlternativeRearBlowerFragment onCreate");
        mContext = getContext();
        mClimateRearPresenter = new ClimateAlternativeRearBlowerPresenter(this,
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
        return inflater.inflate(R.layout.fragment_blower_rear, container, false);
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
    }

    /**
     * @brief Method to init the rear fragment view instance.
     * @param view Current view instance of the fragment.
     */
    private void init(View view) {
        mToneListener = null;
        mParentFragment = getParentFragment();
        mToneListener = (ITouchToneListener) mParentFragment;

        mRearBlowerStatus = view.findViewById(R.id.tv_rear_climate_status);
        mRearBlowerInfo = view.findViewById(R.id.tv_rear_climate_info);
        mRearLockUnLockText = view.findViewById(R.id.tv_rear_lock);
        mRearBlowerOnOffBtn = view.findViewById(R.id.button_on_off);

        mRearLockUnLockImg = view.findViewById(R.id.img_rear_lock);

        mLockBtn = view.findViewById(R.id.li_rear_lock);
        mLockBtn.setOnTouchListener(this);
        mLockBtn.setOnTouchToneListener(mToneListener);

        mOnOffBtn = view.findViewById(R.id.rl_on_off);
        mOnOffBtn.setOnTouchListener(this);
        mOnOffBtn.setOnTouchToneListener(mToneListener);

        mBlowerProgress = view.findViewById(R.id.blower_fan_progress);
        mBlowerProgress.setItemSelectedListener(this);
        mBlowerProgress.setOnTouchToneListener(mToneListener);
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
    }

    /**
     *@breif Called when the fragment is invisible to the user and actively running.
     *       This is generally Activity's lifecycle.
     */
    @Override
    public void onPause() {
        mClimateRearPresenter.stop();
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
        TraceLog.log(Log.INFO, Constants.TAG, " onTouch " + i);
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
            TraceLog.log(Log.DEBUG, Constants.TAG, "Not valid action");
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
        if (viewId == R.id.li_rear_lock) {
            TraceLog.log(Log.INFO, Constants.TAG, " li_rear_lock click " + pressStatus);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_LI_REAR_LOCK_CLICK_STATUS, pressStatus);
            mClimateRearPresenter.setLockState(pressStatus);

        } else if (viewId == R.id.rl_on_off) {
            TraceLog.log(Log.INFO, Constants.TAG, " rl_on_off click " + pressStatus);
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_RL_ON_OFF_CLICK_STATUS, pressStatus);
            mClimateRearPresenter.setOffState(pressStatus);

        } else {
            TraceLog.log(Log.INFO, Constants.TAG, " UnHandled click");
            mLogUtility.info(Constants.LOG_CLIMATE_HMI_UNHANDLED_CLICK);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Sync View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     * @param colorId status of Sync View color id.
     * @param statusSyncView status of sync view
     */
    @Override
    public void updateSyncView(int colorId, boolean statusSyncView) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide sync feature
     */
    @Override
    public void hideSyncFeatureView() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show sync feature
     */
    @Override
    public void showSyncFeatureView() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update the Lock View.
     *        Interface provided by Climate Front Fragment Class to update the Sync View.
     * @param colorId status of Sync View color id.
     * @param statusLockView status of lock view
     */
    @Override
    public void updateLockView(int colorId, boolean statusLockView) {
        TraceLog.log(Log.INFO, Constants.TAG, "updateLockView " + statusLockView);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATE_LOCK_VIEW_STATUS, statusLockView);
        if (isAdded()) {
            mLockStatus = statusLockView;
            if (statusLockView) {
                mRearLockUnLockText.setText(Util.getStringResource(getContext(),
                        ResourceConstants.CLIMATE_REAR_UNLOCK));
                mBlowerProgress.setEnabled(false);
                mOnOffBtn.setEnabled(false);
            } else {
                mRearLockUnLockText.setText(Util.getStringResource(getContext(),
                        ResourceConstants.CLIMATE_REAR_LOCK));
                mBlowerProgress.setEnabled(true);
                mOnOffBtn.setEnabled(true);
            }

        }
    }

    /**
     * @brief Interface to update the Lock Image.
     * @param status rear lock status.
     */
    @Override
    public void updateLockImage(Drawable status) {
        if (isAdded()) {
            mRearLockUnLockImg.setImageDrawable(status);
        }
    }

    /**
     * @brief Method to hide lock feature
     */
    @Override
    public void hideLockFeatureView() {

    }

    /**
     * @brief Method to show lock feature
     */
    @Override
    public void showLockFeatureView() {

    }

    /**
     * @brief Interface to update the Fan Speed View.
     *        Interface provided by Climate Front Fragment Class to update the Fan Speed View.
     * @param speed status of Fan Speed View.
     */
    @Override
    public void updateBlowerSpeedView(int speed) {
        TraceLog.log(Log.INFO, Constants.TAG, "updateBlowerSpeedView speed: " + speed);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATE_BLOWER_SPEED, speed);
        if (isAdded()) {
            mBlowerProgress.setCurrentSelected(speed, false);
            if (speed == BLOWER_STATUS_SNA) {
                mBlowerProgress.setEnabled(false);
                mBlowerProgress.setDisabledView();
            } else if (!mLockStatus) {
                mBlowerProgress.setEnabled(true);
            } else {
                TraceLog.log(Log.INFO, Constants.TAG, "updateBlowerSpeedView Lock ON ");
                mLogUtility.info(Constants.LOG_CLIMATE_HMI_UPDATE_BLOWER_SPEED_LOCK_ON);
            }
        }
    }

    /**
     * @brief Interface to update the Mode floor View.
     */
    @Override
    public void updateModeFloorView(int bgColorId, Drawable drawable, boolean statusModeFloor) {
    }


    /**
     * @brief Interface to update the floor View.
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateModeFloorView(int colorId, Drawable drawable, Drawable backgroundDrawable) {
    }

    /**
     * @brief Interface to update the Mode Panel View.
     * @param bgColorId status of Face Air Flow View.
     * @param drawable icon drawable to be updated
     * @param status status of update mode panel
     */
    @Override
    public void updateModePanelView(int bgColorId, Drawable drawable, boolean status) {
    }

    /**
     * @brief Interface to update the panel View.
     * @param colorId status of Feet Air Flow View.
     * @param drawable icon drawable to be updated
     */
    @Override
    public void updateModePanelView(int colorId, Drawable drawable, Drawable backgroundDrawable) {
    }

    /**
     * @brief Method to update the blower mode auto.update
     */
    @Override
    public void updateBlowerAutoMode() {
    }

    /**
     * @brief Method to update the blower mode auto.
     */
    @Override
    public void disableBlowerAutoMode() {
    }

    /**
     * @brief Method to start animation details.
     * @param leftTemp left temperature availability
     * @param rightTemp right temperature availability
     * @param rearZoneTemp availability
     */
    @Override
    public void onInitViewAnimation(boolean leftTemp, boolean rightTemp, boolean rearZoneTemp) {
    }

    /**
     * @breif Method to show the airflow windshield/floor.
     */
    @Override
    public void enableDisableClimateOnView(boolean isEnabled) {
    }

    /**
     * @breif Method to show the rear blower on / off.
     * @param status : On/Off.
     */
    @Override
    public void updateRearBlowerOnOffView(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "updateRearBlowerOnOffView " + status);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_REAR_BLOWER_ON_OFF_STATUS, status);
        mRearPowerStatus = status;
        updateView();
    }

    /**
     * @breif Method to show the rear climate availability.
     * @param status : mode status On/Off.
     */
    @Override
    public void updateRearBlowerAvailability(int status) {
        TraceLog.log(Log.INFO, Constants.TAG, "updateRearBlowerAvailability " + isAdded());
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_REAR_BLOWER_AVAILABILITY_STATUS, status);
        if (status == HvacServiceInterfaceConstants.ModeStatus.PANEL
                || status == HvacServiceInterfaceConstants.ModeStatus.BILVI) {
            mFrontalModeStatus = Constants.STATUS_ON;
        } else {
            mFrontalModeStatus = Constants.STATUS_OFF;
        }
        updateView();
    }

    /**
     * @breif Method to update the Rear climate view.
     */
    private void updateView() {
        TraceLog.log(Log.INFO, Constants.TAG, "updateView Mode " + mFrontalModeStatus + " Power " + mRearPowerStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_REAR_UPDATE_STATUS,
                new Integer[]{mFrontalModeStatus, mRearPowerStatus});
        if (isAdded()) {
            if (mFrontalModeStatus == Constants.STATUS_ON && mRearPowerStatus == Constants.STATUS_ON) {
                mRearBlowerStatus.setVisibility(View.INVISIBLE);
                mRearBlowerInfo.setVisibility(View.INVISIBLE);
                mBlowerProgress.setVisibility(View.VISIBLE);

                mRearBlowerOnOffBtn.setText(Util.getStringResource(getContext(),
                        ResourceConstants.OFF_BUTTON));
                mRearBlowerOnOffBtn.setTextColor(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT));
            } else if (mFrontalModeStatus == Constants.STATUS_ON && mRearPowerStatus == Constants.STATUS_OFF) {
                mRearBlowerStatus.setVisibility(View.VISIBLE);
                mRearBlowerInfo.setVisibility(View.INVISIBLE);
                mBlowerProgress.setVisibility(View.INVISIBLE);

                mRearBlowerOnOffBtn.setText(Util.getStringResource(getContext(),
                        ResourceConstants.ON_BUTTON));
                mRearBlowerStatus.setText(Util.getStringResource(getContext(),
                        ResourceConstants.CLIMATE_REAR_OFF));
                mRearBlowerOnOffBtn.setTextColor(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_DEFAULT));
            } else if (mFrontalModeStatus == Constants.STATUS_OFF && mRearPowerStatus == Constants.STATUS_ON) {
                mRearBlowerStatus.setVisibility(View.VISIBLE);
                mRearBlowerInfo.setVisibility(View.VISIBLE);
                mBlowerProgress.setVisibility(View.INVISIBLE);

                mRearBlowerOnOffBtn.setText(Util.getStringResource(getContext(),
                        ResourceConstants.ON_BUTTON));
                mRearBlowerOnOffBtn.setTextColor(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_WIDGET_TEXT_DISABLED));
            } else if (mFrontalModeStatus == Constants.STATUS_OFF && mRearPowerStatus == Constants.STATUS_OFF) {
                mRearBlowerStatus.setVisibility(View.VISIBLE);
                mRearBlowerInfo.setVisibility(View.VISIBLE);
                mBlowerProgress.setVisibility(View.INVISIBLE);

                mRearBlowerStatus.setText(Util.getStringResource(getContext(),
                        ResourceConstants.CLIMATE_REAR_UNAVAILABLE));
                mRearBlowerOnOffBtn.setText(Util.getStringResource(getContext(),
                        ResourceConstants.ON_BUTTON));
                mRearBlowerOnOffBtn.setTextColor(Util.getColorResource(mContext,
                        ResourceConstants.COLOR_WIDGET_TEXT_DISABLED));
            } else {
                TraceLog.log(Log.DEBUG, Constants.TAG, "updateView unhandled case");
            }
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
        mLogUtility.debug(Constants.LOG_CLIMATE_REAR_PAGE_UNSELCTED);
    }

    /**
     * @breif Method get called when animation gets started.
     * @param animation Current animation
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
        /*
         * Do nothing view get visible after animation.*/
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

    @Override
    public void onItemSelected(int selected, int pressStatus) {
        TraceLog.log(Log.INFO, Constants.TAG, "onItemSelected selected" + selected + " status " + pressStatus);
        mLogUtility.info(Constants.LOG_CLIMATE_HMI_REAR_ITEM_SELECTED,  new Integer[]{selected, pressStatus});
        if (pressStatus == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
            mClimateRearPresenter.onBlowerSpeedSelected(selected,
                    HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else {
            mClimateRearPresenter.onBlowerSpeedSelected(selected,
                    HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
        }
    }
}
