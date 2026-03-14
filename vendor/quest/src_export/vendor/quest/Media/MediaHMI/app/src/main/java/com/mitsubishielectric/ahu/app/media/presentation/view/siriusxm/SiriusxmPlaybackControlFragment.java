/**
 * @file        SiriusxmPlaybackControlFragment.java
 * @brief       This file contains the implementation of playback controls of Siriusxm fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.content.Context;
import android.media.AudioManager;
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
import androidx.core.content.ContextCompat;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.DirectTuneCallback;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LinearTunerCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for SiriusXM PlaybackControlFragment class.
 *        This class contains the implementations for Playback controls like.
 *        Seek Up, Seek Down etc. and also extends MediaBaseFragment class.
 */
public class SiriusxmPlaybackControlFragment extends MediaBaseFragment implements
        ISiriusxmPlaybackControlView, View.OnClickListener, View.OnLongClickListener {

    /**
     * String to store name of SiriusxmPlaybackControlFragment class.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * Variable to store play icon.
     */
    private ImageView mPlayButton;

    /**
     * Variable to store pause icon.
     */
    private ImageView mPauseButton;

    /**
     * Variable to store pause button layout.
     */
    private RelativeLayout mPauseButtonLayout;

    /**
     * Variable to store object of ISiriusxmPlaybackControlPresenter.
     */
    private ISiriusxmPlaybackControlPresenter mSiriusxmPlaybackControlPresenter;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store next button image view.
     */
    private ImageView mNextButton;

    /**
    * Variable to store next button layout.
    */
    private RelativeLayout mNextButtonLayout;

    /**
     * Variable to store previous button image view.
     */
    private ImageView mPrevButton;

    /**
     * Variable to store previous button layout.
     */
    private RelativeLayout mPrevButtonLayout;

    /**
     * Variable to store playbutton layout.
     */
    private RelativeLayout mPlayButtonLayout;

    /**
     * Variable to store live text.
     */
    private TextView mTextLivePoint;

    /**
     * Variable to store live text layout.
     */
    private RelativeLayout mLivePointLayout;

    /**
     * Variable to store INotifySiriusxmPlaying.
     */
    private INotifySiriusxmPlaying mNotifySiriusxmPlaying;

    /**
     * Variable to store LinearTunerCallback instance.
     */
    private LinearTunerCallback mLinearTunerCallback;

    /**
     * Variable to store the status of Forward controls.
     */
    private boolean mForwardEnable = true;

    /**
     * Variable to store the status of Backward controls.
     */
    private boolean mBackWardEnable = true;

    /**
     * Variable to store the status of Live controls.
     */
    private boolean mLiveEnable = true;

    /**
     * Variable to store the status of Play controls.
     */
    private boolean mPlayEnable = true;

    /**
     * Variable to store the status of Pause controls.
     */
    private boolean mPauseEnable = true;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the visibility of play pause control.
     */
    private  boolean mVisibilityStatus;

    /**
     * Variable to store DirectTuneCallback instance.
     */
    private DirectTuneCallback mDirectTuneCallback;

    /**
     * @brief Siriusxm Playback Control fragment Constructor.
     */
    public SiriusxmPlaybackControlFragment() {
        mSiriusxmPlaybackControlPresenter =
                new SiriusxmPlaybackControlPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mSiriusxmPlaybackControlPresenter);
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : object of LayoutInflater.
     * @param  container : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View : object of View.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_playback_control_siriusxm, container, false);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_FRAGMENT_ON_CREATE_VIEW);
        mPlayButtonLayout = view.findViewById(R.id.relative_layout_sxm_play);
        mPlayButtonLayout.setOnClickListener(this);
        mPlayButton = view.findViewById(R.id.image_play_icon);
        mNextButtonLayout = view.findViewById(R.id.relative_layout_sxm_next);
        mNextButton = view.findViewById(R.id.image_seeknext_icon);
        mNextButtonLayout.setOnClickListener(this);
        mNextButtonLayout.setOnLongClickListener(this);
        mPrevButtonLayout = view.findViewById(R.id.relative_layout_sxm_seekprevious);
        mPrevButton = view.findViewById(R.id.image_seekprevious_icon);
        mPrevButtonLayout.setOnClickListener(this);
        mPrevButtonLayout.setOnLongClickListener(this);
        mPauseButtonLayout = view.findViewById(R.id.relative_layout_sxm_pause);
        mPauseButton = view.findViewById(R.id.image_pause_icon);
        mPauseButtonLayout.setOnClickListener(this);
        mLivePointLayout = view.findViewById(R.id.relative_layout_sxm_live);
        mTextLivePoint = view.findViewById(R.id.text_view_live_text);
        mTextLivePoint.setText(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_siriusxm_widget_live_text));
        mLivePointLayout.setOnClickListener(this);
        Context viewContext = view.getContext();
        mAudioManager = (AudioManager) viewContext.getSystemService(Context.AUDIO_SERVICE);
        Bundle bundle = getArguments();
        if (bundle != null) {
            mVisibilityStatus = bundle.getBoolean(MediaConstants.BUNDLE_PLAYHEAD_CONTROL_STATUS);
            if (getArguments() != null && getArguments().containsKey(MediaConstants.BUNDLE_PLAYHEAD_TOUCH_STATUS)) {
                mNotifySiriusxmPlaying = getArguments().getParcelable(MediaConstants.BUNDLE_PLAYHEAD_TOUCH_STATUS);
            }
            if (getArguments() != null && getArguments().containsKey(MediaConstants.BUNDLE_PARCEL_KEY)) {
                mLinearTunerCallback = getArguments().getParcelable(MediaConstants.BUNDLE_PARCEL_KEY);
            }
            if (getArguments() != null && getArguments().containsKey(MediaConstants.BUNDLE_DIRECT_TUNE_PARCEL_KEY)) {
                mDirectTuneCallback = bundle.getParcelable(MediaConstants.BUNDLE_DIRECT_TUNE_PARCEL_KEY);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "SiriusxmPlaybackControlFragment : Bundle is null");
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment Lifecycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mSiriusxmPlaybackControlPresenter.getCurrentPlayState();
        mSiriusxmPlaybackControlPresenter.getForwardButtonStatus();
        TraceLog.log(Log.INFO, TAG, "onResume");
    }

    /**
     * @brief Method to destroy the view.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_FRAGMENT_ON_DESTROY);
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.relative_layout_sxm_seekprevious) {
            onClickSeekPrevious();
        } else if (viewId == R.id.relative_layout_sxm_next) {
            onClickSeekNext();
        } else if (viewId == R.id.relative_layout_sxm_play) {
            onClickPlayIcon();
        } else if (viewId == R.id.relative_layout_sxm_pause) {
            onClickPauseIcon();
        } else if (viewId == R.id.relative_layout_sxm_live) {
            onClickLiveText();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_FRAGMENT_CLICK_NOT_HANDLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onViewCreated.
     * @param view               : Object of View.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (mVisibilityStatus) {
            enablePlayHeadControls();
        } else {
            disablePlayHeadControls();
        }
    }

    /**
     * @brief Method to add Progress bar in Now Playing screen.
     */
    private void notifySiriusxmProgressBar() {
        if (mNotifySiriusxmPlaying != null) {
            mNotifySiriusxmPlaying.notifyPlayheadTouch();
        } else {
            TraceLog.log(Log.INFO, TAG, "mNotifySiriusxmPlaying is null");
        }
    }

    /**
     * @brief Method to notify when the play state changes.
     * @param playState : Playing state.
     */
    @Override
    public void onNotifyPlayState(int playState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYBACK_CONTROL_ON_NOTIFY_PLAYSTATE);
        if (playState == SiriusxmConstants.PlayState.PLAY) {
            mPauseButtonLayout.setVisibility(View.VISIBLE);
            mPauseEnable = true;
            updatePauseButton(true);
            mPlayButtonLayout.setVisibility(View.GONE);
        } else if (playState == SiriusxmConstants.PlayState.PAUSE) {
            mPlayButtonLayout.setVisibility(View.VISIBLE);
            mPlayEnable = true;
            updatePlayButton(true);
            mPauseButtonLayout.setVisibility(View.GONE);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "playState other than PLAY and PAUSE");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show play button.
     */
    @Override
    public void showPlayIcon() {
        mPlayButtonLayout.setVisibility(View.VISIBLE);
        mPauseButtonLayout.setVisibility(View.GONE);
    }

    /**
     * @brief Method to show the pause icon.
     */
    @Override
    public void showPauseIcon() {
        mPlayButtonLayout.setVisibility(View.GONE);
        mPauseButtonLayout.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to set the skip forward to Live
     */
    @Override
    public void showLiveIcon() {
        mLiveEnable = true;
        mBackWardEnable = true;
        updatePrevButton(true);
        mNextButtonLayout.setVisibility(View.GONE);
        mLivePointLayout.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to set the backward button disabled.
     */
    @Override
    public void disableSkipBackward() {
        TraceLog.log(Log.INFO, TAG, "Skip disableSkipBackward");
        mLivePointLayout.setVisibility(View.GONE);
        mNextButtonLayout.setVisibility(View.VISIBLE);
        updateNextButton(true);
        mBackWardEnable = false;
        updatePrevButton(false);
    }

    /**
     * @brief Method to show the skip forward icon.
     */
    @Override
    public void showSkipForward() {
        TraceLog.log(Log.INFO, TAG, "Skip showSkipForward");
        mBackWardEnable = true;
        mNextButtonLayout.setVisibility(View.VISIBLE);
        updateNextButton(true);
        mLivePointLayout.setVisibility(View.GONE);
        updatePrevButton(true);
    }

    /**
     * @brief Method to disable the skip back icon.
     */
    @Override
    public void disableSkipBackIcon() {
        TraceLog.log(Log.INFO, TAG, "Skip backward disabled");
        mBackWardEnable = false;
        updatePrevButton(false);
    }

    /**
     * @brief Method to disable the skip forward icon.
     */
    @Override
    public void disableSkipForwardIcon() {
        TraceLog.log(Log.INFO, TAG, "Skip forward disabled");
        updateNextButton(false);
        mForwardEnable = false;
    }

    /**
     * @brief Method to disable the play icon.
     */
    @Override
    public void disablePlayIcon() {
        mPlayEnable = false;
        updatePlayButton(false);
    }

    /**
     * @brief Method to disable pause icon.
     */
    @Override
    public void disablePauseIcon() {
        updatePauseButton(false);
        mPauseEnable = false;
    }

    /**
     * @breif  Method to override the long click.
     * @param  view : Object of view.
     * @return boolean : True or false.
     */
    @Override
    public boolean onLongClick(View view) {
        int viewId = view.getId();
        if (viewId == R.id.relative_layout_sxm_next) {
            onLongClickNext();
        } else if (viewId == R.id.relative_layout_sxm_seekprevious) {
            onLongClickPrev();
        } else {
            TraceLog.log(Log.INFO, TAG, "unhandled case");
        }
        return true;
    }

    /**
     * @brief Method to update previous button
     * @param status : disable and enable status.
     */
    public void updatePrevButton(boolean status) {
        TraceLog.log(Log.INFO, TAG, "widget updatePrevButton" + status);
        if (status) {
            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                mPrevButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable.ic_rewind_56));
            } else if (MediaUtils.isSeven(getContext())) {
                mPrevButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable.ic_previous_80));
            } else {
                TraceLog.log(Log.INFO, TAG, "invalid screen size");
            }
        } else {
            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                mPrevButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources
                                .R.drawable.ic_rewind_disabled_56));
            } else if (MediaUtils.isSeven(getContext())) {

                mPrevButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources
                                .R.drawable.ic_previous_disabled_80));
            } else {
                TraceLog.log(Log.INFO, TAG, "invalid screen size");
            }
        }
    }

    /**
     * @brief Method to update next button
     * @param status : disable and enable status.
     */
    public void updateNextButton(boolean status) {
        TraceLog.log(Log.INFO, TAG, "widget updateNextButton" + status);
        if (status) {

            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                mNextButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable.ic_fast_forward_56));
            } else if (MediaUtils.isSeven(getContext())) {
                mNextButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable.ic_forward_80));
            } else {
                TraceLog.log(Log.INFO, TAG, "invalid screen size");
            }
        } else {
            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                mNextButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources
                                .R.drawable.ic_fast_forward_disabled_56));
            } else if (!MediaUtils.isSeven(getContext())) {
                mNextButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources
                                .R.drawable.ic_forward_disabled_80));
            } else {
                TraceLog.log(Log.INFO, TAG, "invalid screen size");
            }
        }
    }

    /**
     * @brief Method to update play button
     * @param status : disable and enable status.
     */
    public void updatePlayButton(boolean status) {
        TraceLog.log(Log.INFO, TAG, "widget updatePlayButton" + status);
        if (status) {
            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                mPlayButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable.ic_play_56));
            } else if (MediaUtils.isSeven(getContext())) {
                mPlayButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable.ic_play_80));
            } else {
                TraceLog.log(Log.INFO, TAG, "invalid screen size");
            }
        } else {
            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                mPlayButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable.ic_play_disabled_64));
            } else if (MediaUtils.isSeven(getContext())) {
                mPlayButton.setImageDrawable(
                        MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable.ic_play_disabled_80));
            } else {
                TraceLog.log(Log.INFO, TAG, "invalid screen size");
            }
        }

    }

    /**
     * @brief Method to update pause button
     * @param status : disable and enable status.
     */
    public void updatePauseButton(boolean status) {
        TraceLog.log(Log.INFO, TAG, "widget updatePauseButton" + status);
        if (status) {
            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                mPauseButton.setImageDrawable(ContextCompat.getDrawable(getContext(),
                        hmi.common.resources.R.drawable.ic_pause_56));
            } else if (MediaUtils.isSeven(getContext())) {
                mPauseButton.setImageDrawable(ContextCompat.getDrawable(getContext(),
                        hmi.common.resources.R.drawable.ic_pause_80));
            } else {
                TraceLog.log(Log.INFO, TAG, "invalid screen size");
            }
        } else {
            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                mPauseButton.setImageDrawable(ContextCompat.getDrawable(getContext(),
                        hmi.common.resources.R.drawable.ic_pause_disabled_56));
            } else if (MediaUtils.isSeven(getContext())) {
                mPauseButton.setImageDrawable(ContextCompat.getDrawable(getContext(),
                        hmi.common.resources.R.drawable.ic_pause_disabled_80));
            } else {
                TraceLog.log(Log.INFO, TAG, "invalid screen size");
            }
        }
    }

    /**
     * @brief Method to enable the play head controls.
     */
    public void enablePlayHeadControls() {
        if (getView() != null) {
            mForwardEnable = true;
            mBackWardEnable = true;
            mPlayEnable = true;
            mPauseEnable = true;
            updatePlayButton(true);
            updateNextButton(true);
            updatePrevButton(true);
            updatePauseButton(true);

        } else {
            TraceLog.log(Log.INFO, TAG, "enablePlayHeadControls : view not created");
        }
    }

    /**
     * @brief Method to disable the play head controls.
     */
    public void disablePlayHeadControls() {
        if (getView() != null) {
            mForwardEnable = false;
            mBackWardEnable = false;
            mPlayEnable = false;
            mPauseEnable = false;
            updatePlayButton(false);
            updateNextButton(false);
            updatePrevButton(false);
            updatePauseButton(false);

        } else {
            TraceLog.log(Log.INFO, TAG, "disablePlayHeadControls : view not created");
        }
    }

    /**
     * @brief  Method to get keySense value.
     */
    public int getKeySenseValue() {
        return mSiriusxmPlaybackControlPresenter.getKeySenseValue();
    }

    /**
     * @brief Method to show click on PREVIOUS press
     */
    private void onClickSeekPrevious() {
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_FRAGMENT_KEY_SENSE_MUTE_STATE_ON);
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (mBackWardEnable) {
                notifySiriusxmProgressBar();
                TraceLog.log(Log.INFO, TAG, "Active click");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_FRAGMENT_PREV_ICON_CLICK);
                mSiriusxmPlaybackControlPresenter.seek(SiriusxmConstants.TimeShift.BACKWARD, MediaConstants.CONST_ONE);
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "inactive click");
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
                mPrevButtonLayout.setSoundEffectsEnabled(false);
            }
        }
    }

    /**
     * @brief Method to show click on NEXT press
     */
    private void onClickSeekNext() {
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_FRAGMENT_KEY_SENSE_MUTE_STATE_ON, "onClickSeekNext");
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (mForwardEnable) {
                notifySiriusxmProgressBar();
                TraceLog.log(Log.INFO, TAG, "Next icon click");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_FRAGMENT_NEXT_ICON_CLICK);
                mSiriusxmPlaybackControlPresenter.seek(SiriusxmConstants.TimeShift.FORWARD, MediaConstants.CONST_ONE);
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            } else {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
                mNextButtonLayout.setSoundEffectsEnabled(false);
            }
        }
    }

    /**
     * @brief Method to show click on PLAY press
     */
    private void onClickPlayIcon() {
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_FRAGMENT_KEY_SENSE_MUTE_STATE_ON, "onClickPlayIcon");
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (mPlayEnable) {
                notifySiriusxmProgressBar();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_FRAGMENT_CLICK_NOT_HANDLED,
                        "SxmPlaybackControlFrgament :request play state play");
                mSiriusxmPlaybackControlPresenter.requestPlayState(SiriusxmConstants.PlayState.PLAY);
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            } else {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
            }
        }
    }

    /**
     * @brief Method to show click on PAUSE press
     */
    private void onClickPauseIcon() {
        if (mPauseEnable) {
            notifySiriusxmProgressBar();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_FRAGMENT_CLICK_NOT_HANDLED,
                    "SxmPlaybackControlFrgament :request play state pause");
            mSiriusxmPlaybackControlPresenter.requestPlayState(SiriusxmConstants.PlayState.PAUSE);
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
            }
        } else {
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        }
    }

    /**
     * @brief Method to show click on LIVE press
     */
    private void onClickLiveText() {
        if (mLiveEnable) {
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to seek to LIVE on long press
     */
    private void onLongClickNext() {
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_FRAGMENT_KEY_SENSE_MUTE_STATE_ON, "onLongClickNext");
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (mForwardEnable) {
                notifySiriusxmProgressBar();
                mSiriusxmPlaybackControlPresenter.seek(SiriusxmConstants.TimeShift
                        .LIVE, MediaConstants.CONST_ONE);
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            } else {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
            }
        }
    }

    /**
     * @brief Method to seek to start on long press
     */
    private void onLongClickPrev() {
        if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_FRAGMENT_KEY_SENSE_MUTE_STATE_ON, "onLongClickPrev");
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (mBackWardEnable) {
                notifySiriusxmProgressBar();
                mSiriusxmPlaybackControlPresenter.seek(SiriusxmConstants.TimeShift
                        .BEGINNING_OF_BUFFER, MediaConstants.CONST_ONE);
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            } else {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
            }
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "SiriusxmPlaybackControlFragment onTuneKnobScrolledLeft ");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "SiriusxmPlaybackControlPresenter "
                + "getCurrentFragment PLAYING_FRAGMENT" + mSiriusxmPlaybackControlPresenter.getCurrentFragment());
        if (mSiriusxmPlaybackControlPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
            navigateToPlayingFragment(MediaConstants.CONST_PREV_CHANNEL_MODE);
        } else {
            TraceLog.log(Log.INFO, TAG, "SiriusxmPlaybackControlFragment onTuneKnobScrolledLeft is null");
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "SiriusxmPlaybackControlFragment onTuneKnobScrolledRight");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "SiriusxmPlaybackControlFragment "
                + "onTuneKnobScrolledRight" + mSiriusxmPlaybackControlPresenter.getCurrentFragment());
        if (mSiriusxmPlaybackControlPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
            navigateToPlayingFragment(MediaConstants.CONST_NEXT_CHANNEL_MODE);
        } else {
            TraceLog.log(Log.INFO, TAG, "SiriusxmPlaybackControlFragment onTuneKnobScrolledRight is null");
        }
    }

    /**
     * @brief This method is to navigate to SxmLinearTunerFragment
     * @param channelMode : Channel Mode, prev or next.
     */
    private void navigateToPlayingFragment(int channelMode) {
        int channelIndex = SiriusXmConstants.CONST_ZERO;
        if (mSiriusxmPlaybackControlPresenter != null) {
            channelIndex = mSiriusxmPlaybackControlPresenter.nearChannelFinder(channelMode);
        }

        TraceLog.log(Log.INFO, TAG, "Updated ChannelIndex" + channelIndex);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAYBACK_CONTROL_FRAGMENT_CHANNEL_INDEX, channelIndex);

        if (mLinearTunerCallback != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "SxmPlayBackControlFrag "
                    + "navigateToPlayingFragment mLinearTunerCallback");
            mLinearTunerCallback.doLinearTunerTransaction(channelIndex, channelMode, mDirectTuneCallback);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds
                    .SXM_PLAYBACK_CONTROL_FRAGMENT_LINEAR_TUNER_CALLBACK_NULL);
        }
    }

    /**
     * @brief Method used to notify play head controls.
     * @param playHeadControl : Object containing play head control data.
     */
    @Override
    public void notifyPlayHeadControl(PlayHeadControl playHeadControl) {
        boolean isBackwardSkipAllowed = playHeadControl.isBackwardSkipAllowed();
        boolean isForwardSkipAllowed = playHeadControl.isForwardSkipAllowed();
        TraceLog.log(Log.INFO, TAG, "notifyPlayHeadControl isBackwardSkipAllowed:"
                + isBackwardSkipAllowed + " isForwardSkipAllowed:" + isForwardSkipAllowed);
        mForwardEnable = isForwardSkipAllowed;
        mBackWardEnable = isBackwardSkipAllowed;
        if (isForwardSkipAllowed) {
            showSkipForward();
        } else {
            showLiveIcon();
        }
        if (!isBackwardSkipAllowed) {
            disableSkipBackward();
        }
    }

    /**
     * @brief This interface contains the methods to notify the siriusxm playing
     *        fragment when the user interacts with play head controls.
     */
    public interface INotifySiriusxmPlaying {
        /**
         * @brief Method to notify playing fragment.
         */
        void notifyPlayheadTouch();
    }
}