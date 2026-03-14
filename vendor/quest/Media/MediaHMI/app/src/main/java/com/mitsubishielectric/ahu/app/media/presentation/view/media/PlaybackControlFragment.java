/**
 * @file        PlaybackControlFragment.java
 * @brief       This file contains the implementation of playback controls fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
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
import androidx.constraintlayout.widget.ConstraintLayout;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.PlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Locale;
import java.util.concurrent.TimeUnit;


/**
 * @brief   Implementation for PlaybackControlFragment class.
 *          PlaybackControlFragment contains the implementations for Playback controls like
 *          Pay/Pause, Next, Previous and also extends MediaBaseFragment class.
 */
public class PlaybackControlFragment extends MediaBaseFragment implements IPlaybackControlView,
        View.OnClickListener, SeekBar.OnSeekBarChangeListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * String to store track format.
     */
    private static final String TRACK_INFO_FORMAT = "%02d of %02d";
    /**
     * Variable to hold timeformat_nonzero value
     */
    private static String sTimeformatNonzero = "%02d:%02d:%02d";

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
     * Linear layout for pause button.
     */
    private LinearLayout mPlayPauseLinearLayout;
    /**
     * Linear layout for shuffle button.
     */
    private LinearLayout mShuffleLinearLayout;
    /**
     * Linear layout for rewind button.
     */
    private LinearLayout mRewindLinearLayout;
    /**
     * Linear layout for previous button.
     */
    private LinearLayout mPreviousLinearLayout;
    /**
     * Linear layout for shuffle button.
     */
    private LinearLayout mNextLinearLayout;
    /**
     * Linear layout for repeat button.
     */
    private LinearLayout mRepeatLinearLayout;
    /**
     * Linear layout for forward button.
     */
    private LinearLayout mForwardLinearLayout;
    /**
     * Image view to store Next button.
     */
    private ImageView mNextButton;
    /**
     * Image view to store Previous button.
     */
    private ImageView mPrevButton;
    /**
     * Image view to store shuffle button.
     */
    private ImageView mShuffleButton;
    /**
     * Image view to store Rewind button.
     */
    private ImageView mRewindButton;
    /**
     * Image view to store Repeat button.
     */
    private ImageView mRepeatButton;
    /**
     * Image view to store forward button.
     */
    private ImageView mForwardButton;
    /**
     * Interface of PlaybackControlPresenter.
     */
    private IPlaybackControlPresenter mPlaybackControlPresenter;
    /**
     * Instance of ScreenResolution.
     */
    private ScreenResolution mScreenResolution;
    /**
     * Text view to store track information.
     */
    private TextView mTrackInfo;
    /**
     * Seek bar object.
     */
    private SeekBar mSeekBar;
    /**
     * Constraint layout object for seek bar parent layout.
     */
    private ConstraintLayout mSeekbarParent;
    /**
     * Text view for elapsed time.
     */
    private TextView mElapsedTimeText;
    /**
     * Text view for total time.
     */
    private TextView mTotalTimeText;
    /**
     * To store last seek progress.
     */
    private int mLastSeekProgress;
    /**
     * To identify the long press.
     */
    private boolean mTouched = false;
    /**
     * To identify the fast seek touch.
     */
    private boolean mFastSeekTouch = false;
    /**
     * To block the seek bar touch if position jumping not possible.
     */
    private boolean mBlockSeekbar = false;
    /**
     * To block the progress updation in seek bar during slider dragging.
     */
    private boolean mIsSliderTouched = false;
    /**
     * Handler for touch event.
     */
    private Handler mHandlerInstance = new Handler();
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
     * Variable to store progressbar visibility status.
     */
    private boolean mIsProgressVisible = true;

    /**
     * Variable to store media type status.
     */
    private boolean mIsMediaTypeMusic = true;
    /**
     * Variable to store error type.
     */
    private int mErrorType = Constants.ErrorStatus.NO_ERROR;

    /**
     * Variable to store shuffle status when get touch action down.
     */
    private int mShuffleStatusOnTouch = MediaConstants.ITEM_INVALID;

    /**
     * Variable to store repeat status when get touch action down.
     */
    private int mRepeatStatusOnTouch = MediaConstants.ITEM_INVALID;

    /**
     * Variable to store play status when get touch action down.
     */
    private int mPlayStatusOnTouch = MediaConstants.ITEM_INVALID;

    /**
     * Runnable to define the Repeat status delay
     */
    private Handler mRepeatDelayHandler = new Handler();

    /**
     * Runnable to define the Shuffle status delay
     */
    private Handler mShuffleDelayHandler = new Handler();

    /**
     * Variable to store play status when get touch action down.
     */
    private int mKeySenseMuteStatus = Constants.MuteState.OFF;

    /**
     * Variable to store progressbar touch status.
     */
    private boolean mTouchOutside;

    /**
     * Variable to store screen resolution for 8.4 inch screen.
     */
    private boolean mScreenDensityEpf = MediaConstants.CONST_FALSE;

    /**
     * Variable to store screen resolution for 10.1"L screen.
     */
    private boolean mScreenDensityTpol = MediaConstants.CONST_FALSE;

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
     * @brief Playback Control fragment Constructor.
     */
    public PlaybackControlFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlaybackControlFragment.class.getSimpleName());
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
        mInflatedView = inflater.inflate(R.layout.fragment_media_playback_control,
                container, false);
        mContext = mInflatedView.getContext();

        mPlayPauseLinearLayout = mInflatedView.findViewById(R.id.linear_layout_playpause_button);
        mPlayPauseButton = mInflatedView.findViewById(R.id.iv_play_icon);
        mPlayPauseLinearLayout.setOnClickListener(this);
        mPlayPauseLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });

        mNextLinearLayout = mInflatedView.findViewById(R.id.linear_layout_next_button);
        mNextButton = mInflatedView.findViewById(R.id.iv_next_icon);
        mNextLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mNextLinearLayout.setOnClickListener(this);

        mPreviousLinearLayout = mInflatedView.findViewById(R.id.linear_layout_prev_button);
        mPrevButton = mInflatedView.findViewById(R.id.iv_previous_icon);
        mPreviousLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mPreviousLinearLayout.setOnClickListener(this);

        mShuffleLinearLayout = mInflatedView.findViewById(R.id.linear_layout_shuffle_button);
        mShuffleButton = mInflatedView.findViewById(R.id.iv_shuffle_button);
        mShuffleLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mShuffleLinearLayout.setOnClickListener(this);

        mRewindLinearLayout = mInflatedView.findViewById(R.id.linear_layout_rewind_button);
        mRewindButton = mInflatedView.findViewById(R.id.iv_rewind_button);
        mRewindLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mRewindLinearLayout.setOnClickListener(this);

        mRepeatLinearLayout = mInflatedView.findViewById(R.id.linear_layout_repeat_button);
        mRepeatButton = mInflatedView.findViewById(R.id.iv_repeat_icon);
        mRepeatLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mRepeatLinearLayout.setOnClickListener(this);

        mForwardLinearLayout = mInflatedView.findViewById(R.id.linear_layout_forward_button);
        mForwardButton = mInflatedView.findViewById(R.id.iv_forward_icon);
        mForwardLinearLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mForwardLinearLayout.setOnClickListener(this);

        mElapsedTimeText = mInflatedView.findViewById(R.id.tv_elapsed_time);
        mTotalTimeText = mInflatedView.findViewById(R.id.tv_total_seek_time);
        mSeekBar = mInflatedView.findViewById(R.id.sb_song);

        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpol = MediaUtils.isTenPointOneL(mContext);
        mScreenResolution = ScreenResolution.getInstance(mContext);
        int screenSize = getScreenSize();
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mTrackInfo = mInflatedView.findViewById(R.id.tv_track_info);
            mSeekBar.setPaddingRelative(0, 0, 0, 0);
        } else {
            TraceLog.log(Log.INFO, TAG, "onCreateView screenSize is not eight point four " + screenSize);
        }

        int colorSelected = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_transparent);
        mSeekBar.setThumbTintList(ColorStateList.valueOf(colorSelected));
        ColorDrawable seekBarThumb = new ColorDrawable(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_transparent));
        mSeekBar.setThumb(seekBarThumb);
        mSeekBar.setOnSeekBarChangeListener(this);

        mElapsedTimeText.setText(getTimeFormat(MediaConstants.CONST_ZERO));
        mTotalTimeText.setText(getTimeFormat(MediaConstants.CONST_ZERO));
        if (mScreenDensityEpf || mScreenDensityTpol) {
            mSeekbarParent = mInflatedView.findViewById(R.id.constraint_layout_seekbarparent);
            mSeekbarParent.setOnTouchListener((v, motionEvent) -> {
                boolean isTouchReceived = MediaConstants.CONST_FALSE;
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                    case MotionEvent.ACTION_MOVE:
                        if (motionEvent.getX() >= mSeekBar.getX()
                                && motionEvent.getX() < mSeekBar.getX() + mSeekBar.getWidth()
                                && motionEvent.getY() >= MediaConstants.CONST_ZERO
                                && motionEvent.getY() < mSeekbarParent.getHeight()) {
                            MotionEvent event = MotionEvent.obtain(motionEvent.getEventTime(),
                                    motionEvent.getEventTime(), motionEvent.getAction(),
                                    motionEvent.getX() - mSeekBar.getX(), motionEvent.getY() - mSeekBar.getY(),
                                    motionEvent.getMetaState());
                            isTouchReceived = mSeekBar.dispatchTouchEvent(event);
                            event.recycle();
                            TraceLog.log(Log.INFO, TAG, "SeekBar Parent Motion Event: " + event);
                            TraceLog.log(Log.INFO, TAG, "Seekbar parent ACTION: " + motionEvent.getAction());
                        } else {
                            motionEvent.setAction(MotionEvent.ACTION_CANCEL);
                            mSeekBar.dispatchTouchEvent(motionEvent);
                            getActivity().dispatchTouchEvent(motionEvent);
                        }
                        break;
                    case MotionEvent.ACTION_CANCEL:
                    case MotionEvent.ACTION_UP:
                        mSeekBar.dispatchTouchEvent(motionEvent);
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "Seekbar parent ACTION: "
                                + motionEvent.getAction());
                        break;
                    default:
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "Invalid seekbar parent action: "
                                + motionEvent.getAction());
                }
                return isTouchReceived;
            });
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Seekbar parent not required for other variants");
        }

        mSeekBar.setOnTouchListener((view, motionEvent) -> {
            if (!mBlockSeekbar) {
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_MOVE:
                        boolean isTouchOutsideEpf = MediaConstants.CONST_FALSE;
                        boolean isTouchOutsideSeven = MediaConstants.CONST_FALSE;
                        if (mScreenDensityEpf || mScreenDensityTpol) {
                            isTouchOutsideSeven = MediaConstants.CONST_FALSE;
                            float seekBarHalfHeight = (float) (mSeekBar.getHeight() / MediaConstants.DIGIT_TWO);
                            float seekBarParentHalfHeight
                                    = (float) (mSeekbarParent.getHeight() / MediaConstants.DIGIT_TWO);
                            isTouchOutsideEpf = ((motionEvent.getY() < MediaConstants.CONST_ZERO
                                    && Math.abs(motionEvent.getY()) > (seekBarParentHalfHeight - seekBarHalfHeight))
                                    || Math.abs(motionEvent.getY()) > (seekBarParentHalfHeight + seekBarHalfHeight));
                        } else {
                            isTouchOutsideEpf = MediaConstants.CONST_FALSE;
                            isTouchOutsideSeven = (motionEvent.getY() < MediaConstants.CONST_ZERO
                                    || motionEvent.getY() > mSeekBar.getHeight());
                        }
                        if (motionEvent.getX() < MediaConstants.CONST_ZERO || motionEvent.getX() > mSeekBar.getWidth()
                                || isTouchOutsideEpf || isTouchOutsideSeven) {
                            mTouchOutside = true;
                            motionEvent.setAction(MotionEvent.ACTION_CANCEL);
                            getActivity().dispatchTouchEvent(motionEvent);
                        }
                        TraceLog.log(Log.INFO, TAG, "SeekBar Motion Event: " + motionEvent);
                        break;
                    case MotionEvent.ACTION_CANCEL:
                    case MotionEvent.ACTION_UP:
                        mTouchOutside = false;
                        mIsSliderTouched = false;
                        break;
                    default:
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "Invalid seekbar action");
                        break;
                }
            } else {
                mTouchOutside = true;
            }
            return mTouchOutside;
        });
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
        mScreenResolution = ScreenResolution.getInstance(mContext);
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
        TraceLog.log(TAG, "onDestroy");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_DESTROY);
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
     * @param playStatus : play status information.
     * @brief method is used to notify play status information.
     */
    @Override
    public void onNotifyPlayStatus(int playStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_PLAY_STATUS, playStatus);
        if (isAdded()) {
            updatePlayStatus(playStatus);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_IS_ADDED_FAILED_ON_NOTIFY_PLAY_STATUS);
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
        if (mediaProgress == null
                || (!mIsProgressVisible) || mediaProgress.getElapsedTime() < MediaConstants.CONST_ZERO
                || mediaProgress.getTotalTime() <= MediaConstants.CONST_ZERO) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlaybackControlFragment onNotifyProgressUpdate mediaProgress");
            setProgressbarVisibility(false);
        } else {
            if (!mIsSliderTouched) {
                updateProgress(mediaProgress);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify file error in current source.
     * @param errorType : file error type.
     */
    @Override
    public void onNotifyFileError(int errorType) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "errorType : " + errorType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_FILE_ERR_TYPE, errorType);
            mErrorType = errorType;
            MediaProgress mediaProgress = mPlaybackControlPresenter.getCurrentMediaProgress();
            if (mediaProgress != null && errorType != Constants.ErrorStatus.NO_ERROR) {
                updateProgress(mediaProgress);
                setProgressbarVisibility(false);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlaybackControlFragment onNotifyProgressUpdate mediaProgress");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_IS_ADDED_FAILED_ON_NOTIFY_FILE_ERR);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify device connection.
     * @param deviceConnectionInfo : device connection information.
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_DEVICE_CONNECTION);
        if (isAdded()) {
            SourceStateInfo sourceState = mPlaybackControlPresenter.getCurrentSourceState();
            if (sourceState != null && deviceConnectionInfo != null) {
                int currentSource = sourceState.getSourceType();
                int connectedDevice = deviceConnectionInfo.getSourceType();
                int connectionStatus = deviceConnectionInfo.getConnectionStatus();
                TraceLog.log(Log.INFO, TAG, "connectedDevice : " + connectedDevice);
                TraceLog.log(Log.INFO, TAG, "connectionStatus : " + connectionStatus);
                TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
                mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_DEV_CONN_CONNECTED_DEV_CONN_STATUS_CRNT_SRC,
                        new Integer[]{connectedDevice, connectionStatus, currentSource});
                if (currentSource == connectedDevice) {
                    if (Constants.ConnectionStatus.CONNECTED != connectionStatus) {
                        setProgressbarVisibility(false);
                        updatePlayStatus(Constants.PlayStatus.PAUSE);
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlaybackControlFragment onNotifyDeviceConnection sourceState");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_DEV_CONN);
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_TRACK_CHANGE);
        if (isAdded()) {
            mIsSliderTouched = false;
            TraceLog.log(Log.INFO, TAG, " TrackInfo" + trackInfo);
            boolean isMediaTypeMusic = isMediaTypeMusic(trackInfo);
            TraceLog.log(Log.INFO, TAG, " onNotifyTrackChange isMediaTypeMusic:"
                    + isMediaTypeMusic + "mIsMediaTypeMusic:" + mIsMediaTypeMusic);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_TRACK_CHANGE_MEDIA_TYPE,
                    "mIsMediaTypeMusic:" + mIsMediaTypeMusic);
            if (isMediaTypeMusic != mIsMediaTypeMusic) {
                updateIpodControls(isMediaTypeMusic);
            } else {
                TraceLog.log(Log.INFO, TAG, "same media type is playing");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_TRACK_CHANGE_SAME_MEDIA_TYPE);
            }
            loadTrackInfo(trackInfo);
            if (trackInfo != null) {
                TraceLog.log(Log.INFO, TAG, "TrackInfo not null");
                mIsProgressVisible = trackInfo.getIsProgressbarVisible();
                TraceLog.log(Log.INFO, TAG, "TrackInfo" + mIsProgressVisible);
            }
            updateProgressbar();
            //release the fast forward/rewind action
            int deviceType = getCurrentDeviceType();
            if (deviceType != Constants.DeviceType.IPOD && (mPlaybackControlPresenter
                    .getCurrentSourceState().getSourceType() != Constants.SourceType.BTA)) {
                TraceLog.log(Log.INFO, TAG, "connected device is not iPod"
                        + deviceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_TRK_CHNG_SRC_TYPE,
                        deviceType);
                if (mTouched) {
                    mTouched = false;
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_TRK_CHNG_CONN_DEVICE_IPOD);
            }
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
            updateShuffleStatus(shuffleStatus);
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
            updateRepeatStatus(repeatStatus);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_REPEAT_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source state changes
     * @param sourceStateInfo : source state info
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_SOURCE_STATE);
        TraceLog.log(Log.INFO, TAG, "source state change : ");
        if (isAdded()) {
            // CACDF-31401, fix to avoid unwanted SourceStateChange notification changes
            if (sourceStateInfo != null && MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                updateView();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify indexing status.
     * @param indexingStatus : indexing status.
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            TrackInfo mediaTrackInfo = mPlaybackControlPresenter.getCurrentTrackInfo();
            if (indexingStatus != null && mediaTrackInfo != null) {
                updateIndexingStatus(indexingStatus.getIndexingProgress());
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_NOTIFY_INDEXING_STATUS,
                        "onNotifyIndexingStatus:" + indexingStatus.getIndexingProgress());
                int screenSize = getScreenSize();
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    checkSourceAndUpdateTrackNumber(mediaTrackInfo.getCurrentTrack(),
                            mediaTrackInfo.getTotalTrack(), indexingStatus.getCount());
                } else {
                    TraceLog.log(Log.INFO, TAG, "onNotifyIndexingStatus screenSize is not "
                            + "eight point four " + screenSize);
                }
            } else {
                TraceLog.log(TAG, "indexingStatusObj is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlaybackControlFragment onNotifyIndexingStatus indexingStatus");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_FAILED_TO_ADD_ON_NOTIFY_INDEXING_STATUS);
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_TUNE_KNOB_SCROLL_LEFT,
                isPlaybackControlFragmentActive());
        TraceLog.log(Log.INFO, TAG, "PlaybackControl Tune left");
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (isAdded() && isPlaybackControlFragmentActive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_TUNE_KNOB_SKIP_PREV);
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_TUNE_KNOB_SCROLL_RIGHT,
                isPlaybackControlFragmentActive());
        TraceLog.log(Log.INFO, TAG, "PlaybackControl Tune Right");
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (isAdded() && isPlaybackControlFragmentActive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_TUNE_KNOB_SKIP_NEXT);
                mPlaybackControlPresenter.skip(Constants.SkipDirection.NEXT, stepSize);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Meyhod to check BT metadata is null or not.
     * @param trackInfo : Track info object.
     * @return boolean : BT Metadata status.
     */
    private boolean getBtMetaDataStatus(TrackInfo trackInfo) {
        TraceLog.entryLog();
        boolean metaDataStatus = false;
        if (trackInfo != null) {
            MediaMetaData mediaMetaData = trackInfo.getMediaMetaData();
            if (mediaMetaData != null) {
                String artistName = mediaMetaData.getArtist();
                String albumName = mediaMetaData.getAlbumName();
                String albumSongName = mediaMetaData.getAlbumSongName();
                String composerName = mediaMetaData.getComposer();
                String genreName = mediaMetaData.getGenre();
                String year = mediaMetaData.getYear();
                metaDataStatus = (artistName == null || artistName.isEmpty()
                        || artistName.equals(MediaConstants.UNKNOWN_METADATA)) && (albumName == null
                        || albumName.isEmpty()
                        || albumName.equals(MediaConstants.UNKNOWN_METADATA)) && (albumSongName == null
                        || albumSongName.isEmpty()
                        || albumSongName.equals(MediaConstants.UNKNOWN_METADATA)) && (composerName == null
                        || composerName.isEmpty()
                        || composerName.equals(MediaConstants.UNKNOWN_METADATA)) && (genreName == null
                        || genreName.isEmpty()
                        || genreName.equals(MediaConstants.UNKNOWN_METADATA)) && (year == null || year.isEmpty()
                        || year.equals(MediaConstants.UNKNOWN_METADATA));
                TraceLog.log(Log.INFO, TAG, "getBtMetaDataStatus:" + metaDataStatus);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_GET_BT_METADATA_STATUS, metaDataStatus);
            }
        }
        TraceLog.exitLog();
        return metaDataStatus;
    }

    /**
     *  @brief Function to check source and update the track number.
     *  @param currentTrack : currentTrack
     *  @param totalTrack : totalTrack
     *  @param count : count
     */
    private void checkSourceAndUpdateTrackNumber(int currentTrack, int totalTrack, int count) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDT_TRK_NO,
                "ct" + currentTrack + " count: " + count + "totalTrack" + totalTrack);
        SourceStateInfo currentSourceState = mPlaybackControlPresenter.getCurrentSourceState();
        if (currentSourceState != null) {
            int sourceType = currentSourceState.getSourceType();
            if (sourceType == Constants.SourceType.BTA || isIdevicePlaying()) {
                updateTrackNumber(currentTrack, totalTrack);
            } else {
                updateTrackNumber(currentTrack, count);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update the track number.
     * @param currentTrack : current track information.
     * @param totalTrack : total track information.
     */
    private void updateTrackNumber(int currentTrack, int totalTrack) {
        TraceLog.entryLog();
        // Set current and total track information
        if ((currentTrack <= Constants.DEFAULT_INT_VALUE_ZERO) || (totalTrack <= Constants.DEFAULT_INT_VALUE_ZERO)) {
            TraceLog.log(Log.INFO, TAG, "updateTrackNumber:trackNumberInfo is invalid: ");
            mTrackInfo.setVisibility(View.GONE);
        } else {
            String trackNumberFormat = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_total_song_count);
            String trackNumberInfo = String.format(trackNumberFormat, currentTrack, totalTrack);
            TraceLog.log(Log.INFO, TAG, "trackNumberInfo : " + trackNumberInfo);
            mTrackInfo.setVisibility(View.VISIBLE);
            mTrackInfo.setText(trackNumberInfo);
        }
        TraceLog.log(Log.INFO, TAG, "currentTrack: " + currentTrack);
        TraceLog.log(Log.INFO, TAG, "totalTrack: " + totalTrack);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_NUM_CRNT_TRACK, currentTrack);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_NUM_TOTAL_TRACK, totalTrack);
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
     * @brief get screen size
     */
    private int getScreenSize() {
        TraceLog.entryLog();
        int screenSize = mScreenResolution.getScreenSize();
        TraceLog.log(Log.INFO, TAG, "screenSize : " + screenSize);
        TraceLog.exitLog();
        return screenSize;
    }


    /**
     * @brief Method call to show popup while indexing not complete
     */
    private void showIndexingProgressPopup() {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SHOW_INDX_PRG_POPUP);
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        int sourceType = mPlaybackControlPresenter.getCurrentSourceState().getSourceType();
        TraceLog.log(Log.INFO, TAG, "CURRENT SOURCE TYPE :" + sourceType);
        mediaPopupInfo.setPopupTitle(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_title_browse));
        mediaPopupInfo.setPopupMessage(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_body_browse));
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.DEFAULT_TIMEOUT);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.BROWSE_LOADING);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.ONE_BUTTON);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_ok)});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SHOW_INDEXING_PROGRESS_POPUP_ID, popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id.
             * @param buttonId : button Id.
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SHOW_INDEXING_PROGRESS_POPUP_ID_BTN_ID,
                        new Integer[]{popupId, buttonId});
                if (popupId == MediaConstants.MediaPopupId.BROWSE_LOADING) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.SINGLE_BUTTON) {
                        TraceLog.log(Log.INFO, TAG, "OK button pressed");
                        mLogUtility.warn(MediaHmiLogIds
                                .MEDIA_HMI_PL_CNTRL_FRAG_SHOW_INDEXING_PROGRESS_POPUP_OK_BUTTON_PRESSED);
                    }
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BROWSE_LOADING);
                }
                TraceLog.exitLog();
            }
        });
    }

    /**
     * @brief Seek bar progress changed callback.
     * @param seekBar : object of SeekBar.
     * @param seekTime : seek time.
     * @param fromUser : from user state.
     */
    @Override
    public void onProgressChanged(SeekBar seekBar, int seekTime, boolean fromUser) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "seekTime : " + seekTime);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_PROGRESS_CHNGD_SEEK_TIME, seekTime);
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            mSeekBar.setProgress(mLastSeekProgress);
            if (mIsSliderTouched) {
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            }
        } else {
            mLastSeekProgress = seekTime;
        }
        if (fromUser) {
            setProgressBarLayout(mLastSeekProgress, seekBar.getMax());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Seek bar progress touch tracking start.
     * @param seekBar : object of SeekBar.
     */
    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        TraceLog.entryLog();
        mIsSliderTouched = true;
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Seek bar progress touch tracking stop.
     * @param seekBar : object of SeekBar.
     */
    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        TraceLog.entryLog();
        if (mIsSliderTouched) {
            mIsSliderTouched = false;
        }
        int seekTime = (int) TimeUnit.SECONDS.toMillis(seekBar.getProgress());
        TraceLog.log(Log.INFO, TAG, "jumpToPosition : " + seekTime);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_STOP_TRKING_TOUCH_JUMP_TO_POSITION, seekTime);
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            mSeekBar.setProgress(mLastSeekProgress);
        } else {
            mPlaybackControlPresenter.jumpToPosition(seekTime);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting touch listeners of the class.
     * @param view : object of View.
     * @param motionEvent : motion event.
     */
    public void touchEventHandler(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        if (isIdevicePlaying()) {
            handleTouchForIdevice(view, motionEvent);
        } else {
            handleTouchForOtherDevice(view, motionEvent);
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
        int playStatus = mPlaybackControlPresenter.getCurrentPlayStatus();
        updatePlayStatus(playStatus);
        TrackInfo trackInfo = mPlaybackControlPresenter.getCurrentTrackInfo();
        loadTrackInfo(trackInfo);
        SourceStateInfo currentSourceState = mPlaybackControlPresenter.getCurrentSourceState();
        if (currentSourceState != null) {
            int sourceType = currentSourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, " updateView  :sourceType " + sourceType);
            updatePlayControls(sourceType, trackInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update play controls for usb.
     * @param sourceType : source type.
     * @param trackInfo : TrackInfo obj.
     */
    private void updatePlayControls(int sourceType, TrackInfo trackInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PLAY_CONTROLS, sourceType);
        TraceLog.log(Log.INFO, TAG, "updatePlayControls" + mIsMediaTypeMusic);
        int deviceType = mPlaybackControlPresenter.getConnectedDeviceType(sourceType);
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
            case Constants.SourceType.BTA:
            case Constants.SourceType.CP_PROJECTION:
            case Constants.SourceType.AA_PROJECTION:
            case Constants.SourceType.CL_PROJECTION:
                if (sourceType == Constants.SourceType.BTA
                        || (deviceType == Constants.DeviceType.MTP
                        || deviceType == Constants.DeviceType.IPOD
                        || deviceType == Constants.DeviceType.MSC)) {
                    boolean isMediaTypeMusic = isMediaTypeMusic(trackInfo);
                    if (mIsMediaTypeMusic != isMediaTypeMusic) {
                        updateIpodControls(isMediaTypeMusic);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "updatePlayControls same media type");
                    }
                    mSeekBar.setEnabled(true);
                    MediaIndexingStatus indexingStatusObj = mPlaybackControlPresenter
                            .getIndexingStatus();
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_INDX_OBJ);
                    if (indexingStatusObj != null) {
                        int indexingStatus = indexingStatusObj.getIndexingProgress();
                        updateIndexingStatus(indexingStatus);
                        updateProgressbar();
                    } else {
                        TraceLog.log(TAG, "indexingStatusObj is null");
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "indexingStatusObj");
                    }
                } else {
                    if (deviceType != Constants.DeviceType.NONE) {
                        //Update play controls for projection
                        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
                        int shuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
                        updateProgressbar();
                        if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP) {
                            shuffleStatus = mPlaybackControlPresenter.getShuffleStatus();
                            repeatStatus = mPlaybackControlPresenter.getRepeatStatus();
                        }
                        updateShuffleStatus(shuffleStatus);
                        updateRepeatStatus(repeatStatus);
                        mSeekBar.setEnabled(false);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Invalid device type");
                    }
                }
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Source not handled" + sourceType);
                break;
        }
    }

    /**
     * @brief method to update indexing Status.
     */
    private void updateIndexingStatus(int indexingStatus) {
        TraceLog.entryLog();
        int shuffleStatus;
        int repeatStatus;
        TraceLog.log(Log.INFO, TAG, "updateIndexingStatus mIsMediaTypeMusic : "
                + mIsMediaTypeMusic);
        TraceLog.log(Log.INFO, TAG, "updateIndexingStatus indexingStatus : " + indexingStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_INDEXING_STATUS, indexingStatus);
        SourceStateInfo currentSourceState = mPlaybackControlPresenter.getCurrentSourceState();
        if ((indexingStatus != Constants.IndexingStatus.COMPLETED)
                && (Constants.SourceType.BTA != currentSourceState.getSourceType())) {
            shuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
            repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        } else {
            shuffleStatus = mPlaybackControlPresenter.getShuffleStatus();
            repeatStatus = mPlaybackControlPresenter.getRepeatStatus();
        }
        updateShuffleStatus(shuffleStatus);
        updateRepeatStatus(repeatStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_INDEXING_STATUS_MED_TYPE,
                "mIsMediaTypeMusic: " + mIsMediaTypeMusic);
        TraceLog.exitLog();
    }

    /**
     * @brief method to check the possibility to display seek bar.
     */
    private void updateProgressbar() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_PROGRESS_BAR);
        //Check whether current source supports progress bar
        if (checkProgressbarAvailability()) {
            MediaProgress mediaProgress = mPlaybackControlPresenter.getCurrentMediaProgress();
            SourceStateInfo currentSourceState = mPlaybackControlPresenter.getCurrentSourceState();
            if (mediaProgress == null || ((currentSourceState != null)
                    && Constants.SourceType.BTA == currentSourceState.getSourceType()
                    && (mediaProgress.getElapsedTime() < MediaConstants.CONST_ZERO
                    || mediaProgress.getTotalTime() <= MediaConstants.CONST_ZERO))) {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlaybackControlFragment updateProgressbar mediaProgress");
                setProgressbarVisibility(false);
            } else {
                updateProgress(mediaProgress);
            }
        } else {
            setProgressbarVisibility(false);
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
        if (drawable != null) {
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

            int screenSize = getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                String appendTimeFormatted = new StringBuilder("/").append(totalTimeFormatted).toString();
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
            TraceLog.log(Log.INFO, TAG, "clearProgressBarLayout:Set current and total track information");
            // Set current and total track information
            TrackInfo trackInfo = mPlaybackControlPresenter.getCurrentTrackInfo();
            int screenSize = getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mTrackInfo.setText(MediaConstants.EMPTY_STRING);
                if (trackInfo != null) {
                    TraceLog.log(Log.INFO, TAG, "trackInfo : " + trackInfo.toString());
                    updateTrackNumber(trackInfo.getCurrentTrack(), trackInfo.getTotalTrack());
                } else {
                    updateTrackNumber(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
                }

            } else {
                TraceLog.log(Log.INFO, TAG, "clearProgressBarLayout screenSize is not eight point four " + screenSize);
            }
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
        String timeFormat = sTimeformatNonzero;
        String ms = String.format(Locale.ENGLISH, timeFormat, hours,
                minutes, sec - TimeUnit.MINUTES.toSeconds(TimeUnit.SECONDS.toMinutes(sec)));
        TraceLog.exitLog();
        return ms;
    }

    /**
     * @brief Method to check current source supports progress bar.
     */
    private boolean checkProgressbarAvailability() {
        TraceLog.entryLog();
        boolean isAvailable = false;
        SourceStateInfo sourceState = mPlaybackControlPresenter.getCurrentSourceState();
        int deviceType;
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            int connectionStatus = mPlaybackControlPresenter.getConnectionStatus(currentSource);
            deviceType = mPlaybackControlPresenter.getConnectedDeviceType(currentSource);
            if ((Constants.ConnectionStatus.CONNECTED == connectionStatus) && (Constants.ErrorStatus
                    .NO_ERROR == mPlaybackControlPresenter.getErrorStatus())) {
                TraceLog.log(Log.INFO, TAG, "Device connected:");
                isAvailable = true;
                if (Constants.SourceType.BTA == currentSource) {
                    mSeekBar.getThumb().mutate().setAlpha(MediaConstants.CONST_ALPHA_MIN);
                    mBlockSeekbar = true;
                } else {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        if (mIsProgressVisible) {
                            isAvailable = true;
                        } else {
                            isAvailable = false;
                        }
                    }
                    mSeekBar.getThumb().mutate().setAlpha(MediaConstants.CONST_ALPHA_MAX);
                    mBlockSeekbar = false;
                }
            }
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_CHECK_PROGRESS_BAR_AVAILABILITY, isAvailable);
        return isAvailable;
    }

    /**
     * @brief Method to determine seek/skip direction.
     * @param view : to get component Id.
     * @param isSeek : to identify Seek/Skip.
     */
    private int findAction(View view, boolean isSeek) {
        TraceLog.entryLog();
        int skipDirection = MediaConstants.CONST_ZERO;
        int seekDirection = MediaConstants.CONST_ZERO;
        int currentAction;
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_next_button) {
            skipDirection = Constants.SkipDirection.NEXT;
            seekDirection = Constants.SeekDirection.FAST_FORWARD;

        } else if (viewId == R.id.linear_layout_prev_button) {
            skipDirection = Constants.SkipDirection.PREV;
            seekDirection = Constants.SeekDirection.FAST_REWIND;

        } else {
            TraceLog.log(Log.INFO, TAG, "No action to be done");
        }
        if (isSeek) {
            currentAction = seekDirection;
        } else {
            currentAction = skipDirection;
        }
        TraceLog.exitLog();
        return currentAction;
    }

    /**
     * @brief Method for Update shuffle status.
     * @param shuffleStatus : shuffle status information.
     */
    private void updateShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateShuffleStatus shuffleStatus : " + shuffleStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_SHUFFLE_STATUS, shuffleStatus);
        stopShuffleStatusTimer();
        Drawable drawable;
        mShuffleLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
        switch (shuffleStatus) {
            case Constants.ShuffleStatus.SHUFFLE_OFF:
                // Display player shuffle image when OFF from external apk
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_shuffle_selector_80);
                mShuffleLinearLayout.setSelected(false);
                mShuffleLinearLayout.setEnabled(true);
                break;
            case Constants.ShuffleStatus.SHUFFLE_ON:
                // Display player shuffle image when ON from external apk
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_shuffle_selected_80);
                mShuffleLinearLayout.setSelected(true);
                break;
            case Constants.ShuffleStatus.NOT_SUPPORTED:
            default:
                mShuffleLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                // Display player shuffle image when disabled from external apk
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_shuffle_disabled_80);
                mShuffleLinearLayout.setSelected(false);
                mShuffleLinearLayout.setEnabled(true);
                break;
        }
        mShuffleButton.setImageDrawable(drawable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for Update repeat status.
     * @param repeatStatus : repeat status information.
     */
    private void updateRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateRepeatStatus repeatStatus : " + repeatStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_REPEAT_STATUS, repeatStatus);
        stopRepeatStatusTimer();
        Drawable drawable;
        mRepeatLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
        switch (repeatStatus) {
            case Constants.RepeatStatus.REPEAT_ONE:
                // Display repeat image when status is 1 from external apk
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_repeat_1_80);
                mRepeatLinearLayout.setSelected(true);
                break;
            case Constants.RepeatStatus.REPEAT_ALL:
                // Display repeat image when status is 2 from external apk
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_repeat_all_80);
                mRepeatLinearLayout.setSelected(true);
                break;
            case Constants.RepeatStatus.REPEAT_OFF:
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_repeat_none_80);
                mRepeatLinearLayout.setSelected(false);
                mRepeatLinearLayout.setEnabled(true);
                break;
            case Constants.RepeatStatus.NOT_SUPPORTED:
            default:
                // Display default repeat image from external apk
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_repeat_disabled_80);
                mRepeatLinearLayout.setSelected(false);
                mRepeatLinearLayout.setEnabled(true);
                mRepeatLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                TraceLog.log(Log.INFO, TAG, "Default :RepeatStatus OFF");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_REPEAT_STATUS_DEFAULT_OFF);
                break;
        }
        mRepeatButton.setImageDrawable(drawable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for Update new ipod controls.
     * @param isMediaTypeMusic : current media type status.
     */
    private void updateIpodControls(boolean isMediaTypeMusic) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " updateIpodControls updated " + isMediaTypeMusic);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_UPDATE_IPOD_CNTRL,
                "updateIpodControls updated " + isMediaTypeMusic);
        int viewVisibility = View.INVISIBLE;
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
            viewVisibility = View.GONE;
        } else {
            TraceLog.log(Log.INFO, TAG, " viewVisibility not updated ");
        }
        mIsMediaTypeMusic = isMediaTypeMusic;
        if (mIsMediaTypeMusic) {
            mRewindLinearLayout.setVisibility(viewVisibility);
            mRewindButton.setVisibility(viewVisibility);
            mForwardLinearLayout.setVisibility(viewVisibility);
            mForwardButton.setVisibility(viewVisibility);

            mShuffleLinearLayout.setVisibility(View.VISIBLE);
            mShuffleButton.setVisibility(View.VISIBLE);
            mRepeatLinearLayout.setVisibility(View.VISIBLE);
            mRepeatButton.setVisibility(View.VISIBLE);
        } else {
            mShuffleLinearLayout.setVisibility(viewVisibility);
            mShuffleButton.setVisibility(viewVisibility);
            mRepeatLinearLayout.setVisibility(viewVisibility);
            mRepeatButton.setVisibility(viewVisibility);

            mRewindLinearLayout.setVisibility(View.VISIBLE);
            mRewindButton.setVisibility(View.VISIBLE);
            mForwardLinearLayout.setVisibility(View.VISIBLE);
            mForwardButton.setVisibility(View.VISIBLE);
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
        if (repeatStatus != Constants.RepeatStatus.NOT_SUPPORTED) {
            repeatStatus = getNextRepeatStatus(repeatStatus);
            if (!mIsRepeatStatusRequested) {
                mPlaybackControlPresenter.setRepeatStatus(repeatStatus);
                startRepeatStatusTimer();
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_REPEAT_STATUS_SAME_REQUEST);
            }
        } else {
            //Play CONF2 since repeat setting is not possible
            handleDisabledViewClick();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get new repeat status from current repeat status
     * @return int : new repeat status
     */
    private int getNextRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        switch (repeatStatus) {
            case Constants.RepeatStatus.REPEAT_ONE:
                repeatStatus = Constants.RepeatStatus.REPEAT_ALL;
                break;
            case Constants.RepeatStatus.REPEAT_ALL:
                repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
                break;
            case Constants.RepeatStatus.REPEAT_OFF:
                repeatStatus = Constants.RepeatStatus.REPEAT_ONE;
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "invalid repeatStatus : " + repeatStatus);
                break;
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
        int shuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
        MediaIndexingStatus indexingStatusObj = mPlaybackControlPresenter.getIndexingStatus();
        int sourceType = mPlaybackControlPresenter.getCurrentSourceState().getSourceType();
        int deviceType = mPlaybackControlPresenter.getConnectedDeviceType(sourceType);
        if (sourceType == Constants.SourceType.BTA || (deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP)) {
            shuffleStatus = mPlaybackControlPresenter.getShuffleStatus();
        } else if (indexingStatusObj != null) {
            int indexingStatus = indexingStatusObj.getIndexingProgress();
            if (indexingStatus == Constants.IndexingStatus.COMPLETED) {
                shuffleStatus = mPlaybackControlPresenter.getShuffleStatus();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "ShuffleStatus default");
        }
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
        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        int sourceType = mPlaybackControlPresenter.getCurrentSourceState().getSourceType();
        int deviceType = mPlaybackControlPresenter.getConnectedDeviceType(sourceType);
        MediaIndexingStatus indexingStatusObj = mPlaybackControlPresenter.getIndexingStatus();
        if (sourceType == Constants.SourceType.BTA || (deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP)) {
            repeatStatus = mPlaybackControlPresenter.getRepeatStatus();
        } else if (indexingStatusObj != null) {
            int indexingStatus = indexingStatusObj.getIndexingProgress();
            if (indexingStatus == Constants.IndexingStatus.COMPLETED) {
                repeatStatus = mPlaybackControlPresenter.getRepeatStatus();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "RepeatStatus default");
        }
        TraceLog.log(Log.INFO, TAG, "getRepeatStatus repeatStatus : " + repeatStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_GET_REPEAT_STATUS, repeatStatus);
        TraceLog.exitLog();
        return repeatStatus;
    }


    /**
     * @brief Method called  to start the shuffle Status Timer
     */
    private void startShuffleStatusTimer() {
        TraceLog.entryLog();
        mIsShuffleStatusRequested = true;
        mShuffleDelayHandler.removeCallbacks(mShuffleStatusWait);
        mShuffleDelayHandler.postDelayed(mShuffleStatusWait, REPEAT_SHUFFLE_STATUS_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called  to start the repeat Status Timer
     */
    private void startRepeatStatusTimer() {
        TraceLog.entryLog();
        mIsRepeatStatusRequested = true;
        mRepeatDelayHandler.removeCallbacks(mRepeatStatusWait);
        mRepeatDelayHandler.postDelayed(mRepeatStatusWait, REPEAT_SHUFFLE_STATUS_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called  to stop the repeat Status Timer
     */
    private void stopRepeatStatusTimer() {
        TraceLog.entryLog();
        mIsRepeatStatusRequested = false;
        mRepeatDelayHandler.removeCallbacks(mRepeatStatusWait);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called  to stop the shuffle Status Timer
     */
    private void stopShuffleStatusTimer() {
        TraceLog.entryLog();
        mIsShuffleStatusRequested = false;
        mShuffleDelayHandler.removeCallbacks(mShuffleStatusWait);
        TraceLog.exitLog();
    }

    /**
     *  @brief  Method to get current track info
     *  @param trackInfo : TrackInfo
     */
    private void loadTrackInfo(TrackInfo trackInfo) {
        TraceLog.entryLog();
        int screenSize = getScreenSize();
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            SourceStateInfo sourceState = mPlaybackControlPresenter.getCurrentSourceState();
            int currentSource = mPlaybackControlPresenter.getCurrentSourceState().getSourceType();
            int connectionStatus = mPlaybackControlPresenter.getConnectionStatus(currentSource);
            TraceLog.log(Log.INFO, TAG, "trackInfo" + trackInfo);
            TraceLog.log(Log.INFO, TAG, "connectionStatus : " + connectionStatus);
            if (sourceState != null) {
                if (connectionStatus != Constants.ConnectionStatus.CONNECTED
                        || currentSource == Constants.SourceType.AUX) {
                    mTrackInfo.setVisibility(View.INVISIBLE);
                } else {
                    int fileError = mPlaybackControlPresenter.getErrorStatus();
                    TraceLog.log(Log.INFO, TAG, "fileError type : " + fileError);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_LOAD_TRK_INFO_FILE_ERR_TYPE, fileError);
                    if (fileError == Constants.ErrorStatus.NO_ERROR) {
                        if (sourceState.getSourceType() == Constants.SourceType.BTA) {
                            if (getBtMetaDataStatus(trackInfo)) {
                                if (trackInfo != null) {
                                    updateTrackNumber(trackInfo.getCurrentTrack(), trackInfo.getTotalTrack());
                                } else {
                                    TraceLog.log(Log.WARN, TAG, "loadTrackInfo:trackInfo is null");
                                    updateTrackNumber(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
                                }
                            }
                        }
                    }
                    if (trackInfo == null || trackInfo.getMediaMetaData() == null) {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MetadataFragment loadTrackInfo trackInfo");
                    } else {
                        updateTrackNumber(trackInfo.getCurrentTrack(), trackInfo.getTotalTrack());
                    }
                }
            }
        }
        if (trackInfo != null) {
            mIsProgressVisible = trackInfo.getIsProgressbarVisible();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get iDevice playing status
     * @return boolean : iDevice playing status
     */
    private boolean isIdevicePlaying() {
        TraceLog.entryLog();
        int deviceType = getCurrentDeviceType();
        TraceLog.exitLog();
        return (deviceType == Constants.DeviceType.IPOD
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP);
    }

    /**
     * @brief Method to handle touch for devices except iDevice
     * @param view : object of View.
     * @param motionEvent : motion event.
     */
    private void handleTouchForOtherDevice(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        if (view != null && motionEvent != null) {
            int viewId = view.getId();
            if (viewId == R.id.linear_layout_next_button
                    || viewId == R.id.linear_layout_prev_button) {
                handleNextPrevTouch(view, motionEvent);
            } else {
                if (motionEvent.getAction() == MotionEvent.ACTION_UP) {
                    handleOnClick(view);
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "view or motionEvent is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle touch for iDevice
     * @param view : object of View.
     * @param motionEvent : motion event.
     */
    private void handleTouchForIdevice(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        if (view != null && motionEvent != null) {
            int viewId = view.getId();
            int pressAction = MediaConstants.ITEM_INVALID;
            switch (motionEvent.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    pressAction = Constants.KEY_PRESS_DOWN;
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    pressAction = Constants.KEY_PRESS_RELEASE;
                    break;
                default:
                    break;
            }
            if (pressAction != MediaConstants.ITEM_INVALID) {
                int deviceType = getCurrentDeviceType();
                if (viewId == R.id.linear_layout_next_button) {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        handleNextPrevTouch(view, motionEvent);
                    } else {
                        if (mKeySenseMuteStatus != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                            mPlaybackControlPresenter.nextPressAction(pressAction);
                        } else {
                            if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                            }
                        }
                    }
                } else if (viewId == R.id.linear_layout_prev_button) {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        handleNextPrevTouch(view, motionEvent);
                    } else {
                        if (mKeySenseMuteStatus != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                            mPlaybackControlPresenter.previousPressAction(pressAction);
                        } else {
                            if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                            }
                        }
                    }
                } else if (viewId == R.id.linear_layout_playpause_button) {
                    handleIdevicePlayPauseOnTouch(pressAction);
                } else if (viewId == R.id.linear_layout_shuffle_button) {
                    handleIdeviceShuffleOnTouch(pressAction);
                } else if (viewId == R.id.linear_layout_repeat_button) {
                    handleIdeviceRepeatOnTouch(pressAction);
                } else if (viewId == R.id.linear_layout_rewind_button) {
                    handleForwardRewindTouch(view, Constants.SkipDirection.REWIND, pressAction);
                } else if (viewId == R.id.linear_layout_forward_button) {
                    handleForwardRewindTouch(view, Constants.SkipDirection.FORWARD, pressAction);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid viewId");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid pressAction");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "view or motionEvent is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle iDevice play/pause on touch.
     * @param pressAction : pressAction.
     */
    private void handleIdevicePlayPauseOnTouch(int pressAction) {
        TraceLog.entryLog();
        if (mKeySenseMuteStatus != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            if (pressAction == Constants.KEY_PRESS_DOWN) {
                mPlayStatusOnTouch = mPlaybackControlPresenter.getCurrentPlayStatus();
            }
            TraceLog.log(Log.INFO, TAG, "mPlayStatusOnTouch : " + mPlayStatusOnTouch);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_CRNT_PLAY_STATUS,
                    mPlayStatusOnTouch);
            if (Constants.PlayStatus.PLAY == mPlayStatusOnTouch) {
                TraceLog.log(Log.INFO, TAG, "pause");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_PAUSE);
                mPlaybackControlPresenter.pausePressAction(pressAction);
            } else {
                TraceLog.log(Log.INFO, TAG, "play");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_PLAY);
                mPlaybackControlPresenter.playPressAction(pressAction);
            }
        } else {
            if (pressAction == Constants.KEY_PRESS_DOWN) {
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle iDevice repeat on touch
     * @param pressAction : pressAction
     */
    private void handleIdeviceRepeatOnTouch(int pressAction) {
        TraceLog.entryLog();
        if (pressAction == Constants.KEY_PRESS_DOWN) {
            mRepeatStatusOnTouch = getNextRepeatStatus(getRepeatStatus());
        }
        TraceLog.log(Log.INFO, TAG, "Current repeatStatus : " + mRepeatStatusOnTouch);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_REPEAT_STATUS_CRNT,
                mRepeatStatusOnTouch);
        if (mRepeatStatusOnTouch != Constants.RepeatStatus.NOT_SUPPORTED) {
            mPlaybackControlPresenter.setRepeatStatusPressAction(mRepeatStatusOnTouch, pressAction);
        } else {
            if (pressAction == Constants.KEY_PRESS_RELEASE) {
                //Play CONF2 since repeat setting is not possible
                handleDisabledViewClick();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle iDevice shuffle on touch.
     * @param pressAction : pressAction.
     */
    private void handleIdeviceShuffleOnTouch(int pressAction) {
        TraceLog.entryLog();
        if (pressAction == Constants.KEY_PRESS_DOWN) {
            mShuffleStatusOnTouch = getNewShuffleStatus(getShuffleStatus());
        }
        TraceLog.log(Log.INFO, TAG, "mShuffleStatusOnTouch : " + mShuffleStatusOnTouch);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_CRNT_SHUFFLE_STATUS, mShuffleStatusOnTouch);
        if (mShuffleStatusOnTouch != Constants.ShuffleStatus.NOT_SUPPORTED) {
            mPlaybackControlPresenter.setShuffleStatusPressAction(mShuffleStatusOnTouch, pressAction);
        } else {
            if (pressAction == Constants.KEY_PRESS_RELEASE) {
                //Play CONF2 since shuffle setting is not possible
                handleDisabledViewClick();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Next/Prev touch for devices other than iDevice
     * @param view : object of View.
     * @param motionEvent : motion event.
     */
    private void handleNextPrevTouch(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "handleNextPrevTouch mKeySenseMuteStatus: " + mKeySenseMuteStatus);
        if (view != null) {
            view.setSoundEffectsEnabled(false);
            if (mKeySenseMuteStatus != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                final Runnable mAction = () -> {
                    if (mTouched) {
                        TraceLog.log(Log.INFO, TAG, "Seek Start");
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_TOUCH_RUNNABLE_SEEK_START);
                        mFastSeekTouch = true;
                        mPlaybackControlPresenter
                                .seekMedia(new SeekInfo(Constants.SeekStatus.SEEK_START,
                                        findAction(view, true)));
                    }
                };
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_1);
                        mTouched = true;
                        mFastSeekTouch = false;
                        mHandlerInstance.postDelayed(mAction, MediaConstants.HANDLER_DELAY);
                        break;
                    case MotionEvent.ACTION_UP:
                        TraceLog.log(Log.INFO, TAG, "Released");
                        if (mTouched) {
                            mHandlerInstance.removeCallbacks(mAction, null);
                            mHandlerInstance.removeCallbacksAndMessages(null);
                            TraceLog.log(Log.INFO, TAG, "LongPress duration" + mFastSeekTouch);
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_TOUCH_LONG_PRESS_DURATION,
                                    mFastSeekTouch);
                            if (!mFastSeekTouch) {
                                TraceLog.log(Log.INFO, TAG, "SKIP");
                                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_TOUCH_SKIP);
                                if (mErrorType == Constants.ErrorStatus.FILE_READING_ERROR) {
                                    MediaPopupManager.getInstance()
                                            .hidePopup(MediaConstants.MediaPopupId.FILE_READING_ERROR);
                                }
                                mPlaybackControlPresenter.skip(findAction(view, false), MediaConstants.CONST_ONE);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "Seek Stop");
                                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_TOUCH_SEEK_STOP);
                                mFastSeekTouch = false;
                                mPlaybackControlPresenter.seekMedia(new SeekInfo(Constants.SeekStatus.SEEK_STOP,
                                        findAction(view, true)));
                            }
                        }
                        mTouched = false;
                        break;
                    case MotionEvent.ACTION_CANCEL:
                        TraceLog.log(Log.INFO, TAG, "LongPress duration" + mFastSeekTouch);
                        if (mTouched && mFastSeekTouch) {
                            mHandlerInstance.removeCallbacks(mAction, null);
                            mHandlerInstance.removeCallbacksAndMessages(null);
                            mFastSeekTouch = false;
                            mPlaybackControlPresenter.seekMedia(new SeekInfo(Constants.SeekStatus.SEEK_STOP,
                                    findAction(view, true)));
                        }
                        mTouched = false;
                        break;
                    default:
                        break;
                }
            } else {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Forward/Rewind touch for iDevices
     * @param skipDirection : seek direction
     * @param pressAction : press action
     */
    private void handleForwardRewindTouch(View view, int skipDirection, int pressAction) {
        TraceLog.entryLog();
        if (view != null) {
            view.setSoundEffectsEnabled(false);
            TraceLog.log(Log.INFO, TAG, " handleForwardRewindTouch pressAction" + pressAction);
            TraceLog.log(Log.INFO, TAG, " handleForwardRewindTouch skipDirection" + skipDirection);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_HNDL_FW_RE_TOUCH,
                    "pressAction:" + pressAction + "skipDirection" + skipDirection);
            if (pressAction == Constants.KEY_PRESS_DOWN) {
                if (mKeySenseMuteStatus != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                    playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_1);
                    mPlaybackControlPresenter.forwardRewindSkip(skipDirection);
                } else {
                    MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "handleForwardRewindTouch event not handled ");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "View is null");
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
        } else if (viewId == R.id.linear_layout_shuffle_button) {
            handleShuffleOnClick();
        } else if (viewId == R.id.linear_layout_repeat_button) {
            setRepeatStatus();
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
        if (newShuffleStatus != Constants.ShuffleStatus.NOT_SUPPORTED) {
            if (!mIsShuffleStatusRequested) {
                mPlaybackControlPresenter.setShuffleStatus(newShuffleStatus);
                startShuffleStatusTimer();
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_ON_CLICK_SET_SAME_SHUFFLE_STATUS);
            }
        } else {
            //Play CONF2 since shuffle setting is not possible
            handleDisabledViewClick();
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
     * @brief Method to handle disabled view click
     */
    private void handleDisabledViewClick() {
        playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        SourceStateInfo sourceStateInfo = mPlaybackControlPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            int sourceType = sourceStateInfo.getSourceType();
            TraceLog.log(Log.INFO, TAG, "Source type :" + sourceType);
            if (!mPlaybackControlPresenter.isProjection(sourceType)
                    && sourceType != Constants.SourceType.BTA) {
                showIndexingProgressPopup();
            } else {
                TraceLog.log(Log.INFO, TAG, "source type is projection");
            }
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
            TraceLog.log(Log.INFO, TAG, "Invalid shiffle status");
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
            TraceLog.log(Log.INFO, TAG, "Received onNotifyKeySenseMuteChanged PCF");
            mKeySenseMuteStatus = muteStatus;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current device type
     * @return int : device type
     */
    private int getCurrentDeviceType() {
        TraceLog.entryLog();
        SourceStateInfo sourceStateInfo = mPlaybackControlPresenter
                .getCurrentSourceState();
        int deviceType = Constants.DeviceType.NONE;
        if (sourceStateInfo != null) {
            deviceType = mPlaybackControlPresenter
                    .getConnectedDeviceType(sourceStateInfo.getSourceType());
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_GET_CURRENT_DEV_TYPE, deviceType);
        TraceLog.exitLog();
        return deviceType;
    }

    /**
     * @brief Method to check the current music type status
     * @param trackInfo : TrackInfo object
     * @return boolean : music type status
     */
    private boolean isMediaTypeMusic(TrackInfo trackInfo) {
        TraceLog.entryLog();
        boolean isMediaTypeMusic = true;
        if (!MediaUtils.isTenPointOneP(mContext)) {
            TraceLog.log(Log.INFO, TAG, "isMediaTypeMusic screen variant is not 10.1P");
            int currentDeviceType = getCurrentDeviceType();
            if (currentDeviceType == Constants.DeviceType.IPOD) {
                if (trackInfo != null && trackInfo.getMediaMetaData() != null) {
                    TraceLog.log(Log.INFO, TAG, " isMediaTypeMusic MediaMetaData:"
                            + trackInfo.getMediaMetaData().toString());
                    int mediaType = trackInfo.getMediaMetaData().getMediaType();
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_IS_MED_TYPE,
                            "media type:" + mediaType);
                    TraceLog.log(Log.INFO, TAG, " isMediaTypeMusic media type:" + mediaType);
                    if (mediaType == Constants.MediaType.PODCAST
                            || mediaType == Constants.MediaType.AUDIOBOOK) {
                        isMediaTypeMusic = false;
                    } else {
                        TraceLog.log(Log.INFO, TAG, "isMediaTypeMusic Not PC or AB");
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "isMediaTypeMusic trackinfo null");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "isMediaTypeMusic Not ipod device");
            }
        }
        TraceLog.log(Log.INFO, TAG, " isMediaTypeMusic status :" + isMediaTypeMusic);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_IS_MED_TYPE_MUCK,
                "status :" + isMediaTypeMusic);
        TraceLog.exitLog();
        return isMediaTypeMusic;
    }
}