/**
 * @file        IAuxPlayingPresenter.java
 * @brief       This file contains the aux playing presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana VG
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;

/**
 * @brief   This interface is for
 *          {@link
 *          AuxPlayingPresenterImpl}
 */
public interface IAuxPlayingPresenter extends IMediaBasePresenter {

    /**
     * Method to get current device name
     */
    String getDeviceName(int sourceType);
}
