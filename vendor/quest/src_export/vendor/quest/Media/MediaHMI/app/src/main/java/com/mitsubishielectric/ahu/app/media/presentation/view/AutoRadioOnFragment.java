/**
 * @file        AutoRadioOnFragment.java
 * @brief       This file contains the implementation of the auto radio On fragment.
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
 * @brief Implementation for AutoRadioOnFragment class.
 *        AutoRadioOnFragment class contains the implementations for switching media auto radio On
 *        source and it also extends Fragment class.
 */
public class AutoRadioOnFragment extends Fragment implements View.OnClickListener {

    /**
     * String to store the trace tag string.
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
     * TextView for auto radio on title.
     */
    private TextView mTextViewAutoRadioOnTitle;

    /**
     * Button view to store AutoRadio On.
     */
    private TextView mButtonAutoRadioOnOn;

    /**
     * Button view to store AutoRadio Off.
     */
    private TextView mButtonAutoRadioOnOff;

    /**
     * Button view to store AutoRadio Recall Back.
     */
    private TextView mButtonAutoRadioOnRecall;

    /**
     * LinearLayout view to store AutoRadio On.
     */
    private LinearLayout mLayoutButtonRadioOn;

    /**
     * Button view to store AutoRadio Off.
     */
    private LinearLayout mLayoutButtonRadioOff;

    /**
     * Button view to store AutoRadio Recall.
     */
    private LinearLayout mLayoutButtonRadioRecall;

    /**
     * Variable to store context of current state object.
     */
    private Context mContext;

    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;

