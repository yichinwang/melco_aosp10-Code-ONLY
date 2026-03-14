/**
 * @file        RadioOffWithDoorFragment.java
 * @brief       This file contains the implementation of the radio Off with door fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Prasant
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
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
 * @brief   Implementation for RadioOffWithDoorFragment class.
 *          RadioOffWithDoorFragment class contains the implementations for showing radio off with
 *          door open and close information and also extends Fragment class.
 */
public class RadioOffWithDoorFragment extends Fragment implements View.OnClickListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance.
     */
    private FragmentLog mFragmentLog;

    /**
     * TextView for radio off with door title.
     */
    private TextView mTextViewRadioOffWithDoorTitle;

    /**
     * Parent listener object of type ISettingsView.
     */
    @Nullable
    private ISettingsView mParentListener;

    /**
     * LinearLayout view to store RadioOffWithDoor On for 8.4/10.1.
     */
    private LinearLayout mButtonRadioOffWithDoorOnLayout;

    /**
     * LinearLayout view to store RadioOffWithDoor Off for 8.4/10.1.
     */
    private LinearLayout mButtonRadioOffWithDoorOffLayout;

    /**
     * Button view to store RadioOffWithDoor On.
     */
    private TextView mButtonRadioOffWithDoorOn;

    /**
     * Button view to store RadioOffWithDoor Off.
     */
    private TextView mButtonRadioOffWithDoorOff;

    /**
     * TextView for radio off with door description.
     */
    private TextView mTextViewRadioOffWithDoorDescription;

    /**
     * @brief RadioOffWithDoorFragment Constructor.
     */
    public RadioOffWithDoorFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioOffWithDoorFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater :           object of LayoutInflater.
     * @param container :          object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return view : view object
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_radio_off_with_door, container, false);
        mContext = view.getContext();
        mTextViewRadioOffWithDoorDescription = view.findViewById(R.id.text_radio_off_with_door_description);
        mButtonRadioOffWithDoorOnLayout = view.findViewById(R.id.layout_btn_radio_off_with_door_on);
        mButtonRadioOffWithDoorOffLayout = view.findViewById(R.id.layout_btn_radio_off_with_door_off);
        mButtonRadioOffWithDoorOn = view.findViewById(R.id.btn_radio_off_with_door_on);
        mButtonRadioOffWithDoorOff = view.findViewById(R.id.btn_radio_off_with_door_off);

        mButtonRadioOffWithDoorOnLayout.setOnClickListener(this);
        mButtonRadioOffWithDoorOffLayout.setOnClickListener(this);
        if (MediaUtils.isSeven(mContext)) {
            mTextViewRadioOffWithDoorTitle = view.findViewById(R.id.text_settings_item_title);
            RelativeLayout relativeLayoutBackButton = view.findViewById(R.id.relative_layout_back_button);
            relativeLayoutBackButton.setOnClickListener(this);
        }
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW);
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
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        TraceLog.log(Log.INFO, TAG, "mChosenAutoRadioOffWithDoorId :" + viewId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_ON_CLICK_VIEW_ID, viewId);
        if (mParentListener != null) {
            if (viewId == R.id.relative_layout_back_button) {
                mParentListener.onBackButtonSelected();
            } else if (viewId == R.id.layout_btn_radio_off_with_door_on) {
                mParentListener.setRadioOffWithDoorSettings(
                        Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
            } else if (viewId == R.id.layout_btn_radio_off_with_door_off) {
                mParentListener.setRadioOffWithDoorSettings(
                        Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_ON_CLICK_EVENT_NOT_HANDLED);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioOffWithDoorFragment onClick mParentListener");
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
     * @brief method to update radio off with door status message view.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (MediaUtils.isSeven(mContext)) {
                mTextViewRadioOffWithDoorTitle.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.vf_text_radio_off_with_door));
            }
            mTextViewRadioOffWithDoorDescription.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.vf_text_radio_off_with_door_text));
            mButtonRadioOffWithDoorOn.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.vf_text_on));
            mButtonRadioOffWithDoorOff.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.vf_text_off));
            if (mParentListener != null) {
                int radioOffWithDoorValue = mParentListener.getRadioOffWithDoorSettings();
                TraceLog.log(Log.INFO, TAG, "radioOffWithDoorValue : " + radioOffWithDoorValue);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_UPDATE_VIEW_VALUE,
                        radioOffWithDoorValue);
                updateRadioOffWithDoorSettings(radioOffWithDoorValue);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "RadioOffWithDoorFragment updateView mParentListener");
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_NOT_ADDED_UPDATE_SETTINGS);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Updates the Radio status corresponding to the Door settings.
     * @param settingStatus : Setting status.
     */
    public void updateRadioOffWithDoorSettings(int settingStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "settingStatus : " + settingStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_UPDATE_SETTINGS, settingStatus);
        if (isAdded()) {
            switch (settingStatus) {
                case Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON:
                    if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                            || MediaUtils.isTenPointOneP(mContext)) {
                        mButtonRadioOffWithDoorOff.setText(getResourceString(hmi.common.resources.R.string
                                .vf_text_off));
                        mButtonRadioOffWithDoorOn.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
                        mButtonRadioOffWithDoorOff.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                    }
                    mButtonRadioOffWithDoorOnLayout.setSelected(true);
                    mButtonRadioOffWithDoorOffLayout.setSelected(false);
                    break;
                case Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF:
                    if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                            || MediaUtils.isTenPointOneP(mContext)) {
                        mButtonRadioOffWithDoorOn.setText(getResourceString(hmi.common.resources.R.string
                                .vf_text_on));
                        mButtonRadioOffWithDoorOff.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
                        mButtonRadioOffWithDoorOn.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                    }
                    mButtonRadioOffWithDoorOffLayout.setSelected(true);
                    mButtonRadioOffWithDoorOnLayout.setSelected(false);
                    break;
                default:
                    mLogUtility.info(MediaHmiLogIds
                            .MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_UPDATE_SETTINGS_CLICK_NOT_HANDLED);
                    break;
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_RAD_OFF_WITH_DOOR_FRAG_NOT_ADDED_UPDATE_SETTINGS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the string Id.
     * @param  stringId : string id.
     * @return String : resource name.
     */
    @NonNull
    private String getResourceString(int stringId) {
        TraceLog.entryLog();
        String text = "";
        try {
            text = MediaUtils.getStringResource(mContext, stringId);
        } catch (NoSuchFieldError nameException) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, nameException);
        }
        TraceLog.exitLog();
        return text;
    }
}
