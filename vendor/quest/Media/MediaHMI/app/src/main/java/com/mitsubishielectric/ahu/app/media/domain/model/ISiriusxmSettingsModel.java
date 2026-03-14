/**
 * @file        ISiriusxmSettingsModel.java
 * @brief       Interface for SiriusxmSettings Model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link com.mitsubishielectric.ahu.app.media.domain.model.SiriusxmSettingsModelImpl}
 */
public interface ISiriusxmSettingsModel extends IMediaBaseModel {
    /**
     * @brief  Method to get siriusxm setting list.
     * @return List :  Array list of type SiriusxmSettingsListItem.
     */
    List<SiriusxmSettingsListItem> getAvailableSiriusxmSettingsListCategory();
}
