/**
 * @file        ISiriusxmProgressBarModel.java
 * @brief       Interface for siriusxm progress bar model.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;

/**
 * @brief This interface is for
 *        {@link SiriusxmProgressBarModelImpl}.
 */
public interface ISiriusxmProgressBarModel extends IMediaBaseModel {

    /**
     * @brief  This method is called to get the current live progress.
     * @return LiveProgress : The saved current live progress.
     */
    LiveProgress getCurrentLiveProgress();
}
