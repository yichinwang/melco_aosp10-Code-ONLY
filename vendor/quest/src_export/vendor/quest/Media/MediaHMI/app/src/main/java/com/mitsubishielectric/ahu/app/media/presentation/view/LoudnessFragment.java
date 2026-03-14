/**
 * @file       LoudnessFragment.java
 * @brief      LoudnessFragment loads view for Loudness Setting.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
 * @brief Implementation for LoudnessFragment class.
 *          LoudnessFragment class contains the implementations for showing Loudness
 *          also extends Fragment class.
 */
public class LoudnessFragment extends Fragment implements View.OnClickListener {

    /**
     * String to store trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Instance of LogDog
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
     * Variable to store back button image.
     */
    private ImageView mImageViewBack;

    /**
     * TextView for loudness title.
     */
    private TextView mTextViewLoudnessTitle;

    /**
     * TextView view to store Loudness On.
     */
    private TextView mLoudnessOn;

    /**
     * LinearLayout to store Loudness On Button.
     */
    private LinearLayout mLayoutButtonLoudnessOn;

    /**
     * LinearLayout to store Loudness On Button.
     */
    private LinearLayout mLayoutButtonLoudnessOff;

    /**
     * TextView view to store Loudness Off.
     */
    private TextView mLoudnessOff;

    /**
     * TextView for Loudness description.
     */
    private TextView mTextViewLoudnessDescription;

    /**
     * @brief Constructor for SpeedAdjustedVolume fragment.
     */
    public LoudnessFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                LoudnessFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater :           object of LayoutInflater
     * @param container :          object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return view : view object
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_loudness, container, false);
        mContext = view.getContext();
        if (MediaUtils.isSeven(mContext)) {
            mImageViewBack = view.findViewById(R.id.image_back_button);
            mTextViewLoudnessTitle = view.findViewById(R.id.text_settings_item_title);
            mImageViewBack.setOnClickListener(this);
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen size is not seven inch");
        }
        mTextViewLoudnessDescription =
                view.findViewById(R.id.text_loudness_description);

        mLayoutButtonLoudnessOn = view.findViewById(R.id.linear_layout_tv_loudness_on);
        mLayoutButtonLoudnessOff = view.findViewById(R.id.linear_layout_tv_loudness_off);
        mLoudnessOn = view.findViewById(R.id.tv_loudness_on);
        mLoudnessOff = view.findViewById(R.id.tv_loudness_off);

        mLayoutButtonLoudnessOn.setOnClickListener(this);
        mLayoutButtonLoudnessOff.setOnClickListener(this);

        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Parent is not ISettingsView");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW);
        }
        updateView();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mChosenAutoLoudnessId :" + view.getId());
        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_LOUDNESS_FRAGMENT_ID, view.getId());
        int viewId = view.getId();
        TraceLog.log(Log.INFO, TAG, "mChosenAutoLoudnessId :" + viewId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LOUDNESS_FRAGMENT_ID, viewId);
        if (mParentListener != null) {
            if (viewId == R.id.image_back_button) {
                mParentListener.onBackButtonSelected();
            } else if (viewId == R.id.linear_layout_tv_loudness_on) {
                mParentListener.setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_ON);
            } else if (viewId == R.id.linear_layout_tv_loudness_off) {
                mParentListener.setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
            } else {
                TraceLog.log(Log.ERROR, TAG, "click event not handled");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_LOUDNESS_FRAGMENT_EVENT_NOT_HANDLE);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "LoudnessFragment onClick mParentListener");
        }
        TraceLog.exitLog();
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
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mFragmentLog.logOnDetach();
        mParentListener = null;
    }

    /**
     * @brief method to update Loudness status message view.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (MediaUtils.isSeven(mContext)) {
                mTextViewLoudnessTitle.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.vf_text_loudness));
            }
            mTextViewLoudnessDescription.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.vf_text_loudness_text));
            mLoudnessOn.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.vf_text_on));
            mLoudnessOff.setText(MediaUtils.getStringResource(mContext, hmi.common.resources.R.string.vf_text_off));
            if (mParentListener != null) {
                int loudnessValue = mParentListener.getLoudnessSettings();
                TraceLog.log(Log.INFO, TAG, "loudnessValue : " + loudnessValue);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LOUDNESS_VALUE, loudnessValue);
                updateLoudnessSettings(loudnessValue);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "LoudnessFragment updateView mParentListener");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LOUDNESS_FRAGMENT_NOT_ADDED);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Updates the Loudness status corresponding to the Door settings.
     * @param settingStatus : Setting status.
     */
    public void updateLoudnessSettings(int settingStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "settingStatus : " + settingStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LOUDNESS_SETTING_STATUS, settingStatus);

        if (isAdded()) {
            switch (settingStatus) {
                case Constants.LoudnessStatus.LOUDNESS_SETTING_ON:
                    if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                            || MediaUtils.isTenPointOneP(mContext)) {
                        mLoudnessOn.setTextColor(MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
                        mLoudnessOff.setTextColor(MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                    }
                    mLayoutButtonLoudnessOn.setSelected(true);
                    mLayoutButtonLoudnessOff.setSelected(false);
                    break;
                case Constants.LoudnessStatus.LOUDNESS_SETTING_OFF:
                    if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                            || MediaUtils.isTenPointOneP(mContext)) {
                        mLoudnessOff.setTextColor(MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
                        mLoudnessOn.setTextColor(MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                    }
                    mLayoutButtonLoudnessOff.setSelected(true);
                    mLayoutButtonLoudnessOn.setSelected(false);
                    break;
                default:
                    TraceLog.log(Log.ERROR, TAG, "click event not handled");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LOUDNESS_EVENT_NOT_HANDLE);
                    break;
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LOUDNESS_FRAGMENT_NOT_ADDED);

        }
        TraceLog.exitLog();
    }
}
