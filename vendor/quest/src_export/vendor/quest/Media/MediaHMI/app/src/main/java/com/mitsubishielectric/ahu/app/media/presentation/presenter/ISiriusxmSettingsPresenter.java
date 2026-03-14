/**
 * @file        ISiriusxmSettingsPresenter.java
 * @brief       This file contains the siriusxm setting presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;

import java.util.List;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.presentation.presenter.SiriusxmSettingsPresenterImpl}
 */
public interface ISiriusxmSettingsPresenter extends IMediaBasePresenter {
    /**
     * @brief  Method to get siriusxm setting list.
     * @return List :  Array list of type SiriusxmSettingsListItem.
     */
    List<SiriusxmSettingsListItem> getAvailableSiriusxmSettingsListCategory();
}
