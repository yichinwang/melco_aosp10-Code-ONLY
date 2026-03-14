/**
 * @file        AutoPlayFragment.java
 * @brief       This file contains the implementation of the auto play fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Prasant
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils.getImageResource;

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
 * @brief   Implementation for AutoPlayFragment class.
 *          AutoPlayFragment class contains the implementations for showing auto play information
 *          and also extends Fragment class.
 */
public class AutoPlayFragment extends Fragment implements View.OnClickListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;
    /**
     * FragmentLog Instance.
     */
    private FragmentLog mFragmentLog;

    /**
     * Parent listener object of type ISettingsView.
     */
    @Nullable
    private ISettingsView mParentListener;

    /**
     * TextView for auto play title.
     */
    private TextView mTextViewAutoPlayTitle;

    /**
     * TextView view to store AutoPlay On.
     */
    private TextView mAutoPlayOn;

    /**
     * TextView view to store AutoPlay Off.
     */
    private TextView mAutoPlayOff;

    /**
     * LinearLayout view to store AutoPlay On.
     */
    private LinearLayout mLayoutButtonAutoPlayOn;

    /**
     * Button view to store AutoPlay Off.
     */
    private LinearLayout mLayoutButtonAutoPlayOff;

    /**
     * TextView for auto play image.
     */
    private ImageView mImageViewAutoPlay;

    /**
     * View for context.
     */
    private Context mContext;

    /**
     * View for drawable image.
     */
    private Drawable mSourceImage = null;

    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;

    /**
     * @brief Constructor of AutoPlayFragment.
     */
    public AutoPlayFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                AutoPlayFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : view object.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_auto_play, container, false);
        mContext = mInflatedView.getContext();
        if (MediaUtils.isSeven(mContext)) {
            RelativeLayout relativeLayoutBackButton = mInflatedView.findViewById(R.id.relative_layout_back_button);
            mTextViewAutoPlayTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
            relativeLayoutBackButton.setOnClickListener(this);
        }
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            mImageViewAutoPlay = mInflatedView.findViewById(R.id.auto_image);
        }

        mAutoPlayOn = mInflatedView.findViewById(R.id.tv_auto_play_on);
        mAutoPlayOff = mInflatedView.findViewById(R.id.tv_auto_play_off);
        mLayoutButtonAutoPlayOn = mInflatedView.findViewById(R.id.layout_tv_auto_play_on);
        mLayoutButtonAutoPlayOff = mInflatedView.findViewById(R.id.layout_tv_auto_play_off);
        mLayoutButtonAutoPlayOn.setOnClickListener(this);
        mLayoutButtonAutoPlayOff.setOnClickListener(this);

        TextView textViewAutoPlayDesc = mInflatedView.findViewById(R.id.text_auto_play_description);
        textViewAutoPlayDesc.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_autoplay_text));
        mAutoPlayOn.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_on));
        mAutoPlayOff.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_off));

        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Parent is not ISettingsView");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW);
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
        TraceLog.log(Log.INFO, TAG, "mChosenAutoPlayId :" + view.getId());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_ON_CLICK_CHOSEN_AUTO_PLAY_ID, view.getId());
        int viewId = view.getId();
        TraceLog.log(Log.INFO, TAG, "mChosenAutoPlayId :" + viewId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_ON_CLICK_CHOSEN_AUTO_PLAY_ID, viewId);
        if (mParentListener != null) {
            if (viewId == R.id.relative_layout_back_button) {
                mParentListener.onBackButtonSelected();
            } else if (viewId == R.id.layout_tv_auto_play_on) {

                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    mSourceImage = getImageResource(mContext, hmi.common.resources.R.drawable.graphics_autoplay_on);
                    mImageViewAutoPlay.setImageDrawable(mSourceImage);
                }
                mParentListener.setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_ON);
            } else if (viewId == R.id.layout_tv_auto_play_off) {
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    mSourceImage = getImageResource(mContext, hmi.common.resources.R.drawable.graphics_autoplay_off);
                    mImageViewAutoPlay.setImageDrawable(mSourceImage);
                }
                mParentListener.setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
            } else {
                TraceLog.log(Log.WARN, TAG, "click event not handled");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_ON_CLICK_NOT_HANDLED, viewId);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AutoPlayFragment onClick mParentListener");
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
    public void  updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (MediaUtils.isSeven(mContext)) {
                mTextViewAutoPlayTitle.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                        hmi.common.resources.R.string.vf_text_auto_play));
            }
            if (mParentListener != null) {
                int autoPlaySettingStatus = mParentListener.getAutoPlaySettings();
                TraceLog.log(Log.INFO, TAG, "autoPlaySettingStatus : " + autoPlaySettingStatus);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_UPDATE_VIEW_AUTO_PLAY_SETTING_STATUS,
                        autoPlaySettingStatus);
                updateAutoPlaySettings(autoPlaySettingStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "AutoPlayFragment updateView mParentListener");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "updateView Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_NOT_ADDED_UPDATE_AUTO_PLAY_SETTING);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Setting the current auto play status message.
     * @param autoPlayStatus : auto play status.
     */
    public void updateAutoPlaySettings(int autoPlayStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "autoPlayStatus : " + autoPlayStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_UPDATE_AUTO_PLAY_SETTING_STATUS, autoPlayStatus);
        if (isAdded()) {
            switch (autoPlayStatus) {
                case Constants.AutoPlayStatus.AUTO_PLAY_ON:
                    if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                            || MediaUtils.isTenPointOneP(mContext)) {
                        mAutoPlayOn.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
                        mAutoPlayOff.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                    } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                        mSourceImage = getImageResource(mContext, hmi.common.resources.R.drawable.graphics_autoplay_on);
                        mImageViewAutoPlay.setImageDrawable(mSourceImage);
                    } else {
                        TraceLog.log(Log.ERROR, TAG, "AUTO_PLAY_ON Fragment is not added to activity");
                    }
                    mLayoutButtonAutoPlayOn.setSelected(true);
                    mLayoutButtonAutoPlayOff.setSelected(false);
                    break;
                case Constants.AutoPlayStatus.AUTO_PLAY_OFF:
                    if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                            || MediaUtils.isTenPointOneP(mContext)) {
                        mAutoPlayOff.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
                        mAutoPlayOn.setTextColor(MediaUtils.getColorResource(getActivity(),
                                hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
                    } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                        mSourceImage = getImageResource(mContext, hmi.common.resources
                                .R.drawable.graphics_autoplay_off);
                        mImageViewAutoPlay.setImageDrawable(mSourceImage);

                    } else {

                        TraceLog.log(Log.ERROR, TAG, "AUTO_PLAY_OFF Fragment is not added to activity");
                    }
                    mLayoutButtonAutoPlayOff.setSelected(true);
                    mLayoutButtonAutoPlayOn.setSelected(false);
                    break;
                default:
                    TraceLog.log(Log.ERROR, TAG, "click event not handled");
                    mLogUtility.info(MediaHmiLogIds
                            .MEDIA_HMI_AUTO_PL_FRAG_UPDATE_AUTO_PLAY_SETTING_DEFAULT_NOT_HANDLED);
                    break;
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "updateAutoPlaySettings Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_NOT_ADDED_UPDATE_AUTO_PLAY_SETTING);
        }
        TraceLog.exitLog();
    }
}
