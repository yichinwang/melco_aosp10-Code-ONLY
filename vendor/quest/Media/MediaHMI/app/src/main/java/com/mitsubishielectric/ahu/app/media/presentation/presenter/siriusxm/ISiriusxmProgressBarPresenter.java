/**
 * @file        ISiriusxmProgressBarPresenter.java
 * @brief       This file contains the progress bar siriusxm presenter interface methods.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;

/**
 * @brief This interface is for
 *        {@link SiriusxmProgressBarPresenterImpl}.
 */
public interface ISiriusxmProgressBarPresenter extends IMediaBasePresenter {
    /**
     * @brief This method is used to notify the live progress update for now playing screen.
     * @param liveProgress : Object for live progress now playing update details.
     */
    void onNotifyLiveProgressChange(LiveProgress liveProgress);

    /**
     * @brief  This method is called to get the current live progress.
     * @return LiveProgress : The saved current live progress.
     */
    LiveProgress getCurrentLiveProgress();
}
