/**
 * @file       LinearTunerCallback.java.
 * @brief      This file contains Siriusxm LinearTunerCallback
 *             interface methods.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener;

import android.os.Parcelable;

/**
 * @brief This interface is for SiriusxmPlayingFragment class.
 */
public interface LinearTunerCallback extends Parcelable {

    /**
     * @brief Method to do LinearTuner Transaction.
     * @param channelIndex       : Channel Index to be passed from Now Playing.
     * @param channelMode        : Channel Mode, prev or next.
     * @param directTuneCallback : Instance of DirectTuneCallback.
     */
    void doLinearTunerTransaction(int channelIndex, int channelMode, DirectTuneCallback directTuneCallback);

    /**
     * @brief Method to set the background image while exiting linear tuner.
     */
    void setBackgroundOnExit();

    /**
     * @brief Method to remove the background image and lineratuner show status while launching linear tuner.
     */
    void linearTunerFragmentCreated();

    /**
     * @brief Method to set the background image and lineratuner hide status while exiting linear tuner.
     */
    void linearTunerFragmentDestroyed();
}
