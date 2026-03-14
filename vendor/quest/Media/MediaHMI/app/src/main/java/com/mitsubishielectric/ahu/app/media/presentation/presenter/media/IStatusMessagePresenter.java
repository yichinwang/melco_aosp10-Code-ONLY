/**
 * @file        IStatusMessagePresenter.java
 * @brief       This file contains the status message presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;

/**
 * @brief   This interface is for
 *        {@link com.mitsubishielectric.ahu.app.media.presentation.presenter.media.StatusMessagePresenterImpl}
 */
public interface IStatusMessagePresenter extends IMediaBasePresenter {
    /**
     *Method to get current track information.
     */
    TrackInfo getCurrentTrackInfo();

    /**
     *Method to get current device name.
     */
    String getDeviceName(int sourceType);

    /**
     * Method to get GetStartedButtonActivatedStatus
     */
    void getStartedButtonActivated();


}
