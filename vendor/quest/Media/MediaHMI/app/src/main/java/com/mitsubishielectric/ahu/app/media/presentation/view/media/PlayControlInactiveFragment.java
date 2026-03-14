/**
 * @file        PlayControlInactiveFragment.java
 * @brief       This file contains the implementation of PlayControlInactiveFragment class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.content.Context;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.PlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief PlayControlInactiveFragment class contain the implementation to keep and display media
 *        play back controls when AUX playback is on-going.
 */

public class PlayControlInactiveFragment extends MediaBaseFragment implements IPlaybackControlView,
        View.OnClickListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Interface of PlaybackControlPresenter.
     */
    private IPlaybackControlPresenter mPlaybackControlPresenter;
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
     * Image view to store Play/Pause button.
     */
    private ImageView mPlayPauseButton;
    /**
     * Image view to store Next button.
     */
    private ImageView mNextButton;
    /**
     * Image view to store Previous button.
     */
    private ImageView mPrevButton;
    /**
     * Image view for repeat button.
     */
    private ImageView mRepeatButton;
    /**
     * Image view for shuffle button.
     */
    private ImageView mShuffleButton;

    /**
     * LinearLayout viewGroup for shuffle button.
     */
    private LinearLayout mShuffleLayout;

    /**
     * LinearLayout viewGroup for previous button.
     */
    private LinearLayout mPreviousLayout;

    /**
     * LinearLayout viewGroup for play button.
     */
    private LinearLayout mPlayPauseLayout;

    /**
     * LinearLayout viewGroup for next button.
     */
    private LinearLayout mNextLayout;

    /**
     * LinearLayout viewGroup for repeat button.
     */
    private LinearLayout mRepeatLayout;

    /**
     * @brief Playback Control fragment Constructor.
     */
    public PlayControlInactiveFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlayControlInactiveFragment.class.getSimpleName());
        mPlaybackControlPresenter = new PlaybackControlPresenterImpl(this);
        initBaseFragment(mPlaybackControlPresenter);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return view  : view object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_media_playback_control_inactive, container,
                false);
        mContext = view.getContext();
        mPlayPauseButton = view.findViewById(R.id.iv_play_icon);
        mNextButton = view.findViewById(R.id.iv_next_icon);
        mPrevButton = view.findViewById(R.id.iv_previous_icon);
        mRepeatButton = view.findViewById(R.id.iv_repeat_icon);
        mShuffleButton = view.findViewById(R.id.iv_shuffle_button);
        mShuffleLayout = view.findViewById(R.id.linear_layout_shuffle);
        mPreviousLayout = view.findViewById(R.id.linear_layout_previous);
        mPlayPauseLayout = view.findViewById(R.id.linear_layout_play);
        mNextLayout = view.findViewById(R.id.linear_layout_next);
        mRepeatLayout = view.findViewById(R.id.linear_layout_repeat);

        mPlayPauseLayout.setOnClickListener(this);
        mNextLayout.setOnClickListener(this);
        mPreviousLayout.setOnClickListener(this);
        mRepeatLayout.setOnClickListener(this);
        mShuffleLayout.setOnClickListener(this);

        mPlayPauseLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
        mNextLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
        mPreviousLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
        mRepeatLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
        mShuffleLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);

        updateView();
        TraceLog.exitLog();
        return view;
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
     * @brief Setting click listeners of the class.
     * @param view : object of View..
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_play
                || viewId == R.id.linear_layout_shuffle
                || viewId == R.id.linear_layout_repeat
                || viewId == R.id.linear_layout_previous
                || viewId == R.id.linear_layout_next) {
            // Click event is to be handled but no action since grayed out
            TraceLog.log(Log.INFO, TAG, "Click event handled. No action to be done");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_INACTIVE_FRAG_ON_CLICK_EVNT_HANDLED_NO_ACTN_DONE);
            //If play control is inactive, then confirmation tone 2 is played
            mPlaybackControlPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                    .CONFIRMATION_TONE_2);

        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_INACTIVE_FRAG_ON_CLICK_EVNT_NOT_HANDLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update playback control view.
     */
    public void updateView() {
        TraceLog.entryLog();
        disablePlaybackControlIcons();
        TraceLog.exitLog();
    }

    /**
     * @brief method to update grayed out playback control buttons in the view.
     */
    private void disablePlaybackControlIcons() {
        TraceLog.entryLog();
        Drawable drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_play_disabled_80);
        if (drawable != null) {
            mPlayPauseButton.setImageDrawable(drawable);
        }
        // Display next button image from external apk
        drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_forward_disabled_80);
        if (drawable != null) {
            mNextButton.setImageDrawable(drawable);
        }
        // Display previous button image from external apk
        drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_previous_disabled_80);
        if (drawable != null) {
            mPrevButton.setImageDrawable(drawable);
        }
        // Display repeat button image from external apk
        drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_repeat_disabled_80);
        if (drawable != null) {
            mRepeatButton.setImageDrawable(drawable);
        }
        // Display shuffle button image from external apk
        drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_shuffle_disabled_80);
        if (drawable != null) {
            mShuffleButton.setImageDrawable(drawable);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the image value.
     * @param  imageId : image Id.
     * @return Drawable : resource image.
     */
    @Nullable
    private Drawable getImageResource(int imageId) {
        TraceLog.entryLog();
        Drawable drawable;
        try {
            drawable = MediaUtils.getImageResource(mContext,
                    imageId);
        } catch (NoSuchFieldError nameException) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, nameException);
            drawable = null;
        }
        TraceLog.exitLog();
        return drawable;
    }
}
