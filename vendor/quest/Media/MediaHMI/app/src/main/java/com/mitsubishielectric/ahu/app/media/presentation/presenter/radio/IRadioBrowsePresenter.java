/**
 * @file        IRadioBrowsePresenter.java
 * @brief       This file contains the MediaBasePresenter methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;


/**
 * @brief This interface is for
 *        {@link IRadioBrowsePresenter}.
 */
public interface IRadioBrowsePresenter extends IMediaBasePresenter {

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);
}
