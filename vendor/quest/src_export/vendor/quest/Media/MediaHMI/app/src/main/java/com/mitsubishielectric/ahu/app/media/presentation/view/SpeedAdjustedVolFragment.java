/**
 * @file        SpeedAdjustedVolFragment.java
 * @brief       This file contains the implementation of SpeedAdjustedVolFragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Austin Renitez C
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief  Implementation for SpeedAdjustedVolFragment class.
 *         SpeedAdjustedVolFragment class contains the implementation for
 *         fixing speed adjusted volume level
 */
public class SpeedAdjustedVolFragment extends Fragment implements View.OnClickListener {
    /**
     * String to store trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;
    /**
     * Parent listener object of type ISettingsView.
     */
    @Nullable
    private ISettingsView mParentListener;
    /**
     * Variable for back button parent layout
     */
    private RelativeLayout mRelativeLayoutBackButton;
    /**
     * TextView for speed adjusted volume title.
     */
    private TextView mSpeedAdjustedVolumeTitle;

    /**
     * View for selected volume level Off.
     */
    private View mSpeedOffView;
    /**
     * View for selected volume level one.
     */
    private View mSpeedOneView;
    /**
     * View for selected volume level two.
     */
    private View mSpeedTwoView;
    /**
     * View for selected volume level three.
     */
    private View mSpeedThreeView;
    /**
     * image for selected volume level off.
     */
    private ImageView mSpeedOffimage;
    /**
     * image for selected volume level one.
     */
    private ImageView mSpeedOneimage;
    /**
     * image for selected volume level two.
     */
    private ImageView mSpeedTwoimage;
    /**
     * image for selected volume level three.
     */
    private ImageView mSpeedThreeimage;
    /**
     * Variable to store context of current state object.
     */
    private Context mContext;

