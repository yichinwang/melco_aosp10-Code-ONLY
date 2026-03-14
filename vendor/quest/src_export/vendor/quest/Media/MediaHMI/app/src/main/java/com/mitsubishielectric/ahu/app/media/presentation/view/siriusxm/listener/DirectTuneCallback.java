/**
 * @file        DirectTuneCallback.java.
 * @brief       This file contains SiriusXM DirectTuneCallback interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Sandra.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener;

import android.os.Parcelable;

/**
 * @brief This interface is for SiriusxmNowPlayingFragment class.
 */
public interface DirectTuneCallback extends Parcelable {

    /**
     * @brief Method to show DirectTune fragment from SiriusxmNowPlayingFragment.
     */
    void addDirectTune();

    /**
     * @brief Method to dismiss DirectTune during screen navigation.
     */
    void dismissDirectTune();

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    void onTuneKnobScrollLeftForDirectTune(int stepSize);

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    void onTuneKnobScrollRightForDirectTune(int stepSize);
}