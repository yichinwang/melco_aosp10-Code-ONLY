/**
 * @file        MetadataFragment.java
 * @brief       This file contains the implementation of the metadata display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media.widgets;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IStatusMessagePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.MetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.PlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.StatusMessagePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.WidgetNowPlayFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IMetadataView;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IPlaybackControlView;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IStatusMessageView;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * @brief   Implementation for MediaWidgetNowplayFragment class.
 */
public class MediaWidgetNowplayFragment extends MeaaFragment implements
        IPlaybackControlView, IMetadataView, View.OnClickListener, SeekBar.OnSeekBarChangeListener, IStatusMessageView {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * String to store artist-album format.
     */
    private static final String ARTIST_ALBUM_FORMAT = "%s - %s";

    /**
     * String to store title number format.
     */
    private static final String TITLE_INFO_FORMAT = "%s %d";

    /**
     * String to store reading-device format.
     */
    private static final String READING_DEVICE_FORMAT = "%s %s";

    /**
     * Variable to hold hour timeformat_nonzero value
     */
    private static final  String HOURS_TIME_FORMAT_NONZERO = "%02d:%02d:%02d";

    /**
     * Variable to hold minute timeformat_nonzero value
     */
    private static final String MINUTES_TIME_FORMAT_NONZERO = "%02d:%02d";

    /**
     * Variable to hold widget load track info timeout.
     */
    private  static final int WIDGET_LOAD_TRACK_INFO_DELAY = 50;

    /**
     * Variable to check view is created or not.
     */
    private boolean mIsAllViewsInitialized = false;

    /**
     * Text view to store track info.
     */
    private TextView mTrackInfo;

    /**
     * Text view to store source name.
     */
    private TextView mSourceName;

    /**
     * Text view to store song name.
     */
    private TextView mSongName;

    /**
     * Text view to store artist name.
     */
    private TextView mArtistName;

    /**
     * Text view to store album name.
     */
    private TextView mAlbumName;

    /**
     * Text view for elapsed time.
     */
    private TextView mElapsedTimeText;

    /**
     * Text view for total time.
     */
    private TextView mTotalTimeText;

    /**
     * Text view for status message.
     */
    private TextView mStatusMessage;

    /**
     * Image view to display the media source image.
     */
    private ImageView mSourceImage;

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
     * Image View to store Msp Logo.
     */
    private ImageView mMspLogo;

    /**
     * Runnable for setting Msp Logo.
     */
    private Runnable mMspLogoUiAction;

    /**
     * RelativeLayout for now playing.
     */
    private RelativeLayout mNowPlayingLayout;

    /**
     * RelativeLayout for aux.
     */
    private RelativeLayout mAuxConnectedLayout;

    /**
     * RelativeLayout for Play/Pause button.
     */
    private RelativeLayout mPlayPauseButtonLayout;

    /**
     * RelativeLayout for Next button.
     */
    private RelativeLayout mNextButtonLayout;

    /**
     * RelativeLayout for Previous button.
     */
    private RelativeLayout mPrevButtonLayout;

    /**
     * RelativeLayout for album art.
     */
    private RelativeLayout mAlbumArtLayout;

    /**
     * RelativeLayout for msp logo.
     */
    private RelativeLayout mMspLogoLayout;

    /**
     * Linear layout to store Cover/Album art.
     */
    private ImageView mAlbumArt;

    /**
     * Linear layout to store Cover/Album art.
     */
    private ImageView mAlbumArtImage;

    /**
     * View to store Get Started button
     */
    private LinearLayout mGetStartedButton;

    /**
     * Variable to store context
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Seek bar object.
     */
    private SeekBar mSeekBar;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * RelativeLayout to handle play controls visibility
     */
    private RelativeLayout mPlayControlLayout;

    /**
     * RelativeLayout to switch between source and widget now play screen
     */
    private RelativeLayout mSwitchNextPageLayout;

    /**
     * LinearLayout to switch to source widget screen
     */
    private LinearLayout mSourceSelectionLayout;

    /**
     * Interface of PlaybackControlPresenter.
     */
    private IPlaybackControlPresenter mPlaybackControlPresenter;

    /**
     * Interface for metadata presenter implementation.
     */
    private IMetadataPresenter mMetadataPresenter;

    /**
     * Interface for status message presenter implementation.
     */
    private IStatusMessagePresenter mStatusMessagePresenter;

    /**
     * To block the seek bar touch if position jumping not possible.
     */
    private boolean mBlockSeekbar = false;

    /**
     * To identify the long press.
     */
    private boolean mTouched = false;

    /**
     * To hold the time when touch detected.
     */
    private long mTouchTime;

    /**
     * Handler for touch event.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * Variable to store progressbar visibility status.
     */
    private boolean mIsProgressVisible = true;

    /**
     * Variable to store mPlayPauseEnabled enable status.
     */
    private boolean mPlayPauseEnabled = false;

    /**
     * Variable to store play status when get touch action down.
     */
    private int mPlayStatusOnTouch = MediaConstants.ITEM_INVALID;

    /**
     * Variable to store Container width
     */

    private int mContainerWidth = MediaConstants.ITEM_INVALID;

    /**
     * Variable to store Container Height
     */

    private int mContainerHeight = MediaConstants.ITEM_INVALID;

    /**
     * Variable to store play status when get touch action down.
     */
    private int mKeySenseMuteStatus = Constants.MuteState.OFF;

    /**
     * Variable to store play pause button availability.
     */
    private boolean mPlayPauseAvailable = false;

    /**
     * Variable to store next button availability.
     */
    private boolean mNextAvailable = false;

    /**
     * Variable to store previous button availability.
     */
    private boolean mPreviousAvailable = false;

    /**
     * Variable to store progressbar button availability.
     */
    private boolean mProgressBarAvailable = true;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEpf = false;

    /**
     * Variable to store screen resolution for 10.1l screen
     */
    private boolean mScreenDensityTpol = false;

    /**
     * Variable to store the default album-art loaded flag for projection sources.
     */
    private boolean mIsDefaultAlbumArtLoaded = false;

    /**
     * To block the progress updation in seek bar during slider dragging.
     */
    private boolean mIsSliderTouched = false;

    /**
     * Variable to store the track info load handler.
     */
    private final Handler mTrackInfoHandler = new Handler();

    /**
     * Runnable for setting album art.
     */
    private Runnable mAlbumArtUiAction;

    /**
     * Variable to lock album-art background thread runnable action.
     */
    private final Object mAlbumArtSyncBlock = new Object();

    /**
     * Variable to store the album-art background thread runnable.
     */
    private Runnable mAlbumArtBackgroundAction;

    /**
     * Variable to store inflated view constant.
     */
    private View mInflatedView;

    /**
     * To store last seek progress.
     */
    private int mLastSeekProgress;

    /**
     * To store coordinates of a view.
     */
    private Point mSeekStartPoint;

    /**
     * Variable to store progressbar touch status.
     */
    private boolean mTouchOutside;

    /**
     * Variable to store cover art alpha value.
     */
    private float mAlbumArtAlpha;

    /**
     * Variable to store trackInfo action runnable.
     */
    private final Runnable mTrackInfoAction = () -> {
        TrackInfo trackInfo = mMetadataPresenter.getCurrentTrackInfo();
        loadTrackInfo(trackInfo);
    };

    /**
     * @brief Widget now play fragment constructor.
     */
    public MediaWidgetNowplayFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mPlaybackControlPresenter = new PlaybackControlPresenterImpl(this);
        mMetadataPresenter = new MetadataPresenterImpl(this);
        mStatusMessagePresenter = new StatusMessagePresenterImpl(this);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                MediaWidgetNowplayFragment.class.getSimpleName());
    }

    /**
     * @brief onCreate
     * @param savedInstanceState : object of Bundle.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFragmentLog.logOnCreate();
        mPlaybackControlPresenter.start();
        mMetadataPresenter.start();
        mStatusMessagePresenter.start();
    }

    /**
     * @brief onResume
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);

    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @return View : view object.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view = null;
        //Checking whether widget is 50*50 or 33*33.
        WidgetNowPlayFragment widgetNowPlayFragment = (WidgetNowPlayFragment) getParentFragment();
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (widgetNowPlayFragment != null) {
                mContainerWidth = widgetNowPlayFragment.getWidth();
                mContainerHeight = widgetNowPlayFragment.getHeight();
                if (MediaUtils.isTenPointTwoFive(getActivity())
                        && (mContainerWidth > MediaConstants.WIDGET_ONE_THIRD_WIDTH_MIN
                        && mContainerWidth < MediaConstants.WIDGET_ONE_THIRD_WIDTH_MAX)) {
                    view = inflater.inflate(R.layout.fragment_nowplay_widget_one_third, container, false);
                    TraceLog.log(Log.INFO, TAG, "33*33 widget is displayed");
                } else if (MediaUtils.isTenPointOneP(getActivity())
                        && mContainerWidth == MediaConstants.WIDGET_HALF) {
                    view = inflater.inflate(R.layout.fragment_nowplay_widget_half, container, false);
                } else if (MediaUtils.isTenPointOneL(getActivity())
                        && mContainerHeight > MediaConstants.WIDGET_QUARTER_HEIGHT_MIN_TEN_POINT_ONE_L
                        && mContainerHeight < MediaConstants.WIDGET_QUARTER_HEIGHT_MAX_TEN_POINT_ONE_L) {
                    if (currentSource == Constants.SourceType.ALEXA && !mMetadataPresenter.isAlexaLinked()) {
                        view = inflater.inflate(R.layout.fragment_alexa_nowplay_widget_small, container, false);
                        mAlbumName = view.findViewById(R.id.tv_widget_album_name);
                        mGetStartedButton = view.findViewById(R.id.get_started_button);
                        mGetStartedButton.setOnClickListener(this);
                    } else {
                        view = inflater.inflate(R.layout.fragment_nowplay_widget_small, container, false);
                        mAlbumName = view.findViewById(R.id.tv_widget_album_name);
                    }
                } else {
                    if (currentSource == Constants.SourceType.ALEXA && !mMetadataPresenter.isAlexaLinked()) {
                        view = inflater.inflate(R.layout.fragment_alexa_nowplay_widget, container, false);
                        mAlbumName = view.findViewById(R.id.tv_widget_album_name);
                        mGetStartedButton = view.findViewById(R.id.get_started_button);
                        mGetStartedButton.setOnClickListener(this);
                    } else {
                        view = inflater.inflate(R.layout.fragment_nowplay_widget, container, false);
                        mAlbumName = view.findViewById(R.id.tv_widget_album_name);
                    }
                }
            } else {
                if (currentSource == Constants.SourceType.ALEXA && !mMetadataPresenter.isAlexaLinked()) {
                    view = inflater.inflate(R.layout.fragment_alexa_nowplay_widget, container, false);
                    mAlbumName = view.findViewById(R.id.tv_widget_album_name);
                    mGetStartedButton = view.findViewById(R.id.get_started_button);
                    mGetStartedButton.setOnClickListener(this);
                } else {
                    view = inflater.inflate(R.layout.fragment_nowplay_widget, container, false);
                    mAlbumName = view.findViewById(R.id.tv_widget_album_name);
                }
                TraceLog.log(Log.INFO, TAG, "WidgetNowPlayFragment is null");
            }
        }
        mInflatedView = view;
        mContext = view.getContext();
        mSourceName = view.findViewById(R.id.tv_widget_source_name);
        mSongName = view.findViewById(R.id.tv_widget_song_name);
        mArtistName = view.findViewById(R.id.tv_widget_artist_name);
        mPlayPauseButtonLayout = view.findViewById(R.id.rl_widget_play_icon);
        mNextButtonLayout = view.findViewById(R.id.rl_widget_next_icon);
        mPrevButtonLayout = view.findViewById(R.id.rl_widget_previous_icon);
        mPlayPauseButton = view.findViewById(R.id.iv_widget_play_icon);
        mNextButton = view.findViewById(R.id.iv_widget_next_icon);
        mPrevButton = view.findViewById(R.id.iv_widget_previous_icon);
        mSeekBar = view.findViewById(R.id.sb_widget_song);
        mAlbumArt = view.findViewById(R.id.iv_album_art);
        mAlbumArt.setClipToOutline(true);
        if (MediaUtils.isTenPointOneP(mContext) && mContainerWidth == MediaConstants.WIDGET_HALF) {
            mAlbumArtImage = view.findViewById(R.id.iv_album_art_image);
            mAlbumArtImage.setScaleType(ImageView.ScaleType.FIT_XY);
            mTrackInfo = view.findViewById(R.id.tv_track_info);
        }
        mPlayControlLayout = view.findViewById(R.id.relative_layout_widget_play_control);
        mSwitchNextPageLayout = view.findViewById(R.id.rl_widget_source_selection_icon);
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpol = MediaUtils.isTenPointOneL(mContext);
        if (mScreenDensityTpol || mScreenDensityEpf) {
            mAlbumArtLayout = view.findViewById(R.id.relative_layout_album_art);
            mSourceImage = view.findViewById(R.id.iv_source);
            mNowPlayingLayout = view.findViewById(R.id.rl_now_playing);
            mAuxConnectedLayout = view.findViewById(R.id.rl_aux_device_connected);
            mAuxConnectedLayout.setVisibility(View.GONE);
            mStatusMessage = view.findViewById(R.id.tv_status_msg);
            mElapsedTimeText = view.findViewById(R.id.tv_elapsed_time);
            mTotalTimeText = view.findViewById(R.id.tv_total_seek_time);
            mElapsedTimeText.setText(getTimeFormat(MediaConstants.CONST_ZERO));
            mTotalTimeText.setText(getTimeFormat(MediaConstants.CONST_ZERO));
            mMspLogoLayout = view.findViewById(R.id.rl_msp_logo_icon);
            mMspLogo = view.findViewById(R.id.iv_msp_logo);
            mSourceSelectionLayout = view.findViewById(R.id.linear_layout_widget_source_selection);
            mSourceSelectionLayout.setOnClickListener(this);
        } else if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
            if (MediaUtils.isSeven(mContext)) {
                mMspLogoLayout = view.findViewById(R.id.rl_msp_logo_icon);
                mMspLogo = view.findViewById(R.id.iv_msp_logo);
            }
            mSwitchNextPageLayout.setOnClickListener(this);
        } else {
            TraceLog.log(Log.INFO, TAG, "MediaWidgetNowPlayFrag : Failed to inflate view");
        }
        setAllViewsInitialized(true);
        TypedValue typedValue = new TypedValue();
        getResources().getValue(hmi.common.resources.R.dimen.widget_cover_art_transparency, typedValue, true);
        mAlbumArtAlpha = typedValue.getFloat();

        mPlayPauseButtonLayout.setTag(MediaStringConstants.ENABLED);
        mNextButtonLayout.setTag(MediaStringConstants.ENABLED);
        mPrevButtonLayout.setTag(MediaStringConstants.ENABLED);
        mPlayPauseButtonLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mPlayPauseButtonLayout.setOnClickListener(this);
        mNextButtonLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mNextButtonLayout.setOnClickListener(this);
        mPrevButtonLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mPrevButtonLayout.setOnClickListener(this);
        if (mAudioManager != null) {
            mAudioManager = (AudioManager) getActivity().getSystemService(Context.AUDIO_SERVICE);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaWidgetNowplayFragment onCreateView mAudioManager");
        }
        ColorStateList colorTint = ColorStateList.valueOf(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_transparent));
        mSeekBar.setThumbTintList(colorTint);
        mSeekBar.setThumb(new ColorDrawable(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_transparent)));
        mSeekBar.setPadding(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO,
                MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
        if (sourceState != null && sourceState.getSourceType() != Constants.SourceType.ALEXA) {
            mSeekBar.setOnSeekBarChangeListener(this);
        } else if (sourceState != null && sourceState.getSourceType() == Constants.SourceType.ALEXA) {
            mBlockSeekbar = true;
        } else {
            TraceLog.log(Log.INFO, TAG, "SeekBar touch is enabled");
        }
        mSeekStartPoint = getCoordinateOfView(mSeekBar);
        mSeekBar.setOnTouchListener((view1, motionEvent) -> {
            TraceLog.entryLog();
            if (!mBlockSeekbar) {
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_MOVE:
                        if (motionEvent.getY() < mSeekStartPoint.y
                                || motionEvent.getY() > mSeekStartPoint.y + mSeekBar.getHeight()
                                || motionEvent.getX() < mSeekStartPoint.x
                                || motionEvent.getX() > mSeekStartPoint.x + mSeekBar.getWidth()) {
                            mTouchOutside = true;
                            motionEvent.setAction(MotionEvent.ACTION_CANCEL);
                            getActivity().dispatchTouchEvent(motionEvent);
                        }
                        break;
                    case MotionEvent.ACTION_CANCEL:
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
        if (sourceState != null) {
            updateView();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaWidgetNowplayFragment onCreateView sourceState");
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        setAllViewsInitialized(false);
        mFragmentLog.logOnDestroy();
        mPlaybackControlPresenter.stop();
        mMetadataPresenter.stop();
        mStatusMessagePresenter.stop();
        mTrackInfoHandler.removeCallbacksAndMessages(null);
        if (mAlbumArtBackgroundAction != null) {
            MediaLiveModelImpl.getInstance().getBackgroundThreadHandler()
                    .removeCallbacks(mAlbumArtBackgroundAction);
        }
    }

    /**
     * @brief method is used to notify play status information.
     * @param playStatus : play status information.
     */
    @Override
    public void onNotifyPlayStatus(int playStatus) {
        TraceLog.entryLog();
        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_NOTIFY_PL_STATUS, playStatus);
        if (isAllViewsInitialized()) {
            updatePlayStatus(playStatus);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED_ON_NOTIFY_PL_STATUS);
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
                || (!mIsProgressVisible) || !mProgressBarAvailable
                || mediaProgress.getElapsedTime() < MediaConstants.CONST_ZERO
                || mediaProgress.getTotalTime() <= MediaConstants.CONST_ZERO) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaWidgetNowplayFragment onNotifyProgressUpdate mediaProgress");
            setProgressbarVisibility(false);
        } else {
            if (!mIsSliderTouched) {
                updateProgress(mediaProgress);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.rl_widget_source_selection_icon
            || viewId == R.id.linear_layout_widget_source_selection) {
            TraceLog.log(TAG, "Switching to source page");
            WidgetNowPlayFragment widgetNowPlayFragment = (WidgetNowPlayFragment) getParentFragment();
            widgetNowPlayFragment.switchToSourceFragment();
        } else if (viewId == R.id.get_started_button) {
            mStatusMessagePresenter.getStartedButtonActivated();
        } else {
            TraceLog.log(Log.INFO, TAG, "click event not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify track change.
     * @param trackInfo : metadata information.
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            mIsSliderTouched = false;
            TraceLog.log(Log.INFO, TAG, "TrackInfo" + trackInfo);
            if (trackInfo != null) {
                TraceLog.log(Log.INFO, TAG, "TrackInfo not null");
                mIsProgressVisible = trackInfo.getIsProgressbarVisible();
                TraceLog.log(Log.INFO, TAG, "TrackInfo" + mIsProgressVisible);
            }
            int sourceType = mPlaybackControlPresenter.getCurrentSourceState().getSourceType();
            int connectedDeviceType = mPlaybackControlPresenter.getConnectedDeviceType(sourceType);
            boolean isAlexaLinked = mMetadataPresenter.isAlexaLinked();
            if (sourceType == Constants.SourceType.ALEXA && isAlexaLinked) {
                ControllerList controllerList = mPlaybackControlPresenter.getControllerList();
                updateAlexaPlayControls(controllerList);
            } else if (connectedDeviceType != Constants.DeviceType.IPOD && (sourceType != Constants.SourceType.BTA)) {
                TraceLog.log(Log.INFO, TAG, "connected device is not iPod" + connectedDeviceType);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_NOTIFY_TRK_CHNG_SRC_TYPE,
                        connectedDeviceType);
                if (mTouched) {
                    mTouched = false;
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Failed to change source type");
            }
            mTrackInfoHandler.removeCallbacksAndMessages(null);
            mTrackInfoHandler.postDelayed(mTrackInfoAction, WIDGET_LOAD_TRACK_INFO_DELAY);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED_ON_NOTIFY_TRK_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connection status.
     * @param deviceConnectInfo : device connection information.
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
            if (sourceState != null && deviceConnectInfo != null) {
                int currentSource = sourceState.getSourceType();
                int currentSourceStatus = sourceState.getSourceStatus();
                int connectedDevice = deviceConnectInfo.getSourceType();
                int connectionStatus = deviceConnectInfo.getConnectionStatus();
                int deviceType = deviceConnectInfo.getDeviceType();
                String deviceName = deviceConnectInfo.getDeviceName();

                TraceLog.log(Log.INFO, TAG, "onNotifyDeviceConnection connectedDevice : " + connectedDevice);
                TraceLog.log(Log.INFO, TAG, "onNotifyDeviceConnection connectionStatus : " + connectionStatus);
                TraceLog.log(Log.INFO, TAG, "onNotifyDeviceConnection: currentSource : "
                        + currentSource);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_NOTIFY_DEV_CONN_DEV_STATUS_CRNT_SRC,
                        new Integer[]{connectedDevice, connectionStatus, currentSource});
                if (currentSource == connectedDevice) {
                    //Hide detailed metadata info if device disconnected
                    if (Constants.ConnectionStatus.CONNECTED != connectionStatus) {
                        clearMetadata();
                        setProgressbarVisibility(false);
                        updatePlayStatus(Constants.PlayStatus.PAUSE);
                        updateStatusMessage(currentSourceStatus, connectedDevice, connectionStatus,
                                deviceType, deviceName);
                        disablePlaybackControlIcons();
                    }
                    if (MediaUtils.isTenPointOneP(mContext)
                            && mContainerWidth == MediaConstants.WIDGET_HALF) {
                        int albumdeviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
                        Drawable defaultAlbumArt = MediaUtils.getDefaultAlbumArtImage(mContext,
                                currentSource, albumdeviceType);
                        setAlbumArtImageView(defaultAlbumArt, mAlbumArt);
                    }
                    updateView();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaWidgetNowplayFragment onNotifyDeviceConnection sourceState, deviceConnectInfo");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED_ON_NOTIFY_DEV_CONN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify cover art change.
     * @param coverArtPath : cover art path information.
     */
    @Override
    public void onNotifyCoverArtPath(String coverArtPath) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            loadAlbumArt(MediaConstants.CONST_FALSE, coverArtPath);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED_ON_NOTIFY_COVER_ART_PATH);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify msp logo change.
     * @param mspLogoPath : mspLogo path information.
     */
    @Override
    public void onNotifyMspLogoPath(String mspLogoPath) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MSP_LOGO_CHANGE, mspLogoPath);
        boolean isAlexaLinked = mMetadataPresenter.isAlexaLinked();
        if (isAllViewsInitialized() && isAlexaLinked) {
            loadMspLogo(mspLogoPath);
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyMspLogoPath: Is added failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets the Msp Logo
     * @param mspLogoPath : Msp Logo path
     */
    public void loadMspLogo(String mspLogoPath) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "mspLogoPath" + mspLogoPath);
        if (mspLogoPath != null) {
            handleMspLogo(mspLogoPath);
        } else {
            mMspLogoLayout.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle update msp logo.
     * @param newMspLogoPath : msp logo path.
     */
    public void handleMspLogo(String newMspLogoPath) {
        Uri mspLogoPathUri = Uri.parse(newMspLogoPath);
        TraceLog.log(Log.INFO, TAG, "HMI mspLogPathUri" + mspLogoPathUri);
        try {
            Bitmap myBitmap;
            if (mspLogoPathUri != null && isAllViewsInitialized()) {
                myBitmap = MediaStore.Images.Media.getBitmap(mContext.getContentResolver(),
                        mspLogoPathUri);
                TraceLog.log(Log.INFO, TAG, "HMImyBitmap get");
                if (myBitmap != null) {
                    if (mInflatedView != null) {
                        mInflatedView.removeCallbacks(mMspLogoUiAction);
                        mMspLogoUiAction = () -> {
                            if (isAllViewsInitialized()) {
                                mMspLogoLayout.setVisibility(View.VISIBLE);
                                mMspLogo.setImageBitmap(myBitmap);
                            }
                        };
                        mInflatedView.post(mMspLogoUiAction);
                    }
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MetaDataFragment handleMspLogo");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "handleMspLogo failed");
            }
        } catch (FileNotFoundException e) {
            TraceLog.exceptionLog("FileNotFoundException: ", e);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PLAY_FRAG_LOAD_MSP_LOGO_EXCEPTN,
                    e.getMessage());
        } catch (IOException e) {
            TraceLog.exceptionLog("IOException: ", e);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PLAY_FRAG_LOAD_MSP_LOGO_EXCEPTN,
                    e.getMessage());
        }
    }

    /**
     * @brief Function to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        //empty function, not required for widget implementation
    }

    /**
     * @brief Function to get the listener of tune knob scrolling right.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        //empty function, not required for widget implementation
    }

    /**
     * @brief Function to get the listener of tune knob scrolling left.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        //empty function, not required for widget implementation
    }

    /**
     * @brief Setting touch listeners of the class.
     * @param view : object of View.
     * @param motionEvent : motion event.
     */
    public void touchEventHandler(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        if (view.getTag() != null) {
            SourceStateInfo sourceStateInfo = mMetadataPresenter.getCurrentSourceState();
            if (sourceStateInfo != null && sourceStateInfo.getSourceType()
                    != Constants.SourceType.ALEXA) {
                view.setSoundEffectsEnabled(false);
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_1);
                }
            }
            if (view.getTag().equals(MediaStringConstants.DISABLED)) {
                if (motionEvent.getAction() == MotionEvent.ACTION_UP) {
                    if (mAudioManager != null) {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MediaWidgetNowplayFragment onClick mAudioManager");
                    }
                }
            } else {
                if (isIdevicePlaying()) {
                    handleTouchForIdevice(view, motionEvent);
                } else {
                    handleTouchForOtherDevice(view, motionEvent);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "view.getTag()");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update metadata view based on current source.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (MediaUtils.isSeven(mContext)) {
            mKeySenseMuteStatus = MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
            TraceLog.log(Log.INFO, TAG, "updateView mKeySenseMuteStatus" + mKeySenseMuteStatus);
        }
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (isAllViewsInitialized()) {
            if (sourceState != null) {
                int currentSource = sourceState.getSourceType();
                int connectionStatus
                        = mMetadataPresenter.getConnectionStatus(currentSource);
                //int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
                int deviceType = mMetadataPresenter.getLastAttachedDeviceType(currentSource);
                TraceLog.log(Log.INFO, TAG, "deviceType : " + deviceType);
                String sourceName = MediaUtils.getSourceNameUpdate(mContext, currentSource, deviceType);
                TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);

                if (MediaUtils.isTenPointTwoFive(mContext) || MediaUtils.isSeven(mContext)
                        || MediaUtils.isTenPointOneP(mContext)) {
                    mSourceName.setText(sourceName);
                } else {
                    Drawable defaultAlbumArt = null;
                    if (MediaUtils.isEightPointFour(mContext)) {
                        defaultAlbumArt = MediaUtils.getWidgetSourceImageEightPointFour(mContext,
                                currentSource, deviceType);
                    } else {
                        defaultAlbumArt = MediaUtils.getWidgetSourceImageTenPointOneL(mContext,
                                currentSource, deviceType);
                    }
                    setAlbumArtImageView(defaultAlbumArt, mSourceImage);
                }
                if (currentSource == Constants.SourceType.AUX) {
                    String statusMsg;
                    if (Constants.ConnectionStatus.CONNECTED != connectionStatus) {
                        clearMetadata();
                        statusMsg = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_widget_usb_textview_msg_connect_device);
                        mSongName.setText(statusMsg);
                        setStatusMessage(statusMsg);
                    } else {
                        statusMsg = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_aux_device_connected);
                        mSongName.setText(statusMsg);
                        setStatusMessage(statusMsg);
                    }
                    showHideAux(View.VISIBLE, View.GONE);
                    disablePlaybackControlIcons();
                    mAlbumArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    mAlbumArt.setImageAlpha(MediaConstants.CONST_ALPHA_MAX);
                    if (MediaUtils.isTenPointOneP(mContext) && mContainerWidth == MediaConstants.WIDGET_HALF) {
                        Drawable albumartCoverDrawable;
                        // Display album art image from external apk
                        albumartCoverDrawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.ic_media_auxiliary_cover_img);
                        if (albumartCoverDrawable != null) {
                            Drawable coverDrawable = albumartCoverDrawable;
                            setAlbumArtImageView(coverDrawable, mAlbumArtImage);
                        }
                    }
                } else {
                    mPlayControlLayout.setVisibility(View.VISIBLE);
                    TraceLog.log(Log.INFO, TAG, "updateView: currentSource : " + currentSource);
                    int sourceStatus = sourceState.getSourceStatus();
                    int sourceType = sourceState.getSourceType();
                    String deviceName = mMetadataPresenter.getDeviceName(sourceType);
                    TraceLog.log(Log.INFO, TAG, "updateView: sourceStatus : " + sourceStatus);
                    TraceLog.log(Log.INFO, TAG, "updateView connectionStatus : " + connectionStatus);
                    boolean isPlaybackReady
                            = MediaUtils.getPlaybackStatus(connectionStatus, sourceStatus, currentSource);
                    mLogUtility.info(MediaHmiLogIds
                                    .MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_VIEW_CRNT_SRC_SRC_STATUS_CONN_STATUS,
                            new Integer[]{currentSource, sourceStatus, connectionStatus});
                    String albumArtPath = mMetadataPresenter.getCurrentAlbumArt();
                    int fileError = mMetadataPresenter.getErrorStatus();
                    boolean isAlexaLinked = mMetadataPresenter.isAlexaLinked();
                    if (sourceType == Constants.SourceType.ALEXA) {
                        if (isAlexaLinked) {
                            ControllerList controllerList = mPlaybackControlPresenter.getControllerList();
                            updateAlexaPlayControls(controllerList);
                        } else {
                            mPlayControlLayout.setVisibility(View.GONE);
                        }
                    }
                    if (isPlaybackReady && isAllViewsInitialized()) {
                        mTrackInfoHandler.removeCallbacksAndMessages(null);
                        mTrackInfoHandler.postDelayed(mTrackInfoAction, WIDGET_LOAD_TRACK_INFO_DELAY);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "fileError type : " + fileError);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_VIEW_FILE_ERR_TYPE,
                                fileError);
                        if (fileError == Constants.ErrorStatus.NO_ERROR) {
                            TraceLog.log(Log.INFO, TAG, "track info null");
                            clearMetadata();
                        } else {
                            TraceLog.log(Log.INFO, TAG, "Update file not supported error");
                            updateFileErrorStatus(currentSource);
                        }
                        disablePlaybackControlIcons();
                        loadAlbumArt(MediaConstants.CONST_FALSE, albumArtPath);
                        updateStatusMessage(sourceStatus, sourceType, connectionStatus, deviceType, deviceName);
                    }
                    disableSeekbar(sourceType);
                    updateProgress(mPlaybackControlPresenter.getCurrentMediaProgress());
                }
            } else {
                clearMetadata();
                disablePlaybackControlIcons();
                showHideAux(View.VISIBLE, View.GONE);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED, " updateView");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for clearing meta data.
     * @param coverDrawable : drawable image
     * @param albumArtImage : album art image view
     */
    private void setAlbumArtImageView(Drawable coverDrawable, ImageView albumArtImage) {
        if (albumArtImage != null) {
            albumArtImage.setImageDrawable(coverDrawable);
        }
    }

    /**
     * @brief Method for clearing meta data.
     */
    private void clearMetadata() {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null) {
            if (isAllViewsInitialized()) {
                mSongName.setText(MediaConstants.EMPTY_STRING);
                mArtistName.setText(MediaConstants.EMPTY_STRING);
                if (MediaUtils.isTenPointOneP(mContext) && mContainerWidth == MediaConstants.WIDGET_HALF) {
                    mTrackInfo.setText(MediaConstants.EMPTY_STRING);
                }
                loadAlbumArt(MediaConstants.CONST_TRUE, null);
                if (sourceState.getSourceType() == Constants.SourceType.ALEXA) {
                    mAlbumName.setText(MediaConstants.EMPTY_STRING);
                    loadMspLogo(null);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED,
                        " clearMetadata: Is added failed");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set status of view is created or not.
     * @param  status : status of view creation
     */
    private void setAllViewsInitialized(boolean status) {
        TraceLog.entryLog();
        mIsAllViewsInitialized = status;
        TraceLog.log(Log.INFO, TAG, "mIsAllViewsInitialized: " + mIsAllViewsInitialized);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return boolean to check whether view is created or not.
     * @return boolean : status of view creation
     */
    private boolean isAllViewsInitialized() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "isAdded(): " + isAdded());
        TraceLog.log(Log.INFO, TAG, "mIsAllViewsInitialized(): " + mIsAllViewsInitialized);
        TraceLog.exitLog();
        return (isAdded() && mIsAllViewsInitialized);
    }

    /**
     * @brief Driver Distraction restriction state changed
     * @param muteStatus : mute status
     */
    @Override
    public void onNotifyKeySenseMuteChanged(int muteStatus) {
        TraceLog.entryLog();
        if (MediaUtils.isSeven(mContext)) {
            TraceLog.log(Log.INFO, TAG, "Received onNotifyKeySenseMuteChanged");
            mKeySenseMuteStatus = muteStatus;
        } else {
            TraceLog.log(Log.INFO, TAG, "Received onNotifyKeySenseMuteChanged not");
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
        TraceLog.log(Log.INFO, TAG, "onNotifyControllerChanged controllerList : "
                + controllerList);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_NOTIFY_ON_CONTROLLER_CHANGE);
        boolean isAlexaLinked = mMetadataPresenter.isAlexaLinked();
        if (isAdded() && isAlexaLinked) {
            updateAlexaPlayControls(controllerList);
        } else {
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_FAILED_TO_NOTIFY_ON_CONTROLLER_CHANGE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update playback controls.
     * @param controllerList : controller list.
     */
    public void updateAlexaPlayControls(ControllerList controllerList) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_UPDATE_PLAY_CONTROLS);
        clearPlayControlsAvailability();
        boolean nextEnabled = false;
        boolean previousEnabled = false;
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
                        nextEnabled = controllerItemList.get(i).getIsEnabled();
                        break;
                    case Constants.ControllerItemType.PREVIOUS:
                        mPreviousAvailable = true;
                        previousEnabled = controllerItemList.get(i).getIsEnabled();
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
        updatePlayPauseButton(mPlayPauseAvailable, mPlayPauseEnabled);
        updateNextButton(mNextAvailable, nextEnabled);
        updatePreviousButton(mPreviousAvailable, previousEnabled);
        updateProgress(mPlaybackControlPresenter.getCurrentMediaProgress());
        TraceLog.exitLog();
    }

    /**
     * @brief method to update play/pause button.
     * @param isEnabled : play/pause button state.
     */
    private void updatePlayPauseButton(boolean isAvailable, boolean isEnabled) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updatePlayPauseButton isEnabled : " + isEnabled);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_UPDATE_PLAY_PAUSE_BUTTON_STATUS,
                isEnabled);
        if (isAvailable) {
            mPlayPauseButtonLayout.setVisibility(View.VISIBLE);
            int playStatus = mPlaybackControlPresenter.getCurrentPlayStatus();
            Drawable drawable;
            mPlayPauseButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            if (isEnabled) {
                if (playStatus == Constants.PlayStatus.PLAY && mKeySenseMuteStatus != Constants.MuteState.ON) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_pause_selector_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_play_selector_80);
                }
                mPlayPauseButtonLayout.setTag(MediaStringConstants.ENABLED);
                mPlayPauseButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
                mPlayPauseButtonLayout.setBackground(MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.widget_bt_bg));
            } else {
                if (playStatus == Constants.PlayStatus.PLAY) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_pause_disabled_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_play_disabled_80);
                }
                mPlayPauseButtonLayout.setBackground(getContext().getResources().getDrawable(hmi.common.resources
                        .R.drawable.widget_bt_bg_disabled, null));
                mPlayPauseButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                mPlayPauseButtonLayout.setTag(MediaStringConstants.DISABLED);
            }
            if (drawable != null) {
                mPlayPauseButton.setImageDrawable(drawable);
            }
        } else {
            mPlayPauseButtonLayout.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update next button.
     * @param isEnabled : next button state.
     */
    private void updateNextButton(boolean isAvailable, boolean isEnabled) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateNextButton isEnabled : " + isEnabled);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_UPDATE_NEXT_BUTTON_STATUS,
                isEnabled);
        if (isAvailable) {
            mNextButtonLayout.setVisibility(View.VISIBLE);
            Drawable drawable;
            mNextButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            if (isEnabled) {
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_fast_forward_selector_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_forward_selector_80);
                }
                mNextButtonLayout.setTag(MediaStringConstants.ENABLED);
                mNextButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
                mNextButtonLayout.setBackground(MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.widget_bt_bg));
            } else {
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_fast_forward_disabled_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_forward_disabled_80);
                }
                mNextButtonLayout.setBackground(getContext().getResources().getDrawable(hmi.common.resources
                        .R.drawable.widget_bt_bg_disabled, null));
                mNextButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                mNextButtonLayout.setTag(MediaStringConstants.DISABLED);
            }
            if (drawable != null) {
                mNextButton.setImageDrawable(drawable);
            }
        } else {
            mNextButtonLayout.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update previous button.
     * @param isEnabled : previous button state.
     */
    private void updatePreviousButton(boolean isAvailable, boolean isEnabled) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updatePreviousButton isEnabled : " + isEnabled);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_WIDGET_NOW_PLAYING_UPDATE_PREV_BUTTON_STATUS,
                isEnabled);
        if (isAvailable) {
            mPrevButtonLayout.setVisibility(View.VISIBLE);
            Drawable drawable;
            mPrevButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            if (isEnabled) {
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_rewind_selector_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_previous_selector_80);
                }
                mPrevButtonLayout.setTag(MediaStringConstants.ENABLED);
                mPrevButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
                mPrevButtonLayout.setBackground(MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.widget_bt_bg));
            } else {
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_rewind_disabled_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_previous_disabled_80);
                }
                mPrevButtonLayout.setBackground(getContext().getResources().getDrawable(hmi.common.resources
                        .R.drawable.widget_bt_bg_disabled, null));
                mPrevButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                mPrevButtonLayout.setTag(MediaStringConstants.DISABLED);
            }
            if (drawable != null) {
                mPrevButton.setImageDrawable(drawable);
            }
        } else {
            mPrevButtonLayout.setVisibility(View.GONE);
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
        mProgressBarAvailable = false;
        TraceLog.exitLog();
    }

    /**
     * @brief To display track information retrieved from media service.
     * @param trackInfo : track information.
     */
    private void loadTrackInfo(TrackInfo trackInfo) {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null && isAllViewsInitialized()) {
            int currentSource = sourceState.getSourceType();
            // Update the current source name
            int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
            String sourceName = MediaUtils.getSourceNameUpdate(mContext, currentSource, deviceType);
            TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
            if (MediaUtils.isTenPointTwoFive(mContext) || MediaUtils.isSeven(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                mSourceName.setText(sourceName);
            }
            TraceLog.log(Log.INFO, TAG, "loadTrackInfo: currentSource : " + currentSource);
            int connectionStatus = mMetadataPresenter.getConnectionStatus(currentSource);
            TraceLog.log(Log.INFO, TAG, "loadTrackInfo connectionStatus : " + connectionStatus);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_LOAD_TRK_INFO_CRNT_SRC_CONN_STATUS,
                    new Integer[]{currentSource, connectionStatus});
            TraceLog.log(Log.INFO, TAG, "trackInfo" + trackInfo);
            if (connectionStatus != Constants.ConnectionStatus.CONNECTED
                    && currentSource != Constants.SourceType.ALEXA) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_LOAD_TRK_INFO_FAILED);
                clearMetadata();
            } else {
                int fileError = mMetadataPresenter.getErrorStatus();
                TraceLog.log(Log.INFO, TAG, "fileError type : " + fileError);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_LOAD_TRK_INFO_FILE_ERR_TYPE,
                        fileError);
                if (fileError == Constants.ErrorStatus.NO_ERROR) {
                    if ((sourceState.getSourceType() == Constants.SourceType.BTA)
                        || mMetadataPresenter.isProjection(sourceState.getSourceType())) {
                        if (MediaUtils.getMetaDataStatus(trackInfo)) {
                            enablePlaybackControlIcons();
                            updatePlayStatus(mMetadataPresenter.getCurrentPlayStatus());
                            updateDeviceFriendlyName();
                            if (MediaUtils.isTenPointOneP(mContext)
                                    && mContainerWidth == MediaConstants.WIDGET_HALF && trackInfo != null) {
                                updateTrackNumber(trackInfo.getCurrentTrack(), trackInfo.getTotalTrack());
                            }
                            loadAlbumArt(MediaConstants.CONST_TRUE, MediaConstants.EMPTY_STRING);
                            showHideAux(View.GONE, View.VISIBLE);
                            return;
                        }
                    }
                    if (trackInfo == null || trackInfo.getMediaMetaData() == null) {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MediaWidgetNowplayFragment loadTrackInfo trackInfo");
                        clearMetadata();
                        showHideAux(View.GONE, View.VISIBLE);
                    } else {
                        mIsProgressVisible = trackInfo.getIsProgressbarVisible();
                        updateTrackDetails(trackInfo);
                        String albumArtPath = mMetadataPresenter.getCurrentAlbumArt();
                        if (sourceState.getSourceType() != Constants.SourceType.ALEXA) {
                            enablePlaybackControlIcons();
                        }
                        int playStatus = mPlaybackControlPresenter.getCurrentPlayStatus();
                        updatePlayStatus(playStatus);
                        loadAlbumArt(MediaConstants.CONST_FALSE, albumArtPath);
                        boolean isAlexaLinked = mMetadataPresenter.isAlexaLinked();
                        if (sourceState.getSourceType() == Constants.SourceType.ALEXA && isAlexaLinked) {
                            String mspLogoPath = mMetadataPresenter.getCurrentMspLogo();
                            loadMspLogo(mspLogoPath);
                        }
                        showHideAux(View.GONE, View.VISIBLE);
                        updateProgress(mPlaybackControlPresenter.getCurrentMediaProgress());
                    }
                } else {
                    updateFileErrorStatus(currentSource);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaWidgetNowplayFragment loadTrackInfo sourceState");

        }
        TraceLog.exitLog();
    }



    /**
     * @brief Method to update BT HMI when no metadata is available
     */
    private void updateDeviceFriendlyName() {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            String btDeviceName = mMetadataPresenter.getDeviceName(Constants.SourceType.BTA);
            setProgressbarVisibility(MediaConstants.CONST_FALSE);
            int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
            if (mMetadataPresenter.isProjection(sourceState.getSourceType())) {
                mSongName.setText(MediaUtils.getSourceNameUpdate(mContext, currentSource, deviceType));
            } else if ((sourceState.getSourceType() == Constants.SourceType.BTA)) {
                if (btDeviceName != null && !btDeviceName.equals(Constants.DEFAULT_DEVICE_NAME)
                        && !btDeviceName.isEmpty()) {
                    mSongName.setText(MediaUtils.unicodeWrap(btDeviceName));
                    mArtistName.setText(MediaConstants.EMPTY_STRING);
                } else {
                    mSongName.setText(MediaUtils.getSourceNameUpdate(mContext, currentSource, deviceType));
                    mSourceName.setText(MediaConstants.EMPTY_STRING);
                    mArtistName.setText(MediaConstants.EMPTY_STRING);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "condition not satisfied");
            }
            clearTrackTime();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update the track details.
     * @param trackInfo : current track information.
     */
    private void updateTrackDetails(TrackInfo trackInfo) {
        TraceLog.entryLog();
        //fetch the song name
        String songName = updateTitleName(trackInfo);
        TraceLog.log(Log.INFO, TAG, "songName:" + songName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_TRK_DETAILS_SONG_NAME,
                songName);
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null && Constants.SourceType.ALEXA == sourceState.getSourceType()) {
            final String unknownMetadata = getResourceString(
                    hmi.common.resources.R.string.media_textview_unknown_metadata);
            if (songName == null || songName.isEmpty()
                    || songName.equals(MediaConstants.UNKNOWN_METADATA)) {
                songName = unknownMetadata;
            }
        }
        //set song name
        mSongName.setText(MediaUtils.unicodeWrap(songName));
        // Get media meta data from track info.
        MediaMetaData mediaMetaData = trackInfo.getMediaMetaData();
        String artistAlbumName = updateArtistAndAlbumName(mediaMetaData);
        TraceLog.log(Log.INFO, TAG, "artistAlbumName: " + artistAlbumName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_TRK_DETAILS_ARTIST_ALBUM_NAME,
                artistAlbumName);

        //Changing Song name to CarLife and info button to disabled  when current device type projection carlife
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
            if (mArtistName != null && (currentSource != Constants.SourceType.ALEXA
                    || mMetadataPresenter.isAlexaLinked())) {
                mArtistName.setText(MediaUtils.unicodeWrap(artistAlbumName));
            }
            if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
                if (MediaUtils.getMetaDataStatus(trackInfo)) {
                    if (mSourceName != null && mArtistName != null) {
                        mSongName.setText(getResourceString(hmi.common.resources.R.string
                                .media_textview_carlife_no_metadata));
                        mSourceName.setText(MediaConstants.EMPTY_STRING);
                        mArtistName.setText(MediaConstants.EMPTY_STRING);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "mSourceName or mArtistName is null");
                    }
                }
            }
        }

        if (MediaUtils.isTenPointOneP(mContext) && mContainerWidth == MediaConstants.WIDGET_HALF) {
            //update the track number
            updateTrackNumber(trackInfo.getCurrentTrack(), trackInfo.getTotalTrack());
        }

        int playStatus = mPlaybackControlPresenter.getCurrentPlayStatus();
        updatePlayStatus(playStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the title of the track.
     * @param trackInfo : Media track information.
     * @return String : title of the song.
     */
    private String updateTitleName(TrackInfo trackInfo) {
        TraceLog.entryLog();
        String titleName = MediaConstants.UNKNOWN_METADATA;
        if (trackInfo == null) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaWidgetNowplayFragment updateTitleName trackInfo");
        } else {
            MediaMetaData mediaMetaData = trackInfo.getMediaMetaData();
            if (mediaMetaData == null) {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaWidgetNowplayFragment updateTitleName mediaMetaData");
            } else {
                titleName = MediaUtils.getTruncatedString(mediaMetaData.getAlbumSongName());
                TraceLog.log(Log.INFO, TAG, "Metadata titleName: " + titleName);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_TITLE_NAME, titleName);
                if (titleName == null
                        || titleName.equals(MediaConstants.UNKNOWN_METADATA)
                        || titleName.equals(MediaConstants.EMPTY_STRING)) {
                    String songUrl = mediaMetaData.getSongUrl();
                    if (songUrl != null) {
                        titleName = MediaUtils.getFileNameFromUrl(songUrl);
                    }
                }
            }
        }

        TraceLog.log(Log.INFO, TAG, "Title: " + titleName);
        TraceLog.exitLog();
        return titleName;
    }

    /**
     * @brief Method for update play progress.
     * @param mediaProgress : media progress.
     */
    private void updateProgress(MediaProgress mediaProgress) {
        TraceLog.entryLog();
        //Check whether current source supports progress bar
        if (checkProgressbarAvailability()) {
            if (mediaProgress == null || !mProgressBarAvailable
                    || mediaProgress.getElapsedTime() < MediaConstants.CONST_ZERO
                    || mediaProgress.getTotalTime() <= MediaConstants.CONST_ZERO) {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlaybackControlFragment updateProgressbar mediaProgress");
                setProgressbarVisibility(false);
            } else {
                int elapsedTime = (int) TimeUnit.MILLISECONDS.toSeconds(mediaProgress.getElapsedTime());
                TraceLog.log(Log.INFO, TAG, "elapsedTime : " + elapsedTime);
                int totalTime = (int) TimeUnit.MILLISECONDS.toSeconds(mediaProgress.getTotalTime());
                TraceLog.log(Log.INFO, TAG, "totalTime : " + totalTime);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_PROGRESS,
                        new Integer[]{elapsedTime, totalTime});
                setProgressBarLayout(elapsedTime, totalTime);
            }
        } else {
            setProgressbarVisibility(false);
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
        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_PLAYSTATUS, playStatus);
        Drawable drawable = null;
        SourceStateInfo sourceStateInfo = mMetadataPresenter.getCurrentSourceState();
        if (sourceStateInfo != null && (sourceStateInfo.getSourceType() != Constants.SourceType.ALEXA
                || (sourceStateInfo.getSourceType() == Constants.SourceType.ALEXA && mPlayPauseEnabled))) {
            if (playStatus == Constants.PlayStatus.PLAY && mKeySenseMuteStatus != Constants.MuteState.ON) {
                // Display pause button image from external apk
                drawable = MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.ic_pause_selector_80);
            } else {
                // Display play button image from external apk
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_play_selector_80);
            }
        }
        if (drawable != null && isAllViewsInitialized()) {
            setAlbumArtImageView(drawable, mPlayPauseButton);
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
        if (isAllViewsInitialized()) {
            TraceLog.log(Log.INFO, TAG,
                    "elapsedTime(s):" + elapsedTime + " totalTime(s): " + totalTime);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_SET_PROGRESS_BAR_LAYOUT,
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

            if (mScreenDensityEpf || mScreenDensityTpol) {
                String elapsedTimeFormatted = getTimeFormat(elapsedTime);
                String totalTimeFormatted = getTimeFormat(totalTime);
                TraceLog.log(Log.INFO, TAG, "elapsedTime(mmm:ss):" + elapsedTimeFormatted
                                + " totalTime(mmm:ss): " + totalTimeFormatted);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_PROGRESS_BAR_LAYOUT_FORMATED_ELASPSED_TIME,
                        elapsedTimeFormatted);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PL_CNTRL_FRAG_SET_PROGRESS_BAR_LAYOUT_FORMATED_TOTAL_TIME,
                        totalTimeFormatted);
                mElapsedTimeText.setText(elapsedTimeFormatted);
                mTotalTimeText.setText(totalTimeFormatted);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED, " setProgressBarLayout");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set progress bar visibility.
     * @param visibility : component visibility.
     */
    private void setProgressbarVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (visibility) {
                mSeekBar.setVisibility(View.VISIBLE);
            } else {
                clearProgressBarLayout();
                mSeekBar.setVisibility(View.GONE);
            }
            if (mScreenDensityTpol || mScreenDensityEpf) {
                int viewVisibility = visibility ? View.VISIBLE : View.INVISIBLE;
                mTotalTimeText.setVisibility(viewVisibility);
                mElapsedTimeText.setVisibility(viewVisibility);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED, " setProgressbarVisibility");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear progress details.
     */
    private void clearProgressBarLayout() {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            mSeekBar.setMax(MediaConstants.CONST_ZERO);
            mSeekBar.setProgress(MediaConstants.CONST_ZERO);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets the Album cover art.
     * @param isDefaultAlbumArt : To load default cover or not.
     * @param albumArtPath : Album art path
     */
    private void loadAlbumArt(boolean isDefaultAlbumArt, String albumArtPath) {
        TraceLog.entryLog();
        mAlbumArt.setAlpha(mAlbumArtAlpha);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_LOAD_ALBUM_ART, "isDefault : " + isDefaultAlbumArt
                + " Path : " + albumArtPath);
        if (mInflatedView != null) {
            mInflatedView.removeCallbacks(mAlbumArtUiAction);
        }
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (mAlbumArtBackgroundAction != null) {
            MediaLiveModelImpl.getInstance().getBackgroundThreadHandler()
                    .removeCallbacks(mAlbumArtBackgroundAction);
        }
        setProjectionEmptyAlbumArt(albumArtPath, sourceState);
        mAlbumArtBackgroundAction = () -> {
            synchronized (mAlbumArtSyncBlock) {
                boolean isEmptyAlbumArt = true;
                if (mInflatedView != null) {
                    mInflatedView.removeCallbacks(mAlbumArtUiAction);
                }
                if (!isDefaultAlbumArt) {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_LOAD_ALBUM_ART,
                            "Not Default Path : " + albumArtPath);
                    final String newAlbumArtPath = albumArtPath;
                    if (newAlbumArtPath != null && !TextUtils.isEmpty(newAlbumArtPath.trim())) {
                        isEmptyAlbumArt = handleAlbumArt(newAlbumArtPath, isEmptyAlbumArt);
                    }
                }
                if (isEmptyAlbumArt && isAllViewsInitialized()) {
                    if (sourceState != null) {
                        int currentSource = sourceState.getSourceType();
                        int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
                        Drawable defaultAlbumArt = MediaUtils.getDefaultAlbumArtImage(mContext,
                                currentSource, deviceType);
                        mAlbumArtUiAction = () -> {
                            setAlbumArtImageView(null, mAlbumArt);
                            if (MediaUtils.isTenPointOneP(mContext) && mContainerWidth == MediaConstants.WIDGET_HALF) {
                                setAlbumArtImageView(defaultAlbumArt, mAlbumArtImage);
                            }
                            TraceLog.log(Log.INFO, TAG, "HMI myBitmap get");
                        };
                        if (mInflatedView != null) {
                            mInflatedView.removeCallbacks(mAlbumArtUiAction);
                            mInflatedView.post(mAlbumArtUiAction);
                        }
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MetadataFragment loadAlbumArt sourceState");
                    }
                }
            }
        };
        if (mAlbumArtBackgroundAction != null) {
            MediaLiveModelImpl.getInstance().getBackgroundThreadHandler()
                    .post(mAlbumArtBackgroundAction);
            mIsDefaultAlbumArtLoaded = true;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief For all projection source after source switch will show empty album-art.
     * @param albumArtPath : album-art path.
     * @param sourceState : source state.
     */
    private void setProjectionEmptyAlbumArt(String albumArtPath, SourceStateInfo sourceState) {
        TraceLog.entryLog();
        if (!mIsDefaultAlbumArtLoaded && albumArtPath != null && !TextUtils.isEmpty(albumArtPath.trim())
                && sourceState != null
                && (sourceState.getSourceType() == Constants.SourceType.AA_PROJECTION
                || sourceState.getSourceType() == Constants.SourceType.CP_PROJECTION
                || sourceState.getSourceType() == Constants.SourceType.CL_PROJECTION)) {
            setAlbumArtImageView(null, mAlbumArt);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to handle update album-art.
     * @param newAlbumArtPath : album art path.
     * @return isEmptyAlbumArt.
     */
    private boolean handleAlbumArt(String newAlbumArtPath, boolean isEmptyAlbumArt) {
        TraceLog.log(Log.INFO, TAG, "HMI AlbumArt" + newAlbumArtPath);
        Uri albumArtPathUri = Uri.parse(newAlbumArtPath);
        TraceLog.log(Log.INFO, TAG, "HMI albumArtPathUri" + albumArtPathUri);
        try {
            Bitmap myBitmap;
            if (albumArtPathUri != null) {
                myBitmap = MediaStore.Images.Media.getBitmap(mContext.getContentResolver(),
                        albumArtPathUri);
                TraceLog.log(Log.INFO, TAG, "HMImyBitmap get");
                if (myBitmap != null) {
                    isEmptyAlbumArt = false;
                    if (mInflatedView != null) {
                        mInflatedView.removeCallbacks(mAlbumArtUiAction);
                        mAlbumArtUiAction = () -> {
                            if (isAllViewsInitialized()) {
                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                    @Override
                                    public void run() {
                                        mAlbumArt.setImageBitmap(null);
                                        mAlbumArt.postInvalidate();
                                        mAlbumArt.setImageBitmap(myBitmap);
                                    }
                                });
                                if (MediaUtils.isTenPointOneP(mContext)
                                        && mContainerWidth == MediaConstants.WIDGET_HALF) {
                                    new Handler().post(() -> mAlbumArtImage.setImageBitmap(myBitmap));
                                }
                            }
                        };
                        mInflatedView.post(mAlbumArtUiAction);
                    }
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "MetaDataFragment handleAlbumArt");
                }
            }
        } catch (FileNotFoundException e) {
            TraceLog.exceptionLog("FileNotFoundException: ", e);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_ALBUM_ART_EXCEPTN, e.getMessage());
        } catch (IOException e) {
            TraceLog.exceptionLog("IOException: ", e);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_ALBUM_ART_EXCEPTN, e.getMessage());
        }
        return isEmptyAlbumArt;
    }

    /**
     * @brief Update the file error status message.
     * @param currentSource : current source.
     */
    private void updateFileErrorStatus(int currentSource) {
        TraceLog.entryLog();
        clearMetadata();
        // Update the current source name
        int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
        String sourceName = MediaUtils.getSourceNameUpdate(mContext, currentSource, deviceType);
        TraceLog.log(Log.INFO, TAG, "updateFileErrorStatus: currentSource : "
                + currentSource);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_FILE_ERR_STATUS_CRNT_STATUS,
                currentSource);
        int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
        if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mSourceName.setText(sourceName);
        }
        String errorMessage = "";
        int fileError = mMetadataPresenter.getErrorStatus();
        boolean isPlayControlsEnabled = false;
        // Update files not supported status message
        if ((currentSource == Constants.SourceType.BTA)
                && (fileError == Constants.ErrorStatus.PRESS_PLAY_MESSAGE)) {
            isPlayControlsEnabled = true;
            errorMessage = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_bt_textview_error_press_play);
        } else if (fileError == Constants.ErrorStatus.STOP_STATE_ERROR
                || ((fileError == Constants.ErrorStatus.UNKNOWN)
                && (deviceType == Constants.DeviceType.IPOD))) {
            errorMessage = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.text_stop_state_error);
        } else if (fileError == Constants.ErrorStatus.FILE_READING_ERROR
                && deviceType == Constants.DeviceType.MTP) {
            isPlayControlsEnabled = true;
            errorMessage = MediaUtils.getStringResource(getContext(),
                    hmi.common.resources.R.string.media_text_file_reading_error);
        } else {
            errorMessage = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_file_not_supported);
        }
        mSongName.setText(errorMessage);
        setStatusMessage(errorMessage);
        if (isPlayControlsEnabled) {
            updatePlayStatus(mMetadataPresenter.getCurrentPlayStatus());
            setProgressbarVisibility(MediaConstants.CONST_FALSE);
            clearTrackTime();
        } else {
            disablePlaybackControlIcons();
            showHideAux(View.VISIBLE, View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear elapsed and total time for 8.4' & 10.1'.
     * */
    private void clearTrackTime() {
        if (isAllViewsInitialized()) {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                mElapsedTimeText.setText(MediaConstants.EMPTY_STRING);
                mTotalTimeText.setText(MediaConstants.EMPTY_STRING);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED, " clearTrackTime");
        }
    }

    /**
     * @brief Setting the current source status message.
     * @param sourceStatus : Current source status.
     * @param sourceType : Current source type.
     * @param connStatus : Connection Status.
     * @param deviceType : Device Type.
     */
    private void updateStatusMessage(int sourceStatus, int sourceType, int connStatus,
                                     int deviceType, String deviceName) {
        TraceLog.entryLog();
        String statusMessage = MediaConstants.EMPTY_STRING;

        TraceLog.log(Log.INFO, TAG, "connection status: " + connStatus);
        TraceLog.log(Log.INFO, TAG, "SOURCE TYPE : " + sourceType);
        mLogUtility.info(MediaHmiLogIds
                        .MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_STATUS_MSG_SRC_STATUS_SRC_TYPE_CONN_STATUS_DEV_TYPE,
                new Integer[]{sourceStatus, sourceType, connStatus, deviceType});
        if (connStatus == Constants.ConnectionStatus.DISCONNECTED) {
            if (sourceType == Constants.SourceType.BTA) {
                statusMessage = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_bt_textview_error_no_device);
            } else if (sourceType == Constants.SourceType.CL_PROJECTION) {
                statusMessage = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_connect_carlife_device_message);
            } else {
                statusMessage = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_widget_usb_textview_msg_connect_device);
            }
            showHideAux(View.VISIBLE, View.GONE);
        } else {
            switch (sourceStatus) {
                case Constants.SourceState.READING:
                    if (sourceType == Constants.SourceType.BTA) {
                        statusMessage = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_bt_textview_error_no_device);
                    } else {
                        String readingString = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_textview_reading_device);

                        // Update the current source name
                        String sourceName = MediaUtils.getSourceNameUpdate(mContext, sourceType, deviceType);
                        int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
                        if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                                || screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                            mSourceName.setText(sourceName);
                        }
                        if (deviceName != null && !deviceName.equalsIgnoreCase(Constants.DEFAULT_DEVICE_NAME)) {
                            statusMessage = String.format(
                                    Locale.ENGLISH, READING_DEVICE_FORMAT, readingString, deviceName);
                        } else {
                            statusMessage = String.format(
                                    Locale.ENGLISH, READING_DEVICE_FORMAT, readingString, sourceName);
                        }
                    }
                    showHideAux(View.VISIBLE, View.GONE);
                    break;
                case Constants.SourceState.NO_MEDIA_FILES:
                    statusMessage = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_textview_no_media_files);
                    showHideAux(View.VISIBLE, View.GONE);
                    break;
                case Constants.SourceState.DEVICE_ERROR:
                    if (sourceType == Constants.SourceType.USB1
                            || sourceType == Constants.SourceType.USB2) {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            String connectErrorString = MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.text_device_connect_error);
                            if (deviceName != null && !deviceName.equalsIgnoreCase(Constants.DEFAULT_DEVICE_NAME)) {
                                statusMessage = String.format(
                                        Locale.ENGLISH, READING_DEVICE_FORMAT, deviceName, connectErrorString);
                            } else {
                                deviceName = MediaUtils.getSourceNameUpdate(mContext,
                                        sourceType, Constants.DeviceType.IPOD);
                                statusMessage = String.format(
                                        Locale.ENGLISH, READING_DEVICE_FORMAT, deviceName, connectErrorString);
                            }

                        } else {
                            statusMessage = MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.media_textview_usb_error);
                        }
                    } else {
                        statusMessage = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_textview_device_error);
                    }
                    showHideAux(View.VISIBLE, View.GONE);
                    break;
                case Constants.SourceState.DEVICE_DISCONNECTED:
                    if (sourceType == Constants.SourceType.BTA) {
                        statusMessage = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_bt_textview_error_no_device);
                    } else {
                        statusMessage = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_widget_usb_textview_msg_connect_device);
                    }
                    showHideAux(View.VISIBLE, View.GONE);
                    break;

                case Constants.SourceState.A2DP_CONNECTION_ERROR:
                    statusMessage = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_textview_bt_audio_not_available);
                    showHideAux(View.VISIBLE, View.GONE);
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "status type not handled: " + sourceStatus);
                    break;
            }
        }
        mSongName.setText(statusMessage);
        setStatusMessage(statusMessage);
        TraceLog.log(Log.INFO, TAG, "statusMessage : " + statusMessage);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_STATUS_MSG, statusMessage);

        TraceLog.exitLog();
    }

    /**
     * @brief method to update grayed out playback control buttons in the view
     */
    private void disablePlaybackControlIcons() {
        TraceLog.entryLog();
        Drawable drawable;
        if (isAllViewsInitialized()) {
            setProgressbarVisibility(false);
            drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_play_disabled_80);
            if (drawable != null) {
                setAlbumArtImageView(drawable, mPlayPauseButton);
                mPlayPauseButtonLayout.setBackground(getContext().getResources().getDrawable(hmi.common.resources
                        .R.drawable.widget_bt_bg_disabled, null));
                mPlayPauseButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                mPlayPauseButtonLayout.setTag(MediaStringConstants.DISABLED);
            }
            // Display next button image from external apk
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_fast_forward_disabled_80);
            } else {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_forward_disabled_80);
            }
            if (drawable != null) {
                setAlbumArtImageView(drawable, mNextButton);
                mNextButtonLayout.setBackground(getContext().getResources().getDrawable(hmi.common.resources
                        .R.drawable.widget_bt_bg_disabled, null));
                mNextButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                mNextButtonLayout.setTag(MediaStringConstants.DISABLED);
            }
            // Display previous button image from external apk
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_rewind_disabled_80);
            } else {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_previous_disabled_80);
            }
            if (drawable != null) {
                setAlbumArtImageView(drawable, mPrevButton);
                mPrevButtonLayout.setBackground(getContext().getResources().getDrawable(hmi.common.resources
                        .R.drawable.widget_bt_bg_disabled, null));
                mPrevButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                mPrevButtonLayout.setTag(MediaStringConstants.DISABLED);
            }
            setProgressbarVisibility(MediaConstants.CONST_FALSE);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED, " disablePlaybackControlIcons");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the artist and album name of the track.
     * @param mediaMetaData : Media track metadata.
     * @return String : artistAlbumName.
     */
    private String updateArtistAndAlbumName(MediaMetaData mediaMetaData) {
        TraceLog.entryLog();

        // fetch default value of unknown album from external apk;
        final String unknownArtist = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_unknown_artist);
        final String unknownAlbum = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_unknown_album);
        final String unKnown = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_unknown_metadata);
        SourceStateInfo sourceStateInfo = mMetadataPresenter.getCurrentSourceState();
        String artistName = MediaUtils.getTruncatedString(mediaMetaData.getArtist());
        TraceLog.log(Log.INFO, TAG, "artistName: " + artistName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_ARTIST_AND_ALBUM_NAME_ARTIST, artistName);
        if (TextUtils.isEmpty(artistName) || artistName.equals(MediaConstants.UNKNOWN_METADATA)) {
            artistName = unknownArtist;
        }
        String albumName = MediaUtils.getTruncatedString(mediaMetaData.getAlbumName());
        TraceLog.log(Log.INFO, TAG, "albumName: " + albumName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_ARTIST_AND_ALBUM_NAME_ALBUM, albumName);
        if (TextUtils.isEmpty(albumName) || albumName.equals(MediaConstants.UNKNOWN_METADATA)) {
            albumName = unknownAlbum;
        }
        String artistAlbumName = unKnown;
        boolean isAlexaLinked = mMetadataPresenter.isAlexaLinked();
        if (!(artistName.equals(unknownArtist) && albumName.equals(unknownAlbum))) {
            // Follow the framework: Artist – Album
            if (sourceStateInfo != null && Constants.SourceType.ALEXA == sourceStateInfo.getSourceType()) {
                if (isAlexaLinked) {
                    if (artistName.trim().length() <= 0 && albumName.trim().length() > 0) {
                        artistAlbumName = albumName;
                    } else if (artistName.trim().length() > 0 && albumName.trim().length() <= 0) {
                        artistAlbumName = artistName;
                    } else if (artistName.trim().length() <= 0) {
                        artistAlbumName = artistName;
                    } else {
                        artistAlbumName = String.format(Locale.ENGLISH, ARTIST_ALBUM_FORMAT, artistName, albumName);
                    }
                } else {
                    if (mArtistName != null) {
                        mArtistName.setText(MediaUtils.unicodeWrap(artistName));
                    }
                    if (mAlbumName != null) {
                        mAlbumName.setText(MediaUtils.unicodeWrap(albumName));
                    }
                }
            } else {
                artistAlbumName = String.format(Locale.ENGLISH, ARTIST_ALBUM_FORMAT, artistName, albumName);
            }
        }

        TraceLog.log(Log.INFO, TAG, "artistAlbumName: " + artistAlbumName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_UPDATE_ARTIST_AND_ALBUM_NAME_ARTISTALBUM,
                artistAlbumName);
        TraceLog.exitLog();
        return artistAlbumName;
    }

    /**
     * @brief Method to notify file error in current source.
     * @param errorType : file error type.
     */
    @Override
    public void onNotifyFileError(int errorType) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            mTrackInfoHandler.removeCallbacksAndMessages(null);
            mTrackInfoHandler.postDelayed(mTrackInfoAction, WIDGET_LOAD_TRACK_INFO_DELAY);
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED_ON_NOTIFY_FILE_ERR);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief method to update grayed out playback control buttons in the view
     */
    private void enablePlaybackControlIcons() {
        TraceLog.entryLog();
        Drawable drawable;
        drawable = MediaUtils.getImageResource(mContext,  hmi.common.resources.R.drawable.ic_pause_80);
        if (drawable != null) {
            setAlbumArtImageView(drawable, mPlayPauseButton);
            mPlayPauseButtonLayout.setTag(MediaStringConstants.ENABLED);
            mPlayPauseButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            mPlayPauseButtonLayout.setBackground(MediaUtils.getImageResource(getContext(),
                    hmi.common.resources.R.drawable.widget_bt_bg));
        }
        // Display next button image from external apk
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_fast_forward_selector_80);
        } else {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_forward_selector_80);
        }
        if (drawable != null) {
            setAlbumArtImageView(drawable, mNextButton);
            mNextButtonLayout.setTag(MediaStringConstants.ENABLED);
            mNextButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            mNextButtonLayout.setBackground(MediaUtils.getImageResource(getContext(),
                    hmi.common.resources.R.drawable.widget_bt_bg));
        }
        // Display previous button image from external apk
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_rewind_selector_80);
        } else {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_previous_selector_80);
        }
        if (drawable != null) {
            setAlbumArtImageView(drawable, mPrevButton);
            mPrevButtonLayout.setTag(MediaStringConstants.ENABLED);
            mPrevButtonLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            mPrevButtonLayout.setBackground(MediaUtils.getImageResource(getContext(),
                    hmi.common.resources.R.drawable.widget_bt_bg));
        }
        if (mIsProgressVisible) {
            setProgressbarVisibility(MediaConstants.CONST_TRUE);
        } else {
            setProgressbarVisibility(MediaConstants.CONST_FALSE);
        }
        TraceLog.exitLog();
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_PROGRESS_CHNGD_SEEK_TIME, seekTime);
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            mSeekBar.setProgress(mLastSeekProgress);
            if (mIsSliderTouched) {
                mPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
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
            mPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_STOP_TRKING_TOUCH_JUMP_TO_POSITION, seekTime);
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            mPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
        } else {
            mPlaybackControlPresenter.jumpToPosition(seekTime);
        }

        TraceLog.exitLog();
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
        if (viewId == R.id.rl_widget_next_icon) {
            skipDirection = Constants.SkipDirection.NEXT;
            seekDirection = Constants.SeekDirection.FAST_FORWARD;

        } else if (viewId == R.id.rl_widget_previous_icon) {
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
     * @brief Method to check current source supports progress bar.
     */
    private boolean checkProgressbarAvailability() {
        TraceLog.entryLog();
        boolean isAvailable = true;
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        int deviceType;
        if (sourceState != null && isAllViewsInitialized()) {
            int currentSource = sourceState.getSourceType();
            int connectionStatus = mPlaybackControlPresenter.getConnectionStatus(currentSource);
            deviceType = mPlaybackControlPresenter.getConnectedDeviceType(currentSource);
            if ((Constants.ConnectionStatus.CONNECTED == connectionStatus) && (Constants.ErrorStatus
                    .NO_ERROR == mPlaybackControlPresenter.getErrorStatus())) {
                TraceLog.log(Log.INFO, TAG, "Device connected:");

                if (Constants.SourceType.BTA == currentSource) {
                    if (mSeekBar != null) {
                        mSeekBar.getThumb().mutate().setAlpha(MediaConstants.CONST_ALPHA_MIN);
                    }
                    mBlockSeekbar = true;
                } else {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        isAvailable = mIsProgressVisible;
                    }
                    if (mSeekBar != null) {
                        mSeekBar.getThumb().mutate().setAlpha(MediaConstants.CONST_ALPHA_MAX);
                        mBlockSeekbar = false;
                    }
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED, " checkProgressbarAvailability");
        }
        return isAvailable;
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
        String ms = String.format(Locale.ENGLISH, HOURS_TIME_FORMAT_NONZERO, hours,
                minutes, sec - TimeUnit.MINUTES.toSeconds(TimeUnit.SECONDS.toMinutes(sec)));
        TraceLog.log(Log.INFO, TAG, "Formatted time: " + ms);
        TraceLog.exitLog();
        return ms;
    }

    /**
     * @brief Method to show or hide the aux and now playing layouts.
     * @param auxVisibility : int aux visible or not.
     * @param nowPayingVisibility : int now playing visible or not.
     */
    private void showHideAux(int auxVisibility, int nowPayingVisibility) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                mAuxConnectedLayout.setVisibility(auxVisibility);
                mNowPlayingLayout.setVisibility(nowPayingVisibility);
                mAlbumArtLayout.setVisibility(nowPayingVisibility);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED, " showHideAux");
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief  Method to get the Resource id.
     * @param  resourceId : resource id.
     * @return String : string value of the resource name.
     */
    @NonNull
    private String getResourceString(int resourceId) {
        TraceLog.entryLog();
        String text = "";
        try {
            text = MediaUtils.getStringResource(mContext, resourceId);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, noSuchFieldError);
        }
        TraceLog.exitLog();
        return text;
    }

    /**
     * @brief Method to disable seekbar
     * @param sourceType : int
     */
    private void disableSeekbar(int sourceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_DISABLE_SEEKBAR, sourceType);
        int deviceType = mPlaybackControlPresenter.getConnectedDeviceType(sourceType);
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
            case Constants.SourceType.CP_PROJECTION:
            case Constants.SourceType.AA_PROJECTION:
            case Constants.SourceType.CL_PROJECTION:
                if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL
                        || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                        || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                        || deviceType == Constants.DeviceType.PROJECTION_WIRED_AA
                        || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_AA) {
                    mSeekBar.setEnabled(false);
                } else if (deviceType == Constants.DeviceType.MTP
                        || deviceType == Constants.DeviceType.IPOD
                        || deviceType == Constants.DeviceType.MSC) {
                    mSeekBar.setEnabled(true);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid source");
                }
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Source not handled" + sourceType);
                break;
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
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                mPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
            }
        } else {
            final Runnable mAction = () -> {
                if (mTouched) {
                    TraceLog.log(Log.INFO, TAG, "Seek Start");
                    mPlaybackControlPresenter.seekMedia(new SeekInfo(Constants.SeekStatus.SEEK_START,
                            findAction(view, true)));
                }
            };
            switch (motionEvent.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mTouchTime = System.currentTimeMillis();
                    mTouched = true;
                    if (view.getTag() != null && !view.getTag().equals(MediaStringConstants.DISABLED)) {
                        mHandlerInstance.postDelayed(mAction, MediaConstants.HANDLER_DELAY);
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    TraceLog.log(Log.INFO, TAG, "Released");
                    if (mTouched) {
                        mHandlerInstance.removeCallbacks(mAction, null);
                        mHandlerInstance.removeCallbacksAndMessages(null);
                        long duration = getDuration();
                        TraceLog.log(Log.INFO, TAG, "LongPress duration" + duration);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_TOUCH_LONG_PRESS_DURATION,
                                String.valueOf(duration));
                        if (duration < MediaConstants.HANDLER_DELAY) {
                            TraceLog.log(Log.INFO, TAG, "SKIP");
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_TOUCH_SKIP);
                            mPlaybackControlPresenter.skip(findAction(view, false), MediaConstants.CONST_ONE);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "Seek Stop");
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_TOUCH_SEEK_STOP);
                            mPlaybackControlPresenter.seekMedia(new SeekInfo(Constants.SeekStatus.SEEK_STOP,
                                    findAction(view, true)));
                        }
                    }
                    mTouched = false;
                    break;
                case MotionEvent.ACTION_CANCEL:
                    long duration = getDuration();
                    if (mTouched && duration > MediaConstants.HANDLER_DELAY) {
                        mHandlerInstance.removeCallbacks(mAction, null);
                        mHandlerInstance.removeCallbacksAndMessages(null);
                        mPlaybackControlPresenter.seekMedia(new SeekInfo(Constants.SeekStatus.SEEK_STOP,
                                findAction(view, true)));
                    }
                    mTouched = false;
                    break;
                default:
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to get button pressed duration.
     */
    private long getDuration() {
        TraceLog.entryLog();
        long releaseTime = System.currentTimeMillis();
        long duration = releaseTime - mTouchTime;
        TraceLog.exitLog();
        return duration;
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
                if (viewId == R.id.rl_widget_next_icon) {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        handleNextPrevTouch(view, motionEvent);
                    } else {
                        if (mKeySenseMuteStatus != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                            mPlaybackControlPresenter.nextPressAction(pressAction);
                        } else {
                            if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                                mPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
                            }
                        }
                    }
                } else if (viewId == R.id.rl_widget_previous_icon) {
                    if (deviceType == Constants.DeviceType.IPOD) {
                        handleNextPrevTouch(view, motionEvent);
                    } else {
                        if (mKeySenseMuteStatus != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                            mPlaybackControlPresenter.previousPressAction(pressAction);
                        } else {
                            if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                                mPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
                            }
                        }
                    }
                } else if (viewId == R.id.rl_widget_play_icon) {
                    handleIdevicePlayPauseOnTouch(pressAction);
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
     * @brief Method to handle touch for devices except iDevice
     * @param view : object of View.
     * @param motionEvent : motion event.
     */
    private void handleTouchForOtherDevice(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        if (view != null && motionEvent != null) {
            SourceStateInfo sourceState = mPlaybackControlPresenter.getCurrentSourceState();
            int viewId = view.getId();
            if (sourceState != null && sourceState.getSourceType() != Constants.SourceType.ALEXA
                    && (viewId == R.id.rl_widget_next_icon || viewId == R.id.rl_widget_previous_icon)) {
                handleNextPrevTouch(view, motionEvent);
            } else {
                if (motionEvent.getAction() == MotionEvent.ACTION_UP) {
                    if (viewId == R.id.rl_widget_play_icon) {
                        handlePlayPauseOnClick();
                    } else if (viewId == R.id.rl_widget_next_icon
                            || viewId == R.id.rl_widget_previous_icon) {
                        handleNextPrevOnClick(view);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "view or motionEvent is null");
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "view or motionEvent is null");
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_CLICK_CRNT_PL_STATUS, currentPlayStatus);
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            mPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
        } else {
            if (Constants.PlayStatus.PLAY == currentPlayStatus) {
                TraceLog.log(Log.INFO, TAG, "pause");
                mPlaybackControlPresenter.pause();
            } else {
                TraceLog.log(Log.INFO, TAG, "play");
                mPlaybackControlPresenter.play();
            }
        }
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
            if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            } else {
                TraceLog.log(Log.INFO, TAG, "SKIP");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ON_TOUCH_SKIP);
                mPlaybackControlPresenter.skip(findAction(view, false), MediaConstants.CONST_ONE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle iDevice play/pause on touch.
     * @param pressAction : pressAction.
     */
    private void handleIdevicePlayPauseOnTouch(int pressAction) {
        TraceLog.entryLog();
        if (mKeySenseMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            if (pressAction == Constants.KEY_PRESS_DOWN) {
                mPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
            }
        } else {
            if (pressAction == Constants.KEY_PRESS_DOWN) {
                mPlayStatusOnTouch = mPlaybackControlPresenter.getCurrentPlayStatus();
            }
            TraceLog.log(Log.INFO, TAG, "mPlayStatusOnTouch : " + mPlayStatusOnTouch);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_HANDLE_IDEVICE_PLAY_PAUSE_STATUS,
                    mPlayStatusOnTouch);
            if (Constants.PlayStatus.PLAY == mPlayStatusOnTouch) {
                TraceLog.log(Log.INFO, TAG, "pause");
                mPlaybackControlPresenter.pausePressAction(pressAction);
            } else {
                TraceLog.log(Log.INFO, TAG, "play");
                mPlaybackControlPresenter.playPressAction(pressAction);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get coordinates of view.
     * @param view : object of View.
     * @return Point :x, y coorfdinates of view
     */
    private Point getCoordinateOfView(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        int x = location[0];
        int y = location[1];
        return new Point(x, y);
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
     * @brief Method to get current status.
     * @param statusMessage : Current status message.
     */
    private void setStatusMessage(String statusMessage) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                mStatusMessage.setText(statusMessage);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED, " setStatusMessage");
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief Function to check source and update the track number.
     *  @param currentTrack : currentTrack
     *  @param totalTrack : totalTrack
     *  @param count : count
     */
    private void checkSourceAndUpdateTrackNumber(int currentTrack, int totalTrack, int count) {
        TraceLog.entryLog();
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
        if (isAllViewsInitialized()) {
            // Set current and total track information
            if ((currentTrack == Constants.DEFAULT_INT_VALUE_ZERO)
                    || (totalTrack == Constants.DEFAULT_INT_VALUE_ZERO)) {
                mTrackInfo.setVisibility(View.GONE);
            } else {
                String trackNumberFormat = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_total_song_count);
                String trackNumberInfo = String.format(trackNumberFormat, currentTrack, totalTrack);
                mTrackInfo.setVisibility(View.VISIBLE);
                mTrackInfo.setText(trackNumberInfo);
            }
            TraceLog.log(Log.INFO, TAG, "currentTrack: " + currentTrack);
            TraceLog.log(Log.INFO, TAG, "totalTrack: " + totalTrack);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_NUM_CRNT_TRACK, currentTrack);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_NUM_TOTAL_TRACK, totalTrack);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED, " updateTrackNumber");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify indexing status.
     * @param indexingStatus : indexing status.
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (MediaUtils.isTenPointOneP(mContext) && mContainerWidth == MediaConstants.WIDGET_HALF) {
                TrackInfo mediaTrackInfo = mMetadataPresenter.getCurrentTrackInfo();
                if (mediaTrackInfo != null && indexingStatus != null) {
                    checkSourceAndUpdateTrackNumber(mediaTrackInfo.getCurrentTrack(),
                            mediaTrackInfo.getTotalTrack(), indexingStatus.getCount());
                    int indexStatus = indexingStatus.getIndexingProgress();
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_NOTIFY_INDEXING_STATUS, indexStatus);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MetadataFragment onNotifyIndexingStatus mediaTrackInfo");
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_FRAG_ON_NOTIFY_INDEXING_STATUS);
            }
        } else  {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_WIDGET_NOW_PL_FRAG_ADDED_FAILED, " onNotifyIndexingStatus");
        }
        TraceLog.exitLog();
    }
}
