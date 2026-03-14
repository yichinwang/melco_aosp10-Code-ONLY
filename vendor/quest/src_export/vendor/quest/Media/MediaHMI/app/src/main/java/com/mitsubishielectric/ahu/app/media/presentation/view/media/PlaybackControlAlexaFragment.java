/**
 * @file        PlaybackControlAlexaFragment.java
 * @brief       This file contains the implementation of alexa playback controls fragment
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aravind CV
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.PlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * @brief   Implementation for PlayControlAlexaFragment class.
 *          PlayControlAlexaFragment contains the implementations for Playback controls for Alexa source like
 *          Pay/Pause, Next, Previous and also extends MediaBaseFragment class.
 */
public class PlaybackControlAlexaFragment extends MediaBaseFragment implements IPlaybackControlView,
        View.OnClickListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Variable to hold timeFormat_nonzero value
     */
    private static String sTimeFormatNonZero = "%02d:%02d:%02d";

    /**
     * Constant for repeat status delay
     */
    private static final int REPEAT_SHUFFLE_STATUS_DELAY = 2000;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Image view to store Play/Pause button.
     */
    private ImageView mPlayPauseButton;

    /**
     * Linear layout for Play/Pause button.
     */
    private LinearLayout mPlayPauseLinearLayout;

    /**
     * Linear layout for Play/Pause button view.
     */
    private LinearLayout mPlayPauseLinearLayoutView;

    /**
     * Linear layout for shuffle button.
     */
    private LinearLayout mShuffleLinearLayout;

    /**
     * Linear layout for shuffle button view.
     */
    private LinearLayout mShuffleLinearLayoutView;

    /**
     * Linear layout for previous button.
     */
    private LinearLayout mPreviousLinearLayout;

    /**
     * Linear layout for previous button view.
     */
    private LinearLayout mPreviousLinearLayoutView;

    /**
     * Linear layout for shuffle button.
     */
    private LinearLayout mNextLinearLayout;

    /**
     * Linear layout for next button view.
     */
    private LinearLayout mNextLinearLayoutView;

    /**
     * Linear layout for repeat button.
     */
    private LinearLayout mRepeatLinearLayout;

    /**
     * Linear layout for repeat button view.
     */
    private LinearLayout mRepeatLinearLayoutView;

    /**
     * Linear layout for thumb up button.
     */
    private LinearLayout mThumbUpLinearLayout;

    /**
     * Linear layout for thumb up button view.
     */
    private LinearLayout mThumbUpLinearLayoutView;

    /**
     * Linear layout for thumb down button.
     */
    private LinearLayout mThumbDownLinearLayout;

    /**
     * Linear layout for thumb down button view.
     */
    private LinearLayout mThumbDownLinearLayoutView;

    /**
     * Linear layout for alexa button.
     */
    private LinearLayout mAlexaLinearLayout;

    /**
     * Linear layout for alexa button view.
     */
    private LinearLayout mAlexaLinearLayoutView;

    /**
     * Image view to store shuffle button.
     */
    private ImageView mShuffleButton;

    /**
     * Image view to store Repeat button.
     */
    private ImageView mRepeatButton;

    /**
     * Image view to store thumb up button.
     */
    private ImageView mThumbUpButton;

    /**
     * Image view to store thumb down button.
     */
    private ImageView mThumbDownButton;

    /**
     * Image view to store previous button.
     */
    private ImageView mPreviousButton;

    /**
     * Image view to store next button.
     */
    private ImageView mNextButton;

    /**
     * Interface of PlaybackControlPresenter.
     */
    private IPlaybackControlPresenter mPlaybackControlPresenter;

    /**
     * Seek bar object.
     */
    private SeekBar mSeekBar;

    /**
     * Text view for elapsed time.
     */
    private TextView mElapsedTimeText;

    /**
     * Text view for total time.
     */
    private TextView mTotalTimeText;

    /**
     * Variable to hold inflated view instance.
     */
    private View mInflatedView;

    /**
     * Variable to store context of current state object.
     */
    private Context mContext;

    /**
     * Member variable to keep the repeat requested status.
     */
    private boolean mIsRepeatStatusRequested;

    /**
     * Member variable to keep the shuffle requested status.
     */
    private boolean mIsShuffleStatusRequested;

    /**
     * Member variable to keep the thumb up requested state.
     */
    private boolean mIsThumbUpStateRequested;

    /**
     * Member variable to keep the thumb down requested state.
     */
    private boolean mIsThumbDownStateRequested;

    /**
     * Runnable to define the Repeat status delay
     */
    private Handler mRepeatDelayHandler = new Handler();

    /**
     * Runnable to define the Shuffle status delay
     */
    private Handler mShuffleDelayHandler = new Handler();

    /**
     * Runnable to define the Thumb up state delay
     */
    private Handler mThumbUpDelayHandler = new Handler();

    /**
     * Runnable to define the Thumb down state delay
     */
    private Handler mThumbDownDelayHandler = new Handler();

    /**
     * Variable to store play status when get touch action down.
     */
    private int mKeySenseMuteStatus = Constants.MuteState.OFF;

    /**
     * Variable to store play pause button availability.
     */
    private boolean mPlayPauseAvailable = false;

    /**
     * Variable to store play pause button enabled state
     */
    private boolean mPlayPauseEnabled = false;

    /**
     * Variable to store Next button enabled state
     */
    private boolean mNextEnabled = false;

    /**
     * Variable to store Previous button enabled state
     */
    private boolean mPreviousEnabled = false;

    /**
     * Variable to store Shuffle button enabled state
     */
    private boolean mShuffleEnabled = false;

    /**
     * Variable to store Repeat button enabled state
     */
    private boolean mRepeatEnabled = false;

    /**
     * Variable to store ThumbUp button enabled state
     */
    private boolean mThumbUpEnabled = false;

    /**
     * Variable to store ThumbDown button enabled state
     */
    private boolean mThumbDownEnabled = false;

    /**
     * Variable to store next button availability.
     */
    private boolean mNextAvailable = false;

    /**
     * Variable to store previous button availability.
     */
    private boolean mPreviousAvailable = false;

    /**
     * Variable to store shuffle button availability.
     */
    private boolean mShuffleAvailable = false;

    /**
     * Variable to store repeat button availability.
     */
    private boolean mRepeatAvailable = false;

    /**
     * Variable to store thumb down button availability.
     */
    private boolean mThumbDownAvailable = false;

    /**
     * Variable to store thumb up button availability.
     */
    private boolean mThumbUpAvailable = false;

    /**
     * Variable to store progressbar button availability.
     */
    private boolean mProgressBarAvailable = false;

    /**
     * Variable to define repeat status wait
     */
    private Runnable mRepeatStatusWait = new Runnable() {
        @Override
        public void run() {
            TraceLog.log(Log.INFO, TAG, "Repeat status wait");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_REPEAT_STATUS_HANDLER);
            mIsRepeatStatusRequested = false;
        }
    };

    /**
     * Variable to define shuffle status wait
     */
    private Runnable mShuffleStatusWait = new Runnable() {
        @Override
        public void run() {
            TraceLog.log(Log.INFO, TAG, "Shuffle status wait");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHUFFLE_STATUS_HANDLER);
            mIsShuffleStatusRequested = false;
        }
    };

    /**
     * Variable to define thumb up state wait
     */
    private Runnable mThumbUpStateWait = new Runnable() {
        @Override
        public void run() {
            TraceLog.log(Log.INFO, TAG, "ThumbUp status wait");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_THUMB_UP_STATUS_HANDLER);
            mIsThumbUpStateRequested = false;
        }
    };

    /**
     * Variable to define thumb down state wait
     */
    private Runnable mThumbDownStateWait = new Runnable() {
        @Override
        public void run() {
            TraceLog.log(Log.INFO, TAG, "ThumbDown status wait");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_THUMB_DOWN_STATUS_HANDLER);
            mIsThumbDownStateRequested = false;
        }
    };

    /**
     * @brief Playback Control fragment Constructor.
     */
    public PlaybackControlAlexaFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlaybackControlAlexaFragment.class.getSimpleName());
        mPlaybackControlPresenter = new PlaybackControlPresenterImpl(this);
        initBaseFragment(mPlaybackControlPresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return mInflatedView : inflated view object.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_playback_control_alexa,
                container, false);
        mContext = mInflatedView.getContext();

        mPlayPauseLinearLayoutView = mInflatedView.findViewById(R.id.linear_layout_playpause_button_view);
        mPlayPauseLinearLayout = mInflatedView.findViewById(R.id.linear_layout_playpause_button);
        mPlayPauseButton = mInflatedView.findViewById(R.id.iv_play_icon);
        mPlayPauseLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mPlayPauseLinearLayout.setOnClickListener(this);

        mNextLinearLayoutView = mInflatedView.findViewById(R.id.linear_layout_next_button_view);
        mNextLinearLayout = mInflatedView.findViewById(R.id.linear_layout_next_button);
        mNextButton = mInflatedView.findViewById(R.id.iv_next_icon);
        mNextLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mNextLinearLayout.setOnClickListener(this);

        mPreviousLinearLayoutView = mInflatedView.findViewById(R.id.linear_layout_prev_button_view);
        mPreviousLinearLayout = mInflatedView.findViewById(R.id.linear_layout_prev_button);
        mPreviousButton = mInflatedView.findViewById(R.id.iv_previous_icon);
        mPreviousLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mPreviousLinearLayout.setOnClickListener(this);

        mShuffleLinearLayoutView = mInflatedView.findViewById(R.id.linear_layout_shuffle_button_view);
        mShuffleLinearLayout = mInflatedView.findViewById(R.id.linear_layout_shuffle_button);
        mShuffleButton = mInflatedView.findViewById(R.id.iv_shuffle_button);
        mShuffleLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mShuffleLinearLayout.setOnClickListener(this);

        mRepeatLinearLayoutView = mInflatedView.findViewById(R.id.linear_layout_repeat_button_view);
        mRepeatLinearLayout = mInflatedView.findViewById(R.id.linear_layout_repeat_button);
        mRepeatButton = mInflatedView.findViewById(R.id.iv_repeat_icon);
        mRepeatLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mRepeatLinearLayout.setOnClickListener(this);

        mThumbUpLinearLayoutView = mInflatedView.findViewById(R.id.linear_layout_thumbsUp_button_view);
        mThumbUpLinearLayout = mInflatedView.findViewById(R.id.linear_layout_thumbsUp_button);
        mThumbUpButton = mInflatedView.findViewById(R.id.iv_thumbsUp);
        mThumbUpLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mThumbUpLinearLayout.setOnClickListener(this);

        mThumbDownLinearLayoutView = mInflatedView.findViewById(R.id.linear_layout_thumbsDown_button_view);
        mThumbDownLinearLayout = mInflatedView.findViewById(R.id.linear_layout_thumbsDown_button);
        mThumbDownButton = mInflatedView.findViewById(R.id.iv_thumbsDown);
        mThumbDownLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mThumbDownLinearLayout.setOnClickListener(this);

        mAlexaLinearLayoutView = mInflatedView.findViewById(R.id.linear_layout_alexa_button_view);
        mAlexaLinearLayout = mInflatedView.findViewById(R.id.linear_layout_alexa_button);
        mAlexaLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mAlexaLinearLayout.setOnClickListener(this);

        mElapsedTimeText = mInflatedView.findViewById(R.id.tv_elapsed_time);
        mTotalTimeText = mInflatedView.findViewById(R.id.tv_total_seek_time);
        mSeekBar = mInflatedView.findViewById(R.id.sb_song);
        mSeekBar.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return true;
            }
        });

        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            mSeekBar.setPaddingRelative(0, 0, 0, 0);
        } else {
            TraceLog.log(Log.INFO, TAG, "onCreateView screenSize is not eight point four");
        }

        int colorSelected = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_transparent);
        mSeekBar.setThumbTintList(ColorStateList.valueOf(colorSelected));
        ColorDrawable seekBarThumb = new ColorDrawable(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_transparent));
        mSeekBar.setThumb(seekBarThumb);

        mElapsedTimeText.setText(getTimeFormat(MediaConstants.CONST_ZERO));
        mTotalTimeText.setText(getTimeFormat(MediaConstants.CONST_ZERO));

        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_CREATE);
        updateView();
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.log(Log.INFO, TAG, "View Id : " + view.getId());
    }

    /**
     * @brief Method to destroy the view.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
    }

    /**
     * @brief Method to get the current judgement state.
     * @param judgementType : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     */
    @Override
    public void onNotifyDdStateChanged(int judgementType, int restrictionState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyDdStateChanged received");
        TraceLog.exitLog();
    }

    /**
     * @brief method is used to notify play status information.
     * @param playStatus : play status information.
     */
    @Override
    public void onNotifyPlayStatus(int playStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_PLAY_STATUS, playStatus);
        if (isAdded() && mPlayPauseAvailable && mPlayPauseEnabled) {
            updatePlayStatus(playStatus);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_IS_ADDED_FAILED_ON_NOTIFY_PLAY_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method is used to notify alexa authentication state change.
     * @param authState : authentication state.
     */
    @Override
    public void onNotifyAuthStateChange(boolean authState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_ALEXA_PLAY_BACK_CONTROL_AUTH_STATE_CHANGE,
                authState);
        if (isAdded()) {
            updateAlexaButton(authState);
        } else {
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_ALEX_PL_CNTRL_FRAG_IS_ADDED_FAILED_ON_NOTIFY_AUTH_STATE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method is used to notify controller list information.
     * @param controllerList : controller list information.
     */
    @Override
    public void onNotifyControllerChanged(ControllerList controllerList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyControllerChanged controllerList : " + controllerList);
        boolean isAlexaLinked = mPlaybackControlPresenter.isAlexaLinked();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_ALEXA_PLAY_CONTROL_NOTIFY_ON_CONTROLLER_CHANGE);
        if (isAdded() && isAlexaLinked) {
            updatePlayControls(controllerList);
        } else {
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_SRC_ALEXA_PLAY_CONTROL_FAILED_TO_NOTIFY_ON_CONTROLLER_CHANGE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method is used to notify thumbUpChange information.
     * @param thumbUpState : thumbUpState information.
     */
    @Override
    public void onNotifyThumbUpChanged(boolean thumbUpState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyThumbUpChanged thumbUpState : " + thumbUpState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_ALEXA_PL_CNTRL_FRAG_ON_NOTIFY_THUMB_UP_STATUS,
                thumbUpState);
        if (isAdded()) {
            updateThumbUpState(MediaConstants.CONST_TRUE, MediaConstants.CONST_TRUE, thumbUpState);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_THUMB_UP_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method is used to notify thumbDownChange information.
     * @param thumbDownState : thumbDownState information.
     */
    @Override
    public void onNotifyThumbDownChanged(boolean thumbDownState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyThumbDownChanged thumbDownState : " + thumbDownState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_ALEXA_PL_CNTRL_FRAG_ON_NOTIFY_THUMB_DOWN_STATUS,
                thumbDownState);
        if (isAdded()) {
            updateThumbDownState(MediaConstants.CONST_TRUE, MediaConstants.CONST_TRUE, thumbDownState);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_THUMB_DOWN_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify progress update.
     * @param mediaProgress : media progress.
     */
    @Override
    public void onNotifyProgressUpdate(MediaProgress mediaProgress) {
        TraceLog.entryLog();
        if (mediaProgress == null || !mProgressBarAvailable
                || mediaProgress.getElapsedTime() < MediaConstants.CONST_ZERO
                || mediaProgress.getTotalTime() <= MediaConstants.CONST_ZERO) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlaybackAlexaControlFragment onNotifyProgressUpdate mediaProgress is null");
            setProgressbarVisibility(false);
        } else {
            updateProgress(mediaProgress);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify track change.
     * @param trackInfo : track information.
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " NotifyTrackChange in Play control");
        boolean isAlexaLinked = mPlaybackControlPresenter.isAlexaLinked();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_TRACK_CHANGE);
        if (isAdded() & isAlexaLinked) {
            ControllerList controllerList = mPlaybackControlPresenter.getControllerList();
            updatePlayControls(controllerList);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_TRK_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify shuffle status.
     * @param shuffleStatus : shuffle status.
     */
    @Override
    public void onNotifyShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyShuffleStatus shuffleStatus : " + shuffleStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_SHUFFLE_STATUS, shuffleStatus);
        if (isAdded()) {
            updateShuffleStatus(MediaConstants.CONST_TRUE, MediaConstants.CONST_TRUE, shuffleStatus);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_SHUFFLE_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify repeat status.
     * @param repeatStatus : repeat status.
     */
    @Override
    public void onNotifyRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyRepeatStatus repeatStatus : " + repeatStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_REPEAT_STATUS, repeatStatus);
        if (isAdded()) {
            updateRepeatStatus(MediaConstants.CONST_TRUE, MediaConstants.CONST_TRUE, repeatStatus);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_REPEAT_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune knob enter press.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_TUNE_KNOB_BROWSE_ENTER);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune knob scrolled to left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "PlaybackControl Tune left");
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (isAdded() && isPlaybackControlFragmentActive()) {
                mPlaybackControlPresenter.skip(Constants.SkipDirection.PREV, stepSize);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune knob scrolled to right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "PlaybackControl Tune Right");
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (isAdded() && isPlaybackControlFragmentActive()) {
                mPlaybackControlPresenter.skip(Constants.SkipDirection.NEXT, stepSize);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call to check if PlayControl fragment is active
     */
    private boolean isPlaybackControlFragmentActive() {
        return (mPlaybackControlPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.PLAYING_FRAGMENT
                && mPlaybackControlPresenter.getAppActiveStatus()
                == MediaConstants.ActiveTag.ACTIVE);
    }

    /**
     * @brief Setting touch listeners of the class.
     * @param view : object of View.
     * @param motionEvent : motion event.
     */
    public void touchEventHandler(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        if (view != null && motionEvent != null) {
            if (motionEvent.getAction() == MotionEvent.ACTION_UP) {
                handleOnClick(view);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "view or motionEvent is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update playback control view.
     */
    public void updateView() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_VIEW);
        if (MediaUtils.isSeven(mContext)) {
            mKeySenseMuteStatus = MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
            TraceLog.log(Log.INFO, TAG, " updateView:mKeySenseMuteStatus " + mKeySenseMuteStatus);
        }
        boolean authState = mPlaybackControlPresenter.isAlexaLinked();
        if (isAdded()) {
            updateAlexaButton(authState);
            if (authState) {
                ControllerList controllerList = mPlaybackControlPresenter.getControllerList();
                updatePlayControls(controllerList);
            } else {
                TraceLog.log(Log.INFO, TAG, " Play Controls not updated ");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update playback controls.
     * @param controllerList : controller list.
     */
    public void updatePlayControls(ControllerList controllerList) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_ALEXA_PLAY_CNTRL_UPDATE_PLAY_CONTROLS);
        clearPlayControlsAvailability();
        boolean thumbUpSelected = false;
        boolean thumbDownSelected = false;
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        if (controllerList != null) {
            List<ControllerItem> controllerItemList = controllerList.getControllerItemList();
            for (int i = 0; i < controllerItemList.size(); i++) {
                switch (controllerItemList.get(i).getControlType()) {
                    case Constants.ControllerItemType.PLAY_PAUSE:
                        mPlayPauseAvailable = true;
                        mPlayPauseEnabled = controllerItemList.get(i).getIsEnabled();
                        break;
                    case Constants.ControllerItemType.NEXT:
                        mNextAvailable = true;
                        mNextEnabled = controllerItemList.get(i).getIsEnabled();
                        break;
                    case Constants.ControllerItemType.PREVIOUS:
                        mPreviousAvailable = true;
                        mPreviousEnabled = controllerItemList.get(i).getIsEnabled();
                        break;
                    case Constants.ControllerItemType.SHUFFLE:
                        mShuffleAvailable = true;
                        mShuffleEnabled = controllerItemList.get(i).getIsEnabled();
                        if (controllerItemList.get(i).getIsSelected()) {
                            shuffleStatus = Constants.ShuffleStatus.SHUFFLE_ON;
                        } else {
                            shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
                        }
                        break;
                    case Constants.ControllerItemType.LOOP:
                        mRepeatAvailable = true;
                        mRepeatEnabled = controllerItemList.get(i).getIsEnabled();
                        if (controllerItemList.get(i).getIsSelected()) {
                            repeatStatus = Constants.RepeatStatus.REPEAT_ONE;
                        } else {
                            repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
                        }
                        break;
                    case Constants.ControllerItemType.THUMBS_UP:
                        mThumbUpAvailable = true;
                        mThumbUpEnabled = controllerItemList.get(i).getIsEnabled();
                        thumbUpSelected = controllerItemList.get(i).getIsSelected();
                        break;
                    case Constants.ControllerItemType.THUMBS_DOWN:
                        mThumbDownAvailable = true;
                        mThumbDownEnabled = controllerItemList.get(i).getIsEnabled();
                        thumbDownSelected = controllerItemList.get(i).getIsSelected();
                        break;
                    case Constants.ControllerItemType.PROGRESS_BAR:
                        mProgressBarAvailable = true;
                        break;
                    default:
                        TraceLog.log(Log.INFO, TAG, "controller type not recognised");
                        break;
                }
            }
        }
        updateProgressbar();
        updatePlayPauseButton(mPlayPauseAvailable, mPlayPauseEnabled);
        updateNextButton(mNextAvailable, mNextEnabled);
        updatePreviousButton(mPreviousAvailable, mPreviousEnabled);
        updateShuffleStatus(mShuffleAvailable, mShuffleEnabled, shuffleStatus);
        updateRepeatStatus(mRepeatAvailable, mRepeatEnabled, repeatStatus);
        updateThumbUpState(mThumbUpAvailable, mThumbUpEnabled, thumbUpSelected);
        updateThumbDownState(mThumbDownAvailable, mThumbDownEnabled, thumbDownSelected);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update alexa button.
     * @param authState : authentication state.
     */
    private void updateAlexaButton(boolean authState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_ALEXA_PLAY_CNTRL_UPDATE_ALEXA_BUTTON);
        if (authState) {
            mAlexaLinearLayoutView.setVisibility(View.VISIBLE);
        } else {
            mAlexaLinearLayoutView.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update play/pause button.
     * @param isAvailable : play/pause button available status.
     * @param isEnabled : play/pause button enabled status.
     */
    private void updatePlayPauseButton(boolean isAvailable, boolean isEnabled) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updatePlayPauseButton isEnabled : " + isEnabled);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_UPDATE_PLAY_PAUSE_BUTTON_STATUS,
                isEnabled);
        if (isAvailable) {
            mPlayPauseLinearLayoutView.setVisibility(View.VISIBLE);
            int playStatus = mPlaybackControlPresenter.getCurrentPlayStatus();
            Drawable drawable;
            mPlayPauseLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            if (isEnabled) {
                if (playStatus == Constants.PlayStatus.PLAY && mKeySenseMuteStatus
                        != Constants.MuteState.ON) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_pause_selector_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_play_selector_80);
                }
            } else {
                if (playStatus == Constants.PlayStatus.PLAY) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_pause_disabled_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_play_disabled_80);
                }
                mPlayPauseLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
            }
            if (drawable != null) {
                mPlayPauseButton.setImageDrawable(drawable);
            }
        } else {
            mPlayPauseLinearLayoutView.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update next button.
     * @param isAvailable : next button available status.
     * @param isEnabled : next button enabled status.
     */
    private void updateNextButton(boolean isAvailable, boolean isEnabled) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateNextButton isEnabled : " + isEnabled);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_UPDATE_NEXT_BUTTON_STATUS,
                isEnabled);
        if (isAvailable) {
            mNextLinearLayoutView.setVisibility(View.VISIBLE);
            Drawable drawable;
            mNextLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            if (isEnabled) {
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_fast_forward_selector_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_forward_selector_80);
                }
                mNextLinearLayout.setEnabled(true);
            } else {
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_fast_forward_disabled_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_forward_disabled_80);
                }
                mNextLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
            }
            if (drawable != null) {
                mNextButton.setImageDrawable(drawable);
            }
        } else {
            mNextLinearLayoutView.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update previous button.
     * @param isAvailable : previous button available status.
     * @param isEnabled : previous button enabled status.
     */
    private void updatePreviousButton(boolean isAvailable, boolean isEnabled) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updatePreviousButton isEnabled : " + isEnabled);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_UPDATE_PREV_BUTTON_STATUS,
                isEnabled);
        if (isAvailable) {
            mPreviousLinearLayoutView.setVisibility(View.VISIBLE);
            Drawable drawable;
            mPreviousLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            if (isEnabled) {
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_rewind_selector_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_previous_selector_80);
                }
                mPreviousLinearLayout.setEnabled(true);
            } else {
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_rewind_disabled_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_previous_disabled_80);
                }
                mPreviousLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
            }
            if (drawable != null) {
                mPreviousButton.setImageDrawable(drawable);
            }
        } else {
            mPreviousLinearLayoutView.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to clear play controls availability.
     */
    private void clearPlayControlsAvailability() {
        TraceLog.entryLog();
        mPlayPauseAvailable = false;
        mNextAvailable = false;
        mPreviousAvailable = false;
        mShuffleAvailable = false;
        mRepeatAvailable = false;
        mThumbDownAvailable = false;
        mThumbUpAvailable = false;
        mProgressBarAvailable = false;
        TraceLog.exitLog();
    }

    /**
     * @brief method to check the possibility to display seek bar.
     */
    private void updateProgressbar() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PROGRESS_BAR);
        MediaProgress mediaProgress = mPlaybackControlPresenter.getCurrentMediaProgress();
        if (mediaProgress == null || !mProgressBarAvailable
                || mediaProgress.getElapsedTime() < MediaConstants.CONST_ZERO
                || mediaProgress.getTotalTime() <= MediaConstants.CONST_ZERO) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlaybackControlAlexaFragment updateProgressbar mediaProgress is null");
            setProgressbarVisibility(false);
        } else {
            updateProgress(mediaProgress);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for update play progress.
     * @param mediaProgress : media progress.
     */
    private void updateProgress(MediaProgress mediaProgress) {
        TraceLog.entryLog();
        if (mediaProgress != null) {
            int elapsedTime = (int) TimeUnit.MILLISECONDS.toSeconds(mediaProgress.getElapsedTime());
            TraceLog.log(Log.INFO, TAG, "elapsedTime : " + elapsedTime);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PROGRESS_ELAPSED_TIME, elapsedTime);
            int totalTime = (int) TimeUnit.MILLISECONDS.toSeconds(mediaProgress.getTotalTime());
            TraceLog.log(Log.INFO, TAG, "totalTime : " + totalTime);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PROGRESS_TOTAL_TIME, totalTime);
            setProgressBarLayout(elapsedTime, totalTime);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for Update play status.
     * @param playStatus : play status information.
     */
    private void updatePlayStatus(int playStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "playStatus : " + playStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PLAY_STATUS, playStatus);
        Drawable drawable;
        if (playStatus == Constants.PlayStatus.PLAY && mKeySenseMuteStatus != Constants.MuteState.ON) {
            // Display pause button image from external apk
            drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable.ic_pause_selector_80);
        } else {
            // Display play button image from external apk
            drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable.ic_play_selector_80);
        }
        if (mPlayPauseAvailable && drawable != null) {
            mPlayPauseButton.setImageDrawable(drawable);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method calls to set the elapse time and duration for progress bar layout.
     * @param elapsedTime : elapse time of the Song.
     * @param totalTime   : duration time of the Song.
     */
    private void setProgressBarLayout(int elapsedTime, int totalTime) {
        TraceLog.entryLog();
        setProgressbarVisibility(true);
        int timeElapsed = elapsedTime;
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG,
                    "elapsedTime(s):" + elapsedTime + " totalTime(s): " + totalTime);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_PROGRESS_BAR_LAYOUT,
                    new Integer[]{elapsedTime, totalTime});
            if (timeElapsed > totalTime) {
                timeElapsed = totalTime;
                TraceLog.log(Log.INFO, TAG,
                        "setProgressBarLayout timeElapsed > duration , ElapsedTime:"
                                + timeElapsed);
            }
            mSeekBar.setMax(totalTime);
            if (timeElapsed >= MediaConstants.CONST_ZERO) {
                mSeekBar.setProgress(timeElapsed);
            }
            String elapsedTimeFormatted = getTimeFormat(elapsedTime);
            String totalTimeFormatted = getTimeFormat(totalTime);
            TraceLog.log(Log.INFO, TAG,
                    "elapsedTime(mmm:ss):" + elapsedTimeFormatted
                            + " totalTime(mmm:ss): " + totalTimeFormatted);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_PROGRESS_BAR_LAYOUT_FORMATED_ELASPSED_TIME,
                    elapsedTimeFormatted);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_PROGRESS_BAR_LAYOUT_FORMATED_TOTAL_TIME,
                    totalTimeFormatted);
            mElapsedTimeText.setText(elapsedTimeFormatted);
            mTotalTimeText.setText(totalTimeFormatted);

            if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                String appendTimeFormatted = "/" + totalTimeFormatted;
                mTotalTimeText.setText(appendTimeFormatted);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set progress bar visibility.
     * @param visibility : component visibility.
     */
    private void setProgressbarVisibility(boolean visibility) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_PROGRESS_BAR_VISIBILITY, visibility);
        if (visibility) {
            mSeekBar.setVisibility(View.VISIBLE);
            mElapsedTimeText.setVisibility(View.VISIBLE);
            mTotalTimeText.setVisibility(View.VISIBLE);
        } else {
            clearProgressBarLayout();
            mSeekBar.setVisibility(View.GONE);
            mElapsedTimeText.setVisibility(View.GONE);
            mTotalTimeText.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear progress details.
     */
    private void clearProgressBarLayout() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_CLEAR_PROGRESSBAR);
        if (isAdded()) {
            mSeekBar.setMax(MediaConstants.CONST_ZERO);
            mSeekBar.setProgress(MediaConstants.CONST_ZERO);
            mElapsedTimeText.setText(getTimeFormat(MediaConstants.CONST_ZERO));
            mTotalTimeText.setText(getTimeFormat(MediaConstants.CONST_ZERO));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get the time in string format.
     * @param sec : time in seconds.
     * @return String : time format.
     */
    private String getTimeFormat(int sec) {
        TraceLog.entryLog();
        long minutes = TimeUnit.SECONDS.toMinutes(sec);
        long hours = TimeUnit.MINUTES.toHours(minutes);
        if (hours != MediaConstants.CONST_ZERO) {
            minutes = minutes - (hours * TimeUnit.HOURS.toMinutes(1));
        }
        TraceLog.log(Log.INFO, TAG, "minutes:" + minutes);
        TraceLog.log(Log.INFO, TAG, "hours:" + hours);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_GET_TIME_FORMAT_HOUR_MIN_SEC,
                new Integer[]{Math.toIntExact(hours), Math.toIntExact(minutes), sec});
        String timeFormat = sTimeFormatNonZero;
        String ms = String.format(Locale.ENGLISH, timeFormat, hours,
                minutes, sec - TimeUnit.MINUTES.toSeconds(TimeUnit.SECONDS.toMinutes(sec)));
        TraceLog.exitLog();
        return ms;
    }

    /**
     * @brief Method to determine skip direction.
     * @param view : to get component Id.
     */
    private int findAction(View view) {
        TraceLog.entryLog();
        int skipDirection = MediaConstants.CONST_ZERO;
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_next_button) {
            skipDirection = Constants.SkipDirection.NEXT;
        } else if (viewId == R.id.linear_layout_prev_button) {
            skipDirection = Constants.SkipDirection.PREV;
        } else {
            TraceLog.log(Log.INFO, TAG, "No action to be done");
        }
        TraceLog.exitLog();
        return skipDirection;
    }

    /**
     * @brief Method for Update thumb up state.
     * @param isAvailable : thumb up button available status.
     * @param isEnabled : thumb up button enabled status.
     * @param thumbUpState : thumb up button selected status.
     */
    private void updateThumbUpState(boolean isAvailable, boolean isEnabled, boolean thumbUpState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateThumbUpState thumbUpState : " + thumbUpState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_UPDATE_THUMB_UP_STATUS, thumbUpState);
        if (isAvailable) {
            mThumbUpLinearLayoutView.setVisibility(View.VISIBLE);
            stopThumbUpStateTimer();
            Drawable drawable;
            mThumbUpLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            if (isEnabled) {
                if (thumbUpState) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_alexa_like_on);
                    mThumbUpLinearLayout.setSelected(true);
                    mThumbUpLinearLayout.setEnabled(true);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_alexa_like);
                    mThumbUpLinearLayout.setSelected(false);
                    mThumbUpLinearLayout.setEnabled(true);
                }
            } else {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_alexa_like_disabled);
                mThumbUpLinearLayout.setSelected(false);
                mThumbUpLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
            }
            if (drawable != null) {
                mThumbUpButton.setImageDrawable(drawable);
            }
        } else {
            mThumbUpLinearLayoutView.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method for Update thumb down state.
     * @param isAvailable : thumb down button available status.
     * @param isEnabled : thumb down button enabled status.
     * @param thumbDownState : thumb down button selected status.
     */
    private void updateThumbDownState(boolean isAvailable, boolean isEnabled, boolean thumbDownState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateThumbDownState thumbDownState : " + thumbDownState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_UPDATE_THUMB_DOWN_STATUS,
                thumbDownState);
        if (isAvailable) {
            mThumbDownLinearLayoutView.setVisibility(View.VISIBLE);
            stopThumbDownStateTimer();
            Drawable drawable;
            mThumbDownLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            if (isEnabled) {
                if (thumbDownState) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_alexa_dislike_on);
                    mThumbDownLinearLayout.setSelected(true);
                    mThumbDownLinearLayout.setEnabled(true);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_alexa_dislike);
                    mThumbDownLinearLayout.setSelected(false);
                    mThumbDownLinearLayout.setEnabled(true);
                }
            } else {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_alexa_dislike_disabled);
                mThumbDownLinearLayout.setSelected(false);
                mThumbDownLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
            }
            if (drawable != null) {
                mThumbDownButton.setImageDrawable(drawable);
            }
        } else {
            mThumbDownLinearLayoutView.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method for Update shuffle status.
     * @param isAvailable : shuffle button available status.
     * @param isEnabled : shuffle button enabled status.
     * @param shuffleStatus : shuffle button selected status.
     */
    private void updateShuffleStatus(boolean isAvailable, boolean isEnabled, int shuffleStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateShuffleStatus shuffleStatus : " + shuffleStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_SHUFFLE_STATUS, shuffleStatus);
        if (isAvailable) {
            mShuffleLinearLayoutView.setVisibility(View.VISIBLE);
            stopShuffleStatusTimer();
            mShuffleLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            Drawable drawable;
            if (isEnabled) {
                switch (shuffleStatus) {
                    case Constants.ShuffleStatus.SHUFFLE_OFF:
                        drawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.ic_shuffle_selector_80);
                        mShuffleLinearLayout.setSelected(false);
                        mShuffleLinearLayout.setEnabled(true);
                        break;
                    case Constants.ShuffleStatus.SHUFFLE_ON:
                        drawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.ic_shuffle_selected_80);
                        mRepeatLinearLayout.setEnabled(true);
                        mShuffleLinearLayout.setSelected(true);
                        break;
                    default:
                        drawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.ic_shuffle_disabled_80);
                        mShuffleLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                        mShuffleLinearLayout.setSelected(false);
                        break;
                }
            } else {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_shuffle_disabled_80);
                mShuffleLinearLayout.setSelected(false);
                mShuffleLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
            }
            mShuffleButton.setImageDrawable(drawable);
        } else {
            mShuffleLinearLayoutView.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for Update repeat status.
     * @param isAvailable : repeat button available status.
     * @param isEnabled : repeat button enabled status.
     * @param repeatStatus : repeat button selected status.
     */
    private void updateRepeatStatus(boolean isAvailable, boolean isEnabled, int repeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateRepeatStatus repeatStatus : " + repeatStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_REPEAT_STATUS, repeatStatus);
        if (isAvailable) {
            mRepeatLinearLayoutView.setVisibility(View.VISIBLE);
            stopRepeatStatusTimer();
            mRepeatLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            Drawable drawable;
            if (isEnabled) {
                switch (repeatStatus) {
                    // Alexa supports repeat_all & repeat_none icons
                    case Constants.RepeatStatus.REPEAT_ONE:
                        drawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.ic_repeat_all_80);
                        mRepeatLinearLayout.setEnabled(true);
                        mRepeatLinearLayout.setSelected(true);
                        break;
                    case Constants.RepeatStatus.REPEAT_OFF:
                        drawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.ic_repeat_none_80);
                        mRepeatLinearLayout.setSelected(false);
                        mRepeatLinearLayout.setEnabled(true);
                        break;
                    default:
                        drawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.ic_repeat_disabled_80);
                        mRepeatLinearLayout.setSelected(false);
                        mRepeatLinearLayout.setEnabled(true);
                        mRepeatLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                        break;
                }
            } else {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_repeat_disabled_80);
                mRepeatLinearLayout.setSelected(false);
                mRepeatLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
            }
            mRepeatButton.setImageDrawable(drawable);
        } else {
            mRepeatLinearLayoutView.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set repeat status based on button click.
     */
    private void setRepeatStatus() {
        TraceLog.entryLog();
        int repeatStatus = getRepeatStatus();
        TraceLog.log(Log.INFO, TAG, "Current repeatStatus : " + repeatStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_REPEAT_STATUS_CRNT, repeatStatus);
        if (mRepeatEnabled) {
            repeatStatus = getNextRepeatStatus(repeatStatus);
            if (!mIsRepeatStatusRequested) {
                mPlaybackControlPresenter.setRepeatStatus(repeatStatus);
                startRepeatStatusTimer();
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_REPEAT_STATUS_SAME_REQUEST);
            }
        } else {
            //Play CONF2 since repeat setting is not possible
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set thumb up state based on button click.
     */
    private void setThumbUpState() {
        TraceLog.entryLog();
        boolean thumbUpState = getThumbUpState();
        TraceLog.log(Log.INFO, TAG, "Current thumbUpState : " + thumbUpState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_REPEAT_STATUS_CRNT, thumbUpState);
        if (mThumbUpEnabled) {
            if (!mIsThumbUpStateRequested) {
                mPlaybackControlPresenter.setThumbUpState(!thumbUpState);
                startThumbUpStateTimer();
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_REPEAT_STATUS_SAME_REQUEST);
            }
        } else {
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set thumb down state based on button click.
     */
    private void setThumbDownState() {
        TraceLog.entryLog();
        boolean thumbDownState = getThumbDownState();
        TraceLog.log(Log.INFO, TAG, "Current thumbDownState : " + thumbDownState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_REPEAT_STATUS_CRNT, thumbDownState);
        if (mThumbDownEnabled) {
            if (!mIsThumbDownStateRequested) {
                mPlaybackControlPresenter.setThumbDownState(!thumbDownState);
                startThumbDownStateTimer();
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_REPEAT_STATUS_SAME_REQUEST);
            }
        } else {
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for open alexa session based on alexa button click.
     */
    private void alexaButtonActivated() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_ALEXA_PLY_CNTRL_OPEN_ALEXA_SESSION);
        mPlaybackControlPresenter.alexaButtonActivated();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get new repeat status from current repeat status
     * @return int : new repeat status
     */
    private int getNextRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        if (repeatStatus == Constants.RepeatStatus.REPEAT_OFF) {
            repeatStatus = Constants.RepeatStatus.REPEAT_ONE;
        } else if (repeatStatus == Constants.RepeatStatus.REPEAT_ONE) {
            repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid repeat status");
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_GET_NEXT_REPEAT_STATUS, repeatStatus);
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief  Method to get current shuffle status
     * @return int : shuffle status
     */
    private int getShuffleStatus() {
        TraceLog.entryLog();
        int shuffleStatus;
        shuffleStatus = mPlaybackControlPresenter.getShuffleStatus();
        TraceLog.log(Log.INFO, TAG, "getShuffleStatus shuffleStatus : " + shuffleStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_GET_SHUFFLE_STATUS, shuffleStatus);
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief  Method to get current repeat status
     * @return int : repeat status
     */
    private int getRepeatStatus() {
        TraceLog.entryLog();
        int repeatStatus;
        repeatStatus = mPlaybackControlPresenter.getRepeatStatus();
        TraceLog.log(Log.INFO, TAG, "getRepeatStatus repeatStatus : " + repeatStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_GET_REPEAT_STATUS, repeatStatus);
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief  Method to get current thumb up state
     * @return boolean : thumb up state
     */
    private boolean getThumbUpState() {
        TraceLog.entryLog();
        boolean thumbUpState;
        thumbUpState = mPlaybackControlPresenter.getThumbUpState();
        TraceLog.log(Log.INFO, TAG, "getThumbUpState thumbUpState : " + thumbUpState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_ALEXA_PL_CNTRL_FRAG_GET_THUMB_UP_STATUS,
                thumbUpState);
        TraceLog.exitLog();
        return thumbUpState;
    }

    /**
     * @brief  Method to get current thumb down state
     * @return boolean : thumb down state
     */
    private boolean getThumbDownState() {
        TraceLog.entryLog();
        boolean thumbDownState;
        thumbDownState = mPlaybackControlPresenter.getThumbDownState();
        TraceLog.log(Log.INFO, TAG, "getThumbDownState thumbDownState : " + thumbDownState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_ALEXA_PL_CNTRL_FRAG_GET_THUMB_DOWN_STATUS,
                thumbDownState);
        TraceLog.exitLog();
        return thumbDownState;
    }

    /**
     * @brief Method called to start the shuffle Status Timer
     */
    private void startShuffleStatusTimer() {
        TraceLog.entryLog();
        mIsShuffleStatusRequested = true;
        mShuffleDelayHandler.removeCallbacks(mShuffleStatusWait);
        mShuffleDelayHandler.postDelayed(mShuffleStatusWait, REPEAT_SHUFFLE_STATUS_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called to start the repeat Status Timer
     */
    private void startRepeatStatusTimer() {
        TraceLog.entryLog();
        mIsRepeatStatusRequested = true;
        mRepeatDelayHandler.removeCallbacks(mRepeatStatusWait);
        mRepeatDelayHandler.postDelayed(mRepeatStatusWait, REPEAT_SHUFFLE_STATUS_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called to start the thumb up State Timer
     */
    private void startThumbUpStateTimer() {
        TraceLog.entryLog();
        mIsThumbUpStateRequested = true;
        mThumbUpDelayHandler.removeCallbacks(mThumbUpStateWait);
        mThumbUpDelayHandler.postDelayed(mThumbUpStateWait, REPEAT_SHUFFLE_STATUS_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called to start the thumb down State Timer
     */
    private void startThumbDownStateTimer() {
        TraceLog.entryLog();
        mIsThumbDownStateRequested = true;
        mThumbDownDelayHandler.removeCallbacks(mThumbDownStateWait);
        mThumbDownDelayHandler.postDelayed(mThumbDownStateWait, REPEAT_SHUFFLE_STATUS_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called to stop the repeat Status Timer
     */
    private void stopRepeatStatusTimer() {
        TraceLog.entryLog();
        mIsRepeatStatusRequested = false;
        mRepeatDelayHandler.removeCallbacks(mRepeatStatusWait);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called to stop the shuffle Status Timer
     */
    private void stopShuffleStatusTimer() {
        TraceLog.entryLog();
        mIsShuffleStatusRequested = false;
        mShuffleDelayHandler.removeCallbacks(mShuffleStatusWait);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called to stop the thumb up State Timer
     */
    private void stopThumbUpStateTimer() {
        TraceLog.entryLog();
        mIsThumbUpStateRequested = false;
        mThumbUpDelayHandler.removeCallbacks(mThumbUpStateWait);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called to stop the thumb down State Timer
     */
    private void stopThumbDownStateTimer() {
        TraceLog.entryLog();
        mIsThumbDownStateRequested = false;
        mThumbDownDelayHandler.removeCallbacks(mThumbDownStateWait);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Next/Prev click
     * @param view : object of View.
     */
    private void handleNextPrevOnClick(View view) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "handleNextPrevOnClick mKeySenseMuteStatus: " + mKeySenseMuteStatus);
        if (view != null) {
            int skipDirection = findAction(view);
            if ((skipDirection == Constants.SkipDirection.NEXT && mNextEnabled)
                    || (skipDirection == Constants.SkipDirection.PREV && mPreviousEnabled)) {
                if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                    MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                } else {
                    TraceLog.log(Log.INFO, TAG, "SKIP");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_TOUCH_SKIP);
                    mPlaybackControlPresenter.skip(skipDirection, MediaConstants.CONST_ONE);
                }
            } else {
                playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    private void handleOnClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_playpause_button) {
            handlePlayPauseOnClick();
        } else if (viewId == R.id.linear_layout_next_button
                || viewId == R.id.linear_layout_prev_button) {
            handleNextPrevOnClick(view);
        } else if (viewId == R.id.linear_layout_shuffle_button) {
            handleShuffleOnClick();
        } else if (viewId == R.id.linear_layout_repeat_button) {
            setRepeatStatus();
        } else if (viewId == R.id.linear_layout_thumbsDown_button) {
            setThumbDownState();
        } else if (viewId == R.id.linear_layout_thumbsUp_button) {
            setThumbUpState();
        } else if (viewId == R.id.linear_layout_alexa_button) {
            alexaButtonActivated();
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_NOT_HANDLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle shuffle on click
     */
    private void handleShuffleOnClick() {
        TraceLog.entryLog();
        int currentShuffleStatus = getShuffleStatus();
        TraceLog.log(Log.INFO, TAG, "currentShuffleStatus : " + currentShuffleStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_CRNT_SHUFFLE_STATUS, currentShuffleStatus);
        int newShuffleStatus = getNewShuffleStatus(currentShuffleStatus);
        TraceLog.log(Log.INFO, TAG, "newShuffleStatus : " + newShuffleStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_NEW_SHUFFLE_STATUS, newShuffleStatus);
        if (mShuffleEnabled) {
            if (!mIsShuffleStatusRequested) {
                mPlaybackControlPresenter.setShuffleStatus(newShuffleStatus);
                startShuffleStatusTimer();
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_SET_SAME_SHUFFLE_STATUS);
            }
        } else {
            //Play CONF2 since shuffle setting is not possible
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle play pause on click
     */
    private void handlePlayPauseOnClick() {
        TraceLog.entryLog();
        int currentPlayStatus = mPlaybackControlPresenter.getCurrentPlayStatus();
        TraceLog.log(Log.INFO, TAG, "currentPlayStatus : " + currentPlayStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_CRNT_PLAY_STATUS, currentPlayStatus);
        if (mPlayPauseEnabled) {
            if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            } else {
                if (Constants.PlayStatus.PLAY == currentPlayStatus) {
                    TraceLog.log(Log.INFO, TAG, "pause");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_PAUSE);
                    mPlaybackControlPresenter.pause();
                } else {
                    TraceLog.log(Log.INFO, TAG, "play");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_PLAY);
                    mPlaybackControlPresenter.play();
                }
            }
        } else {
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play confirmation tone
     * @param confirmationToneType : confirmation tone type
     */
    private void playConfirmationTone(int confirmationToneType) {
        if (mPlaybackControlPresenter != null) {
            mPlaybackControlPresenter.playConfirmationTone(confirmationToneType);
        }
    }

    /**
     * @brief Method to get newShuffleStatus from currentShuffle status
     * @param shuffleStatus : shuffleStatus
     */
    private int getNewShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        if (shuffleStatus == Constants.ShuffleStatus.SHUFFLE_OFF) {
            shuffleStatus = Constants.ShuffleStatus.SHUFFLE_ON;
        } else if (shuffleStatus == Constants.ShuffleStatus.SHUFFLE_ON) {
            shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid shuffle status");
        }
        TraceLog.log(Log.INFO, TAG, "shuffleStatus" + shuffleStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_GET_NEW_SHUFFLE_STATUS, shuffleStatus);
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief Driver Distraction restriction state changed
     * @param muteStatus : mute status
     */
    @Override
    public void onNotifyKeySenseMuteChanged(int muteStatus) {
        TraceLog.entryLog();
        if (MediaUtils.isSeven(mContext)) {
            TraceLog.log(Log.INFO, TAG, "Received onNotifyKeySenseMuteChanged PAF");
            mKeySenseMuteStatus = muteStatus;
        }
        TraceLog.exitLog();
    }

}
