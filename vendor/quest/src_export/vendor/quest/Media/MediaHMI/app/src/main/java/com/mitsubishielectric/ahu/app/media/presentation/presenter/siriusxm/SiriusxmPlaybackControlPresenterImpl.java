/**
 * @file        SiriusxmPlaybackControlPresenterImpl.java
 * @brief       This file contains the playback control radio presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmPlaybackControlModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmPlaybackControlModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmPlaybackControlView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of siriusxm playback control Presenter class.
 *        This class contain implementation for siriusxm playback control presenter class.
 */
public class SiriusxmPlaybackControlPresenterImpl extends MediaBasePresenterImpl
        implements ISiriusxmPlaybackControlPresenter {

    /**
     * Variable store object of ISiriusxmPlaybackControlView.
     */
    private ISiriusxmPlaybackControlView mSiriusxmPlaybackControlView;

    /**
     * Variable store object of ISiriusxmPlaybackControlModel.
     */
    private ISiriusxmPlaybackControlModel mSiriusxmPlaybackControlModel;

    /**
     * Variable to store object of MetadataInfo.
     */
    private MetadataInfo mMetadataInfo;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief PlaybackControlPresenterImpl constructor.
     * @param playbackControlView : object of IPlaybackControlView.
     */
    public SiriusxmPlaybackControlPresenterImpl(ISiriusxmPlaybackControlView playbackControlView) {
        mSiriusxmPlaybackControlView = playbackControlView;
        mSiriusxmPlaybackControlModel = new SiriusxmPlaybackControlModelImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        // Initialize media base presenter class
        initBasePresenter(mSiriusxmPlaybackControlView, mSiriusxmPlaybackControlModel);
    }

    /**
     * @brief Method to request siriusxm seek.
     * @param direction : seek next/previous station.
     * @param mode : seek mode.
     */
    @Override
    public void seek(int direction, int mode) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_PRESENTER_SEEK_DIRECTION, direction);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PLAY_BACK_CONTROL_PRESENTER_SEEK_MODE, mode);
        mSiriusxmPlaybackControlModel.setPlaybackPressed(true);
        if (direction == SiriusxmConstants.TimeShift.FORWARD || direction == SiriusxmConstants.TimeShift.BACKWARD) {
            onSeekForwardOrBackward(direction, mode);
        } else if (direction == SiriusxmConstants.TimeShift.LIVE) {
            mSiriusxmPlaybackControlModel.seek(direction, mode);
        } else if (direction == SiriusxmConstants.TimeShift.BEGINNING_OF_BUFFER) {
            mSiriusxmPlaybackControlModel.seek(direction, mode);
        } else {
            TraceLog.log(Log.INFO, TAG, "Direction other than Forward, Backward and Live");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify the playing state.
     * @param playState : Playing state.
     */
    @Override
    public void onNotifyPlayState(int playState) {
        TraceLog.entryLog();
        mSiriusxmPlaybackControlView.onNotifyPlayState(playState);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mSiriusxmPlaybackControlModel.playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return mSiriusxmPlaybackControlModel.getKeySenseValue();
    }

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playSoundEffect(int toneType) {
        TraceLog.entryLog();
        mSiriusxmPlaybackControlModel.playSoundEffect(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playAlert(int toneType) {
        TraceLog.entryLog();
        mSiriusxmPlaybackControlModel.playAlert(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for request play state change.
     * @param playState : Integer which should be PlayState.PLAY, PlayState.PAUSE.
     */
    @Override
    public int requestPlayState(int playState) {
        TraceLog.entryLog();
        if (playState == SiriusxmConstants.PlayState.PLAY) {
            mSiriusxmPlaybackControlView.disablePlayIcon();
        } else {
            mSiriusxmPlaybackControlView.disablePauseIcon();
        }
        mSiriusxmPlaybackControlModel.setPlaybackPressed(true);
        TraceLog.exitLog();
        return mSiriusxmPlaybackControlModel.requestPlayState(playState);
    }

    /**
     * @brief  This method is called to get current play state saved in common info.
     * @return PlayState : The current play state integer.
     */
    @Override
    public int getCurrentPlayState() {
        TraceLog.entryLog();
        int status = mSiriusxmPlaybackControlModel.getCurrentPlayState();
        if (status == SiriusxmConstants.PlayState.PLAY) {
            mSiriusxmPlaybackControlView.showPauseIcon();
        } else {
            mSiriusxmPlaybackControlView.showPlayIcon();
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Callback method to notify siriusxm metadata.
     * @param metadataInfo : Metadata info.
     */
    @Override
    public void onNotifyMetaDataChange(MetadataInfo metadataInfo) {
        TraceLog.entryLog();
        mMetadataInfo = metadataInfo;
        if (metadataInfo != null) {
            if (!metadataInfo.isForwardSkipAllowed()) {
                mSiriusxmPlaybackControlView.showLiveIcon();
            } else {
                mSiriusxmPlaybackControlView.showSkipForward();
            }
            if (!metadataInfo.isBackwardSkipAllowed()) {
                mSiriusxmPlaybackControlView.disableSkipBackward();
            } else {
                TraceLog.log(Log.INFO, TAG,
                        "onNotifyMetaDataChange MetadataInfo isBackwardSkipAllowed true");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the forward button satus.
     */
    @Override
    public void getForwardButtonStatus() {
        TraceLog.entryLog();
        if (mMetadataInfo == null) {
            mMetadataInfo = mSiriusxmPlaybackControlModel.getCurrentMetadataInfo();
        }
        if (mMetadataInfo != null) {
            if (!mMetadataInfo.isForwardSkipAllowed()) {
                mSiriusxmPlaybackControlView.showLiveIcon();
            } else {
                mSiriusxmPlaybackControlView.showSkipForward();
            }

            if (!mMetadataInfo.isBackwardSkipAllowed()) {
                mSiriusxmPlaybackControlView.disableSkipBackward();
            } else {
                TraceLog.log(Log.INFO, TAG,
                        "getForwardButtonStatus MetadataInfo isBackwardSkipAllowed true");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "MetadataInfo is nul");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method called on seeking forward and backward direction
     * @param direction : Seek direction
     * @param mode : seeking mode
     */
    private void onSeekForwardOrBackward(int direction, int mode) {
        mMetadataInfo = mSiriusxmPlaybackControlModel.getCurrentMetadataInfo();
        TraceLog.log(Log.INFO, TAG, "Skip called with direction" + direction);
        if (mMetadataInfo != null) {
            TraceLog.log(Log.INFO, TAG, "Metatdata info : " + mMetadataInfo.toString());
        }
        if (direction == SiriusxmConstants.TimeShift.FORWARD && mMetadataInfo != null) {
            mSiriusxmPlaybackControlView.disableSkipForwardIcon();
            if (mMetadataInfo.isForwardSkipAllowed()) {
                mSiriusxmPlaybackControlModel.seek(direction, mode);
            } else {
                mSiriusxmPlaybackControlView.showLiveIcon();
            }

        } else if (direction == SiriusxmConstants.TimeShift.BACKWARD && mMetadataInfo != null) {
            mSiriusxmPlaybackControlView.disableSkipBackIcon();
            if (mMetadataInfo.isBackwardSkipAllowed()) {
                mSiriusxmPlaybackControlModel.seek(direction, mode);
            } else if (!mMetadataInfo.isBackwardSkipAllowed()) {
                mSiriusxmPlaybackControlView.disableSkipBackward();
            } else {
                TraceLog.log(Log.INFO, TAG,
                        " Metadatainfo is other than BackwardSkip allowed and not allowed");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Unhandled case");
        }
    }

    /**
     * @brief This method is used to get the flag value which is used to check if
     *        NowPlayUpdateEvent is triggered.
     * @return boolean : Returns flag value
     */
    @Override
    public boolean getNowPlayUpdateReceiveFlag() {
        return mSiriusxmPlaybackControlModel.getNowPlayUpdateReceiveFlag();
    }

    /**
     * @brief This method is to get current playing channel index.
     * @return int : Returns current playing channel index.
     */
    @Override
    public int getCurrentChannelIndex() {
        return mSiriusxmPlaybackControlModel.getCurrentChannelIndex();
    }

    /**
     * @brief This method is called to get channel index change if channel index = -1
     *        in Linear Tuner.-1 Occurs in case if channel list is null and not updated.
     * @return int : Return Channel index value.
     */
    @Override
    public int getCurrentChannelIndexFromEmma() {
        return mSiriusxmPlaybackControlModel.getCurrentChannelIndexFromEmma();
    }

    /**
     * @brief Method used to notify play head controls.
     * @param playHeadControl : Object containing play head control data.
     */
    @Override
    public void notifyPlayHeadControl(PlayHeadControl playHeadControl) {
        mSiriusxmPlaybackControlView.notifyPlayHeadControl(playHeadControl);
    }

    /**
     * @brief    Method to find nearest available channel index, in case of invalid channel number.
     * @param    seekDirection : Seek direction (next/previous).
     * @return   int : Channel index.
     */
    @Override
    public int nearChannelFinder(int seekDirection) {
        return mSiriusxmPlaybackControlModel.nearChannelFinder(seekDirection);
    }

    /**
     * @brief  Method for get current channel Information for siriusxm.
     * @return ChannelInfo : Currently playing channel info.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        TraceLog.log(Log.INFO, TAG, "getCurrentChannelInfo is called");
        return mSiriusxmPlaybackControlModel.getCurrentChannelInfo();
    }
}
