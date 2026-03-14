/**
 * @file        MediaProgress.java
 * @brief       This file contains the media progress time information
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

/**
 * @brief   Implementation for MediaProgress class.
 *          MediaProgress contains the implementations required for Media Playtime Progress
 *          information.
 */
public class MediaProgress {
    /**
     * Elapsed time in milli seconds
     */
    private int mElapsedTime;
    /**
     * Total time in milli seconds
     */
    private int mTotalTime;

    /**
     * @brief MediaProgress Constructor
     * @param elapsedTime : elapsed time in milli seconds
     * @param totalTime : remaining time in milli seconds
     */
    public MediaProgress(int elapsedTime, int totalTime) {
        mElapsedTime = elapsedTime;
        mTotalTime = totalTime;
    }

    /**
     * @brief Function to get elapsed time
     * @return int : elapsed time in milli seconds
     */
    public int getElapsedTime() {
        return mElapsedTime;
    }

    /**
     * @brief Function to get total time
     * @return int : total time in milli seconds
     */
    public int getTotalTime() {
        return mTotalTime;
    }
}