    /**
     * @brief Constructor of AutoRadioOnFragment.
     */
    public AutoRadioOnFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                AutoRadioOnFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return view : view object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_radio_auto_on, container, false);
        mContext = mInflatedView.getContext();
        mButtonAutoRadioOnOn = mInflatedView.findViewById(R.id.button_auto_radio_on);
        mButtonAutoRadioOnOff = mInflatedView.findViewById(R.id.button_auto_radio_off);
        mButtonAutoRadioOnRecall = mInflatedView.findViewById(R.id.button_auto_radio_recall);
        mLayoutButtonRadioOn = mInflatedView.findViewById(R.id.layout_btn_auto_radio_on);
        mLayoutButtonRadioOff = mInflatedView.findViewById(R.id.layout_btn_auto_radio_off);
        mLayoutButtonRadioRecall = mInflatedView.findViewById(R.id.layout_btn_auto_radio_recall);

        mLayoutButtonRadioOn.setOnClickListener(this);
        mLayoutButtonRadioOff.setOnClickListener(this);
        mLayoutButtonRadioRecall.setOnClickListener(this);
        if (MediaUtils.isSeven(mContext)) {
            mTextViewAutoRadioOnTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
            RelativeLayout relativeLayoutBackButton = mInflatedView.findViewById(R.id.relative_layout_back_button);
            relativeLayoutBackButton.setOnClickListener(this);
        }

        TextView radioAutoTitle = mInflatedView.findViewById(R.id.text_auto_radio_description);
        radioAutoTitle.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_auto_radio_on_text));
        mButtonAutoRadioOnOn.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_on));
        mButtonAutoRadioOnOff.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_off));
        mButtonAutoRadioOnRecall.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_auto_radio_button_recall_text));

        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Parent is not ISettingsView");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUTO_ON_RAD_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW);
        }
        updateView();
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        TraceLog.log(Log.INFO, TAG, "mChosenAutoRadioId :" + viewId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUTO_ON_RAD_FRAG_ON_CLICK_VIEW_ID, viewId);
        if (mParentListener != null) {
            if (viewId == R.id.relative_layout_back_button) {
                mParentListener.onBackButtonSelected();
            } else if (viewId == R.id.layout_btn_auto_radio_on) {
                mParentListener.setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
            } else if (viewId == R.id.layout_btn_auto_radio_off) {
                mParentListener.setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
            } else if (viewId == R.id.layout_btn_auto_radio_recall) {
                mParentListener.setAutoRadioSettings(
                        Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
            } else {
                TraceLog.log(Log.WARN, TAG, "click event not handled");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUTO_ON_RAD_FRAG_ON_CLICK_NOT_HANDLED);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AutoRadioOnFragment onClick mParentListener");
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
     * @brief method to update status message view.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (MediaUtils.isSeven(mContext)) {
                mTextViewAutoRadioOnTitle.setText(MediaUtils.getStringResource(
                        mInflatedView.getContext(), hmi.common.resources.R.string.vf_text_auto_on_radio));
            }
            if (mParentListener != null) {
                int autoRadioOnValue = mParentListener.getAutoRadioSettings();
                TraceLog.log(Log.INFO, TAG, "autoRadioOnValue : " + autoRadioOnValue);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUTO_ON_RAD_FRAG_UPDATE_VIEW_AUTO_ON_RAD_VALUE,
                        autoRadioOnValue);
                updateAutoRadioSettings(autoRadioOnValue);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "AutoRadioOnFragment updateView mParentListener");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUTO_ON_RAD_FRAG_NOT_ADDED_UPDATE_SETTINGS);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Setting to update current radio status message.
     * @param settingsStatus : radio status.
     */
    public void updateAutoRadioSettings(int settingsStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "settingsStatus : " + settingsStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUTO_ON_RAD_FRAG_UPDATE_SETTINGS_STATUS, settingsStatus);
        if (isAdded()) {
            switch (settingsStatus) {
                case Constants.AutoRadioStatus.AUTO_RADIO_ON:
                    if ((MediaUtils.isTenPointTwoFive(mContext))
                            || (MediaUtils.isSeven(mContext))
                            || (MediaUtils.isTenPointOneP(mContext))) {
                        mButtonAutoRadioOnOn.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
                        mButtonAutoRadioOnOff.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                        mButtonAutoRadioOnRecall.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                    }
                    mButtonAutoRadioOnOff
                            .setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                                    hmi.common.resources.R.string.vf_text_off));
                    mButtonAutoRadioOnRecall
                            .setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                                    hmi.common.resources.R.string.vf_text_auto_radio_button_recall_text));
                    mLayoutButtonRadioOn.setSelected(true);
                    mLayoutButtonRadioRecall.setSelected(false);
                    mLayoutButtonRadioOff.setSelected(false);
                    break;
                case Constants.AutoRadioStatus.AUTO_RADIO_OFF:
                    if ((MediaUtils.isTenPointTwoFive(mContext))
                            || (MediaUtils.isSeven(mContext))
                            || (MediaUtils.isTenPointOneP(mContext))) {
                        mButtonAutoRadioOnOff.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
                        mButtonAutoRadioOnOn.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                        mButtonAutoRadioOnRecall.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                    }
                    mButtonAutoRadioOnOn.setText(MediaUtils.getStringResource(
                            mInflatedView.getContext(),
                            hmi.common.resources.R.string.vf_text_on));
                    mButtonAutoRadioOnRecall
                            .setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                                    hmi.common.resources.R.string.vf_text_auto_radio_button_recall_text));
                    mLayoutButtonRadioOff.setSelected(true);
                    mLayoutButtonRadioRecall.setSelected(false);
                    mLayoutButtonRadioOn.setSelected(false);
                    break;
                case Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST:
                    if ((MediaUtils.isTenPointTwoFive(mContext))
                            || (MediaUtils.isSeven(mContext))
                            || (MediaUtils.isTenPointOneP(mContext))) {
                        mButtonAutoRadioOnRecall.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
                        mButtonAutoRadioOnOff.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                        mButtonAutoRadioOnOn.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                    }
                    mButtonAutoRadioOnOn.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                            hmi.common.resources.R.string.vf_text_on));
                    mButtonAutoRadioOnOff.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                            hmi.common.resources.R.string.vf_text_off));
                    mLayoutButtonRadioRecall.setSelected(true);
                    mLayoutButtonRadioOn.setSelected(false);
                    mLayoutButtonRadioOff.setSelected(false);
                    break;
                default:
                    TraceLog.log(Log.ERROR, TAG, "click event not handled");
                    mLogUtility.warn(MediaHmiLogIds
                            .MEDIA_HMI_AUTO_ON_RAD_FRAG_UPDATE_SETTINGS_DEFAULT_ACTN_NOT_HANDLED);
                    break;
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUTO_ON_RAD_FRAG_NOT_ADDED_UPDATE_SETTINGS);

        }
        TraceLog.exitLog();
    }
}
