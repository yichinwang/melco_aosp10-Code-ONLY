///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    ProjectionMediaStatus.java
/// @brief   ProjectionMediaStatus.
/// @details Media Status of Aap or CarPlay.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-15                  zhangshuo                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay;

public class ProjectionMediaStatus {
    private int mState;
    private String mSource;
    private int mPlaybackSeconds;
    private boolean mShuffle;
    boolean mRepeat;
    boolean mRepeatOne;

    /**
     * Get State.
     * @return mState.
     */
    public int getState() {
        return mState;
    }

    /**
     * Set State.
     * @param state.
     */
    public void setState(int state) {
        this.mState = state;
    }

    /**
     * Get Source.
     * @return mSource.
     */
    public String getSource() {
        return mSource;
    }

    /**
     * Set source.
     * @param source.
     */
    public void setSource(String source) {
        this.mSource = source;
    }

    /**
     * Get Playback Seconds.
     * @return mPlaybackSeconds.
     */
    public int getPlaybackSeconds() {
        return mPlaybackSeconds;
    }

    /**
     * Set Playback Seconds.
     * @param playbackSeconds.
     */
    public void setPlaybackSeconds(int playbackSeconds) {
        this.mPlaybackSeconds = playbackSeconds;
    }

    /**
     * Get shuffle.
     * @return mShuffle.
     */
    public boolean isShuffle() {
        return mShuffle;
    }

    /**
     * Set shuffle.
     * @param shuffle.
     */
    public void setShuffle(boolean shuffle) {
        this.mShuffle = shuffle;
    }

    /**
     * Get repeat.
     * @return mRepeat.
     */
    public boolean isRepeat() {
        return mRepeat;
    }

    /**
     * Set repeat.
     * @param repeat.
     */
    public void setRepeat(boolean repeat) {
        this.mRepeat = repeat;
    }

    /**
     * Get repeat one.
     * @return mRepeatOne.
     */
    public boolean isRepeatOne() {
        return mRepeatOne;
    }

    /**
     * Set repeat one.
     * @param repeatOne.
     */
    public void setRepeatOne(boolean repeatOne) {
        this.mRepeatOne = repeatOne;
    }

}