    /**
     * @brief Constructor for SpeedAdjustedVolume fragment.
     */
    public SpeedAdjustedVolFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                SpeedAdjustedVolFragment.class.getSimpleName());
    }

    /**
     * @param inflater           :           object of LayoutInflater.
     * @param container          :          object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View  : view object.
     * @brief Fragment lifecycle method onCreateView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_speed_adjusted_vol, container, false);
        mContext = view.getContext();
        if (MediaUtils.isSeven(mContext)) {
            mRelativeLayoutBackButton = view.findViewById(R.id.relative_layout_back_button);
            mSpeedAdjustedVolumeTitle = view.findViewById(R.id.text_settings_item_title);
            mRelativeLayoutBackButton.setOnClickListener(this);
        }
        mSpeedOffimage = view.findViewById(R.id.image_speed_off);
        mSpeedOneimage = view.findViewById(R.id.image_speed_one);
        mSpeedTwoimage = view.findViewById(R.id.image_speed_two);
        mSpeedThreeimage = view.findViewById(R.id.image_speed_three);

        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            mSpeedOffView = view.findViewById(R.id.view_speed_off);
            mSpeedOneView = view.findViewById(R.id.view_speed_one);
            mSpeedTwoView = view.findViewById(R.id.view_speed_two);
            mSpeedThreeView = view.findViewById(R.id.view_speed_three);
            mSpeedOffView.setSelected(true);
            mSpeedOffView.setEnabled(true);
        }

        TextView speedAdjustedVolumeText = view.findViewById(R.id.text_speed_adjusted_vol);
        speedAdjustedVolumeText.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.vf_text_speed_adjusted_vol_text));
        TextView speedAdjustedVolumeOff = view.findViewById(R.id.text_speed_adjusted_vol_off);
        speedAdjustedVolumeOff.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.vf_text_off));
        TextView speedAdjustedVolumeOne = view.findViewById(R.id.text_speed_adjusted_vol_one);
        speedAdjustedVolumeOne.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.vf_text_speed_adjusted_vol_one));
        TextView speedAdjustedVolumeTwo = view.findViewById(R.id.text_speed_adjusted_vol_two);
        speedAdjustedVolumeTwo.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.vf_text_speed_adjusted_vol_two));
        TextView speedAdjustedVolumeThree = view.findViewById(R.id.text_speed_adjusted_vol_three);
        speedAdjustedVolumeThree.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.vf_text_speed_adjusted_vol_three));
        RelativeLayout speedLevelOffLayout = view.findViewById(R.id.relative_layout_speed_off);
        speedLevelOffLayout.setOnClickListener(this);
        RelativeLayout speedLevelOneLayout = view.findViewById(R.id.relative_layout_speed_one);
        speedLevelOneLayout.setOnClickListener(this);
        RelativeLayout speedLevelTwoLayout = view.findViewById(R.id.relative_layout_speed_two);
        speedLevelTwoLayout.setOnClickListener(this);
        RelativeLayout speedLevelThreeLayout = view.findViewById(R.id.relative_layout_speed_three);
        speedLevelThreeLayout.setOnClickListener(this);

        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Parent is not ISettingsView");
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_ON_CREAT_VIEW_PARENT_NOT_ISETTINGS_VIEW);
        }
        updateView();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @param view object of view.
     * @brief Speed level click listeners for the class.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        TraceLog.log(Log.INFO, TAG, "mChosenSpeedAdjustedVolumeId :" + viewId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_ON_CLICK_VIEW_ID, viewId);
        if (mParentListener != null) {
            if (viewId == R.id.relative_layout_back_button) {
                mParentListener.onBackButtonSelected();
            } else if (viewId == R.id.relative_layout_speed_off) {
                mParentListener.setSpeedAdjustedVolSetting(Constants
                        .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
            } else if (viewId == R.id.relative_layout_speed_one) {
                mParentListener.setSpeedAdjustedVolSetting(Constants
                        .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
            } else if (viewId == R.id.relative_layout_speed_two) {
                mParentListener.setSpeedAdjustedVolSetting(Constants
                        .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
            } else if (viewId == R.id.relative_layout_speed_three) {
                mParentListener.setSpeedAdjustedVolSetting(Constants
                        .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
            } else {
                TraceLog.log(Log.WARN, TAG, "click event not handled");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_CLICK_EVENT_NOT_HANDLED);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SpeedAdjustedVolFragment onClick mParentListener");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mFragmentLog.logOnDetach();
        mParentListener = null;
    }

    /**
     * @param level : volume level.
     * @brief Method to update the settings when a change is notified from service.
     */
    public void updateSpeedAdjustedVolSettings(int level) {
        TraceLog.entryLog();
        if (isAdded()) {
            setSelectedVolumeLevel(level);
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_IS_NOT_ADDED_TO_ACTIVITY_UPDATE_SPEED_ADJ_VOL_SETTINGS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set SpeedAdjustedVolume off.
     */
    private void setSpeedLevelOff() {
        TraceLog.entryLog();
        if (mSpeedOneimage != null && mSpeedTwoimage != null && mSpeedThreeimage != null) {
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                mSpeedOneimage.setEnabled(true);
                mSpeedOneimage.setSelected(false);
                mSpeedOneView.setEnabled(true);
                mSpeedOneView.setSelected(false);
                mSpeedTwoimage.setEnabled(true);
                mSpeedTwoimage.setSelected(false);
                mSpeedTwoView.setEnabled(true);
                mSpeedTwoView.setSelected(false);
                mSpeedThreeimage.setEnabled(true);
                mSpeedThreeimage.setSelected(false);
                mSpeedThreeView.setEnabled(true);
                mSpeedThreeView.setSelected(false);
            } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                if (mSpeedOffimage != null) {
                    mSpeedOffimage.setEnabled(true);
                    mSpeedOffimage.setSelected(true);
                    mSpeedOneimage.setEnabled(true);
                    mSpeedOneimage.setSelected(false);
                    mSpeedTwoimage.setEnabled(true);
                    mSpeedTwoimage.setSelected(false);
                    mSpeedThreeimage.setEnabled(true);
                    mSpeedThreeimage.setSelected(false);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "setSpeedLevelOff invalid screen size");
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to set SpeedAdjustedVolume level one.
     */
    private void setSpeedLevelOne() {
        TraceLog.entryLog();
        if (mSpeedOneimage != null && mSpeedTwoimage != null && mSpeedThreeimage != null) {
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                mSpeedOneimage.setEnabled(true);
                mSpeedOneimage.setSelected(true);
                mSpeedOneView.setEnabled(true);
                mSpeedOneView.setSelected(true);
                mSpeedTwoimage.setEnabled(true);
                mSpeedTwoimage.setSelected(false);
                mSpeedTwoView.setEnabled(true);
                mSpeedTwoView.setSelected(false);
                mSpeedThreeimage.setEnabled(true);
                mSpeedThreeimage.setSelected(false);
                mSpeedThreeView.setEnabled(true);
                mSpeedThreeView.setSelected(false);
            } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                if (mSpeedOffimage != null) {
                    mSpeedOffimage.setEnabled(true);
                    mSpeedOffimage.setSelected(false);
                    mSpeedOneimage.setEnabled(true);
                    mSpeedOneimage.setSelected(true);
                    mSpeedTwoimage.setEnabled(true);
                    mSpeedTwoimage.setSelected(false);
                    mSpeedThreeimage.setEnabled(true);
                    mSpeedThreeimage.setSelected(false);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "setSpeedLevelOne invalid screen size");
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to set SpeedAdjustedVolume level two.
     */
    private void setSpeedLevelTwo() {
        TraceLog.entryLog();
        if (mSpeedOneimage != null && mSpeedTwoimage != null && mSpeedThreeimage != null) {
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                mSpeedOneimage.setEnabled(true);
                mSpeedOneimage.setSelected(true);
                mSpeedOneView.setEnabled(true);
                mSpeedOneView.setSelected(true);
                mSpeedTwoimage.setEnabled(true);
                mSpeedTwoimage.setSelected(true);
                mSpeedTwoView.setEnabled(true);
                mSpeedTwoView.setSelected(true);
                mSpeedThreeimage.setEnabled(true);
                mSpeedThreeimage.setSelected(false);
                mSpeedThreeView.setEnabled(true);
                mSpeedThreeView.setSelected(false);
            } else if (MediaUtils.isTenPointOneL(mContext) || MediaUtils.isEightPointFour(mContext)) {
                if (mSpeedOffimage != null) {
                    mSpeedOffimage.setEnabled(true);
                    mSpeedOffimage.setSelected(false);
                    mSpeedOneimage.setEnabled(true);
                    mSpeedOneimage.setSelected(false);
                    mSpeedTwoimage.setEnabled(true);
                    mSpeedTwoimage.setSelected(true);
                    mSpeedThreeimage.setEnabled(true);
                    mSpeedThreeimage.setSelected(false);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "setSpeedLevelTwo invalid screen size");
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to set SpeedAdjustedVolume level three.
     */
    private void setSpeedLevelThree() {
        TraceLog.entryLog();
        if (mSpeedOneimage != null && mSpeedTwoimage != null && mSpeedThreeimage != null) {
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                mSpeedOneimage.setEnabled(true);
                mSpeedOneimage.setSelected(true);
                mSpeedOneView.setEnabled(true);
                mSpeedOneView.setSelected(true);
                mSpeedTwoimage.setEnabled(true);
                mSpeedTwoimage.setSelected(true);
                mSpeedTwoView.setEnabled(true);
                mSpeedTwoView.setSelected(true);
                mSpeedThreeimage.setEnabled(true);
                mSpeedThreeimage.setSelected(true);
                mSpeedThreeView.setEnabled(true);
                mSpeedThreeView.setSelected(true);
            } else if (MediaUtils.isTenPointOneL(mContext) || MediaUtils.isEightPointFour(mContext)) {
                if (mSpeedOffimage != null) {
                    mSpeedOffimage.setEnabled(true);
                    mSpeedOffimage.setSelected(false);
                    mSpeedOneimage.setEnabled(true);
                    mSpeedOneimage.setSelected(false);
                    mSpeedTwoimage.setEnabled(true);
                    mSpeedTwoimage.setSelected(false);
                    mSpeedThreeimage.setEnabled(true);
                    mSpeedThreeimage.setSelected(true);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "setSpeedLevelThree invalid screen size");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to update the Fragment based on the current settings value.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            try {
                if (MediaUtils.isSeven(mContext)) {
                    mSpeedAdjustedVolumeTitle.setText(MediaUtils.getStringResource(getActivity(),
                            hmi.common.resources.R.string.vf_text_speed_adjusted_volume));
                }
            } catch (NoSuchFieldError e) {
                TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, e);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_UPDATE_VIEW_SET_TXT_EXECEPN,
                        e.getMessage());
            }
            if (mParentListener != null) {
                int currentSpeedAdjustedVolLevel = mParentListener.getSpeedAdjustedVolSetting();
                TraceLog.log(Log.INFO, TAG, "mCurrentSpeedAdjustedVolLevel :"
                        + currentSpeedAdjustedVolLevel);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_UPDATE_VIEW_CRNT_SPEED_ADJ_VOL_LVL,
                        currentSpeedAdjustedVolLevel);
                setSelectedVolumeLevel(currentSpeedAdjustedVolLevel);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "SpeedAdjustedVolFragment updateView mParentListener");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_IS_NOT_ADDED_TO_ACTIVITY_UPDATE_SPEED_ADJ_VOL_SETTINGS);
        }

        TraceLog.exitLog();
    }


    /**
     * @param volumeLevel : object of speed adjusted volume level.
     * @brief Method to set selected volume level in view.
     */
    private void setSelectedVolumeLevel(int volumeLevel) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mVolumeLevel :" + volumeLevel);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_SET_SELECTD_VOL_LVL, volumeLevel);
        switch (volumeLevel) {
            case Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF:
                setSpeedLevelOff();
                break;
            case Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE:
                setSpeedLevelOne();
                break;
            case Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO:
                setSpeedLevelTwo();
                break;
            case Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE:
                setSpeedLevelThree();
                break;
            default:
                TraceLog.log(Log.ERROR, TAG, "default level not handled");
                mLogUtility.warn(MediaHmiLogIds
                        .MEDIA_HMI_SPEED_ADJ_VOL_FRGMNT_SET_SELECTD_VOL_DEFAULT_LVL_NOT_HANDLED);
                break;
        }
        TraceLog.exitLog();
    }

}