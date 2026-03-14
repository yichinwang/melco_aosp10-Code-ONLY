/**
 * @file      SurroundSoundFragment.java
 * @brief     This file contains the implementation of SurroundSoundFragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Austin Renitez C
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.IMediaServiceNotifications.TAG;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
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
 * @brief Implementation for SurroundSoundFragment class. SurroundSoundFragment class contains the
 *        implementation for  surround sound on/off
 */
public class SurroundSoundFragment extends Fragment implements View.OnClickListener {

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
    private TextView mSurroundSoundTitle;
    /**
     * Layout for surround sound on.
     */
    private LinearLayout mSurroundSoundOnLayout;
    /**
     * Layout for surround sound off.
     */
    private LinearLayout mSurroundSoundOffLayout;
    /**
     * TextView for surround sound on.
     */
    private TextView mSurroundSoundOnText;
    /**
     * TextView for surround sound off.
     */
    private TextView mSurroundSoundOffText;

    /**
     * Imageview for Surround Sound.
     */
    private ImageView mSurroundSoundImage;

    /**
     * Variable to store context of current state object.
     */
    private Context mContext;

    /**
     * Variable to check surround is 2 or 4 seater.
     */
    private boolean mIsSurroundTwoSeater = false;

    /**
     * @brief Constructor for SurroundSoundFragment fragment.
     */
    public SurroundSoundFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                SurroundSoundFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment lifecycle method onCreateView.
     * @param inflater :           object of LayoutInflater.
     * @param container :          object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View  : view object.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_surround_sound, container, false);
        mContext = view.getContext();
        if (MediaUtils.isSeven(mContext)) {
            mRelativeLayoutBackButton = view.findViewById(R.id.relative_layout_back_button);
            mSurroundSoundTitle = view.findViewById(R.id.text_settings_item_title);
            mRelativeLayoutBackButton.setOnClickListener(this);
        }
        mSurroundSoundImage = view.findViewById(R.id.image_surround_sound);
        mSurroundSoundOnLayout = view.findViewById(R.id.linear_layout_surround_on);
        mSurroundSoundOffLayout = view.findViewById(R.id.linear_layout_surround_off);
        mSurroundSoundOnText = view.findViewById(R.id.text_surround_sound_on);
        mSurroundSoundOffText = view.findViewById(R.id.text_surround_sound_off);

        TextView surroundSoundMode = view.findViewById(R.id.text_surround_sound_mode);
        surroundSoundMode.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.vf_text_surround_sound_mode_text));
        mSurroundSoundOnText.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.vf_text_on));
        mSurroundSoundOffText.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.vf_text_off));
        mSurroundSoundOnLayout.setOnClickListener(this);
        mSurroundSoundOffLayout.setOnClickListener(this);
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Parent is not ISettingsView");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SUR_SOUND_FRGMNT_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW);
        }
        if (mParentListener != null) {
            int surroundSoundStatus = mParentListener.getSurroundSoundSettings();
            mIsSurroundTwoSeater = mParentListener.isSettingAbsent(Constants.SettingsId.FADE);
            initSurroundSoundView(mIsSurroundTwoSeater, surroundSoundStatus);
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
     * @brief Surround sound click listeners for the class.
     * @param view : object of view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        TraceLog.log(Log.INFO, TAG, "mSurroundSoundViewId :" + viewId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SUR_SOUND_FRGMNT_ON_CLICK_VIEW_ID, viewId);
        if (mParentListener != null) {
            if (viewId == R.id.relative_layout_back_button) {
                mParentListener.onBackButtonSelected();
            } else if (viewId == R.id.linear_layout_surround_on) {
                initSurroundSoundView(mIsSurroundTwoSeater, Constants.SurroundStatus.AVAILABLE);
                mParentListener.setSurroundSoundSettings(Constants.SurroundStatus.AVAILABLE);
            } else if (viewId == R.id.linear_layout_surround_off) {
                initSurroundSoundView(mIsSurroundTwoSeater, Constants.SurroundStatus.NOT_AVAILABLE);
                mParentListener.setSurroundSoundSettings(Constants.SurroundStatus.NOT_AVAILABLE);
            } else {
                TraceLog.log(Log.WARN, TAG, "Invalid item");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SUR_SOUND_FRGMNT_ON_CLICK_INVALD_ITM);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SurroundSoundFragment onClick mParentListener");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked during fragment onDetach
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mFragmentLog.logOnDetach();
        mParentListener = null;
    }

    /**
     * @brief Method to update the settings when a change is notified from service.
     * @param settingValue : surround sound status.
     */
    public void updateSurroundSoundSettingsStatus(int settingValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "settingValue :" + settingValue);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SUR_SOUND_FRGMNT_UPDATE_SETTINGS_STATUS, settingValue);
        if (isAdded()) {
            setSurroundSoundStatus(settingValue);
        } else {
            TraceLog.log(Log.WARN, TAG,
                    "updateSurroundSoundSettingsStatus Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_SUR_SOUND_FRGMNT_IS_NOT_ADDED_TO_ACTIVITY_UPDATE_SETTINGS_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set SurroundSound on.
     */
    private void setSurroundSoundOn() {
        TraceLog.entryLog();
        if ((MediaUtils.isTenPointTwoFive(mContext))
                || (MediaUtils.isSeven(mContext))
                || (MediaUtils.isTenPointOneP(mContext))) {
            mSurroundSoundOffText.setTextColor(MediaUtils.getColorResource(getActivity(),
                    hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
            mSurroundSoundOnText.setTextColor(MediaUtils.getColorResource(getActivity(),
                    hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
        }
        mSurroundSoundOnLayout.setSelected(true);
        mSurroundSoundOffLayout.setSelected(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set SurroundSound off.
     */
    private void setSurroundSoundOff() {
        TraceLog.entryLog();
        if ((MediaUtils.isTenPointTwoFive(mContext))
                || (MediaUtils.isSeven(mContext))
                || (MediaUtils.isTenPointOneP(mContext))) {
            mSurroundSoundOffText.setTextColor(MediaUtils.getColorResource(getActivity(),
                    hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
            mSurroundSoundOnText.setTextColor(MediaUtils.getColorResource(getActivity(),
                    hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
        }
        mSurroundSoundOffLayout.setSelected(true);
        mSurroundSoundOnLayout.setSelected(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Fragment based on the current settings value.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            try {
                if (MediaUtils.isSeven(mContext)) {
                    mSurroundSoundTitle.setText(MediaUtils.getStringResource(getContext(),
                            hmi.common.resources.R.string.vf_text_surround_sound));
                }
            } catch (NoSuchFieldError e) {
                TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, e);
            }
            if (mParentListener != null) {
                int surroundSoundStatus = mParentListener.getSurroundSoundSettings();
                TraceLog.log(Log.INFO, TAG, "surroundSoundStatus :" + surroundSoundStatus);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SUR_SOUND_FRGMNT_UPDATE_VIEW_SUR_SOUND_STATUS,
                        surroundSoundStatus);
                setSurroundSoundStatus(surroundSoundStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "SurroundSoundFragment updateView mParentListener");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "updateView Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_SUR_SOUND_FRGMNT_IS_NOT_ADDED_TO_ACTIVITY_UPDATE_SETTINGS_STATUS);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set surround sound status in view.
     * @param status : object of surround sound status.
     */
    private void setSurroundSoundStatus(int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mSetSurroundSoundStatus :" + status);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SUR_SOUND_FRGMNT_SET_SUR_SOUND_STATUS, status);
        switch (status) {
            case Constants.SurroundStatus.NOT_AVAILABLE:
                setSurroundSoundOff();
                break;
            case Constants.SurroundStatus.AVAILABLE:
                setSurroundSoundOn();
                break;
            default:
                TraceLog.log(Log.ERROR, TAG, "default level not handled");
                mLogUtility.warn(MediaHmiLogIds
                        .MEDIA_HMI_SUR_SOUND_FRGMNT_SET_SUR_SOUND_STATUS_DEFAULT_LVL_NOT_HANDLED);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to init the Surround sound background image.
     * @param mIsSurroundTwoSeater : boolean value represent the surround  is 2 or 4 seater.
     * @param surroundSoundStatus : Surround sound status is ON/OFF.
     */
    private void initSurroundSoundView(boolean mIsSurroundTwoSeater, int surroundSoundStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "initSurroundSoundView mIsSurroundTwoSeater : " + mIsSurroundTwoSeater);
        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SUR_SOUND_FRGMNT_INIT_SURROUND_SOUND,
                "mIsSurroundTwoSeater " + mIsSurroundTwoSeater + "surroundSoundStatus " + surroundSoundStatus);
        if (isAdded()) {
            mSurroundSoundImage.setImageDrawable(null);
            if (!mIsSurroundTwoSeater) {
                setGraphicsFourSeater(surroundSoundStatus);
            } else {
                setGraphicsTwoSeater(surroundSoundStatus);
            }

        } else {
            TraceLog.log(Log.WARN, TAG, "initSurroundSoundView "
                    + "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_SUR_SOUND_FRGMNT_IS_NOT_ADDED_TO_ACTIVITY_UPDATE_SETTINGS_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set graphics for four seater surround sound.
     * @param surroundSoundStatus : Surround sound status is ON/OFF
     *
     **/
    private void setGraphicsFourSeater(int surroundSoundStatus) {
        TraceLog.entryLog();
        Drawable drawable;
        if (surroundSoundStatus == Constants.SurroundStatus.AVAILABLE) {
            drawable = MediaUtils.getImageResourceForTheme(mContext,
                    hmi.common.resources.R.drawable.graphics_surround_sound_4_seats);
        } else {
            drawable = MediaUtils.getImageResourceForTheme(mContext,
                    hmi.common.resources.R.drawable.graphics_surround_sound_4_seats_off);
        }
        mSurroundSoundImage.setImageDrawable(drawable);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set graphics for two seater surround sound.
     * @param surroundSoundStatus : Surround sound status is ON/OFF
     *
     **/
    private void setGraphicsTwoSeater(int surroundSoundStatus) {
        TraceLog.entryLog();
        Drawable drawable;
        if (surroundSoundStatus == Constants.SurroundStatus.AVAILABLE) {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_surround_sound_2_seats);
        } else {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_surround_sound_2_seats_off);
        }
        mSurroundSoundImage.setImageDrawable(drawable);
        TraceLog.exitLog();
    }
}

